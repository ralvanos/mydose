package com.io.github.com.ralvanos.mydose.data

import kotlinx.coroutines.flow.Flow

class DoseRepository(private val dao: DoseDao) {
    fun observeAll(): Flow<List<DoseLogEntity>> = dao.observeAll()

    fun observeLastDays(days: Int): Flow<List<DoseLogEntity>> {
        val since = System.currentTimeMillis() - days * 24L * 60L * 60L * 1000L
        return dao.observeSince(since)
    }

    suspend fun insert(
        name: String,
        amount: String,
        unit: String,
        takenAtMillis: Long,
        note: String,
    ): Long =
        dao.insert(
            DoseLogEntity(
                name = name.trim(),
                amount = amount.trim(),
                unit = unit.trim(),
                takenAtMillis = takenAtMillis,
                note = note.trim(),
            ),
        )

    suspend fun update(entity: DoseLogEntity) = dao.update(entity)

    suspend fun delete(entity: DoseLogEntity) = dao.delete(entity)

    suspend fun getById(id: Long): DoseLogEntity? = dao.getById(id)
}
