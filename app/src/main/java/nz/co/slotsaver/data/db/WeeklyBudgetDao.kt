package nz.co.slotsaver.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import nz.co.slotsaver.data.db.entities.WeeklyBudget

@Dao
interface WeeklyBudgetDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(budget: WeeklyBudget)

    @Update
    suspend fun update(budget: WeeklyBudget)

    @Query("SELECT * FROM weekly_budgets WHERE weekStartIso = :weekIso LIMIT 1")
    fun observeWeek(weekIso: String): Flow<WeeklyBudget?>

    @Query("SELECT * FROM weekly_budgets WHERE weekStartIso = :weekIso LIMIT 1")
    suspend fun getWeek(weekIso: String): WeeklyBudget?

    @Query("SELECT * FROM weekly_budgets ORDER BY weekStartIso DESC LIMIT 12")
    fun observeRecent(): Flow<List<WeeklyBudget>>
}
