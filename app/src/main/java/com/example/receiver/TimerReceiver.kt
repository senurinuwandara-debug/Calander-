package com.example.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.system.AlarmScheduler
import com.example.system.NotificationHelper

class TimerReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        NotificationHelper.createChannels(context)
        val label = intent.getStringExtra(AlarmScheduler.EXTRA_TIMER_LABEL) ?: "Countdown timer finished"
        NotificationHelper.showTimerFinished(context, label)
    }
}
