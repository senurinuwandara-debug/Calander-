package com.example.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.MathraDatabase
import com.example.system.AlarmScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val alarms = MathraDatabase.getInstance(context).mathraDao().getEnabledAlarmsOnce()
                alarms.forEach { AlarmScheduler.scheduleAlarm(context, it) }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
