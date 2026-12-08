package ru.urfu.android.practice_semester_end.events.impl.reminder

import android.Manifest
import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import ru.urfu.android.practice_semester_end.events.impl.R
import ru.urfu.android.practice_semester_end.events.impl.domain.model.Event

internal const val EVENT_REMINDER_CHANNEL = "event_reminders"
private const val EXTRA_TITLE = "title"

internal fun scheduleEventReminder(context: Context, event: Event, timeMillis: Long) {
    val intent = Intent(context, EventReminderReceiver::class.java).apply {
        data = Uri.fromParts("event-reminder", event.id.toString(), null)
        putExtra(EXTRA_TITLE, event.title)
    }
    val pendingIntent = PendingIntent.getBroadcast(
        context,
        0,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
    val alarms = checkNotNull(context.getSystemService(AlarmManager::class.java))
    alarms.setExactAndAllowWhileIdle(
        AlarmManager.RTC_WAKEUP,
        timeMillis,
        pendingIntent,
    )
}

class EventReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val eventId = intent.data?.schemeSpecificPart ?: return
        val title = intent.getStringExtra(EXTRA_TITLE) ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) return

        val manager = checkNotNull(context.getSystemService(NotificationManager::class.java))
        if (!manager.areNotificationsEnabled()) return

        manager.createNotificationChannel(
            NotificationChannel(
                EVENT_REMINDER_CHANNEL,
                context.getString(R.string.event_reminder_channel),
                NotificationManager.IMPORTANCE_DEFAULT,
            ),
        )
        val notification = Notification.Builder(context, EVENT_REMINDER_CHANNEL)
            .setSmallIcon(R.drawable.ic_event_reminder)
            .setContentTitle(title)
            .setContentText(context.getString(R.string.event_reminder_started))
            .build()
        manager.notify(eventId, 0, notification)
    }
}
