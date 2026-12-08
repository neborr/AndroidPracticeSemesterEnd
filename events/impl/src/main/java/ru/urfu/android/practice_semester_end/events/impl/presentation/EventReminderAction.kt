package ru.urfu.android.practice_semester_end.events.impl.presentation

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationManager
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.text.format.DateFormat
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import ru.urfu.android.practice_semester_end.events.impl.R
import ru.urfu.android.practice_semester_end.events.impl.domain.model.Event
import ru.urfu.android.practice_semester_end.events.impl.reminder.EVENT_REMINDER_CHANNEL
import ru.urfu.android.practice_semester_end.events.impl.reminder.scheduleEventReminder
import java.util.Date

@Composable
internal fun rememberReminderAction(findEvent: (Long) -> Event?): (Event) -> Unit {
    val context = LocalContext.current
    val alarms = checkNotNull(context.getSystemService(AlarmManager::class.java))
    val notifications = checkNotNull(context.getSystemService(NotificationManager::class.java))
    var pendingEventId by rememberSaveable { mutableStateOf<Long?>(null) }

    fun showMessage(message: Int) = Toast.makeText(context, message, Toast.LENGTH_SHORT).show()

    fun canScheduleExactAlarm(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarms.canScheduleExactAlarms()

    fun schedule(event: Event) {
        val timeMillis = event.time?.toEpochMilli() ?: return
        if (timeMillis <= System.currentTimeMillis()) {
            showMessage(R.string.event_reminder_past)
            return
        }
        if (!notifications.areNotificationsEnabled() ||
            notifications.getNotificationChannel(EVENT_REMINDER_CHANNEL)?.importance ==
            NotificationManager.IMPORTANCE_NONE
        ) {
            showMessage(R.string.event_reminder_notifications_disabled)
            return
        }

        try {
            scheduleEventReminder(context, event, timeMillis)
        } catch (_: SecurityException) {
            showMessage(R.string.event_reminder_exact_alarm_disabled)
            return
        }
        val date = Date(timeMillis)
        val day = DateFormat.getDateFormat(context).format(date)
        val time = DateFormat.getTimeFormat(context).format(date)
        val message = context.getString(R.string.event_reminder_scheduled, "$day $time")
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    val exactAlarmSettings = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) {
        val event = pendingEventId?.let(findEvent)
        pendingEventId = null
        when {
            !canScheduleExactAlarm() -> showMessage(R.string.event_reminder_exact_alarm_disabled)
            event == null -> showMessage(R.string.event_reminder_retry)
            else -> schedule(event)
        }
    }

    fun requestExactAlarmOrSchedule(event: Event) {
        if (canScheduleExactAlarm()) {
            pendingEventId = null
            schedule(event)
            return
        }

        pendingEventId = event.id
        try {
            exactAlarmSettings.launch(
                Intent(
                    Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                    Uri.fromParts("package", context.packageName, null),
                ),
            )
        } catch (_: ActivityNotFoundException) {
            pendingEventId = null
            showMessage(R.string.event_reminder_exact_alarm_disabled)
        }
    }

    val notificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        val event = pendingEventId?.let(findEvent)
        pendingEventId = null
        when {
            !granted -> showMessage(R.string.event_reminder_notifications_disabled)
            event == null -> showMessage(R.string.event_reminder_retry)
            else -> requestExactAlarmOrSchedule(event)
        }
    }

    return { event ->
        val timeMillis = event.time?.toEpochMilli()
        when {
            timeMillis == null -> Unit
            timeMillis <= System.currentTimeMillis() -> showMessage(R.string.event_reminder_past)
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED -> {
                pendingEventId = event.id
                notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
            else -> requestExactAlarmOrSchedule(event)
        }
    }
}
