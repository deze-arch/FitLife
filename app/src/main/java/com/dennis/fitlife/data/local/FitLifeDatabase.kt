package com.dennis.fitlife.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.dennis.fitlife.data.model.ActivityStatsEntity
import com.dennis.fitlife.data.model.DailyWorkoutLogEntity
import com.dennis.fitlife.data.model.UserEntity
import com.dennis.fitlife.data.model.WeightRecordEntity
import com.dennis.fitlife.data.model.WorkoutRecordEntity

@Database(
    entities = [
        UserEntity::class,
        WorkoutRecordEntity::class,
        WeightRecordEntity::class,
        ActivityStatsEntity::class,
        DailyWorkoutLogEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class FitLifeDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun workoutRecordDao(): WorkoutRecordDao
    abstract fun weightRecordDao(): WeightRecordDao
    abstract fun activityStatsDao(): ActivityStatsDao
    abstract fun dailyWorkoutLogDao(): DailyWorkoutLogDao

    companion object {
        @Volatile
        private var INSTANCE: FitLifeDatabase? = null

        fun getDatabase(context: Context): FitLifeDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FitLifeDatabase::class.java,
                    "fitlife_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
