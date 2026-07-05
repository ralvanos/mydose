package com.io.github.com.ralvanos.mydose.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dose_logs")
data class DoseLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val amount: String,
    val unit: String,
    val takenAtMillis: Long,
    val note: String = "",
)
