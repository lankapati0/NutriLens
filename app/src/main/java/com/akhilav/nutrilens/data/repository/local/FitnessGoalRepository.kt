package com.akhilav.nutrilens.data.repository.local

import android.util.Log
import com.akhilav.nutrilens.data.local.dao.FitnessGoalDao
import com.akhilav.nutrilens.data.local.dao.WeightEntryDao
import com.akhilav.nutrilens.data.local.entity.FitnessGoalEntity
import com.akhilav.nutrilens.data.local.entity.RunningEntity
import com.akhilav.nutrilens.utils.healthConnect.HealthConnectManager
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FitnessGoalRepository @Inject constructor(
    private val fitnessGoalDao: FitnessGoalDao,
    private val runningRepository: RunningRepository,
    private val weightEntryDao: WeightEntryDao
){
    fun getAllGoals(): Flow<List<FitnessGoalEntity>> {
        return fitnessGoalDao.getAllGoals()
    }

    suspend fun getActiveWeightGoals(): List<FitnessGoalEntity> {
        return fitnessGoalDao.getActiveWeightGoals()
    }

    suspend fun insertGoal(goal: FitnessGoalEntity){
        fitnessGoalDao.insertGoal(goal)
    }

    suspend fun updateGoal(goal: FitnessGoalEntity){
        fitnessGoalDao.updateGoal(goal)
    }
    suspend fun deleteGoal(goal: FitnessGoalEntity){
        fitnessGoalDao.deleteGoal(goal)
    }

    suspend fun getLatestWeightKg():Double? {
        return weightEntryDao.getLatestWeightOnce()?.weightKg
    }

    suspend fun getActiveGoalByType(goalType:String): FitnessGoalEntity? {
        return fitnessGoalDao.getActiveGoalByType(goalType)
    }

    suspend fun getActiveGoalsByTypes(goalTypes: List<String>): List<FitnessGoalEntity> {
        return fitnessGoalDao.getActiveGoalsByTypes(goalTypes)
    }

    suspend fun getUnsyncedRunsBetween(startTime:Long,endTime: Long): List<RunningEntity> {
        return runningRepository.getUnsyncedRunsBetween(startTime,endTime)
    }


}