package com.akhilav.nutrilens.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
@Entity(tableName = "running_sessions", indices = [Index(value = ["healthConnectSessionId"], unique = true)])
data class RunningEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val startTime: Long,
    val endTime: Long,
    val distanceMeters: Double,
    val durationSeconds: Long,
    val averagePaceSecondsPerKm: Double,
    val caloriesBurned: Double,
    val routePoints: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val healthConnectSessionId: String? = null
)