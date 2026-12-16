package com.dennis.fitlife.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dennis.fitlife.data.model.ActivityStatsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ActivityStatsDao {
    @Query("SELECT * FROM activity_stats WHERE id = 1 LIMIT 1")
    fun getActivityStatsFlow(): Flow<ActivityStatsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertOrUpdateActivityStats(stats: ActivityStatsEntity): Long
}
