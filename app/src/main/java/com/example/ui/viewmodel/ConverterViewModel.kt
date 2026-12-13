package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.RecentConversionEntity
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.CalcRepository
import com.example.data.repository.CurrencyRatesState
import com.example.data.repository.CurrencyRepository
import com.example.engine.ConversionCategory
import com.example.engine.ConversionUnit
import com.example.engine.MathExpressionEngine
import com.example.engine.UnitConverterEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ConverterUiState(
    val category: ConversionCategory = ConversionCategory.LENGTH,
    val fromUnit: ConversionUnit = UnitConverterEngine.unitsFor(ConversionCategory.LENGTH)[2], // Meter
    val toUnit: ConversionUnit = UnitConverterEngine.unitsFor(ConversionCategory.LENGTH)[3],   // Kilometer
    val inputText: String = "1",
    val outputText: String = "0.001",
    val currencyState: CurrencyRatesState = CurrencyRatesState.Loading
)

class ConverterViewModel(
    private val currencyRepository: CurrencyRepository,
    private val calcRepository: CalcRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ConverterUiState())
    val uiState: StateFlow<ConverterUiState> = _uiState.asStateFlow()

    val recentConversions: StateFlow<List<RecentConversionEntity>> = calcRepository
        .getRecentConversions()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun selectCategory(category: ConversionCategory) {
        val units = UnitConverterEngine.unitsFor(category)
        val from = units.first()
        val to = units.getOrElse(1) { units.first() }
        _uiState.update {
            it.copy(
                category = category,
                fromUnit = from,
                toUnit = to,
                inputText = "1"
            )
        }
        if (category == ConversionCategory.CURRENCY) {
            refreshCurrencyRates(forceRefresh = false)
        } else {
            recompute()
        }
    }

    fun selectFromUnit(unit: ConversionUnit) {
        _uiState.update { it.copy(fromUnit = unit) }
        recompute()
    }

    fun selectToUnit(unit: ConversionUnit) {
        _uiState.update { it.copy(toUnit = unit) }
        recompute()
    }

    fun swapUnits() {
        _uiState.update { state ->
            state.copy(fromUnit = state.toUnit, toUnit = state.fromUnit)
        }
        recompute()
    }

    fun onKeypadDigit(digit: String) {
        _uiState.update { state ->
            val current = state.inputText
            val next = when {
                digit == "." && current.contains(".") -> current
                digit == "." && current.isEmpty() -> "0."
                current == "0" && digit != "." -> digit
                else -> current + digit
            }
            state.copy(inputText = next)
        }
        recompute()
    }

    fun onKeypadToggleNegative() {
        _uiState.update { state ->
            if (state.category != ConversionCategory.TEMPERATURE) return@update state
            val next = if (state.inputText.startsWith("-")) {
                state.inputText.drop(1)
            } else {
                "-${state.inputText}"
            }
            state.copy(inputText = next)
        }
        recompute()
    }

    fun onKeypadBackspace() {
        _uiState.update { state ->
            val next = if (state.inputText.length <= 1) "0" else state.inputText.dropLast(1)
            state.copy(inputText = next)
        }
        recompute()
    }

    fun onKeypadClear() {
        _uiState.update { it.copy(inputText = "0") }
        recompute()
    }

    fun setInputTextDirect(text: String) {
        _uiState.update { it.copy(inputText = text) }
        recompute()
    }

    fun refreshCurrencyRates(forceRefresh: Boolean = true) {
        viewModelScope.launch {
            _uiState.update { it.copy(currencyState = CurrencyRatesState.Loading) }
            val result = currencyRepository.fetchRates(forceRefresh = forceRefresh)
            _uiState.update { it.copy(currencyState = result) }
            recompute()
        }
    }

    fun saveCurrentToRecent() {
        val state = _uiState.value
        val output = state.outputText
        if (output == "—" || output == "ERROR") return
        viewModelScope.launch {
            calcRepository.recordConversion(
                category = state.category.name,
                fromUnitId = state.fromUnit.id,
                toUnitId = state.toUnit.id,
                inputValue = state.inputText,
                outputValue = output
            )
        }
    }

    fun restoreRecent(item: RecentConversionEntity) {
        val cat = runCatching { ConversionCategory.valueOf(item.category) }.getOrNull() ?: return
        val from = UnitConverterEngine.findUnit(cat, item.fromUnitId) ?: return
        val to = UnitConverterEngine.findUnit(cat, item.toUnitId) ?: return
        _uiState.update {
            it.copy(
                category = cat,
                fromUnit = from,
                toUnit = to,
                inputText = item.inputValue
            )
        }
        if (cat == ConversionCategory.CURRENCY) {
            refreshCurrencyRates(forceRefresh = false)
        } else {
            recompute()
        }
    }

    private fun recompute() {
        viewModelScope.launch {
            val precision = preferencesRepository.preferencesFlow.first().decimalPrecision
            _uiState.update { state ->
                val inputVal = state.inputText.toDoubleOrNull()
                if (inputVal == null) {
                    return@update state.copy(outputText = "—")
                }

                val out = if (state.category == ConversionCategory.CURRENCY) {
                    when (val cs = state.currencyState) {
                        is CurrencyRatesState.Ready -> {
                            val converted = UnitConverterEngine.convertCurrency(
                                value = inputVal,
                                fromCode = state.fromUnit.id,
                                toCode = state.toUnit.id,
                                ratesRelativeToBase = cs.rates
                            )
                            if (converted == null) "—"
                            else MathExpressionEngine.formatNumber(converted, precision.coerceAtMost(4))
                        }
                        else -> "—"
                    }
                } else {
                    val converted = UnitConverterEngine.convertOffline(inputVal, state.fromUnit, state.toUnit)
                    if (converted.isNaN() || converted.isInfinite()) "ERROR"
                    else MathExpressionEngine.formatNumber(converted, precision)
                }
                state.copy(outputText = out)
            }
        }
    }

    class Factory(
        private val currencyRepository: CurrencyRepository,
        private val calcRepository: CalcRepository,
        private val preferencesRepository: UserPreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ConverterViewModel(currencyRepository, calcRepository, preferencesRepository) as T
        }
    }
}
