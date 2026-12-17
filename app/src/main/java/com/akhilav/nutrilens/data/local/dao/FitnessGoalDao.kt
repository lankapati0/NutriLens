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

    @Query("""SELECT * FROM fitness_goals WHERE goalType = :goalType AND isCompleted = 0 LIMIT 1""")
    suspend fun getActiveGoalByType(goalType:String): FitnessGoalEntity?

    @Query("""SELECT * FROM fitness_goals WHERE goalType IN ('Weight Loss', 'Weight Gain')AND startingWeightKg > 0""")
    suspend fun getActiveWeightGoals(): List<FitnessGoalEntity>

    @Query("""SELECT * FROM fitness_goals WHERE goalType IN (:goalTypes) AND (isCompleted = 0 OR goalType = 'Daily Steps')""")
    suspend fun getActiveGoalsByTypes(goalTypes: List<String>): List<FitnessGoalEntity>


}