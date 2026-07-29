package nz.co.slotsaver.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import nz.co.slotsaver.data.db.entities.SpinRecord

@Dao
interface SpinDao {

    @Insert
    suspend fun insert(record: SpinRecord): Long

    @Query("SELECT * FROM spins ORDER BY timestampMs DESC LIMIT :limit")
    fun observeRecent(limit: Int = 100): Flow<List<SpinRecord>>

    @Query("SELECT * FROM spins ORDER BY timestampMs DESC")
    suspend fun all(): List<SpinRecord>

    @Query("SELECT SUM(commitAmountCents) FROM spins")
    fun observeLifetimeSavedCents(): Flow<Int?>

    @Query("SELECT SUM(commitAmountCents) FROM spins WHERE timestampMs >= :sinceMs")
    fun observeSavedSinceMs(sinceMs: Long): Flow<Int?>

    @Query("SELECT COUNT(*) FROM spins")
    fun observeSpinCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM spins WHERE timestampMs >= :sinceMs")
    fun observeSpinCountSinceMs(sinceMs: Long): Flow<Int>

    @Query("SELECT MAX(celebrationMultiplier) FROM spins WHERE timestampMs >= :sinceMs")
    fun observeBiggestMultiplierSinceMs(sinceMs: Long): Flow<Int?>

    @Query("DELETE FROM spins")
    suspend fun clear()
}
