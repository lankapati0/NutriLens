package com.akhilav.nutrilens.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "workout_sessions", indices = [Index(value = ["healthConnectRecordId"], unique = true)])
data class WorkoutEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val exerciseType: Int,
    val startTime: Long,
    val endTime: Long,
    val caloriesBurned: Double? = null,
    val notes: String = "",
    // MANUAL or HEALTH_CONNECT
    val source: String = "MANUAL",
    // Health Connect record ID for sync and duplicate prevention
    val healthConnectRecordId: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
