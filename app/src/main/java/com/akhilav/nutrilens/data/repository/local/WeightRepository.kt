package com.akhilav.nutrilens.data.repository

import com.akhilav.nutrilens.data.local.dao.WeightEntryDao
import com.akhilav.nutrilens.data.local.dao.WeightGoalDao
import com.akhilav.nutrilens.data.local.entity.WeightEntryEntity
import com.akhilav.nutrilens.data.local.entity.WeightGoalEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WeightRepository @Inject constructor(
    private val weightEntryDao: WeightEntryDao,
    private val weightGoalDao: WeightGoalDao
){
    suspend fun saveWeight(weightKg: Double){
        weightEntryDao.insertWeight(WeightEntryEntity(
            weightKg = weightKg
        ))
    }

    fun getWeightHistory(): Flow<List<WeightEntryEntity>>{
        return weightEntryDao.getAllWeightEntries()
    }

    fun getLatestWeight(): Flow<WeightEntryEntity?> {
        return weightEntryDao.getLatestWeight()
    }

    suspend fun saveWeightGoal(targetWeightKg: Double, startingWeightKg: Double){
        if(targetWeightKg <=0 || startingWeightKg<=0) return
        weightGoalDao.saveWeightGoal(
            WeightGoalEntity(targetWeightKg=targetWeightKg,startingWeightKg=startingWeightKg)
        )
    }

    suspend fun resetWeightGoal(){
        weightGoalDao.deleteWeightGoal()
    }

    fun getWeightGoal(): Flow<WeightGoalEntity?>{
        return weightGoalDao.getWeightGoal()
    }
}