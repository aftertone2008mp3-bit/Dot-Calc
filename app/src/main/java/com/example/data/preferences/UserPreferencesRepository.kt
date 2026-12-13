package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.engine.AngleUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class CalculatorMode(val label: String) {
    SIMPLE("SIMPLE"),
    SCIENTIFIC("SCIENTIFIC"),
    CONVERTER("CONVERTER"),
    MORE("MORE")
}

enum class AppThemeMode(val label: String) {
    AMOLED_DARK("AMOLED DARK"),
    HIGH_CONTRAST_LIGHT("LIGHT MONO"),
    SYSTEM("SYSTEM")
}

data class UserPreferences(
    val lastMode: CalculatorMode = CalculatorMode.SIMPLE,
    val defaultAngleUnit: AngleUnit = AngleUnit.DEG,
    val decimalPrecision: Int = 10,
    val soundEnabled: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val themeMode: AppThemeMode = AppThemeMode.AMOLED_DARK,
    val memoryValue: Double = 0.0,
    val hasMemory: Boolean = false,
    val cachedRatesJson: String? = null,
    val cachedRatesTimestamp: String? = null,
    val cachedRatesFetchedAtMillis: Long = 0L
)

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "dot_calc_prefs")

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val LAST_MODE = stringPreferencesKey("last_mode")
        val ANGLE_UNIT = stringPreferencesKey("angle_unit")
        val DECIMAL_PRECISION = intPreferencesKey("decimal_precision")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val MEMORY_VALUE = doublePreferencesKey("memory_value")
        val HAS_MEMORY = booleanPreferencesKey("has_memory")
        val CACHED_RATES_JSON = stringPreferencesKey("cached_rates_json")
        val CACHED_RATES_TIMESTAMP = stringPreferencesKey("cached_rates_timestamp")
        val CACHED_RATES_FETCHED_MILLIS = longPreferencesKey("cached_rates_fetched_millis")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            lastMode = prefs[Keys.LAST_MODE]?.let { runCatching { CalculatorMode.valueOf(it) }.getOrNull() }
                ?: CalculatorMode.SIMPLE,
            defaultAngleUnit = prefs[Keys.ANGLE_UNIT]?.let { runCatching { AngleUnit.valueOf(it) }.getOrNull() }
                ?: AngleUnit.DEG,
            decimalPrecision = (prefs[Keys.DECIMAL_PRECISION] ?: 10).coerceIn(2, 12),
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: false,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            themeMode = prefs[Keys.THEME_MODE]?.let { runCatching { AppThemeMode.valueOf(it) }.getOrNull() }
                ?: AppThemeMode.AMOLED_DARK,
            memoryValue = prefs[Keys.MEMORY_VALUE] ?: 0.0,
            hasMemory = prefs[Keys.HAS_MEMORY] ?: false,
            cachedRatesJson = prefs[Keys.CACHED_RATES_JSON],
            cachedRatesTimestamp = prefs[Keys.CACHED_RATES_TIMESTAMP],
            cachedRatesFetchedAtMillis = prefs[Keys.CACHED_RATES_FETCHED_MILLIS] ?: 0L
        )
    }

    suspend fun setLastMode(mode: CalculatorMode) {
        context.dataStore.edit { it[Keys.LAST_MODE] = mode.name }
    }

    suspend fun setDefaultAngleUnit(unit: AngleUnit) {
        context.dataStore.edit { it[Keys.ANGLE_UNIT] = unit.name }
    }

    suspend fun setDecimalPrecision(precision: Int) {
        context.dataStore.edit { it[Keys.DECIMAL_PRECISION] = precision.coerceIn(2, 12) }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setMemory(value: Double, hasMemory: Boolean) {
        context.dataStore.edit {
            it[Keys.MEMORY_VALUE] = value
            it[Keys.HAS_MEMORY] = hasMemory
        }
    }

    suspend fun saveCachedCurrencyRates(ratesJson: String, timestamp: String, fetchedAtMillis: Long) {
        context.dataStore.edit {
            it[Keys.CACHED_RATES_JSON] = ratesJson
            it[Keys.CACHED_RATES_TIMESTAMP] = timestamp
            it[Keys.CACHED_RATES_FETCHED_MILLIS] = fetchedAtMillis
        }
    }
}
