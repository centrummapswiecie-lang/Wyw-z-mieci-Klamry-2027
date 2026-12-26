package pl.klamry.smieci

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.RemoteViews
import java.time.LocalDate
import java.time.temporal.ChronoUnit

class WasteWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val location = ReminderScheduler.getLocation(context)
        val today = LocalDate.now()
        val nextEvent = ScheduleData.getNextEvent(location, today)

        val openAppIntent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        appWidgetIds.forEach { appWidgetId ->
            val views = RemoteViews(context.packageName, R.layout.widget_waste_preview)
            views.setTextViewText(R.id.widget_location, location)
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            if (nextEvent != null) {
                val daysLeft = ChronoUnit.DAYS.between(today, nextEvent.date)
                val countdown = when (daysLeft) {
                    0L -> "dzisiaj"
                    1L -> "jutro"
                    else -> "za $daysLeft dni"
                }
                val colorInt = nextEvent.fraction.colorHex.toInt()
                views.setTextViewText(R.id.widget_fraction, nextEvent.fraction.label)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    views.setTextViewTextColor(R.id.widget_fraction, colorInt)
                }
                views.setTextViewText(R.id.widget_countdown, "$countdown • ${nextEvent.date}")
            } else {
                views.setTextViewText(R.id.widget_fraction, "Brak terminów")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    views.setTextViewTextColor(R.id.widget_fraction, 0xFFFFFFFF.toInt())
                }
                views.setTextViewText(R.id.widget_countdown, "Sprawdź harmonogram")
            }

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
