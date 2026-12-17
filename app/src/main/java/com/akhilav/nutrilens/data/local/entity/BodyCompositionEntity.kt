package com.akhilav.nutrilens.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "body_measurements", indices = [Index(
    value = ["healthConnectRecordId"], unique = true
)])
data class BodyCompositionEntity(
    @PrimaryKey(autoGenerate = true)
    val id:Long = 0,
    val measurementType: String,
    val value: Double,
    val recordedAt:Long = System.currentTimeMillis(),
    val healthConnectRecordId:String? = null,
    val source: String = "NUTRILENS"
)
