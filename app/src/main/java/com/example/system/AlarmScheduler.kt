package com.example.system

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.local.AlarmEntity
import com.example.receiver.AlarmReceiver
import com.example.receiver.TimerReceiver
import java.util.Calendar

object AlarmScheduler {

    const val EXTRA_ALARM_ID = "alarm_id"
    const val EXTRA_ALARM_LABEL = "alarm_label"
    const val EXTRA_ALARM_VIBRATE = "alarm_vibrate"
    const val EXTRA_SNOOZE_MIN = "alarm_snooze_min"
    const val EXTRA_TIMER_LABEL = "timer_label"

    fun canScheduleExact(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(AlarmManager::class.java)?.canScheduleExactAlarms() ?: false
        } else {
            true
        }
    }

    fun scheduleAlarm(context: Context, alarm: AlarmEntity) {
        if (!alarm.isEnabled) {
            cancelAlarm(context, alarm.id)
            return
        }
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        val triggerAt = computeNextTriggerMs(alarm.hour, alarm.minute, alarm.repeatDaysMask)
        val pending = buildAlarmPendingIntent(context, alarm)
        scheduleTrigger(context, am, triggerAt, pending)
    }

    fun scheduleSnooze(context: Context, alarmId: Long, label: String, vibrate: Boolean, snoozeMin: Int) {
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        val triggerAt = System.currentTimeMillis() + snoozeMin.coerceAtLeast(1) * 60_000L
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = "com.example.ACTION_ALARM_RING"
            putExtra(EXTRA_ALARM_ID, alarmId)
            putExtra(EXTRA_ALARM_LABEL, "$label (Snoozed)")
            putExtra(EXTRA_ALARM_VIBRATE, vibrate)
            putExtra(EXTRA_SNOOZE_MIN, snoozeMin)
        }
        val pending = PendingIntent.getBroadcast(
            context,
            alarmId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        scheduleTrigger(context, am, triggerAt, pending)
    }

    fun cancelAlarm(context: Context, alarmId: Long) {
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = "com.example.ACTION_ALARM_RING"
        }
        val pending = PendingIntent.getBroadcast(
            context,
            alarmId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        am.cancel(pending)
    }

    fun scheduleTimer(context: Context, durationMs: Long, label: String) {
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        val triggerAt = System.currentTimeMillis() + durationMs.coerceAtLeast(1000L)
        val intent = Intent(context, TimerReceiver::class.java).apply {
            action = "com.example.ACTION_TIMER_DONE"
            putExtra(EXTRA_TIMER_LABEL, label)
        }
        val pending = PendingIntent.getBroadcast(
            context,
            9001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        scheduleTrigger(context, am, triggerAt, pending)
    }

    fun cancelTimer(context: Context) {
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        val intent = Intent(context, TimerReceiver::class.java).apply {
            action = "com.example.ACTION_TIMER_DONE"
        }
        val pending = PendingIntent.getBroadcast(
            context,
            9001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        am.cancel(pending)
    }

    private fun scheduleTrigger(context: Context, am: AlarmManager, triggerAt: Long, pending: PendingIntent) {
        try {
            if (canScheduleExact(context)) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
            } else {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
            }
        } catch (_: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
        }
    }

    private fun buildAlarmPendingIntent(context: Context, alarm: AlarmEntity): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = "com.example.ACTION_ALARM_RING"
            putExtra(EXTRA_ALARM_ID, alarm.id)
            putExtra(EXTRA_ALARM_LABEL, alarm.label)
            putExtra(EXTRA_ALARM_VIBRATE, alarm.vibrate)
            putExtra(EXTRA_SNOOZE_MIN, alarm.snoozeMinutes)
        }
        return PendingIntent.getBroadcast(
            context,
            alarm.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun computeNextTriggerMs(hour: Int, minute: Int, repeatMask: Int): Long {
        val now = Calendar.getInstance()
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (repeatMask == 0) {
            if (cal.timeInMillis <= now.timeInMillis) {
                cal.add(Calendar.DAY_OF_MONTH, 1)
            }
            return cal.timeInMillis
        }
        for (offset in 0..7) {
            val candidate = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, offset) }
            val dayBit = candidate.get(Calendar.DAY_OF_WEEK) - 1 // 0=Sun..6=Sat
            if (((repeatMask shr dayBit) and 1) == 1 && candidate.timeInMillis > now.timeInMillis) {
                return candidate.timeInMillis
            }
        }
        cal.add(Calendar.DAY_OF_MONTH, 1)
        return cal.timeInMillis
    }
}
