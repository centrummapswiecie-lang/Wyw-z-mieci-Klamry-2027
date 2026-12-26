package pl.klamry.smieci

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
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

    fun getDaysBefore(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getInt(KEY_DAYS_BEFORE, 1) // domyślnie 1 dzień przed
    }

    fun getHour(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getInt(KEY_HOUR, 20) // domyślnie 20:00
    }

    fun getMinute(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getInt(KEY_MINUTE, 0)
    }

    fun saveSettings(context: Context, daysBefore: Int, hour: Int, minute: Int) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putInt(KEY_DAYS_BEFORE, daysBefore)
            .putInt(KEY_HOUR, hour)
            .putInt(KEY_MINUTE, minute)
            .apply()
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
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Test: Śmieci Klamry")
            .setContentText("Powiadomienia działają poprawnie!")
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

        val daysBefore = getDaysBefore(context).toLong()
        val hour = getHour(context)
        val minute = getMinute(context)

        // Najpierw usuwamy stare zaplanowane alarmy (dla bezpieczeństwa przy zmianie ustawień)
        ScheduleData.allEvents.forEachIndexed { index, _ ->
            val oldIntent = Intent(context, ReminderReceiver::class.java)
            val oldPending = PendingIntent.getBroadcast(
                context,
                1000 + index,
                oldIntent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (oldPending != null) {
                alarmManager.cancel(oldPending)
            }
        }

        // Planujemy nowe alarmy według aktualnych ustawień
        ScheduleData.allEvents.forEachIndexed { index, event ->
            val triggerDateTime = LocalDateTime.of(
                event.date.minusDays(daysBefore),
                LocalTime.of(hour, minute)
            )
            if (triggerDateTime.isAfter(now)) {
                val triggerMillis = triggerDateTime.atZone(zone).toInstant().toEpochMilli()
                val whenText = when (daysBefore) {
                    0L -> "Dziś"
                    1L -> "Jutro"
                    else -> "Za $daysBefore dni"
                }
                val intent = Intent(context, ReminderReceiver::class.java).apply {
                    putExtra(EXTRA_ID, 1000 + index)
                    putExtra(EXTRA_TITLE, "Wystaw śmieci: ${event.fraction.label}")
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
    }
}
