package nz.co.slotsaver.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import nz.co.slotsaver.AppContainer
import nz.co.slotsaver.data.db.entities.SpinRecord
import nz.co.slotsaver.data.repository.WeeklyBudgetRepository
import nz.co.slotsaver.domain.engine.SlotEngine
import nz.co.slotsaver.domain.engine.ThemeRegistry
import nz.co.slotsaver.domain.model.SlotSymbol
import nz.co.slotsaver.domain.model.SpinResult
import nz.co.slotsaver.util.Currency
import nz.co.slotsaver.util.DateUtils

/**
 * Top-of-screen slot game state.
 *
 * "Balance" in the UI is the user's *spend budget for the current week* (NZD).
 * "Saved" is the lifetime total of money moved from spend → savings via spins.
 *
 * Every spin commits the configurable amount from balance → saved. The slot
 * outcome is purely cosmetic; the celebration multiplier drives visual
 * feedback (win flashes, streak bonus, particle bursts) and a streak credit
 * on the active goal, but no real money returns to the user.
 */
class GameViewModel(
    private val container: AppContainer
) : ViewModel() {

    private val spinRepo = container.spinRepository
    private val weeklyRepo = container.weeklyBudgetRepository
    private val preferences = container.userPreferences

    // Current spin session state
    private val _ui = MutableStateFlow(GameUiState())
    val ui: StateFlow<GameUiState> = _ui.asStateFlow()

    // Aggregate state from DB + prefs (re-rendered on any change)
    val aggregate: StateFlow<GameAggregate> = combine(
        spinRepo.observeLifetimeSavedCents(),
        spinRepo.observeSpinCount(),
        spinRepo.observeRecent(1),
        weeklyRepo.observeCurrentWeek(),
        preferences.commitAmountCents,
        preferences.dailyLimitCents,
        preferences.themeId
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val lifetimeSavedCents = values[0] as Int
        @Suppress("UNCHECKED_CAST")
        val spinCount = values[1] as Int
        @Suppress("UNCHECKED_CAST")
        val recent = values[2] as List<SpinRecord>
        @Suppress("UNCHECKED_CAST")
        val currentWeek = values[3] as nz.co.slotsaver.data.db.entities.WeeklyBudget?
        @Suppress("UNCHECKED_CAST")
        val commitCents = values[4] as Int
        @Suppress("UNCHECKED_CAST")
        val dailyLimitCents = values[5] as Int
        @Suppress("UNCHECKED_CAST")
        val themeId = values[6] as String

        val committedThisWeek = currentWeek?.committedCents ?: 0
        val weeklyLimit = currentWeek?.spendLimitCents ?: 0
        val remainingThisWeek = (weeklyLimit - committedThisWeek).coerceAtLeast(0)

        GameAggregate(
            lifetimeSavedCents = lifetimeSavedCents,
            spinCount = spinCount,
            lastSpin = recent.firstOrNull(),
            weeklyLimitCents = weeklyLimit,
            committedThisWeekCents = committedThisWeek,
            remainingThisWeekCents = remainingThisWeek,
            commitAmountCents = commitCents,
            dailyLimitCents = dailyLimitCents,
            themeId = themeId
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GameAggregate()
    )

    init {
        // Ensure a current-week row exists.
        viewModelScope.launch {
            weeklyRepo.getOrCreateCurrentWeek()
        }
    }

    /**
     * Run a single spin. The engine produces the result synchronously;
     * the UI handles the staggered reel-stop animation, then calls
     * [commitSpin] to persist the spin and update the budget.
     */
    fun prepareSpin(): SpinPreparation {
        val agg = aggregate.value
        val commitCents = agg.commitAmountCents
        val theme = ThemeRegistry.resolve(agg.themeId) ?: ThemeRegistry.classicGold
        val engine = SlotEngine(theme)
        val result = engine.spin()

        // Set session state: spinning, result known
        _ui.update {
            it.copy(
                isSpinning = true,
                lastResult = result,
                streakBonusJustEarned = null,
                spinStartedAtMs = System.currentTimeMillis()
            )
        }

        return SpinPreparation(
            result = result,
            commitCents = commitCents,
            themeId = agg.themeId
        )
    }

    /**
     * Called by the UI after the reel animation has completed. Persists
     * the spin to history, debits the budget, credits savings, updates
     * streak day, and resets the spinning state.
     */
    fun commitSpin(prep: SpinPreparation) {
        viewModelScope.launch {
            val weekIso = WeeklyBudgetRepository.currentWeekIso()

            // Persist spin record
            spinRepo.recordSpin(
                SpinRecord(
                    timestampMs = System.currentTimeMillis(),
                    commitAmountCents = prep.commitCents,
                    reelSymbols = encodeReelSymbols(prep.result),
                    winningPaylineIndices = prep.result.winningPaylines
                        .joinToString(",") { it.paylineIndex.toString() },
                    celebrationMultiplier = prep.result.celebrationMultiplier,
                    scatterCount = prep.result.scatterCount,
                    themeId = prep.themeId
                )
            )

            // Update weekly budget
            weeklyRepo.addCommitted(weekIso, prep.commitCents)

            // Update last spin day (for streak)
            preferences.setLastSpinDay(DateUtils.todayIso())

            // Update session state
            _ui.update {
                it.copy(
                    isSpinning = false,
                    lastResult = prep.result,
                    streakBonusJustEarned = prep.result.celebrationMultiplier
                )
            }
        }
    }

    fun clearStreakBonus() {
        _ui.update { it.copy(streakBonusJustEarned = null) }
    }

    fun setCommitAmount(cents: Int) {
        viewModelScope.launch { preferences.setCommitAmountCents(cents) }
    }

    fun setTheme(themeId: String) {
        viewModelScope.launch { preferences.setThemeId(themeId) }
    }

    /**
     * Encode the top row of the visible grid as 5 comma-separated symbol
     * indices. Used to record a compact representation in the DB (the
     * full grid can be reconstructed from reel positions if needed).
     */
    private fun encodeReelSymbols(result: SpinResult): String =
        result.visibleGrid.joinToString(",") { reel ->
            SlotSymbol.entries.indexOf(reel[0]).toString()
        }
}

// ─────────────────────────────────────────────────────────────────────────────
//  UI state types
// ─────────────────────────────────────────────────────────────────────────────

data class GameUiState(
    val isSpinning: Boolean = false,
    val lastResult: SpinResult? = null,
    val streakBonusJustEarned: Int? = null,
    val spinStartedAtMs: Long = 0L
)

/**
 * Aggregated read-only state for the game screen header and HUD.
 * Computed by combining DB + DataStore flows in the ViewModel.
 */
data class GameAggregate(
    val lifetimeSavedCents: Int = 0,
    val spinCount: Int = 0,
    val lastSpin: SpinRecord? = null,
    val weeklyLimitCents: Int = 0,
    val committedThisWeekCents: Int = 0,
    val remainingThisWeekCents: Int = 0,
    val commitAmountCents: Int = 200,
    val dailyLimitCents: Int = 2_000,
    val themeId: String = "classic_gold"
) {
    val weeklyProgressFraction: Float
        get() = if (weeklyLimitCents <= 0) 0f
                else (committedThisWeekCents.toFloat() / weeklyLimitCents).coerceIn(0f, 1f)
}

data class SpinPreparation(
    val result: SpinResult,
    val commitCents: Int,
    val themeId: String
) {
    val commitmentDisplay: String get() = Currency.formatNzd(commitCents)
}
