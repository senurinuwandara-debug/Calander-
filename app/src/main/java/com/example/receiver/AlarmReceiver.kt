package com.example.receiver

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.system.AlarmScheduler
import com.example.system.NotificationHelper

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val alarmId = intent.getLongExtra(AlarmScheduler.EXTRA_ALARM_ID, 1L)
        val label = intent.getStringExtra(AlarmScheduler.EXTRA_ALARM_LABEL) ?: "Mathra Alarm"
        val vibrate = intent.getBooleanExtra(AlarmScheduler.EXTRA_ALARM_VIBRATE, true)
        val snoozeMin = intent.getIntExtra(AlarmScheduler.EXTRA_SNOOZE_MIN, 10)
        val nm = context.getSystemService(NotificationManager::class.java) ?: return

        when (intent.action) {
            ACTION_DISMISS -> {
                nm.cancel(alarmId.toInt())
                return
            }
            ACTION_SNOOZE -> {
                nm.cancel(alarmId.toInt())
                AlarmScheduler.scheduleSnooze(context, alarmId, label, vibrate, snoozeMin)
                return
            }
        }

        NotificationHelper.createChannels(context)

        val openIntent = PendingIntent.getActivity(
            context, alarmId.toInt(),
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val dismissIntent = PendingIntent.getBroadcast(
            context, alarmId.toInt() + 10000,
            Intent(context, AlarmReceiver::class.java).apply {
                action = ACTION_DISMISS
                putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarmId)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val snoozeIntent = PendingIntent.getBroadcast(
            context, alarmId.toInt() + 20000,
            Intent(context, AlarmReceiver::class.java).apply {
                action = ACTION_SNOOZE
                putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarmId)
                putExtra(AlarmScheduler.EXTRA_ALARM_LABEL, label)
                putExtra(AlarmScheduler.EXTRA_ALARM_VIBRATE, vibrate)
                putExtra(AlarmScheduler.EXTRA_SNOOZE_MIN, snoozeMin)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notif = NotificationCompat.Builder(context, NotificationHelper.CHANNEL_ALARMS)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(label)
            .setContentText("Scheduled Mathra Alarm")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(openIntent)
            .addAction(0, "Snooze ${snoozeMin}m", snoozeIntent)
            .addAction(0, "Dismiss", dismissIntent)
            .apply {
                if (vibrate) {
                    setVibrate(longArrayOf(0, 500, 300, 500, 300, 500))
                }
            }
            .build()

        try {
            nm.notify(alarmId.toInt(), notif)
        } catch (_: SecurityException) {
            // Notification permission missing
        }
    }

    companion object {
        const val ACTION_DISMISS = "com.example.ACTION_ALARM_DISMISS"
        const val ACTION_SNOOZE = "com.example.ACTION_ALARM_SNOOZE"
    }
}
