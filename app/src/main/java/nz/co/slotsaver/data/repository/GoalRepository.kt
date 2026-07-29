package nz.co.slotsaver.data.repository

import kotlinx.coroutines.flow.Flow
import nz.co.slotsaver.data.db.GoalDao
import nz.co.slotsaver.data.db.entities.SavingsGoal

class GoalRepository(private val dao: GoalDao) {

    fun observeActive(): Flow<SavingsGoal?> = dao.observeActive()

    fun observeAll(): Flow<List<SavingsGoal>> = dao.observeAll()

    suspend fun create(name: String, targetCents: Int, makeActive: Boolean = true): Long {
        if (makeActive) dao.deactivateAll()
        return dao.insert(
            SavingsGoal(
                name = name,
                targetCents = targetCents,
                createdAtMs = System.currentTimeMillis(),
                isActive = makeActive
            )
        )
    }

    suspend fun setActive(id: Long) {
        val goal = dao.byId(id) ?: return
        dao.deactivateAll()
        dao.update(goal.copy(isActive = true))
    }

    suspend fun delete(id: Long) = dao.delete(id)
}
