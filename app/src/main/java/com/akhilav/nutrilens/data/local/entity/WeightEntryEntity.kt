package com.akhilav.nutrilens.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "weight_entries", indices = [
    Index(value = ["healthConnectRecordId"], unique = true)
])
data class WeightEntryEntity(
    @PrimaryKey(autoGenerate = true)
    val id:Long = 0,
    val weightKg: Double,
    val recordedAt:Long = System.currentTimeMillis(),
    val healthConnectRecordId:String? = null,
    val source:String = "NUTRILENS",
)
