package nz.co.slotsaver.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import nz.co.slotsaver.AppContainer
import nz.co.slotsaver.data.db.entities.SavingsGoal
import nz.co.slotsaver.data.repository.SpinRepository

class GoalsViewModel(
    private val container: AppContainer
) : ViewModel() {

    private val goalRepo = container.goalRepository
    private val spinRepo: SpinRepository = container.spinRepository

    val state: StateFlow<GoalsState> = combine(
        goalRepo.observeAll(),
        goalRepo.observeActive(),
        spinRepo.observeLifetimeSavedCents()
    ) { goals, active, lifetimeCents ->
        GoalsState(
            allGoals = goals,
            activeGoal = active,
            lifetimeSavedCents = lifetimeCents
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GoalsState()
    )

    fun create(name: String, targetCents: Int, makeActive: Boolean) {
        viewModelScope.launch { goalRepo.create(name, targetCents, makeActive) }
    }

    fun setActive(id: Long) {
        viewModelScope.launch { goalRepo.setActive(id) }
    }

    fun delete(id: Long) {
        viewModelScope.launch { goalRepo.delete(id) }
    }
}

data class GoalsState(
    val allGoals: List<SavingsGoal> = emptyList(),
    val activeGoal: SavingsGoal? = null,
    val lifetimeSavedCents: Int = 0
)
