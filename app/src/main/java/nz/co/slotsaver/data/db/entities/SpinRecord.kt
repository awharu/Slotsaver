package nz.co.slotsaver.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * One row per spin. The amount column is the money that was moved from
 * spend budget to savings pot on this spin. The celebrationMultiplier is
 * recorded for the visual replay / history view; it does not represent a
 * payout (no money returns to the user from the spin outcome).
 *
 * [reelSymbols] is stored as 5 comma-separated slot indices (0..9 into
 * SlotSymbol) for compactness. [visibleGrid] is reconstructed by the UI
 * layer from these indices.
 *
 * All amounts stored in cents (Int) to avoid floating-point drift.
 */
@Entity(tableName = "spins")
data class SpinRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timestampMs: Long,
    val commitAmountCents: Int,
    val reelSymbols: String,           // 5 entries, e.g. "0,3,2,7,1" (top row indices)
    val winningPaylineIndices: String, // comma-separated; empty if no win
    val celebrationMultiplier: Int,
    val scatterCount: Int,
    val themeId: String
) {
    /**
     * Total amount committed across all spins in cents. Computed in the
     * repository via SUM() — not a field on this entity.
     */
    companion object {
        const val NO_PAYLINES = ""
    }
}
