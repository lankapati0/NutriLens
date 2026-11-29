package com.akhilav.nutrilens.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.akhilav.nutrilens.data.local.entity.WeightGoalEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WeightGoalDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveWeightGoal(goal: WeightGoalEntity)

    @Query("SELECT * FROM weight_goal WHERE id = 1")
    fun getWeightGoal(): Flow<WeightGoalEntity?>

    @Query("DELETE FROM weight_goal WHERE id = 1")
    suspend fun deleteWeightGoal()
}