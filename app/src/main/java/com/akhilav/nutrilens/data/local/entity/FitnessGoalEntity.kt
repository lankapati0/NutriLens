package com.akhilav.nutrilens.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "fitness_goals")
data class FitnessGoalEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val title: String,
    val goalType: String,
    val targetValue: Double,
    val currentValue: Double = 0.0,
    val startingWeightKg: Double = 0.0,
    val unit: String,
    val startDate: Long,
    val targetDate: Long,
    val isCompleted: Boolean = false,
)
