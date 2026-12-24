package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MathraDao {

    // Holidays
    @Query("SELECT * FROM holidays ORDER BY dateIso ASC")
    fun observeAllHolidays(): Flow<List<HolidayEntity>>

    @Query("SELECT * FROM holidays ORDER BY dateIso ASC")
    suspend fun getAllHolidaysOnce(): List<HolidayEntity>

    @Query("SELECT * FROM holidays WHERE id = :id LIMIT 1")
    suspend fun getHolidayById(id: String): HolidayEntity?

    @Query("SELECT * FROM holidays WHERE dateIso = :dateIso")
    fun observeHolidaysForDate(dateIso: String): Flow<List<HolidayEntity>>

    @Query("SELECT * FROM holidays WHERE dateIso >= :fromIso ORDER BY dateIso ASC LIMIT :limit")
    fun observeUpcomingHolidays(fromIso: String, limit: Int = 12): Flow<List<HolidayEntity>>

    @Query("SELECT COUNT(*) FROM holidays")
    suspend fun countHolidays(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHoliday(holiday: HolidayEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertHolidaysIgnore(holidays: List<HolidayEntity>)

    @Query("DELETE FROM holidays WHERE id = :id")
    suspend fun deleteHolidayById(id: String)

    // Personal Events
    @Query("SELECT * FROM personal_events ORDER BY dateIso ASC, timeHour ASC, timeMinute ASC")
    fun observeAllPersonalEvents(): Flow<List<PersonalEventEntity>>

    @Query("SELECT * FROM personal_events ORDER BY dateIso ASC")
    suspend fun getAllPersonalEventsOnce(): List<PersonalEventEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPersonalEvent(event: PersonalEventEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPersonalEvents(events: List<PersonalEventEntity>)

    @Delete
    suspend fun deletePersonalEvent(event: PersonalEventEntity)

    // Alarms
    @Query("SELECT * FROM alarms ORDER BY hour ASC, minute ASC")
    fun observeAllAlarms(): Flow<List<AlarmEntity>>

    @Query("SELECT * FROM alarms WHERE isEnabled = 1")
    suspend fun getEnabledAlarmsOnce(): List<AlarmEntity>

    @Query("SELECT * FROM alarms")
    suspend fun getAllAlarmsOnce(): List<AlarmEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAlarm(alarm: AlarmEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlarms(alarms: List<AlarmEntity>)

    @Update
    suspend fun updateAlarm(alarm: AlarmEntity)

    @Delete
    suspend fun deleteAlarm(alarm: AlarmEntity)

    // Photos
    @Query("SELECT * FROM photo_assets ORDER BY isFavorite DESC, id ASC")
    fun observeAllPhotos(): Flow<List<PhotoAssetEntity>>

    @Query("SELECT COUNT(*) FROM photo_assets")
    suspend fun countPhotos(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPhoto(photo: PhotoAssetEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPhotosIgnore(photos: List<PhotoAssetEntity>)

    @Query("UPDATE photo_assets SET isFavorite = :fav WHERE id = :id")
    suspend fun setPhotoFavorite(id: String, fav: Boolean)

    // Weather cache
    @Query("SELECT * FROM weather_cache WHERE cityId = :cityId LIMIT 1")
    fun observeWeather(cityId: String): Flow<WeatherCacheEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWeather(weather: WeatherCacheEntity)

    // Custom Countdowns
    @Query("SELECT * FROM custom_countdowns ORDER BY targetDateIso ASC")
    fun observeCountdowns(): Flow<List<CountdownEntity>>

    @Query("SELECT * FROM custom_countdowns ORDER BY targetDateIso ASC")
    suspend fun getCountdownsOnce(): List<CountdownEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCountdown(countdown: CountdownEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCountdowns(countdowns: List<CountdownEntity>)

    @Delete
    suspend fun deleteCountdown(countdown: CountdownEntity)
}
