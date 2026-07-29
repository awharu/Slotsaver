package nz.co.slotsaver.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import nz.co.slotsaver.data.db.entities.SavingsPayout

@Dao
interface PayoutDao {

    @Insert
    suspend fun insert(payout: SavingsPayout): Long

    @Query("SELECT * FROM savings_payouts ORDER BY timestampMs DESC")
    fun observeAll(): Flow<List<SavingsPayout>>

    @Query("SELECT SUM(amountCents) FROM savings_payouts")
    fun observeTotalBankedCents(): Flow<Int?>

    @Query("DELETE FROM savings_payouts")
    suspend fun clear()
}
