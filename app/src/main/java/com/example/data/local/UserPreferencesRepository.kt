package com.example.data.local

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
import com.example.data.model.AppLanguage
import com.example.data.model.ProfileIds
import com.example.data.model.SupportedCurrencies
import com.example.data.model.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "rupiyal_satha_prefs")

data class UserPreferences(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val displayCurrency: String = "LKR",
    val themePreference: ThemePreference = ThemePreference.LIGHT,
    val autoFetchRates: Boolean = true,
    val lastRateSyncMillis: Long = 0L,
    val lastSyncWasLive: Boolean = false,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 20,
    val reminderMinute: Int = 0,
    val activeProfileId: String = ProfileIds.DEFAULT_ME,
    val predefinedMonthlyBudgetLkr: Double = DEFAULT_PREDEFINED_MONTHLY_BUDGET_LKR,
    val exchangeRatesLkrPerUnit: Map<String, Double> = SupportedCurrencies.all.associate { it.code to it.defaultLkrPerUnit }
) {
    companion object {
        const val DEFAULT_PREDEFINED_MONTHLY_BUDGET_LKR = 100_000.0
    }
}

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val DISPLAY_CURRENCY = stringPreferencesKey("display_currency")
        val THEME_PREFERENCE = stringPreferencesKey("theme_preference")
        val AUTO_FETCH_RATES = booleanPreferencesKey("auto_fetch_rates")
        val LAST_RATE_SYNC = longPreferencesKey("last_rate_sync")
        val LAST_SYNC_WAS_LIVE = booleanPreferencesKey("last_sync_was_live")
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val ACTIVE_PROFILE_ID = stringPreferencesKey("active_profile_id")
        val PREDEFINED_MONTHLY_BUDGET_LKR = doublePreferencesKey("predefined_monthly_budget_lkr")

        fun fxRateKey(currencyCode: String): Preferences.Key<Double> =
            doublePreferencesKey("fx_rate_${currencyCode.uppercase()}")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val language = runCatching {
            AppLanguage.valueOf(prefs[Keys.LANGUAGE] ?: AppLanguage.ENGLISH.name)
        }.getOrDefault(AppLanguage.ENGLISH)

        val theme = runCatching {
            ThemePreference.valueOf(prefs[Keys.THEME_PREFERENCE] ?: ThemePreference.LIGHT.name)
        }.getOrDefault(ThemePreference.LIGHT)

        val storedRates = extractRatesMap(prefs)

        UserPreferences(
            language = language,
            displayCurrency = prefs[Keys.DISPLAY_CURRENCY] ?: "LKR",
            themePreference = theme,
            autoFetchRates = prefs[Keys.AUTO_FETCH_RATES] ?: true,
            lastRateSyncMillis = prefs[Keys.LAST_RATE_SYNC] ?: 0L,
            lastSyncWasLive = prefs[Keys.LAST_SYNC_WAS_LIVE] ?: false,
            reminderEnabled = prefs[Keys.REMINDER_ENABLED] ?: false,
            reminderHour = prefs[Keys.REMINDER_HOUR] ?: 20,
            reminderMinute = prefs[Keys.REMINDER_MINUTE] ?: 0,
            activeProfileId = prefs[Keys.ACTIVE_PROFILE_ID] ?: ProfileIds.DEFAULT_ME,
            predefinedMonthlyBudgetLkr = prefs[Keys.PREDEFINED_MONTHLY_BUDGET_LKR]
                ?.takeIf { it > 0.0 }
                ?: UserPreferences.DEFAULT_PREDEFINED_MONTHLY_BUDGET_LKR,
            exchangeRatesLkrPerUnit = storedRates
        )
    }

    val storedExchangeRates: Flow<Map<String, Double>> = context.dataStore.data.map { prefs ->
        extractRatesMap(prefs)
    }

    private fun extractRatesMap(prefs: Preferences): Map<String, Double> {
        val map = SupportedCurrencies.all.associate { it.code to it.defaultLkrPerUnit }.toMutableMap()
        SupportedCurrencies.all.forEach { spec ->
            val stored = prefs[Keys.fxRateKey(spec.code)]
            if (stored != null && stored > 0.0) {
                map[spec.code] = stored
            }
        }
        map["LKR"] = 1.0
        return map
    }

    suspend fun saveExchangeRates(
        ratesLkrPerUnit: Map<String, Double>,
        timestampMillis: Long,
        wasLive: Boolean
    ) {
        context.dataStore.edit { prefs ->
            SupportedCurrencies.all.forEach { spec ->
                val value = if (spec.code == "LKR") {
                    1.0
                } else {
                    ratesLkrPerUnit[spec.code]?.takeIf { it > 0.0 }
                }
                if (value != null && value > 0.0) {
                    prefs[Keys.fxRateKey(spec.code)] = value
                }
            }
            prefs[Keys.LAST_RATE_SYNC] = timestampMillis
            prefs[Keys.LAST_SYNC_WAS_LIVE] = wasLive
        }
    }

    suspend fun saveSingleExchangeRate(currencyCode: String, lkrPerUnit: Double) {
        if (lkrPerUnit <= 0.0) return
        context.dataStore.edit { prefs ->
            prefs[Keys.fxRateKey(currencyCode)] = if (currencyCode.equals("LKR", ignoreCase = true)) 1.0 else lkrPerUnit
            prefs[Keys.LAST_RATE_SYNC] = System.currentTimeMillis()
            prefs[Keys.LAST_SYNC_WAS_LIVE] = false
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.name }
    }

    suspend fun setDisplayCurrency(currencyCode: String) {
        context.dataStore.edit { it[Keys.DISPLAY_CURRENCY] = currencyCode }
    }

    suspend fun setThemePreference(theme: ThemePreference) {
        context.dataStore.edit { it[Keys.THEME_PREFERENCE] = theme.name }
    }

    suspend fun setAutoFetchRates(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_FETCH_RATES] = enabled }
    }

    suspend fun updateRateSyncStatus(timestampMillis: Long, wasLive: Boolean) {
        context.dataStore.edit {
            it[Keys.LAST_RATE_SYNC] = timestampMillis
            it[Keys.LAST_SYNC_WAS_LIVE] = wasLive
        }
    }

    suspend fun setReminderSettings(enabled: Boolean, hour: Int = 20, minute: Int = 0) {
        context.dataStore.edit {
            it[Keys.REMINDER_ENABLED] = enabled
            it[Keys.REMINDER_HOUR] = hour
            it[Keys.REMINDER_MINUTE] = minute
        }
    }

    suspend fun setActiveProfileId(profileId: String) {
        context.dataStore.edit { it[Keys.ACTIVE_PROFILE_ID] = profileId }
    }

    suspend fun setPredefinedMonthlyBudgetLkr(limitLkr: Double) {
        if (limitLkr > 0.0) {
            context.dataStore.edit { it[Keys.PREDEFINED_MONTHLY_BUDGET_LKR] = limitLkr }
        }
    }
}
