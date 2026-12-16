package com.dennis.fitlife.data.repository

import com.dennis.fitlife.data.local.ActivityStatsDao
import com.dennis.fitlife.data.local.DailyWorkoutLogDao
import com.dennis.fitlife.data.local.UserDao
import com.dennis.fitlife.data.local.WeightRecordDao
import com.dennis.fitlife.data.local.WorkoutRecordDao
import com.dennis.fitlife.data.model.ActivityStatsEntity
import com.dennis.fitlife.data.model.DailyWorkoutLogEntity
import com.dennis.fitlife.data.model.UserEntity
import com.dennis.fitlife.data.model.WeightRecordEntity
import com.dennis.fitlife.data.model.WorkoutRecordEntity
import com.dennis.fitlife.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class FitLifeRepository(
    private val userDao: UserDao,
    private val workoutRecordDao: WorkoutRecordDao,
    private val weightRecordDao: WeightRecordDao,
    private val activityStatsDao: ActivityStatsDao,
    private val dailyWorkoutLogDao: DailyWorkoutLogDao
) {
    val userFlow: Flow<UserEntity?> = userDao.getUserFlow()
    val workoutRecordsFlow: Flow<List<WorkoutRecordEntity>> = workoutRecordDao.getAllWorkoutRecordsFlow()
    val weightRecordsFlow: Flow<List<WeightRecordEntity>> = weightRecordDao.getAllWeightRecordsFlow()
    val activityStatsFlow: Flow<ActivityStatsEntity?> = activityStatsDao.getActivityStatsFlow()
    val dailyWorkoutLogsFlow: Flow<List<DailyWorkoutLogEntity>> = dailyWorkoutLogDao.getAllLogsFlow()

    suspend fun saveUser(user: UserEntity) = withContext(Dispatchers.IO) {
        userDao.insertUser(user)
    }

    suspend fun saveWorkoutRecord(record: WorkoutRecordEntity) = withContext(Dispatchers.IO) {
        workoutRecordDao.insertWorkoutRecord(record)
    }

    suspend fun saveWeightRecord(record: WeightRecordEntity) = withContext(Dispatchers.IO) {
        weightRecordDao.insertWeightRecord(record)
    }

    suspend fun saveActivityStats(stats: ActivityStatsEntity) = withContext(Dispatchers.IO) {
        activityStatsDao.insertOrUpdateActivityStats(stats)
    }

    suspend fun saveDailyWorkoutLog(log: DailyWorkoutLogEntity) = withContext(Dispatchers.IO) {
        dailyWorkoutLogDao.insertLog(log)
    }

    suspend fun fetchTips() = try {
        RetrofitClient.apiService.getFitnessTips()
    } catch (e: Exception) {
        emptyList()
    }
}
