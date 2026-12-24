package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.AppLanguage
import com.example.domain.AppThemeMode
import com.example.domain.ClockStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "mathra_settings")

data class UserSettings(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val themeMode: AppThemeMode = AppThemeMode.PREMIUM,
    val clockStyle: ClockStyle = ClockStyle.CELESTIAL_3D,
    val is24HourClock: Boolean = false,
    val reduceAnimations: Boolean = false,
    val notificationsHolidays: Boolean = true,
    val notificationsPoya: Boolean = true,
    val notificationsPersonal: Boolean = true,
    val selectedCityId: String = "colombo",
    val adminPasscodeHash: String = "",
    val weekStartsOnMonday: Boolean = true
)

class SettingsStore(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val THEME = stringPreferencesKey("theme")
        val CLOCK_STYLE = stringPreferencesKey("clock_style")
        val IS_24H = booleanPreferencesKey("is_24h")
        val REDUCE_ANIM = booleanPreferencesKey("reduce_anim")
        val NOTIF_HOLIDAYS = booleanPreferencesKey("notif_holidays")
        val NOTIF_POYA = booleanPreferencesKey("notif_poya")
        val NOTIF_PERSONAL = booleanPreferencesKey("notif_personal")
        val CITY_ID = stringPreferencesKey("city_id")
        val ADMIN_HASH = stringPreferencesKey("admin_hash")
        val WEEK_MONDAY = booleanPreferencesKey("week_monday")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE] ?: "en"),
            themeMode = AppThemeMode.fromId(prefs[Keys.THEME] ?: "premium"),
            clockStyle = ClockStyle.fromId(prefs[Keys.CLOCK_STYLE] ?: "3d"),
            is24HourClock = prefs[Keys.IS_24H] ?: false,
            reduceAnimations = prefs[Keys.REDUCE_ANIM] ?: false,
            notificationsHolidays = prefs[Keys.NOTIF_HOLIDAYS] ?: true,
            notificationsPoya = prefs[Keys.NOTIF_POYA] ?: true,
            notificationsPersonal = prefs[Keys.NOTIF_PERSONAL] ?: true,
            selectedCityId = prefs[Keys.CITY_ID] ?: "colombo",
            adminPasscodeHash = prefs[Keys.ADMIN_HASH] ?: "",
            weekStartsOnMonday = prefs[Keys.WEEK_MONDAY] ?: true
        )
    }

    suspend fun setLanguage(lang: AppLanguage) = context.dataStore.edit { it[Keys.LANGUAGE] = lang.code }
    suspend fun setTheme(theme: AppThemeMode) = context.dataStore.edit { it[Keys.THEME] = theme.id }
    suspend fun setClockStyle(style: ClockStyle) = context.dataStore.edit { it[Keys.CLOCK_STYLE] = style.id }
    suspend fun set24Hour(enabled: Boolean) = context.dataStore.edit { it[Keys.IS_24H] = enabled }
    suspend fun setReduceAnimations(enabled: Boolean) = context.dataStore.edit { it[Keys.REDUCE_ANIM] = enabled }
    suspend fun setNotifHolidays(enabled: Boolean) = context.dataStore.edit { it[Keys.NOTIF_HOLIDAYS] = enabled }
    suspend fun setNotifPoya(enabled: Boolean) = context.dataStore.edit { it[Keys.NOTIF_POYA] = enabled }
    suspend fun setNotifPersonal(enabled: Boolean) = context.dataStore.edit { it[Keys.NOTIF_PERSONAL] = enabled }
    suspend fun setCityId(cityId: String) = context.dataStore.edit { it[Keys.CITY_ID] = cityId }
    suspend fun setAdminPasscodeHash(hash: String) = context.dataStore.edit { it[Keys.ADMIN_HASH] = hash }
    suspend fun setWeekStartsOnMonday(enabled: Boolean) = context.dataStore.edit { it[Keys.WEEK_MONDAY] = enabled }
}
