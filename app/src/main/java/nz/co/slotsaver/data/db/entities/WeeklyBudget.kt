package nz.co.slotsaver.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * One row per week. Tracks the weekly spend budget, the top-up amount,
 * and what was actually committed to savings that week.
 *
 * All amounts in cents. The week start is Monday (ISO).
 */
@Entity(tableName = "weekly_budgets")
data class WeeklyBudget(
    @PrimaryKey
    val weekStartIso: String,   // "2026-07-28" (Mon)
    val spendLimitCents: Int,
    val committedCents: Int = 0
)
