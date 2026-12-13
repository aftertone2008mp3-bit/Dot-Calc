package com.example.data.repository

import com.example.data.network.CurrencyApiService
import com.example.data.preferences.UserPreferencesRepository
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

sealed class CurrencyRatesState {
    data object Loading : CurrencyRatesState()
    data class Ready(
        val rates: Map<String, Double>,
        val lastUpdated: String,
        val isFromCache: Boolean
    ) : CurrencyRatesState()
    data class Error(val message: String) : CurrencyRatesState()
}

class CurrencyRepository(
    private val apiService: CurrencyApiService,
    private val preferencesRepository: UserPreferencesRepository
) {
    private val moshi = Moshi.Builder().build()
    private val mapType = Types.newParameterizedType(
        Map::class.java,
        String::class.java,
        java.lang.Double::class.java
    )
    private val adapter = moshi.adapter<Map<String, Double>>(mapType)

    suspend fun fetchRates(forceRefresh: Boolean = false): CurrencyRatesState = withContext(Dispatchers.IO) {
        val prefs = preferencesRepository.preferencesFlow.first()
        val now = System.currentTimeMillis()
        val cacheFresh = (now - prefs.cachedRatesFetchedAtMillis) < 15 * 60 * 1000L

        if (!forceRefresh && cacheFresh && !prefs.cachedRatesJson.isNullOrBlank()) {
            val cached = runCatching { adapter.fromJson(prefs.cachedRatesJson) }.getOrNull()
            if (!cached.isNullOrEmpty()) {
                return@withContext CurrencyRatesState.Ready(
                    rates = cached,
                    lastUpdated = prefs.cachedRatesTimestamp ?: "Cached",
                    isFromCache = true
                )
            }
        }

        try {
            val response = apiService.getLatestUsdRates()
            if (response.result.equals("success", ignoreCase = true) && response.rates.isNotEmpty()) {
                val timestamp = response.timeLastUpdateUtc
                    ?.replace(" +0000", " UTC")
                    ?: "Live"
                val json = adapter.toJson(response.rates)
                preferencesRepository.saveCachedCurrencyRates(json, timestamp, now)
                CurrencyRatesState.Ready(
                    rates = response.rates,
                    lastUpdated = timestamp,
                    isFromCache = false
                )
            } else {
                fallbackToCachedOrError(prefs.cachedRatesJson, prefs.cachedRatesTimestamp, "Exchange rate provider returned an invalid response.")
            }
        } catch (e: Exception) {
            fallbackToCachedOrError(
                prefs.cachedRatesJson,
                prefs.cachedRatesTimestamp,
                "Unable to retrieve live exchange rates. Check your connection and retry."
            )
        }
    }

    private fun fallbackToCachedOrError(
        cachedJson: String?,
        cachedTimestamp: String?,
        errorMessage: String
    ): CurrencyRatesState {
        if (!cachedJson.isNullOrBlank()) {
            val cached = runCatching { adapter.fromJson(cachedJson) }.getOrNull()
            if (!cached.isNullOrEmpty()) {
                return CurrencyRatesState.Ready(
                    rates = cached,
                    lastUpdated = "${cachedTimestamp ?: "Earlier"} (Cached)",
                    isFromCache = true
                )
            }
        }
        return CurrencyRatesState.Error(errorMessage)
    }
}
