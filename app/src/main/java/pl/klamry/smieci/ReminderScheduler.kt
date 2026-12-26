package pl.klamry.smieci

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

object ReminderScheduler {
    const val CHANNEL_ID = "waste_reminders_20"
    const val EXTRA_TITLE = "extra_title"
    const val EXTRA_BODY = "extra_body"
    const val EXTRA_ID = "extra_id"

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Przypomnienia o śmieciach (20:00)",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Przypomnienie dzień przed wywozem o godzinie 20:00"
        }
        manager.createNotificationChannel(channel)
    }

    fun scheduleAll(context: Context) {
        ensureChannel(context)
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        val zone = ZoneId.systemDefault()
        val now = LocalDateTime.now(zone)

        ScheduleData.allEvents.forEachIndexed { index, event ->
            val triggerDateTime = LocalDateTime.of(event.date.minusDays(1), LocalTime.of(20, 0))
            if (triggerDateTime.isAfter(now)) {
                val triggerMillis = triggerDateTime.atZone(zone).toInstant().toEpochMilli()
                val intent = Intent(context, ReminderReceiver::class.java).apply {
                    putExtra(EXTRA_ID, 1000 + index)
                    putExtra(EXTRA_TITLE, "Wystaw śmieci: ${event.fraction.label}")
                    putExtra(EXTRA_BODY, "Jutro (${event.date}) odbiór frakcji: ${event.fraction.label}.")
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
