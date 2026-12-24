package com.example.system

import com.example.data.local.AlarmEntity
import com.example.data.local.CountdownEntity
import com.example.data.local.PersonalEventEntity
import com.example.data.remote.OpenMeteoClient
import com.squareup.moshi.JsonClass
import java.security.MessageDigest

@JsonClass(generateAdapter = true)
data class BackupPayload(
    val schemaVersion: Int = 1,
    val exportedAtMs: Long = System.currentTimeMillis(),
    val personalEvents: List<BackupEvent> = emptyList(),
    val alarms: List<BackupAlarm> = emptyList(),
    val countdowns: List<BackupCountdown> = emptyList()
)

@JsonClass(generateAdapter = true)
data class BackupEvent(
    val title: String,
    val notes: String,
    val dateIso: String,
    val timeHour: Int,
    val timeMinute: Int,
    val category: String,
    val repeatRule: String,
    val reminderEnabled: Boolean
)

@JsonClass(generateAdapter = true)
data class BackupAlarm(
    val hour: Int,
    val minute: Int,
    val label: String,
    val isEnabled: Boolean,
    val repeatDaysMask: Int,
    val vibrate: Boolean,
    val snoozeMinutes: Int
)

@JsonClass(generateAdapter = true)
data class BackupCountdown(
    val title: String,
    val targetDateIso: String,
    val category: String
)

object BackupHelper {
    private val adapter = OpenMeteoClient.moshi.adapter(BackupPayload::class.java).indent("  ")

    fun encode(
        events: List<PersonalEventEntity>,
        alarms: List<AlarmEntity>,
        countdowns: List<CountdownEntity>
    ): String {
        val payload = BackupPayload(
            personalEvents = events.map {
                BackupEvent(it.title, it.notes, it.dateIso, it.timeHour, it.timeMinute, it.category, it.repeatRule, it.reminderEnabled)
            },
            alarms = alarms.map {
                BackupAlarm(it.hour, it.minute, it.label, it.isEnabled, it.repeatDaysMask, it.vibrate, it.snoozeMinutes)
            },
            countdowns = countdowns.map {
                BackupCountdown(it.title, it.targetDateIso, it.category)
            }
        )
        return adapter.toJson(payload)
    }

    fun decode(json: String): BackupPayload? = try {
        adapter.fromJson(json)
    } catch (_: Exception) {
        null
    }

    fun sha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
