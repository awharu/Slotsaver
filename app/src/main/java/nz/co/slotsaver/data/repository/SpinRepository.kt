package nz.co.slotsaver.data.repository

import kotlinx.coroutines.flow.Flow
import nz.co.slotsaver.data.db.SpinDao
import nz.co.slotsaver.data.db.entities.SpinRecord

/**
 * Read/write access to spin history. The repository layer is where we
 * translate between persisted storage and the in-memory domain model —
 * no Room types leak past this point.
 */
class SpinRepository(private val dao: SpinDao) {

    fun observeRecent(limit: Int = 100): Flow<List<SpinRecord>> = dao.observeRecent(limit)

    fun observeLifetimeSavedCents(): Flow<Int> = dao.observeLifetimeSavedCents().mapToZero()

    fun observeSavedSinceMs(sinceMs: Long): Flow<Int> =
        dao.observeSavedSinceMs(sinceMs).mapToZero()

    fun observeSpinCount(): Flow<Int> = dao.observeSpinCount()

    fun observeSpinCountSinceMs(sinceMs: Long): Flow<Int> = dao.observeSpinCountSinceMs(sinceMs)

    fun observeBiggestMultiplierSinceMs(sinceMs: Long): Flow<Int> =
        dao.observeBiggestMultiplierSinceMs(sinceMs).mapToZero()

    suspend fun recordSpin(record: SpinRecord): Long = dao.insert(record)

    private fun Flow<Int?>.mapToZero(): Flow<Int> =
        kotlinx.coroutines.flow.map(this) { it ?: 0 }
}
