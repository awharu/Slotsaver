package nz.co.slotsaver.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import nz.co.slotsaver.data.db.entities.SavingsGoal
import nz.co.slotsaver.data.db.entities.SavingsPayout
import nz.co.slotsaver.data.db.entities.SpinRecord
import nz.co.slotsaver.data.db.entities.WeeklyBudget

@Database(
    entities = [
        SpinRecord::class,
        SavingsGoal::class,
        SavingsPayout::class,
        WeeklyBudget::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SlotSaverDatabase : RoomDatabase() {
    abstract fun spinDao(): SpinDao
    abstract fun goalDao(): GoalDao
    abstract fun payoutDao(): PayoutDao
    abstract fun weeklyBudgetDao(): WeeklyBudgetDao

    companion object {
        @Volatile
        private var INSTANCE: SlotSaverDatabase? = null

        fun getInstance(context: Context): SlotSaverDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SlotSaverDatabase::class.java,
                    "slotsaver.db"
                )
                    .fallbackToDestructiveMigration()  // personal app, no migration story
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
