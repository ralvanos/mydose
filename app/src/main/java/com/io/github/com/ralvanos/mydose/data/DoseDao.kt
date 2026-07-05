package com.io.github.com.ralvanos.mydose.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DoseDao {
    @Query("SELECT * FROM dose_logs ORDER BY takenAtMillis DESC")
    fun observeAll(): Flow<List<DoseLogEntity>>

    @Query(
        """
        SELECT * FROM dose_logs 
        WHERE takenAtMillis >= :sinceMillis 
        ORDER BY takenAtMillis DESC
        """,
    )
    fun observeSince(sinceMillis: Long): Flow<List<DoseLogEntity>>

    @Query("SELECT * FROM dose_logs WHERE id = :id")
    suspend fun getById(id: Long): DoseLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: DoseLogEntity): Long

    @Update
    suspend fun update(entity: DoseLogEntity)

    @Delete
    suspend fun delete(entity: DoseLogEntity)

    @Query("DELETE FROM dose_logs")
    suspend fun deleteAll()

    @Query("SELECT * FROM dose_logs")
    suspend fun getAll(): List<DoseLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<DoseLogEntity>)
}

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders ORDER BY doseName ASC")
    fun observeAll(): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders WHERE id = :id")
    suspend fun getById(id: Long): ReminderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ReminderEntity): Long

    @Update
    suspend fun update(entity: ReminderEntity)

    @Delete
    suspend fun delete(entity: ReminderEntity)

    @Query("DELETE FROM reminders")
    suspend fun deleteAll()

    @Query("SELECT * FROM reminders")
    suspend fun getAll(): List<ReminderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<ReminderEntity>)
}
