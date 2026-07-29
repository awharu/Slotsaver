package nz.co.slotsaver

import android.app.Application
import nz.co.slotsaver.data.db.SlotSaverDatabase
import nz.co.slotsaver.data.preferences.UserPreferences
import nz.co.slotsaver.data.repository.GoalRepository
import nz.co.slotsaver.data.repository.PayoutRepository
import nz.co.slotsaver.data.repository.SpinRepository
import nz.co.slotsaver.data.repository.WeeklyBudgetRepository

/**
 * Application-scoped manual DI container.
 *
 * We avoid Hilt to keep the build graph small for a single-device personal app.
 * Everything is lazily initialised here and exposed via the [container] property.
 */
class SlotSaverApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

class AppContainer(application: Application) {
    private val database: SlotSaverDatabase = SlotSaverDatabase.getInstance(application)

    val spinRepository: SpinRepository = SpinRepository(database.spinDao())
    val goalRepository: GoalRepository = GoalRepository(database.goalDao())
    val payoutRepository: PayoutRepository = PayoutRepository(database.payoutDao())
    val weeklyBudgetRepository: WeeklyBudgetRepository = WeeklyBudgetRepository(database.weeklyBudgetDao())
    val userPreferences: UserPreferences = UserPreferences(application)
}
