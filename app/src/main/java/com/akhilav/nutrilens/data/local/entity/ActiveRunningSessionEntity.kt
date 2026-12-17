package com.akhilav.nutrilens.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "active_running_session")
data class ActiveRunningSessionEntity(
    @PrimaryKey
    val id: Int = 1,
    val startTimeMillis: Long,
    val distanceMeters: Double = 0.0,
    val routePoints: String = "[]",
    val isPaused: Boolean = false,
    val pauseStartedAtMillis: Long? = null,
    val totalPausedMillis: Long = 0L
)
