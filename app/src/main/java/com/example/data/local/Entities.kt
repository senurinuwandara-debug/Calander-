package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.AppLanguage

@Entity(tableName = "holidays")
data class HolidayEntity(
    @PrimaryKey val id: String,
    val dateIso: String, // yyyy-MM-dd
    val year: Int,
    val category: String, // poya, religious, national, cultural, international, school
    val englishTitle: String,
    val sinhalaTitle: String,
    val tamilTitle: String,
    val englishDescription: String,
    val sinhalaDescription: String,
    val tamilDescription: String,
    val significance: String,
    val isPublic: Boolean,
    val isBank: Boolean,
    val isMercantile: Boolean,
    val isPoya: Boolean,
    val isSchool: Boolean = false,
    val isConfirmed: Boolean,
    val sourceUrl: String,
    val lastVerified: String,
    val photoKey: String // matches PhotoAssetEntity.photoKey
) {
    fun localizedTitle(language: AppLanguage): String = when (language) {
        AppLanguage.SINHALA -> sinhalaTitle.ifBlank { englishTitle }
        AppLanguage.TAMIL -> tamilTitle.ifBlank { englishTitle }
        AppLanguage.ENGLISH -> englishTitle
    }

    fun localizedDescription(language: AppLanguage): String = when (language) {
        AppLanguage.SINHALA -> sinhalaDescription.ifBlank { englishDescription }
        AppLanguage.TAMIL -> tamilDescription.ifBlank { englishDescription }
        AppLanguage.ENGLISH -> englishDescription
    }
}

@Entity(tableName = "personal_events")
data class PersonalEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val notes: String = "",
    val dateIso: String,
    val timeHour: Int = 9,
    val timeMinute: Int = 0,
    val category: String = "personal", // personal, birthday, anniversary, holiday, note
    val repeatRule: String = "none", // none, yearly, monthly, weekly
    val reminderEnabled: Boolean = true,
    val createdAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "alarms")
data class AlarmEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val hour: Int,
    val minute: Int,
    val label: String = "Alarm",
    val isEnabled: Boolean = true,
    val repeatDaysMask: Int = 0, // bit 0=Sun .. bit 6=Sat
    val vibrate: Boolean = true,
    val snoozeMinutes: Int = 10
)

@Entity(tableName = "photo_assets")
data class PhotoAssetEntity(
    @PrimaryKey val id: String,
    val photoKey: String,
    val category: String, // avurudu, vesak, poson, esala, deepavali, pongal, christmas, special
    val titleEn: String,
    val titleSi: String,
    val titleTa: String,
    val captionEn: String,
    val captionSi: String,
    val captionTa: String,
    val resourceName: String, // drawable name e.g. "img_vesak_poya" OR empty if localUri set
    val localUri: String = "", // content:// URI from Photo Picker
    val attribution: String,
    val sourceUrl: String,
    val licence: String,
    val isFavorite: Boolean = false
) {
    fun localizedTitle(language: AppLanguage): String = when (language) {
        AppLanguage.SINHALA -> titleSi.ifBlank { titleEn }
        AppLanguage.TAMIL -> titleTa.ifBlank { titleEn }
        AppLanguage.ENGLISH -> titleEn
    }

    fun localizedCaption(language: AppLanguage): String = when (language) {
        AppLanguage.SINHALA -> captionSi.ifBlank { captionEn }
        AppLanguage.TAMIL -> captionTa.ifBlank { captionEn }
        AppLanguage.ENGLISH -> captionEn
    }
}

@Entity(tableName = "weather_cache")
data class WeatherCacheEntity(
    @PrimaryKey val cityId: String,
    val temperatureC: Double,
    val apparentTempC: Double,
    val humidityPercent: Int,
    val windSpeedKmh: Double,
    val rainProbability: Int,
    val weatherCode: Int,
    val sunriseIso: String,
    val sunsetIso: String,
    val dailyJson: String,
    val updatedAtMs: Long
)

@Entity(tableName = "custom_countdowns")
data class CountdownEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val targetDateIso: String,
    val category: String = "personal" // festival, birthday, anniversary, personal
)
