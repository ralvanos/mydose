package com.io.github.com.ralvanos.mydose.viewmodel

import android.app.Application
import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.io.github.com.ralvanos.mydose.data.AppBackup
import com.io.github.com.ralvanos.mydose.data.BackupJson
import com.io.github.com.ralvanos.mydose.data.BackupRepository
import com.io.github.com.ralvanos.mydose.data.DatabaseProvider
import com.io.github.com.ralvanos.mydose.data.DoseLogBackup
import com.io.github.com.ralvanos.mydose.data.DoseLogEntity
import com.io.github.com.ralvanos.mydose.data.ReminderBackup
import com.io.github.com.ralvanos.mydose.data.ReminderEntity
import android.util.Log
import com.io.github.com.ralvanos.mydose.notifications.ReminderManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.InputStream
import java.io.OutputStream

private val Context.dataStore by preferencesDataStore(name = "settings")

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val dataStore = application.dataStore
    private val CUSTOM_BUBBLES_KEY = stringSetPreferencesKey("custom_bubbles")
    private val HIDE_COMMON_EXAMPLES_KEY = booleanPreferencesKey("hide_common_examples")
    private val db = DatabaseProvider.get(application)
    private val backupRepository = BackupRepository(db)
    private val reminderManager = ReminderManager(application)
    private val backupMutex = Mutex()

    private val _backupInProgress = MutableStateFlow(false)
    val backupInProgress: StateFlow<Boolean> = _backupInProgress.asStateFlow()

    val customBubbles: StateFlow<Set<String>> = dataStore.data
        .map { preferences -> preferences[CUSTOM_BUBBLES_KEY] ?: emptySet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val hideCommonExamples: StateFlow<Boolean> = dataStore.data
        .map { preferences -> preferences[HIDE_COMMON_EXAMPLES_KEY] ?: false }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun setHideCommonExamples(hide: Boolean) {
        viewModelScope.launch {
            dataStore.edit { preferences ->
                preferences[HIDE_COMMON_EXAMPLES_KEY] = hide
            }
        }
    }

    fun addCustomBubble(name: String) {
        viewModelScope.launch {
            dataStore.edit { preferences ->
                val current = preferences[CUSTOM_BUBBLES_KEY] ?: emptySet()
                preferences[CUSTOM_BUBBLES_KEY] = current + name
            }
        }
    }

    fun removeCustomBubble(name: String) {
        viewModelScope.launch {
            dataStore.edit { preferences ->
                val current = preferences[CUSTOM_BUBBLES_KEY] ?: emptySet()
                preferences[CUSTOM_BUBBLES_KEY] = current - name
            }
        }
    }

    fun exportBackup(outputStream: OutputStream, onSuccess: () -> Unit, onError: (Exception) -> Unit) {
        if (_backupInProgress.value) return

        viewModelScope.launch {
            backupMutex.withLock {
                if (_backupInProgress.value) return@withLock
                _backupInProgress.value = true
                try {
                    val (doses, reminders) = backupRepository.exportSnapshot()
                    val bubbles = customBubbles.first().toList()

                    val backup =
                        AppBackup(
                            doses = doses.map { it.toBackup() },
                            reminders = reminders.map { it.toBackup() },
                            customBubbles = bubbles,
                        )
                    val bytes = BackupJson.encodeToUtf8Bytes(backup)

                    outputStream.use { it.write(bytes) }
                    onSuccess()
                } catch (e: Exception) {
                    onError(e)
                } finally {
                    _backupInProgress.value = false
                }
            }
        }
    }

    fun importBackup(inputStream: InputStream, onSuccess: () -> Unit, onError: (Exception) -> Unit) {
        if (_backupInProgress.value) return

        viewModelScope.launch {
            backupMutex.withLock {
                if (_backupInProgress.value) return@withLock
                _backupInProgress.value = true

                val previousReminders = db.reminderDao().getAll()
                try {
                    val backup = inputStream.use { BackupJson.decodeFromStream(it) }

                    previousReminders.forEach { reminderManager.cancelReminder(it) }

                    val doseEntities = backup.doses.map { it.toEntity() }
                    val reminderEntities = backup.reminders.map { it.toEntity() }
                    try {
                        backupRepository.replaceAll(doseEntities, reminderEntities)
                    } catch (e: Exception) {
                        previousReminders.filter { it.enabled }.forEach { reminder ->
                            runCatching { reminderManager.scheduleReminder(reminder) }
                        }
                        throw e
                    }

                    runCatching {
                        dataStore.edit { preferences ->
                            preferences[CUSTOM_BUBBLES_KEY] = backup.customBubbles.toSet()
                        }
                    }

                    db.reminderDao().getAll().filter { it.enabled }.forEach { reminder ->
                        runCatching { reminderManager.scheduleReminder(reminder) }
                            .onFailure { e ->
                                Log.w(TAG, "Failed to schedule reminder ${reminder.id} after import", e)
                            }
                    }

                    onSuccess()
                } catch (e: Exception) {
                    onError(e)
                } finally {
                    _backupInProgress.value = false
                }
            }
        }
    }

    private fun DoseLogEntity.toBackup() =
        DoseLogBackup(
            name = name,
            amount = amount,
            unit = unit,
            takenAtMillis = takenAtMillis,
            note = note,
        )

    private fun ReminderEntity.toBackup() =
        ReminderBackup(
            doseName = doseName,
            hour = hour,
            minute = minute,
            enabled = enabled,
        )

    private fun DoseLogBackup.toEntity() =
        DoseLogEntity(
            name = name,
            amount = amount,
            unit = unit,
            takenAtMillis = takenAtMillis,
            note = note,
        )

    private fun ReminderBackup.toEntity() =
        ReminderEntity(
            doseName = doseName,
            hour = hour,
            minute = minute,
            enabled = enabled,
        )

    companion object {
        private const val TAG = "SettingsViewModel"
    }
}
