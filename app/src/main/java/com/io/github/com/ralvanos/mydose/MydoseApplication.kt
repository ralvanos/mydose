package com.io.github.com.ralvanos.mydose

import android.app.Application
import com.io.github.com.ralvanos.mydose.notifications.ReminderNotifications
import com.io.github.com.ralvanos.mydose.notifications.rescheduleAllReminders
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class MydoseApplication : Application() {
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        ReminderNotifications.ensureChannel(this)
        applicationScope.launch {
            rescheduleAllReminders(this@MydoseApplication)
        }
    }
}
