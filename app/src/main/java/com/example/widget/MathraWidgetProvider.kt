package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.local.MathraDatabase
import com.example.domain.AppLanguage
import com.example.domain.MathraDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MathraWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val today = MathraDate.today()
                val todayIso = today.toIsoString()
                val nextHoliday = MathraDatabase.getInstance(context).mathraDao()
                    .getAllHolidaysOnce()
                    .firstOrNull { it.dateIso >= todayIso }

                val daysLeftText = if (nextHoliday != null) {
                    val diff = today.daysUntil(MathraDate.parse(nextHoliday.dateIso))
                    when {
                        diff <= 0L -> "Today!"
                        diff == 1L -> "Tomorrow"
                        else -> "In $diff days • ${nextHoliday.dateIso}"
                    }
                } else {
                    today.tamilCalendarInfo()
                }

                appWidgetIds.forEach { widgetId ->
                    val views = RemoteViews(context.packageName, R.layout.widget_mathra)
                    views.setTextViewText(R.id.widget_date, today.formatReadable(AppLanguage.ENGLISH))
                    views.setTextViewText(R.id.widget_sinhala_date, "${today.sinhalaMonthOnly()} • ${today.tamilCalendarInfo()}")
                    views.setTextViewText(R.id.widget_next_holiday, nextHoliday?.englishTitle ?: "Sri Lankan Calendar")
                    views.setTextViewText(R.id.widget_countdown, daysLeftText)

                    val openIntent = PendingIntent.getActivity(
                        context, 0,
                        Intent(context, MainActivity::class.java),
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    views.setOnClickPendingIntent(R.id.widget_root, openIntent)
                    appWidgetManager.updateAppWidget(widgetId, views)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
