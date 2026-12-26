package pl.klamry.smieci

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        ReminderScheduler.ensureChannel(context)
        val id = intent.getIntExtra(ReminderScheduler.EXTRA_ID, 1)
        val title = intent.getStringExtra(ReminderScheduler.EXTRA_TITLE) ?: "Przypomnienie o śmieciach"
        val body = intent.getStringExtra(ReminderScheduler.EXTRA_BODY) ?: "Wystaw pojemnik na jutro."

        val notification = NotificationCompat.Builder(context, ReminderScheduler.CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        val manager = context.getSystemService(NotificationManager::class.java)
        manager.notify(id, notification)
    }
}
