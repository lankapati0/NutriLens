package com.akhilav.nutrilens.data.repository.local

import android.util.Log
import com.akhilav.nutrilens.data.local.dao.WeightEntryDao
import com.akhilav.nutrilens.data.local.dao.WeightGoalDao
import com.akhilav.nutrilens.data.local.entity.WeightEntryEntity
import com.akhilav.nutrilens.data.local.entity.WeightGoalEntity
import com.akhilav.nutrilens.utils.healthConnect.HealthConnectManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WeightRepository @Inject constructor(
    private val weightEntryDao: WeightEntryDao,
    private val weightGoalDao: WeightGoalDao,
    private val healthConnectManager: HealthConnectManager
){
    suspend fun saveWeight(weightKg: Double){
        if (weightKg <= 0) return

        // Save locally first.
        val entry = WeightEntryEntity(weightKg = weightKg)
        val localId = weightEntryDao.insertWeight(entry)
        // Try syncing to Health Connect.
        try {
            val healthConnectId = healthConnectManager.writeWeightRecord(
                weightKg=weightKg, recordedAtMillis = entry.recordedAt
            )
            if(healthConnectId != null){
                weightEntryDao.updateHealthConnectRecordId(weightId = localId, recordId = healthConnectId)
            }
        }catch (e: CancellationException){
            throw e
        }catch (e: Exception){
            Log.e("WeightRepository", "Failed to sync weight to Health Connect", e)
        }
    }

    fun getWeightHistory(): Flow<List<WeightEntryEntity>>{
        return weightEntryDao.getAllWeightEntries()
    }

    fun getLatestWeight(): Flow<WeightEntryEntity?> {
        return weightEntryDao.getLatestWeight()
    }

    suspend fun saveWeightGoal(targetWeightKg: Double, startingWeightKg: Double){
        if(targetWeightKg <=0 || startingWeightKg<=0) return
        weightGoalDao.saveWeightGoal(
            WeightGoalEntity(targetWeightKg=targetWeightKg,startingWeightKg=startingWeightKg)
        )
    }

    suspend fun resetWeightGoal(){
        weightGoalDao.deleteWeightGoal()
    }

    fun getWeightGoal(): Flow<WeightGoalEntity?>{
        return weightGoalDao.getWeightGoal()
    }

    suspend fun syncWeightFromHealthConnect(startTime: Instant, endTime: Instant){
        try {
            val records = healthConnectManager.readWeightRecords(startTime,endTime)
            records.forEach { record ->
                val healthConnectId = record.metadata.id
                // Skip records already imported.
                val existingEntry = weightEntryDao.getWeightByHealthConnectId(healthConnectId)
                if(existingEntry == null){
                    weightEntryDao.insertHealthConnectWeight(
                        WeightEntryEntity(weightKg = record.weight.inKilograms,
                            recordedAt= record.time.toEpochMilli(), healthConnectRecordId  = healthConnectId,
                            source = "HEALTH_CONNECT")
                    )
                }
            }
        }catch (e: CancellationException){
            throw e
        } catch (e: Exception){

        }
    }

}