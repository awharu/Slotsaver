package nz.co.slotsaver.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import nz.co.slotsaver.data.db.PayoutDao
import nz.co.slotsaver.data.db.entities.SavingsPayout

class PayoutRepository(private val dao: PayoutDao) {

    fun observeAll(): Flow<List<SavingsPayout>> = dao.observeAll()

    fun observeTotalBankedCents(): Flow<Int> =
        dao.observeTotalBankedCents().map { it ?: 0 }

    suspend fun recordPayout(amountCents: Int, note: String? = null): Long =
        dao.insert(
            SavingsPayout(
                timestampMs = System.currentTimeMillis(),
                amountCents = amountCents,
                note = note
            )
        )
}
