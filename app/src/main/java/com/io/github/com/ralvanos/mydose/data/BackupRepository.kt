package com.io.github.com.ralvanos.mydose.data

import androidx.room.withTransaction

class BackupRepository(private val db: AppDatabase) {
    suspend fun exportSnapshot(): Pair<List<DoseLogEntity>, List<ReminderEntity>> =
        db.withTransaction {
            db.doseDao().getAll() to db.reminderDao().getAll()
        }

    suspend fun replaceAll(
        doses: List<DoseLogEntity>,
        reminders: List<ReminderEntity>,
    ) {
        db.withTransaction {
            db.doseDao().deleteAll()
            db.reminderDao().deleteAll()
            if (doses.isNotEmpty()) {
                db.doseDao().insertAll(doses)
            }
            if (reminders.isNotEmpty()) {
                db.reminderDao().insertAll(reminders)
            }
        }
    }
}
