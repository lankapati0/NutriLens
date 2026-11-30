package com.akhilav.nutrilens.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "activity_history")
data class ActivityEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val activityType: String,
    val durationMinutes: Int,
    val steps: Int,
    val distanceKm: Double,
    val caloriesBurned: Double,
    val date: String,
    val notes: String? = null,

    val createdAt: Long = System.currentTimeMillis()
)
