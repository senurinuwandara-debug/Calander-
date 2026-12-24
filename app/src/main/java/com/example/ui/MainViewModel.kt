package com.example.ui

import android.app.Application
import android.content.Context
import android.location.LocationManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.MathraApplication
import com.example.data.local.AlarmEntity
import com.example.data.local.CountdownEntity
import com.example.data.local.HolidayEntity
import com.example.data.local.PersonalEventEntity
import com.example.data.local.PhotoAssetEntity
import com.example.data.local.UserSettings
import com.example.data.local.WeatherCacheEntity
import com.example.data.remote.DailyForecastItem
import com.example.data.repository.WeatherFetchResult
import com.example.domain.AppLanguage
import com.example.domain.AppThemeMode
import com.example.domain.ClockStyle
import com.example.domain.MathraDate
import com.example.domain.SriLankanCities
import com.example.system.AlarmScheduler
import com.example.system.BackupHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

data class StopwatchState(
    val elapsedMs: Long = 0L,
    val isRunning: Boolean = false,
    val laps: List<Long> = emptyList()
)

data class TimerState(
    val totalMs: Long = 5 * 60_000L,
    val remainingMs: Long = 5 * 60_000L,
    val isRunning: Boolean = false,
    val isFinished: Boolean = false,
    val label: String = "Meditation / Focus"
)

sealed interface WeatherUiState {
    data object Loading : WeatherUiState
    data class Loaded(val cache: WeatherCacheEntity, val daily: List<DailyForecastItem>, val staleNote: String? = null) : WeatherUiState
    data object OfflineNoCache : WeatherUiState
    data class Error(val message: String) : WeatherUiState
}

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = (application as MathraApplication).repository

    val settings: StateFlow<UserSettings> = repo.settings.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettings()
    )

    val holidays: StateFlow<List<HolidayEntity>> = repo.holidays.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val personalEvents: StateFlow<List<PersonalEventEntity>> = repo.personalEvents.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val alarms: StateFlow<List<AlarmEntity>> = repo.alarms.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val photos: StateFlow<List<PhotoAssetEntity>> = repo.photos.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val customCountdowns: StateFlow<List<CountdownEntity>> = repo.countdowns.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    private val _selectedDate = MutableStateFlow(MathraDate.today())
    val selectedDate: StateFlow<MathraDate> = _selectedDate.asStateFlow()

    private val _nowMillis = MutableStateFlow(System.currentTimeMillis())
    val nowMillis: StateFlow<Long> = _nowMillis.asStateFlow()

    private val _weatherState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val weatherState: StateFlow<WeatherUiState> = _weatherState.asStateFlow()

    private val _stopwatch = MutableStateFlow(StopwatchState())
    val stopwatch: StateFlow<StopwatchState> = _stopwatch.asStateFlow()

    private val _timer = MutableStateFlow(TimerState())
    val timer: StateFlow<TimerState> = _timer.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private var stopwatchJob: Job? = null
    private var stopwatchStartAnchor = 0L
    private var stopwatchAccumulated = 0L
    private var timerJob: Job? = null

    val todayHoliday: StateFlow<HolidayEntity?> = combine(holidays, nowMillis) { list, _ ->
        val iso = MathraDate.today().toIsoString()
        list.firstOrNull { it.dateIso == iso }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val nextPoyaHoliday: StateFlow<HolidayEntity?> = holidays.combine(nowMillis) { list, _ ->
        val iso = MathraDate.today().toIsoString()
        list.firstOrNull { it.isPoya && it.dateIso >= iso }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val upcomingHolidays: StateFlow<List<HolidayEntity>> = holidays.combine(nowMillis) { list, _ ->
        val iso = MathraDate.today().toIsoString()
        list.filter { it.dateIso >= iso }.take(8)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repo.ensureSeeded()
        }
        viewModelScope.launch {
            while (true) {
                _nowMillis.value = System.currentTimeMillis()
                delay(1000L)
            }
        }
        viewModelScope.launch {
            settings
                .flatMapLatest { repo.observeWeather(it.selectedCityId) }
                .collect { cache ->
                    if (cache != null) {
                        _weatherState.value = WeatherUiState.Loaded(
                            cache = cache,
                            daily = repo.decodeDailyForecast(cache.dailyJson)
                        )
                    }
                }
        }
        viewModelScope.launch {
            delay(400L)
            refreshWeather()
        }
    }

    fun selectDate(date: MathraDate) {
        _selectedDate.value = date
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun refreshWeather(cityIdOverride: String? = null) {
        val cityId = cityIdOverride ?: settings.value.selectedCityId
        viewModelScope.launch {
            val current = _weatherState.value
            if (current !is WeatherUiState.Loaded) {
                _weatherState.value = WeatherUiState.Loading
            }
            when (val result = repo.refreshWeather(cityId)) {
                is WeatherFetchResult.Success -> {
                    _weatherState.value = WeatherUiState.Loaded(
                        cache = result.cache,
                        daily = repo.decodeDailyForecast(result.cache.dailyJson)
                    )
                }
                WeatherFetchResult.Offline -> {
                    if (current is WeatherUiState.Loaded && current.cache.cityId == cityId) {
                        _weatherState.value = current.copy(staleNote = "Offline — showing cached data")
                    } else {
                        _weatherState.value = WeatherUiState.OfflineNoCache
                    }
                }
                is WeatherFetchResult.Error -> {
                    if (current is WeatherUiState.Loaded && current.cache.cityId == cityId) {
                        _weatherState.value = current.copy(staleNote = result.message)
                    } else {
                        _weatherState.value = WeatherUiState.Error(result.message)
                    }
                }
            }
        }
    }

    fun selectCityFromLocation(context: Context) {
        try {
            val lm = context.getSystemService(LocationManager::class.java)
            val loc = lm?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                ?: lm?.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            if (loc != null) {
                val nearest = SriLankanCities.nearestCity(loc.latitude, loc.longitude)
                setCity(nearest.id)
                _statusMessage.value = "City updated to ${nearest.nameEn}"
            } else {
                _statusMessage.value = "Location unavailable. Please select a city manually."
            }
        } catch (_: SecurityException) {
            _statusMessage.value = "Location permission denied. Choose a city manually."
        }
    }

    fun setCity(cityId: String) {
        viewModelScope.launch {
            repo.setCityId(cityId)
            refreshWeather(cityId)
        }
    }

    // Personal Events
    fun savePersonalEvent(event: PersonalEventEntity) {
        viewModelScope.launch {
            repo.savePersonalEvent(event)
            _statusMessage.value = "Saved \"${event.title}\""
        }
    }

    fun deletePersonalEvent(event: PersonalEventEntity) {
        viewModelScope.launch {
            repo.deletePersonalEvent(event)
            _statusMessage.value = "Deleted \"${event.title}\""
        }
    }

    // Holidays (Admin CMS)
    fun saveHoliday(holiday: HolidayEntity) {
        viewModelScope.launch {
            repo.upsertHoliday(holiday)
            _statusMessage.value = "Holiday saved"
        }
    }

    fun deleteHoliday(id: String) {
        viewModelScope.launch {
            repo.deleteHoliday(id)
            _statusMessage.value = "Holiday removed"
        }
    }

    // Alarms
    fun saveAlarm(alarm: AlarmEntity) {
        viewModelScope.launch {
            repo.saveAlarm(alarm)
            _statusMessage.value = "Alarm scheduled"
        }
    }

    fun toggleAlarm(alarm: AlarmEntity, enabled: Boolean) {
        viewModelScope.launch {
            repo.toggleAlarm(alarm, enabled)
        }
    }

    fun deleteAlarm(alarm: AlarmEntity) {
        viewModelScope.launch {
            repo.deleteAlarm(alarm)
        }
    }

    // Photos
    fun togglePhotoFavorite(photo: PhotoAssetEntity) {
        viewModelScope.launch {
            repo.togglePhotoFavorite(photo)
        }
    }

    fun addUserPhoto(
        uriString: String,
        category: String,
        titleEn: String,
        titleSi: String,
        titleTa: String,
        caption: String,
        attribution: String,
        licence: String
    ) {
        viewModelScope.launch {
            val photo = PhotoAssetEntity(
                id = "user_photo_${System.currentTimeMillis()}",
                photoKey = category,
                category = category,
                titleEn = titleEn.ifBlank { "Uploaded Festival Photo" },
                titleSi = titleSi.ifBlank { titleEn },
                titleTa = titleTa.ifBlank { titleEn },
                captionEn = caption.ifBlank { "User-selected photo added via Android Photo Picker." },
                captionSi = caption,
                captionTa = caption,
                resourceName = "",
                localUri = uriString,
                attribution = attribution.ifBlank { "Device Photo Picker Upload" },
                sourceUrl = uriString,
                licence = licence.ifBlank { "User-provided image" }
            )
            repo.addCustomPhoto(photo)
            _statusMessage.value = "Photo added to gallery"
        }
    }

    // Countdowns
    fun saveCountdown(title: String, targetDateIso: String, category: String) {
        viewModelScope.launch {
            repo.saveCountdown(CountdownEntity(title = title, targetDateIso = targetDateIso, category = category))
            _statusMessage.value = "Countdown added"
        }
    }

    fun deleteCountdown(countdown: CountdownEntity) {
        viewModelScope.launch {
            repo.deleteCountdown(countdown)
        }
    }

    // Stopwatch
    fun toggleStopwatch() {
        val current = _stopwatch.value
        if (current.isRunning) {
            stopwatchJob?.cancel()
            stopwatchAccumulated = current.elapsedMs
            _stopwatch.value = current.copy(isRunning = false)
        } else {
            stopwatchStartAnchor = System.currentTimeMillis()
            _stopwatch.value = current.copy(isRunning = true)
            stopwatchJob = viewModelScope.launch {
                while (true) {
                    val elapsed = stopwatchAccumulated + (System.currentTimeMillis() - stopwatchStartAnchor)
                    _stopwatch.value = _stopwatch.value.copy(elapsedMs = elapsed, isRunning = true)
                    delay(35L)
                }
            }
        }
    }

    fun lapStopwatch() {
        val current = _stopwatch.value
        if (current.isRunning && current.elapsedMs > 0) {
            _stopwatch.value = current.copy(laps = listOf(current.elapsedMs) + current.laps)
        }
    }

    fun resetStopwatch() {
        stopwatchJob?.cancel()
        stopwatchAccumulated = 0L
        _stopwatch.value = StopwatchState()
    }

    // Countdown Timer
    fun setTimerDuration(durationMs: Long, label: String = _timer.value.label) {
        timerJob?.cancel()
        AlarmScheduler.cancelTimer(getApplication())
        _timer.value = TimerState(
            totalMs = durationMs.coerceAtLeast(1000L),
            remainingMs = durationMs.coerceAtLeast(1000L),
            isRunning = false,
            isFinished = false,
            label = label
        )
    }

    fun toggleTimer() {
        val current = _timer.value
        if (current.isRunning) {
            timerJob?.cancel()
            AlarmScheduler.cancelTimer(getApplication())
            _timer.value = current.copy(isRunning = false)
        } else {
            val startRemaining = if (current.remainingMs <= 0L) current.totalMs else current.remainingMs
            val endTime = System.currentTimeMillis() + startRemaining
            AlarmScheduler.scheduleTimer(getApplication(), startRemaining, current.label)
            _timer.value = current.copy(remainingMs = startRemaining, isRunning = true, isFinished = false)
            timerJob = viewModelScope.launch {
                while (true) {
                    val left = (endTime - System.currentTimeMillis()).coerceAtLeast(0L)
                    if (left == 0L) {
                        _timer.value = _timer.value.copy(remainingMs = 0L, isRunning = false, isFinished = true)
                        break
                    }
                    _timer.value = _timer.value.copy(remainingMs = left, isRunning = true)
                    delay(100L)
                }
            }
        }
    }

    fun resetTimer() {
        timerJob?.cancel()
        AlarmScheduler.cancelTimer(getApplication())
        _timer.value = _timer.value.copy(
            remainingMs = _timer.value.totalMs,
            isRunning = false,
            isFinished = false
        )
    }

    // Settings updates
    fun setLanguage(lang: AppLanguage) = viewModelScope.launch { repo.setLanguage(lang) }
    fun setTheme(theme: AppThemeMode) = viewModelScope.launch { repo.setTheme(theme) }
    fun setClockStyle(style: ClockStyle) = viewModelScope.launch { repo.setClockStyle(style) }
    fun set24Hour(enabled: Boolean) = viewModelScope.launch { repo.set24Hour(enabled) }
    fun setReduceAnimations(enabled: Boolean) = viewModelScope.launch { repo.setReduceAnimations(enabled) }
    fun setNotifHolidays(enabled: Boolean) = viewModelScope.launch { repo.setNotifHolidays(enabled) }
    fun setNotifPoya(enabled: Boolean) = viewModelScope.launch { repo.setNotifPoya(enabled) }
    fun setNotifPersonal(enabled: Boolean) = viewModelScope.launch { repo.setNotifPersonal(enabled) }
    fun setWeekStartsOnMonday(enabled: Boolean) = viewModelScope.launch { repo.setWeekStartsOnMonday(enabled) }

    fun setAdminPasscode(raw: String) = viewModelScope.launch {
        repo.setAdminPasscode(raw)
        _statusMessage.value = "Admin passcode updated"
    }

    fun verifyAdminPasscode(raw: String): Boolean {
        val stored = settings.value.adminPasscodeHash
        return stored.isNotEmpty() && BackupHelper.sha256(raw) == stored
    }

    suspend fun exportBackupJson(): String = repo.exportBackupJson()

    fun importBackupJson(json: String) {
        viewModelScope.launch {
            val count = repo.importBackupJson(json)
            _statusMessage.value = if (count >= 0) {
                "Restored $count items from backup"
            } else {
                "Invalid backup JSON file"
            }
        }
    }

    fun currentHourMinuteSecond(): Triple<Int, Int, Int> {
        val cal = Calendar.getInstance().apply { timeInMillis = _nowMillis.value }
        return Triple(
            cal.get(Calendar.HOUR_OF_DAY),
            cal.get(Calendar.MINUTE),
            cal.get(Calendar.SECOND)
        )
    }
}
