package com.io.github.com.ralvanos.mydose.notifications

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.io.github.com.ralvanos.mydose.MainActivity
import com.io.github.com.ralvanos.mydose.R
import com.io.github.com.ralvanos.mydose.data.DatabaseProvider
import com.io.github.com.ralvanos.mydose.data.ReminderEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar

object ReminderScheduling {
    const val EXTRA_REMINDER_ID = "reminder_id"
    const val EXTRA_DOSE_NAME = "dose_name"

    fun nextFireTimeMillis(
        hour: Int,
        minute: Int,
        now: Calendar = Calendar.getInstance(),
    ): Long {
        val fireAt =
            (now.clone() as Calendar).apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (before(now)) {
                    add(Calendar.DATE, 1)
                }
            }
        return fireAt.timeInMillis
    }
}

object ReminderNotifications {
    const val CHANNEL_ID = "dose_reminders"
    private const val CHANNEL_NAME = "Dose Reminders"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel =
                NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH,
                )
            notificationManager.createNotificationChannel(channel)
        }
    }
}

class ReminderManager(private val context: Context) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun scheduleReminder(reminder: ReminderEntity) {
        if (!reminder.enabled) return

        val intent = reminderIntent(reminder.id, reminder.doseName)
        val pendingIntent = broadcastPendingIntent(reminder.id.toInt(), intent)
        val fireAtMillis = ReminderScheduling.nextFireTimeMillis(reminder.hour, reminder.minute)
        scheduleAlarm(fireAtMillis, pendingIntent, reminder.id)
    }

    fun snoozeReminder(reminderId: Long, doseName: String) {
        val intent = reminderIntent(reminderId, doseName)
        val requestCode = snoozeRequestCode(reminderId)
        val pendingIntent = broadcastPendingIntent(requestCode, intent)
        val fireAtMillis = System.currentTimeMillis() + SNOOZE_DELAY_MS
        scheduleAlarm(fireAtMillis, pendingIntent, reminderId)
    }

    fun cancelReminder(reminder: ReminderEntity) {
        val intent = Intent(context, ReminderReceiver::class.java)
        val pendingIntent = broadcastPendingIntent(reminder.id.toInt(), intent)
        alarmManager.cancel(pendingIntent)
        alarmManager.cancel(broadcastPendingIntent(snoozeRequestCode(reminder.id), intent))
    }

    private fun reminderIntent(reminderId: Long, doseName: String): Intent =
        Intent(context, ReminderReceiver::class.java).apply {
            putExtra(ReminderScheduling.EXTRA_REMINDER_ID, reminderId)
            putExtra(ReminderScheduling.EXTRA_DOSE_NAME, doseName)
        }

    private fun broadcastPendingIntent(requestCode: Int, intent: Intent): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

    private fun snoozeRequestCode(reminderId: Long): Int =
        SNOOZE_REQUEST_CODE_OFFSET + reminderId.toInt()

    private fun scheduleAlarm(fireAtMillis: Long, pendingIntent: PendingIntent, reminderId: Long) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        fireAtMillis,
                        pendingIntent,
                    )
                } else {
                    Log.w(TAG, "Exact alarms not allowed; scheduling inexact alarm for reminder $reminderId")
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        fireAtMillis,
                        pendingIntent,
                    )
                }
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    fireAtMillis,
                    pendingIntent,
                )
            } else {
                alarmManager.set(
                    AlarmManager.RTC_WAKEUP,
                    fireAtMillis,
                    pendingIntent,
                )
            }
        } catch (e: SecurityException) {
            Log.w(TAG, "Failed to schedule exact alarm for reminder $reminderId; falling back to inexact", e)
            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                fireAtMillis,
                pendingIntent,
            )
        }
    }

    companion object {
        private const val TAG = "ReminderManager"
        const val ACTION_SNOOZE = "com.io.github.com.ralvanos.mydose.ACTION_SNOOZE"
        const val SNOOZE_DELAY_MS = 15 * 60 * 1000L
        private const val SNOOZE_REQUEST_CODE_OFFSET = 100_000
        internal const val LOG_DOSE_REQUEST_CODE_OFFSET = 200_000
        internal const val SNOOZE_ACTION_REQUEST_CODE_OFFSET = 300_000
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            "android.intent.action.QUICKBOOT_POWERON",
            Intent.ACTION_MY_PACKAGE_REPLACED,
            -> {
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        rescheduleAllReminders(context)
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
        }
    }
}

class TimeChangeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            -> {
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        rescheduleAllReminders(context)
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
        }
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val doseName = intent.getStringExtra(ReminderScheduling.EXTRA_DOSE_NAME) ?: "Dose"
        val reminderId = intent.getLongExtra(ReminderScheduling.EXTRA_REMINDER_ID, 0)

        if (intent.action == ReminderManager.ACTION_SNOOZE) {
            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.cancel(reminderId.toInt())
            ReminderManager(context).snoozeReminder(reminderId, doseName)
            return
        }

        showNotification(context, doseName, reminderId)

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = DatabaseProvider.get(context)
                val reminder = db.reminderDao().getById(reminderId)
                if (reminder != null && reminder.enabled) {
                    ReminderManager(context).scheduleReminder(reminder)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    @SuppressLint("NotificationPermission")
    private fun showNotification(context: Context, doseName: String, reminderId: Long) {
        ReminderNotifications.ensureChannel(context)
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notificationId = reminderId.toInt()

        val contentIntent =
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
        val contentPendingIntent =
            PendingIntent.getActivity(
                context,
                notificationId,
                contentIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

        val logDoseIntent =
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(MainActivity.EXTRA_OPEN_ADD_DOSE, true)
                putExtra(MainActivity.EXTRA_DOSE_NAME, doseName)
            }
        val logDosePendingIntent =
            PendingIntent.getActivity(
                context,
                ReminderManager.LOG_DOSE_REQUEST_CODE_OFFSET + notificationId,
                logDoseIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

        val snoozeIntent =
            Intent(context, ReminderReceiver::class.java).apply {
                action = ReminderManager.ACTION_SNOOZE
                putExtra(ReminderScheduling.EXTRA_REMINDER_ID, reminderId)
                putExtra(ReminderScheduling.EXTRA_DOSE_NAME, doseName)
            }
        val snoozePendingIntent =
            PendingIntent.getBroadcast(
                context,
                ReminderManager.SNOOZE_ACTION_REQUEST_CODE_OFFSET + notificationId,
                snoozeIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

        val notification =
            NotificationCompat.Builder(context, ReminderNotifications.CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification_reminder)
                .setContentTitle("Time for your dose")
                .setContentText("It's time to take your $doseName")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(contentPendingIntent)
                .addAction(0, "Log dose", logDosePendingIntent)
                .addAction(0, "Snooze 15 min", snoozePendingIntent)
                .build()

        notificationManager.notify(notificationId, notification)
    }
}

internal suspend fun rescheduleAllReminders(context: Context) {
    ReminderNotifications.ensureChannel(context)
    val db = DatabaseProvider.get(context)
    val reminderManager = ReminderManager(context)
    val reminders = db.reminderDao().observeAll().first()
    reminders.filter { it.enabled }.forEach { reminder ->
        reminderManager.scheduleReminder(reminder)
    }
}
