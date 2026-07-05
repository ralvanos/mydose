package com.io.github.com.ralvanos.mydose.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val doseName: String,
    val hour: Int,
    val minute: Int,
    val enabled: Boolean = true
)
