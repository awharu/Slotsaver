package nz.co.slotsaver.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import nz.co.slotsaver.AppContainer
import nz.co.slotsaver.domain.engine.ThemeRegistry
import nz.co.slotsaver.domain.model.SlotTheme

class SettingsViewModel(
    private val container: AppContainer
) : ViewModel() {

    private val preferences = container.userPreferences
    private val weeklyRepo = container.weeklyBudgetRepository

    val state: StateFlow<SettingsState> = combine(
        preferences.commitAmountCents,
        preferences.dailyLimitCents,
        preferences.themeId,
        preferences.soundEnabled,
        preferences.hapticsEnabled,
        weeklyRepo.observeCurrentWeek()
    ) { commitCents, dailyLimitCents, themeId, sound, haptics, week ->
        SettingsState(
            commitAmountCents = commitCents,
            dailyLimitCents = dailyLimitCents,
            themeId = themeId,
            soundEnabled = sound,
            hapticsEnabled = haptics,
            weeklyLimitCents = week?.spendLimitCents ?: 0,
            committedThisWeekCents = week?.committedCents ?: 0,
            availableThemes = ThemeRegistry.allThemes()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsState()
    )

    fun setCommitAmount(cents: Int) {
        viewModelScope.launch { preferences.setCommitAmountCents(cents) }
    }

    fun setDailyLimit(cents: Int) {
        viewModelScope.launch { preferences.setDailyLimitCents(cents) }
    }

    fun setTheme(themeId: String) {
        viewModelScope.launch { preferences.setThemeId(themeId) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { preferences.setSoundEnabled(enabled) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferences.setHapticsEnabled(enabled) }
    }

    fun setWeeklyLimit(cents: Int) {
        viewModelScope.launch {
            weeklyRepo.updateLimit(
                weekIso = nz.co.slotsaver.data.repository.WeeklyBudgetRepository.currentWeekIso(),
                newLimitCents = cents
            )
        }
    }
}

data class SettingsState(
    val commitAmountCents: Int = 200,
    val dailyLimitCents: Int = 2_000,
    val themeId: String = "classic_gold",
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val weeklyLimitCents: Int = 0,
    val committedThisWeekCents: Int = 0,
    val availableThemes: List<SlotTheme> = emptyList()
)
