package nz.co.slotsaver.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import nz.co.slotsaver.data.db.entities.SavingsGoal

@Dao
interface GoalDao {

    @Insert
    suspend fun insert(goal: SavingsGoal): Long

    @Update
    suspend fun update(goal: SavingsGoal)

    @Query("SELECT * FROM savings_goals WHERE isActive = 1 LIMIT 1")
    fun observeActive(): Flow<SavingsGoal?>

    @Query("SELECT * FROM savings_goals ORDER BY isActive DESC, createdAtMs DESC")
    fun observeAll(): Flow<List<SavingsGoal>>

    @Query("SELECT * FROM savings_goals WHERE id = :id")
    suspend fun byId(id: Long): SavingsGoal?

    @Query("UPDATE savings_goals SET isActive = 0")
    suspend fun deactivateAll()

    @Query("DELETE FROM savings_goals WHERE id = :id")
    suspend fun delete(id: Long)
}
