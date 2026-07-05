package com.io.github.com.ralvanos.mydose.data

import kotlinx.serialization.Serializable

@Serializable
data class AppBackup(
    val version: Int = BackupJson.FORMAT_VERSION,
    val doses: List<DoseLogBackup> = emptyList(),
    val reminders: List<ReminderBackup> = emptyList(),
    val customBubbles: List<String> = emptyList(),
)

@Serializable
data class DoseLogBackup(
    val name: String,
    val amount: String,
    val unit: String,
    val takenAtMillis: Long,
    val note: String = "",
)

@Serializable
data class ReminderBackup(
    val doseName: String,
    val hour: Int,
    val minute: Int,
    val enabled: Boolean = true,
)
