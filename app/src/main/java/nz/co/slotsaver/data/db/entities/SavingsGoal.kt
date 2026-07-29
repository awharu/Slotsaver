package nz.co.slotsaver.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A user-defined savings target. The user can have multiple goals (e.g.
 * "Holiday $2000", "Tama school shoes $200") and switch the active one.
 *
 * [createdAtMs] and [archivedAtMs] (null while active) are used to keep
 * a history of completed goals for the report view.
 */
@Entity(tableName = "savings_goals")
data class SavingsGoal(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val targetCents: Int,
    val createdAtMs: Long,
    val archivedAtMs: Long? = null,
    val isActive: Boolean = false
)
