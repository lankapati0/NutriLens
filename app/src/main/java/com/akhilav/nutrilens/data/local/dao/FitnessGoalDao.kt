package com.akhilav.nutrilens.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.akhilav.nutrilens.data.local.entity.FitnessGoalEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FitnessGoalDao {
    @Insert
    suspend fun insertGoal(goal: FitnessGoalEntity)
    @Update
    suspend fun updateGoal(goal: FitnessGoalEntity)
    @Delete
    suspend fun deleteGoal(goal: FitnessGoalEntity)
    @Query("SELECT * FROM fitness_goals ORDER BY startDate DESC")
    fun getAllGoals(): Flow<List<FitnessGoalEntity>>
}