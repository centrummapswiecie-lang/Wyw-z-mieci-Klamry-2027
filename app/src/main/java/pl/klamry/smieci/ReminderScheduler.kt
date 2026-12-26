package pl.klamry.smieci

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

object ReminderScheduler {
    const val CHANNEL_ID = "waste_reminders_20"
    const val EXTRA_TITLE = "extra_title"
    const val EXTRA_BODY = "extra_body"
    const val EXTRA_ID = "extra_id"

    private const val PREFS_NAME = "smieci_prefs"
    private const val KEY_DAYS_BEFORE = "days_before"
    private const val KEY_HOUR = "hour"
    private const val KEY_MINUTE = "minute"
    private const val KEY_LOCATION = "location"
    private const val MAX_ALARM_SLOTS = 260

    fun getLocation(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = prefs.getString(KEY_LOCATION, ScheduleData.DEFAULT_LOCATION)
        return if (saved != null && saved in ScheduleData.allLocations) {
            saved
        } else {
            ScheduleData.DEFAULT_LOCATION
        }
    }

    fun getDaysBefore(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getInt(KEY_DAYS_BEFORE, 1).coerceAtLeast(1)
    }

    fun getHour(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getInt(KEY_HOUR, 20)
    }

    fun getMinute(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getInt(KEY_MINUTE, 0)
    }

    fun saveSettings(
        context: Context,
        location: String,
        daysBefore: Int,
        hour: Int,
        minute: Int
    ) {
        val safeLocation = if (location in ScheduleData.allLocations) location else ScheduleData.DEFAULT_LOCATION
        val safeDays = daysBefore.coerceAtLeast(1)
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_LOCATION, safeLocation)
            .putInt(KEY_DAYS_BEFORE, safeDays)
            .putInt(KEY_HOUR, hour)
            .putInt(KEY_MINUTE, minute)
            .apply()
        updateWidgets(context)
    }

    fun updateWidgets(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val component = ComponentName(context, WasteWidgetProvider::class.java)
        val ids = manager.getAppWidgetIds(component)
        if (ids.isNotEmpty()) {
            val intent = Intent(context, WasteWidgetProvider::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
            }
            context.sendBroadcast(intent)
        }
    }

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Przypomnienia o śmieciach",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Powiadomienia o wystawieniu odpowiedniej frakcji śmieci"
        }
        manager.createNotificationChannel(channel)
    }

    fun sendTestNotification(context: Context) {
        ensureChannel(context)
        val location = getLocation(context)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Test: Śmieci ($location)")
            .setContentText("Powiadomienia dla wybranej miejscowości działają poprawnie!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        val manager = context.getSystemService(NotificationManager::class.java)
        manager.notify(9999, notification)
    }

    fun scheduleAll(context: Context) {
        ensureChannel(context)
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        val zone = ZoneId.systemDefault()
        val now = LocalDateTime.now(zone)

        val location = getLocation(context)
        val daysBefore = getDaysBefore(context).toLong()
        val hour = getHour(context)
        val minute = getMinute(context)
        val events = ScheduleData.getEventsForLocation(location)

        for (slot in 0 until MAX_ALARM_SLOTS) {
            val oldIntent = Intent(context, ReminderReceiver::class.java)
            val oldPending = PendingIntent.getBroadcast(
                context,
                1000 + slot,
                oldIntent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (oldPending != null) {
                alarmManager.cancel(oldPending)
            }
        }

        events.forEachIndexed { index, event ->
            if (index >= MAX_ALARM_SLOTS) return@forEachIndexed
            val triggerDateTime = LocalDateTime.of(
                event.date.minusDays(daysBefore),
                LocalTime.of(hour, minute)
            )
            if (triggerDateTime.isAfter(now)) {
                val triggerMillis = triggerDateTime.atZone(zone).toInstant().toEpochMilli()
                val whenText = when (daysBefore) {
                    1L -> "Jutro"
                    else -> "Za $daysBefore dni"
                }
                val intent = Intent(context, ReminderReceiver::class.java).apply {
                    putExtra(EXTRA_ID, 1000 + index)
                    putExtra(EXTRA_TITLE, "Wystaw śmieci ($location): ${event.fraction.label}")
                    putExtra(EXTRA_BODY, "$whenText (${event.date}) odbiór frakcji: ${event.fraction.label}.")
                }
                val pendingIntent = PendingIntent.getBroadcast(
                    context,
                    1000 + index,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pendingIntent)
                } else {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pendingIntent)
                }
            }
        }

        updateWidgets(context)
    }
}
