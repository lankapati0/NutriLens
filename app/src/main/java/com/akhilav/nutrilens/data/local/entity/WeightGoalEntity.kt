package com.akhilav.nutrilens.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "weight_goal")
data class WeightGoalEntity(
    @PrimaryKey
    val id: Int = 1,
    val targetWeightKg: Double,
    val startingWeightKg: Double,
    val updatedAt: Long = System.currentTimeMillis()
)
