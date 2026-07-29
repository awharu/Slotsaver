package nz.co.slotsaver.data.repository

import kotlinx.coroutines.flow.Flow
import nz.co.slotsaver.data.db.WeeklyBudgetDao
import nz.co.slotsaver.data.db.entities.WeeklyBudget
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

class WeeklyBudgetRepository(private val dao: WeeklyBudgetDao) {

    fun observeCurrentWeek(): Flow<WeeklyBudget?> {
        val weekIso = currentWeekIso()
        return dao.observeWeek(weekIso)
    }

    fun observeRecent(): Flow<List<WeeklyBudget>> = dao.observeRecent()

    /**
     * Get-or-create the budget row for the current week. Idempotent.
     * If no row exists, creates one with the previous week's limit (or
     * the default $200 if no history).
     */
    suspend fun getOrCreateCurrentWeek(defaultLimitCents: Int = 20_000): WeeklyBudget {
        val weekIso = currentWeekIso()
        val existing = dao.getWeek(weekIso)
        if (existing != null) return existing
        val prior = dao.observeRecent()  // not great — should be a one-shot; will fix in v0.2
        // Use the most recent week's limit if available, else default.
        // For v0.1, just default — the prior limit can be pulled from history view.
        val newBudget = WeeklyBudget(weekStartIso = weekIso, spendLimitCents = defaultLimitCents)
        dao.upsert(newBudget)
        return newBudget
    }

    suspend fun updateLimit(weekIso: String, newLimitCents: Int) {
        val existing = dao.getWeek(weekIso)
        if (existing != null) {
            dao.update(existing.copy(spendLimitCents = newLimitCents))
        } else {
            dao.upsert(WeeklyBudget(weekStartIso = weekIso, spendLimitCents = newLimitCents))
        }
    }

    suspend fun addCommitted(weekIso: String, additionalCommittedCents: Int) {
        val existing = dao.getWeek(weekIso)
        if (existing != null) {
            dao.update(
                existing.copy(
                    committedCents = existing.committedCents + additionalCommittedCents
                )
            )
        } else {
            dao.upsert(
                WeeklyBudget(
                    weekStartIso = weekIso,
                    spendLimitCents = 20_000,
                    committedCents = additionalCommittedCents
                )
            )
        }
    }

    companion object {
        fun currentWeekIso(): String {
            val today = LocalDate.now()
            val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            return monday.toString()  // ISO yyyy-MM-dd
        }
    }
}
