package nz.co.slotsaver.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Records each time the user "banks" savings from the in-app pot to their
 * real-world savings account. The app doesn't move money itself — the user
 * does the transfer, then taps "Mark as banked" so the in-app pot resets.
 *
 * All amounts in cents.
 */
@Entity(tableName = "savings_payouts")
data class SavingsPayout(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timestampMs: Long,
    val amountCents: Int,
    val note: String? = null
)
