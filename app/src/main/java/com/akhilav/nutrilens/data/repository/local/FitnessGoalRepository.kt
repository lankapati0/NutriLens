package com.akhilav.nutrilens.data.repository

import com.akhilav.nutrilens.data.local.dao.FitnessGoalDao
import com.akhilav.nutrilens.data.local.entity.FitnessGoalEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FitnessGoalRepository @Inject constructor(
    private val fitnessGoalDao: FitnessGoalDao
){
    fun getAllGoals(): Flow<List<FitnessGoalEntity>> {
        return fitnessGoalDao.getAllGoals()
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

}