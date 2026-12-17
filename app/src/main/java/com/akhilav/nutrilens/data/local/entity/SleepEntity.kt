package com.akhilav.nutrilens.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "sleep_records", indices = [Index(value = ["healthConnectRecordId"], unique = true)])
data class SleepEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val date: String,
    val bedtime: String,
    val wakeUpTime: String,

    val totalSleepMinutes: Int,
    val awakeMinutes: Int,
    val remMinutes: Int,
    val lightMinutes: Int,
    val deepMinutes: Int,

    val sleepScore: Int,
    val sleepGoalMinutes: Int,
    @ColumnInfo(defaultValue = "'MANUAL'")
    val source:String = "MANUAL",
    val healthConnectRecordId: String? = null,
    @ColumnInfo(defaultValue = "0")
    val unclassifiedSleepMinutes: Int = 0,

    @ColumnInfo(defaultValue = "1")
    val hasSleepStageData: Boolean = true,

    @ColumnInfo(defaultValue = "1")
    val hasSleepScore: Boolean = true,

    @ColumnInfo(defaultValue = "1")
    val hasSleepGoal: Boolean = true,
    @ColumnInfo(defaultValue = "'NOT_SYNCED'")
    val healthConnectSyncStatus: String = "NOT_SYNCED",
)
