package com.io.github.com.ralvanos.mydose.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.io.github.com.ralvanos.mydose.data.DatabaseProvider
import com.io.github.com.ralvanos.mydose.data.ReminderEntity
import com.io.github.com.ralvanos.mydose.data.ReminderRepository
import com.io.github.com.ralvanos.mydose.notifications.ReminderManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ReminderViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = ReminderRepository(DatabaseProvider.get(application).reminderDao())
    private val reminderManager = ReminderManager(application)

    val reminders = repo.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun addReminder(doseName: String, hour: Int, minute: Int, onDuplicate: () -> Unit = {}) {
        viewModelScope.launch {
            val existing = repo.observeAll().first().find { 
                it.doseName.equals(doseName, ignoreCase = true) && it.hour == hour && it.minute == minute 
            }
            if (existing != null) {
                onDuplicate()
                return@launch
            }
            val reminder = ReminderEntity(doseName = doseName, hour = hour, minute = minute, enabled = true)
            val id = repo.insert(reminder)
            val saved = reminder.copy(id = id)
            if (saved.enabled) {
                reminderManager.scheduleReminder(saved)
            }
        }
    }

    fun updateReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            repo.update(reminder)
            if (reminder.enabled) {
                reminderManager.scheduleReminder(reminder)
            } else {
                reminderManager.cancelReminder(reminder)
            }
        }
    }

    fun editReminder(
        reminder: ReminderEntity,
        doseName: String,
        hour: Int,
        minute: Int,
        onDuplicate: () -> Unit = {},
    ) {
        viewModelScope.launch {
            val duplicate =
                repo.observeAll().first().find {
                    it.id != reminder.id &&
                        it.doseName.equals(doseName, ignoreCase = true) &&
                        it.hour == hour &&
                        it.minute == minute
                }
            if (duplicate != null) {
                onDuplicate()
                return@launch
            }
            val updated = reminder.copy(doseName = doseName, hour = hour, minute = minute)
            repo.update(updated)
            if (updated.enabled) {
                reminderManager.scheduleReminder(updated)
            } else {
                reminderManager.cancelReminder(updated)
            }
        }
    }

    fun deleteReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            repo.delete(reminder)
            reminderManager.cancelReminder(reminder)
        }
    }
}
