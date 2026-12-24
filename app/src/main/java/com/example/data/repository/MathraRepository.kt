package com.example.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.data.local.AlarmEntity
import com.example.data.local.CountdownEntity
import com.example.data.local.HolidayEntity
import com.example.data.local.MathraDao
import com.example.data.local.PersonalEventEntity
import com.example.data.local.PhotoAssetEntity
import com.example.data.local.SeedData
import com.example.data.local.SettingsStore
import com.example.data.local.UserSettings
import com.example.data.local.WeatherCacheEntity
import com.example.data.remote.DailyForecastItem
import com.example.data.remote.OpenMeteoClient
import com.example.domain.AppLanguage
import com.example.domain.AppThemeMode
import com.example.domain.ClockStyle
import com.example.domain.MathraDate
import com.example.domain.SriLankanCities
import com.example.system.AlarmScheduler
import com.example.system.BackupHelper
import com.example.system.NotificationHelper
import com.squareup.moshi.Types
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

sealed interface WeatherFetchResult {
    data class Success(val cache: WeatherCacheEntity) : WeatherFetchResult
    data object Offline : WeatherFetchResult
    data class Error(val message: String) : WeatherFetchResult
}

class MathraRepository(
    private val context: Context,
    private val dao: MathraDao,
    private val settingsStore: SettingsStore
) {

    private val forecastListAdapter by lazy {
        val type = Types.newParameterizedType(List::class.java, DailyForecastItem::class.java)
        OpenMeteoClient.moshi.adapter<List<DailyForecastItem>>(type)
    }

    val settings: Flow<UserSettings> = settingsStore.settingsFlow
    val holidays: Flow<List<HolidayEntity>> = dao.observeAllHolidays()
    val personalEvents: Flow<List<PersonalEventEntity>> = dao.observeAllPersonalEvents()
    val alarms: Flow<List<AlarmEntity>> = dao.observeAllAlarms()
    val photos: Flow<List<PhotoAssetEntity>> = dao.observeAllPhotos()
    val countdowns: Flow<List<CountdownEntity>> = dao.observeCountdowns()

    fun observeWeather(cityId: String): Flow<WeatherCacheEntity?> = dao.observeWeather(cityId)

    /**
     * Seeds verified official holidays & bundled festival photos without overwriting personal events.
     */
    suspend fun ensureSeeded() {
        dao.insertHolidaysIgnore(SeedData.officialHolidays())
        dao.insertPhotosIgnore(SeedData.bundledPhotos())
    }

    suspend fun getHolidayById(id: String): HolidayEntity? = dao.getHolidayById(id)

    suspend fun upsertHoliday(holiday: HolidayEntity) = dao.upsertHoliday(holiday)

    suspend fun deleteHoliday(id: String) = dao.deleteHolidayById(id)

    suspend fun savePersonalEvent(event: PersonalEventEntity): Long = dao.upsertPersonalEvent(event)

    suspend fun deletePersonalEvent(event: PersonalEventEntity) = dao.deletePersonalEvent(event)

    suspend fun saveAlarm(alarm: AlarmEntity): Long {
        val id = dao.upsertAlarm(alarm)
        val saved = if (alarm.id == 0L) alarm.copy(id = id) else alarm
        AlarmScheduler.scheduleAlarm(context, saved)
        return id
    }

    suspend fun toggleAlarm(alarm: AlarmEntity, enabled: Boolean) {
        val updated = alarm.copy(isEnabled = enabled)
        dao.updateAlarm(updated)
        if (enabled) {
            AlarmScheduler.scheduleAlarm(context, updated)
        } else {
            AlarmScheduler.cancelAlarm(context, updated.id)
        }
    }

    suspend fun deleteAlarm(alarm: AlarmEntity) {
        AlarmScheduler.cancelAlarm(context, alarm.id)
        dao.deleteAlarm(alarm)
    }

    suspend fun togglePhotoFavorite(photo: PhotoAssetEntity) {
        dao.setPhotoFavorite(photo.id, !photo.isFavorite)
    }

    suspend fun addCustomPhoto(photo: PhotoAssetEntity) = dao.upsertPhoto(photo)

    suspend fun saveCountdown(countdown: CountdownEntity) = dao.upsertCountdown(countdown)

    suspend fun deleteCountdown(countdown: CountdownEntity) = dao.deleteCountdown(countdown)

    // Settings
    suspend fun setLanguage(lang: AppLanguage) = settingsStore.setLanguage(lang)
    suspend fun setTheme(theme: AppThemeMode) = settingsStore.setTheme(theme)
    suspend fun setClockStyle(style: ClockStyle) = settingsStore.setClockStyle(style)
    suspend fun set24Hour(enabled: Boolean) = settingsStore.set24Hour(enabled)
    suspend fun setReduceAnimations(enabled: Boolean) = settingsStore.setReduceAnimations(enabled)
    suspend fun setNotifHolidays(enabled: Boolean) = settingsStore.setNotifHolidays(enabled)
    suspend fun setNotifPoya(enabled: Boolean) = settingsStore.setNotifPoya(enabled)
    suspend fun setNotifPersonal(enabled: Boolean) = settingsStore.setNotifPersonal(enabled)
    suspend fun setCityId(cityId: String) = settingsStore.setCityId(cityId)
    suspend fun setWeekStartsOnMonday(enabled: Boolean) = settingsStore.setWeekStartsOnMonday(enabled)
    suspend fun setAdminPasscode(rawPasscode: String) {
        settingsStore.setAdminPasscodeHash(BackupHelper.sha256(rawPasscode))
    }

    fun isNetworkAvailable(): Boolean {
        val cm = context.getSystemService(ConnectivityManager::class.java) ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    suspend fun refreshWeather(cityId: String): WeatherFetchResult {
        if (!isNetworkAvailable()) return WeatherFetchResult.Offline
        val city = SriLankanCities.byId(cityId)
        return try {
            val res = OpenMeteoClient.api.getForecast(city.lat, city.lon)
            val current = res.current ?: return WeatherFetchResult.Error("Incomplete weather response")
            val daily = res.daily
            val times = daily?.time.orEmpty()
            val items = times.mapIndexed { idx, date ->
                DailyForecastItem(
                    dateIso = date,
                    weatherCode = daily?.weatherCode?.getOrNull(idx) ?: 0,
                    maxTemp = daily?.tempMax?.getOrNull(idx) ?: 0.0,
                    minTemp = daily?.tempMin?.getOrNull(idx) ?: 0.0,
                    rainProb = daily?.precipProbMax?.getOrNull(idx) ?: 0
                )
            }
            val cache = WeatherCacheEntity(
                cityId = cityId,
                temperatureC = current.temperature2m ?: 0.0,
                apparentTempC = current.apparentTemperature ?: current.temperature2m ?: 0.0,
                humidityPercent = current.relativeHumidity2m ?: 0,
                windSpeedKmh = current.windSpeed10m ?: 0.0,
                rainProbability = items.firstOrNull()?.rainProb ?: 0,
                weatherCode = current.weatherCode ?: 0,
                sunriseIso = daily?.sunrise?.firstOrNull().orEmpty(),
                sunsetIso = daily?.sunset?.firstOrNull().orEmpty(),
                dailyJson = forecastListAdapter.toJson(items),
                updatedAtMs = System.currentTimeMillis()
            )
            dao.upsertWeather(cache)
            WeatherFetchResult.Success(cache)
        } catch (e: Exception) {
            WeatherFetchResult.Error(e.localizedMessage ?: "Unable to fetch live weather")
        }
    }

    fun decodeDailyForecast(json: String): List<DailyForecastItem> = try {
        forecastListAdapter.fromJson(json).orEmpty()
    } catch (_: Exception) {
        emptyList()
    }

    suspend fun exportBackupJson(): String {
        return BackupHelper.encode(
            dao.getAllPersonalEventsOnce(),
            dao.getAllAlarmsOnce(),
            dao.getCountdownsOnce()
        )
    }

    suspend fun importBackupJson(json: String): Int {
        val payload = BackupHelper.decode(json) ?: return -1
        val events = payload.personalEvents.map {
            PersonalEventEntity(
                title = it.title, notes = it.notes, dateIso = it.dateIso,
                timeHour = it.timeHour, timeMinute = it.timeMinute,
                category = it.category, repeatRule = it.repeatRule, reminderEnabled = it.reminderEnabled
            )
        }
        val alarms = payload.alarms.map {
            AlarmEntity(
                hour = it.hour, minute = it.minute, label = it.label,
                isEnabled = it.isEnabled, repeatDaysMask = it.repeatDaysMask,
                vibrate = it.vibrate, snoozeMinutes = it.snoozeMinutes
            )
        }
        val cds = payload.countdowns.map {
            CountdownEntity(title = it.title, targetDateIso = it.targetDateIso, category = it.category)
        }
        if (events.isNotEmpty()) dao.insertPersonalEvents(events)
        if (alarms.isNotEmpty()) dao.insertAlarms(alarms)
        if (cds.isNotEmpty()) dao.insertCountdowns(cds)
        return events.size + alarms.size + cds.size
    }

    suspend fun checkUpcomingNotifications() {
        val prefs = settings.first()
        val today = MathraDate.today()
        val tomorrowIso = today.plusDays(1).toIsoString()
        val holidays = dao.getAllHolidaysOnce()

        holidays.filter { it.dateIso == today.toIsoString() || it.dateIso == tomorrowIso }.forEach { h ->
            val shouldNotify = (h.isPoya && prefs.notificationsPoya) || (!h.isPoya && prefs.notificationsHolidays)
            if (shouldNotify) {
                val prefix = if (h.dateIso == today.toIsoString()) "Today" else "Tomorrow"
                NotificationHelper.showReminderNotification(
                    context,
                    h.id.hashCode(),
                    "$prefix: ${h.localizedTitle(prefs.language)}",
                    h.localizedDescription(prefs.language).take(140)
                )
            }
        }

        if (prefs.notificationsPersonal) {
            dao.getAllPersonalEventsOnce()
                .filter { it.reminderEnabled && (it.dateIso == today.toIsoString() || it.dateIso == tomorrowIso) }
                .forEach { ev ->
                    val prefix = if (ev.dateIso == today.toIsoString()) "Today" else "Tomorrow"
                    NotificationHelper.showReminderNotification(
                        context,
                        (ev.id + 4000).toInt(),
                        "$prefix: ${ev.title}",
                        ev.notes.ifBlank { "Personal reminder on ${ev.dateIso}" }
                    )
                }
        }
    }
}
