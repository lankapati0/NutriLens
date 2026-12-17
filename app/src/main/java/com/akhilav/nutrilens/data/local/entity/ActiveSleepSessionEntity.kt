package com.akhilav.nutrilens.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "active_sleep_session")
data class ActiveSleepSessionEntity(
    @PrimaryKey
    val id:Int = 1,
    val startTime:Long,
    val endTime:Long = 0L
)