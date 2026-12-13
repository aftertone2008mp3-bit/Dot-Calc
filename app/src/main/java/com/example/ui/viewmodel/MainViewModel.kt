package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.CalculationHistoryEntity
import com.example.data.preferences.AppThemeMode
import com.example.data.preferences.CalculatorMode
import com.example.data.preferences.UserPreferences
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.CalcRepository
import com.example.engine.AngleUnit
import com.example.engine.MathExpressionEngine
import com.example.engine.MathResult
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CalculatorUiState(
    val expression: String = "",
    val liveResult: String = "0",
    val errorMessage: String? = null,
    val justEvaluated: Boolean = false,
    val isSecondFn: Boolean = false,
    val angleUnit: AngleUnit = AngleUnit.DEG,
    val lastAnswer: String = "0"
)

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(
    private val preferencesRepository: UserPreferencesRepository,
    private val calcRepository: CalcRepository
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = preferencesRepository.preferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserPreferences()
        )

    private val _historyQuery = MutableStateFlow("")
    val historyQuery: StateFlow<String> = _historyQuery.asStateFlow()

    val historyItems: StateFlow<List<CalculationHistoryEntity>> = _historyQuery
        .flatMapLatest { query ->
            if (query.isBlank()) calcRepository.getAllHistory()
            else calcRepository.searchHistory(query.trim())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _calcState = MutableStateFlow(CalculatorUiState())
    val calcState: StateFlow<CalculatorUiState> = _calcState.asStateFlow()

    private val _easterEggActive = MutableStateFlow(false)
    val easterEggActive: StateFlow<Boolean> = _easterEggActive.asStateFlow()

    private var angleUnitInitialized = false

    init {
        viewModelScope.launch {
            preferencesRepository.preferencesFlow.collect { prefs ->
                if (!angleUnitInitialized) {
                    angleUnitInitialized = true
                    _calcState.update { it.copy(angleUnit = prefs.defaultAngleUnit) }
                }
            }
        }
    }

    fun selectMode(mode: CalculatorMode) {
        viewModelScope.launch {
            preferencesRepository.setLastMode(mode)
        }
    }

    fun onDigit(digit: String) {
        _calcState.update { state ->
            val base = if (state.justEvaluated) "" else state.expression
            val next = if (base == "0" && digit == "0") "0" else base + digit
            recalculate(state.copy(expression = next, justEvaluated = false, errorMessage = null))
        }
    }

    fun onDecimalPoint() {
        _calcState.update { state ->
            val base = if (state.justEvaluated) "" else state.expression
            // Prevent multiple decimals in the current number token
            val trailingToken = base.takeLastWhile { it.isDigit() || it == '.' }
            if (trailingToken.contains('.')) return@update state
            val addition = if (base.isEmpty() || !base.last().isDigit()) "0." else "."
            recalculate(state.copy(expression = base + addition, justEvaluated = false, errorMessage = null))
        }
    }

    fun onOperator(op: String) {
        _calcState.update { state ->
            val expr = state.expression
            if (expr.isEmpty()) {
                if (op == "−" || op == "-") {
                    return@update recalculate(state.copy(expression = "−", justEvaluated = false, errorMessage = null))
                }
                return@update state
            }
            val operators = setOf('+', '−', '-', '×', '*', '÷', '/', '^')
            val lastChar = expr.last()
            val nextExpr = when {
                lastChar in operators -> expr.dropLast(1) + op
                lastChar == '(' && op != "−" -> expr
                else -> expr + op
            }
            recalculate(state.copy(expression = nextExpr, justEvaluated = false, errorMessage = null))
        }
    }

    fun onPercent() {
        _calcState.update { state ->
            val expr = state.expression
            if (expr.isEmpty()) return@update state
            val last = expr.last()
            if (last.isDigit() || last == ')' || last == 'π' || last == 'e') {
                recalculate(state.copy(expression = "$expr%", justEvaluated = false, errorMessage = null))
            } else {
                state
            }
        }
    }

    fun onParenthesis(paren: String) {
        _calcState.update { state ->
            val base = if (state.justEvaluated && paren == "(") "" else state.expression
            if (paren == ")") {
                val openCount = base.count { it == '(' }
                val closeCount = base.count { it == ')' }
                if (openCount <= closeCount || base.isEmpty() || base.last() == '(') {
                    return@update state
                }
            }
            recalculate(state.copy(expression = base + paren, justEvaluated = false, errorMessage = null))
        }
    }

    fun onToggleSign() {
        _calcState.update { state ->
            val expr = state.expression
            if (expr.isEmpty()) {
                return@update recalculate(state.copy(expression = "−", justEvaluated = false, errorMessage = null))
            }
            // Wrap or toggle sign on trailing number or whole expression
            val next = if (expr.startsWith("−") && expr.drop(1).all { it.isDigit() || it == '.' }) {
                expr.drop(1)
            } else if (expr.all { it.isDigit() || it == '.' }) {
                if (expr == "0") expr else "−$expr"
            } else {
                val idx = expr.indexOfLast { !it.isDigit() && it != '.' }
                if (idx == -1) {
                    "−$expr"
                } else {
                    val prefix = expr.substring(0, idx + 1)
                    val num = expr.substring(idx + 1)
                    if (prefix.endsWith("(−")) {
                        prefix.dropLast(2) + num
                    } else if (num.isNotEmpty()) {
                        "$prefix(−$num)"
                    } else {
                        "${expr}−"
                    }
                }
            }
            recalculate(state.copy(expression = next, justEvaluated = false, errorMessage = null))
        }
    }

    fun onFunction(fnPrefix: String) {
        _calcState.update { state ->
            val base = if (state.justEvaluated) "" else state.expression
            recalculate(state.copy(expression = base + fnPrefix, justEvaluated = false, errorMessage = null))
        }
    }

    fun onConstant(symbol: String) {
        _calcState.update { state ->
            val base = if (state.justEvaluated) "" else state.expression
            recalculate(state.copy(expression = base + symbol, justEvaluated = false, errorMessage = null))
        }
    }

    fun onPostfixToken(token: String) {
        _calcState.update { state ->
            val expr = state.expression
            if (expr.isEmpty()) return@update state
            recalculate(state.copy(expression = expr + token, justEvaluated = false, errorMessage = null))
        }
    }

    fun onScientificNotationE() {
        _calcState.update { state ->
            val expr = state.expression
            if (expr.isEmpty() || !expr.last().isDigit()) return@update state
            recalculate(state.copy(expression = "${expr}E", justEvaluated = false, errorMessage = null))
        }
    }

    fun onReciprocal() {
        _calcState.update { state ->
            val expr = state.expression
            if (expr.isEmpty()) {
                recalculate(state.copy(expression = "1÷(", justEvaluated = false, errorMessage = null))
            } else {
                recalculate(state.copy(expression = "1÷($expr)", justEvaluated = false, errorMessage = null))
            }
        }
    }

    fun onAnswerInsert() {
        _calcState.update { state ->
            val base = if (state.justEvaluated) "" else state.expression
            val ans = state.lastAnswer
            recalculate(state.copy(expression = base + ans, justEvaluated = false, errorMessage = null))
        }
    }

    fun onBackspace() {
        _calcState.update { state ->
            if (state.expression.isEmpty()) return@update state
            if (state.justEvaluated) {
                return@update recalculate(state.copy(expression = "", liveResult = "0", justEvaluated = false, errorMessage = null))
            }
            val expr = state.expression
            val multiTokens = listOf("sin⁻¹(", "cos⁻¹(", "tan⁻¹(", "cbrt(", "sqrt(", "sin(", "cos(", "tan(", "abs(", "exp(", "log(", "ln(", "10^(", "e^(")
            val matched = multiTokens.firstOrNull { expr.endsWith(it) }
            val next = if (matched != null) expr.dropLast(matched.length) else expr.dropLast(1)
            recalculate(state.copy(expression = next, errorMessage = null))
        }
    }

    fun onClearAll() {
        _calcState.update {
            it.copy(
                expression = "",
                liveResult = "0",
                errorMessage = null,
                justEvaluated = false
            )
        }
    }

    fun onToggleSecondFn() {
        _calcState.update { it.copy(isSecondFn = !it.isSecondFn) }
    }

    fun onToggleAngleUnit() {
        _calcState.update { state ->
            val next = if (state.angleUnit == AngleUnit.DEG) AngleUnit.RAD else AngleUnit.DEG
            recalculate(state.copy(angleUnit = next))
        }
    }

    fun onEquals(mode: CalculatorMode) {
        val current = _calcState.value
        val raw = current.expression.trim()

        // Hidden Easter Egg interception strictly in Simple mode
        if (mode == CalculatorMode.SIMPLE && MathExpressionEngine.isEasterEggTrigger(raw)) {
            _easterEggActive.value = true
            return
        }

        if (raw.isEmpty()) return

        val precision = preferences.value.decimalPrecision
        when (val result = MathExpressionEngine.evaluate(raw, current.angleUnit, precision)) {
            is MathResult.Success -> {
                _calcState.update {
                    it.copy(
                        expression = result.formatted,
                        liveResult = result.formatted,
                        errorMessage = null,
                        justEvaluated = true,
                        lastAnswer = result.formatted
                    )
                }
                viewModelScope.launch {
                    calcRepository.recordCalculation(
                        expression = raw,
                        result = result.formatted,
                        mode = mode.name
                    )
                }
            }
            is MathResult.Error -> {
                _calcState.update {
                    it.copy(errorMessage = result.message, justEvaluated = false)
                }
            }
        }
    }

    fun dismissEasterEgg() {
        _easterEggActive.value = false
        onClearAll()
    }

    // Memory functions
    fun memoryClear() {
        viewModelScope.launch {
            preferencesRepository.setMemory(0.0, false)
        }
    }

    fun memoryRecall() {
        val prefs = preferences.value
        val memStr = MathExpressionEngine.formatNumber(prefs.memoryValue, prefs.decimalPrecision)
        _calcState.update { state ->
            val base = if (state.justEvaluated) "" else state.expression
            recalculate(state.copy(expression = base + memStr, justEvaluated = false, errorMessage = null))
        }
    }

    fun memoryAdd() {
        val currentVal = currentEvaluatedDouble() ?: return
        val prefs = preferences.value
        viewModelScope.launch {
            preferencesRepository.setMemory(prefs.memoryValue + currentVal, true)
        }
    }

    fun memorySubtract() {
        val currentVal = currentEvaluatedDouble() ?: return
        val prefs = preferences.value
        viewModelScope.launch {
            preferencesRepository.setMemory(prefs.memoryValue - currentVal, true)
        }
    }

    private fun currentEvaluatedDouble(): Double? {
        val state = _calcState.value
        val precision = preferences.value.decimalPrecision
        if (state.expression.isEmpty()) return state.liveResult.toDoubleOrNull()
        return when (val res = MathExpressionEngine.evaluate(state.expression, state.angleUnit, precision)) {
            is MathResult.Success -> res.value
            is MathResult.Error -> null
        }
    }

    fun loadFromHistory(item: CalculationHistoryEntity, loadResult: Boolean = true) {
        val value = if (loadResult) item.result else item.expression
        _calcState.update { state ->
            recalculate(state.copy(expression = value, justEvaluated = loadResult, errorMessage = null))
        }
    }

    fun updateHistoryQuery(query: String) {
        _historyQuery.value = query
    }

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch { calcRepository.deleteHistoryItem(id) }
    }

    fun clearAllHistory() {
        viewModelScope.launch { calcRepository.clearHistory() }
    }

    fun recordCustomCalculation(expression: String, result: String, mode: String) {
        viewModelScope.launch {
            calcRepository.recordCalculation(expression, result, mode)
        }
    }

    // Settings mutations
    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setSoundEnabled(enabled) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setHapticsEnabled(enabled) }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { preferencesRepository.setThemeMode(mode) }
    }

    fun setDecimalPrecision(precision: Int) {
        viewModelScope.launch {
            preferencesRepository.setDecimalPrecision(precision)
            _calcState.update { recalculate(it, precision) }
        }
    }

    fun setDefaultAngleUnit(unit: AngleUnit) {
        viewModelScope.launch {
            preferencesRepository.setDefaultAngleUnit(unit)
            _calcState.update { recalculate(it.copy(angleUnit = unit)) }
        }
    }

    private fun recalculate(
        state: CalculatorUiState,
        precisionOverride: Int? = null
    ): CalculatorUiState {
        if (state.expression.isEmpty()) {
            return state.copy(liveResult = "0", errorMessage = null)
        }
        val precision = precisionOverride ?: preferences.value.decimalPrecision
        return when (val res = MathExpressionEngine.evaluate(state.expression, state.angleUnit, precision)) {
            is MathResult.Success -> state.copy(liveResult = res.formatted, errorMessage = null)
            is MathResult.Error -> state.copy(liveResult = state.liveResult) // Don't flash errors mid-typing
        }
    }

    class Factory(
        private val preferencesRepository: UserPreferencesRepository,
        private val calcRepository: CalcRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(preferencesRepository, calcRepository) as T
        }
    }
}
