package com.akhilav.nutrilens.data.repository.local

import android.util.Log
import com.akhilav.nutrilens.data.local.dao.WaterIntakeDao
import com.akhilav.nutrilens.data.local.entity.WaterIntakeEntity
import com.akhilav.nutrilens.utils.healthConnect.HealthConnectManager
import com.google.firebase.StartupTime
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WaterIntakeRepository @Inject constructor(
    private val waterIntakeDao: WaterIntakeDao,
    private val healthConnectManager: HealthConnectManager
){
    private fun getTodayRange(): Pair<Long,Long> {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY,0)
        calendar.set(Calendar.MINUTE,0)
        calendar.set(Calendar.SECOND,0)
        calendar.set(Calendar.MILLISECOND,0)
        val startTime = calendar.timeInMillis
        calendar.add(Calendar.DAY_OF_YEAR,1)
        val endTime = calendar.timeInMillis
        return Pair(startTime,endTime)
    }

    fun getTodayWaterIntake(): Flow<List<WaterIntakeEntity>> {
        val (startTime,endTime) = getTodayRange()
        return waterIntakeDao.getTodayWaterIntake(startTime,endTime)
    }

    suspend fun addWater(amountMl: Int) {
        if (amountMl <= 0) return

        val consumedAt = System.currentTimeMillis()

        // Save locally first
        val waterId = waterIntakeDao.insertWaterIntake(
            WaterIntakeEntity(
                amountMl = amountMl,
                consumedAt = consumedAt
            )
        )

        // Stop if Room insertion failed
        if (waterId == -1L) return

        // Write to Health Connect
        val healthConnectRecordId =
            healthConnectManager.writeHydrationRecord(
                amountMl,
                consumedAt
            )

        // Update local record with Health Connect result
        if (healthConnectRecordId != null) {
            waterIntakeDao.updateWaterIntake(
                WaterIntakeEntity(
                    id = waterId,
                    amountMl = amountMl,
                    consumedAt = consumedAt,
                    source = "MANUAL",
                    healthConnectRecordId = healthConnectRecordId,
                    healthConnectSyncStatus = "SYNCED"
                )
            )
        }
    }

    fun getTodayTotalWater(): Flow<Int>{
        val (startTime,endTime) = getTodayRange()
        return waterIntakeDao.getTodayTotalWater(startTime, endTime )
    }


    suspend fun deleteWaterIntake(intake: WaterIntakeEntity) {
        Log.d("WaterDelete", "Source: ${intake.source}")
        Log.d("WaterDelete", "HC Record ID: ${intake.healthConnectRecordId}")

        if (
            intake.source == "MANUAL" &&
            intake.healthConnectRecordId != null
        ) {
            val deleted = try {
                healthConnectManager.deleteHydrationRecord(intake.healthConnectRecordId)
            } catch (e: Exception) {
                Log.e("WaterIntakeRepository", "Health Connect deletion failed", e)
                false
            }

            if (!deleted) {
                // Keep the record ID for a future deletion retry.
                waterIntakeDao.updateWaterIntake(
                    intake.copy(healthConnectSyncStatus = "DELETE_PENDING"))
                return
            }
        }

        // Delete locally after successful remote deletion,
        // or immediately for entries without a remote record.
        waterIntakeDao.deleteWaterIntake(intake)
    }


    private fun getLast7DaysRange():Pair<Long,Long> {
        val calendar = Calendar.getInstance()
        // End time: tomorrow at midnight
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)

        calendar.add(Calendar.DAY_OF_YEAR, 1)
        val endTime = calendar.timeInMillis

        // Start time: midnight, six days before today
        calendar.add(Calendar.DAY_OF_YEAR, -7)
        val startTime = calendar.timeInMillis

        return Pair(startTime,endTime)
    }

    fun getWeeklyWaterIntake(): Flow<List<WaterIntakeEntity>> {
        val (startTime, endTime) = getLast7DaysRange()
        return waterIntakeDao.getWaterIntakeBetween(startTime,endTime)
    }

    suspend fun syncHydrationFromHealthConnect(startTime: Instant, endTime: Instant){
        try {
            val records = healthConnectManager.readHydrationRecords(startTime,endTime)

            records.forEach { record ->
                val amountMl = (record.volume.inLiters * 1000).toInt()
                if (amountMl <= 0) return@forEach
                waterIntakeDao.insertWaterIntake(
                    WaterIntakeEntity(
                        amountMl=amountMl,consumedAt=record.startTime.toEpochMilli(),
                        source = "HEALTH_CONNECT",
                        healthConnectRecordId = record.metadata.id, healthConnectSyncStatus = "SYNCED"
                    )
                )
            }
        }catch (e: Exception){
            Log.e("WaterIntakeRepository","Failed to sync hydration from Health Connect", e)
        }
    }

    suspend fun retryPendingWaterEntries(){
        val pendingEntries = waterIntakeDao.getPendingWaterEntries()
        pendingEntries.forEach { entry ->
            val healthConnectRecordId = healthConnectManager.writeHydrationRecord(entry.amountMl,entry.consumedAt)
            if(healthConnectRecordId != null){
                waterIntakeDao.updateWaterIntake(
                    entry.copy(healthConnectRecordId=healthConnectRecordId, healthConnectSyncStatus = "SYNCED")
                )
            }
        }
    }

    suspend fun retryPendingWaterDeletions() {
        val pendingDeletions = waterIntakeDao.getPendingWaterDeletions()

        pendingDeletions.forEach { entry ->
            try {
                val recordId = entry.healthConnectRecordId ?: return@forEach

                val deleted = healthConnectManager.deleteHydrationRecord(recordId)

                if (deleted) {
                    waterIntakeDao.deleteWaterIntake(entry)

                    Log.d(
                        "WaterIntakeRepository",
                        "Pending Health Connect deletion completed: ${entry.id}"
                    )
                }
            } catch (e: Exception) {
                Log.e("WaterIntakeRepository", "Pending deletion retry failed: ${entry.id}", e)
            }
        }
    }
}