package nz.co.slotsaver.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import nz.co.slotsaver.AppContainer
import nz.co.slotsaver.data.db.entities.SavingsPayout
import nz.co.slotsaver.data.db.entities.SpinRecord
import nz.co.slotsaver.util.DateUtils

class HistoryViewModel(
    private val container: AppContainer
) : ViewModel() {

    private val spinRepo = container.spinRepository
    private val payoutRepo = container.payoutRepository

    val state: StateFlow<HistoryState> = combine(
        spinRepo.observeRecent(200),
        payoutRepo.observeAll(),
        spinRepo.observeLifetimeSavedCents(),
        spinRepo.observeSavedSinceMs(DateUtils.startOfWeekMs()),
        spinRepo.observeSpinCountSinceMs(DateUtils.startOfWeekMs())
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val spins = values[0] as List<SpinRecord>
        @Suppress("UNCHECKED_CAST")
        val payouts = values[1] as List<SavingsPayout>
        @Suppress("UNCHECKED_CAST")
        val lifetimeCents = values[2] as Int
        @Suppress("UNCHECKED_CAST")
        val weekCents = values[3] as Int
        @Suppress("UNCHECKED_CAST")
        val weekSpinCount = values[4] as Int

        HistoryState(
            spins = spins,
            payouts = payouts,
            lifetimeSavedCents = lifetimeCents,
            savedThisWeekCents = weekCents,
            spinCountThisWeek = weekSpinCount
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HistoryState()
    )

    /**
     * Mark the current in-app savings pot as transferred to the user's
     * real bank account. Records a payout entry for the lifetime total
     * and resets the in-app display of "available to bank" to 0.
     *
     * NOTE: this is a record-keeping action only. The user must do the
     * actual money transfer with their bank; the app doesn't move money.
     */
    fun bankCurrentPot(amountCents: Int, note: String? = null) {
        viewModelScope.launch { payoutRepo.recordPayout(amountCents, note) }
    }
}

data class HistoryState(
    val spins: List<SpinRecord> = emptyList(),
    val payouts: List<SavingsPayout> = emptyList(),
    val lifetimeSavedCents: Int = 0,
    val savedThisWeekCents: Int = 0,
    val spinCountThisWeek: Int = 0
)
