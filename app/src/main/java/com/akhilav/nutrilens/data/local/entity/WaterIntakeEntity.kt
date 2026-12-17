package com.akhilav.nutrilens.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "water_intake", indices = [Index(value = ["healthConnectRecordId"], unique = true)])
data class WaterIntakeEntity(
    @PrimaryKey(autoGenerate = true)
    val id:Long = 0,
    val amountMl : Int,
    val consumedAt: Long = System.currentTimeMillis(),
    val source:String = "MANUAL",
    val healthConnectRecordId: String? = null,
    val healthConnectSyncStatus: String = "NOT_SYNCED"
)
