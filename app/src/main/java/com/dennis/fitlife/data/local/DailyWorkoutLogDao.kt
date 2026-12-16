package com.dennis.fitlife.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dennis.fitlife.data.model.DailyWorkoutLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyWorkoutLogDao {
    @Query("SELECT * FROM daily_workout_logs ORDER BY timestamp DESC")
    fun getAllLogsFlow(): Flow<List<DailyWorkoutLogEntity>>

    @Query("SELECT * FROM daily_workout_logs WHERE dateString = :date ORDER BY timestamp DESC")
    fun getLogsByDateFlow(date: String): Flow<List<DailyWorkoutLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertLog(log: DailyWorkoutLogEntity): Long
}
