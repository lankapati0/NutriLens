package com.akhilav.nutrilens.data.repository.local

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresExtension
import com.akhilav.nutrilens.data.local.dao.BodyCompositionDao
import com.akhilav.nutrilens.data.local.entity.BodyCompositionEntity
import com.akhilav.nutrilens.utils.healthConnect.HealthConnectManager
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.util.concurrent.CancellationException
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class BodyCompositionRepository @Inject constructor(
    private val bodyCompositionDao: BodyCompositionDao,
    private val healthConnectManager: HealthConnectManager
) {

    @RequiresExtension(extension = Build.VERSION_CODES.UPSIDE_DOWN_CAKE, version = 7)
    suspend fun saveMeasurement(
        measurementType: String,
        value: Double
    ) {
        if (!value.isFinite() || value <= 0) return

        if (measurementType == BodyMeasurementType.BODY_FAT && value > 100) return
        if (measurementType == BodyMeasurementType.HEIGHT && value > 300) return
        if (measurementType == BodyMeasurementType.BASAL_METABOLIC_RATE && value > 10000) return

        val entry = BodyCompositionEntity(
            measurementType = measurementType,
            value = value
        )

        // Save locally first.
        val localId = bodyCompositionDao.insertMeasurement(entry)

        // Try writing to Health Connect.
        try {
            val healthConnectId = when (measurementType) {

                BodyMeasurementType.HEIGHT ->
                    healthConnectManager.writeHeightRecord(value, entry.recordedAt)

                BodyMeasurementType.BODY_FAT ->
                    healthConnectManager.writeBodyFatRecord(value, entry.recordedAt)

                BodyMeasurementType.LEAN_BODY_MASS ->
                    healthConnectManager.writeLeanBodyMassRecord(value, entry.recordedAt)

                BodyMeasurementType.BODY_WATER_MASS ->
                    healthConnectManager.writeBodyWaterMassRecord(value, entry.recordedAt)

                BodyMeasurementType.BONE_MASS ->
                    healthConnectManager.writeBoneMassRecord(value, entry.recordedAt)

                BodyMeasurementType.BASAL_METABOLIC_RATE ->
                    healthConnectManager.writeBasalMetabolicRateRecord(value, entry.recordedAt)

                else -> null
            }

            if (healthConnectId != null) {
                bodyCompositionDao.updateHealthConnectRecordId(
                    measurementId = localId,
                    recordId = healthConnectId
                )
            }

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("BodyCompositionRepository", "Health Connect write failed", e)
        }
    }

    fun getAllMeasurements(): Flow<List<BodyCompositionEntity>> =
        bodyCompositionDao.getAllMeasurements()

    fun getMeasurementsByType(
        type: String
    ): Flow<List<BodyCompositionEntity>> =
        bodyCompositionDao.getMeasurementsByType(type)

    // Import records from Health Connect.
    suspend fun syncBodyCompositionFromHealthConnect(
        startTime: Instant,
        endTime: Instant
    ) {
        syncMeasurementType("Height") {
            healthConnectManager.readHeightRecords(startTime, endTime)
                .forEach { record ->
                    saveImportedMeasurement(
                        BodyMeasurementType.HEIGHT,
                        record.height.inMeters * 100,
                        record.time.toEpochMilli(),
                        record.metadata.id
                    )
                }
        }

        syncMeasurementType("Body Fat") {
            healthConnectManager.readBodyFatRecords(startTime, endTime)
                .forEach { record ->
                    saveImportedMeasurement(
                        BodyMeasurementType.BODY_FAT,
                        record.percentage.value,
                        record.time.toEpochMilli(),
                        record.metadata.id
                    )
                }
        }

        syncMeasurementType("Lean Body Mass") {
            healthConnectManager.readLeanBodyMassRecords(startTime, endTime)
                .forEach { record ->
                    saveImportedMeasurement(
                        BodyMeasurementType.LEAN_BODY_MASS,
                        record.mass.inKilograms,
                        record.time.toEpochMilli(),
                        record.metadata.id
                    )
                }
        }

        syncMeasurementType("Body Water Mass") {
            healthConnectManager.readBodyWaterMassRecords(startTime, endTime)
                .forEach { record ->
                    saveImportedMeasurement(
                        BodyMeasurementType.BODY_WATER_MASS,
                        record.mass.inKilograms,
                        record.time.toEpochMilli(),
                        record.metadata.id
                    )
                }
        }

        syncMeasurementType("Bone Mass") {
            healthConnectManager.readBoneMassRecords(startTime, endTime)
                .forEach { record ->
                    saveImportedMeasurement(
                        BodyMeasurementType.BONE_MASS,
                        record.mass.inKilograms,
                        record.time.toEpochMilli(),
                        record.metadata.id
                    )
                }
        }

        syncMeasurementType("Basal Metabolic Rate") {
            healthConnectManager.readBasalMetabolicRateRecords(startTime, endTime)
                .forEach { record ->
                    saveImportedMeasurement(
                        BodyMeasurementType.BASAL_METABOLIC_RATE,
                        record.basalMetabolicRate.inKilocaloriesPerDay,
                        record.time.toEpochMilli(),
                        record.metadata.id
                    )
                }
        }
    }

    private suspend fun saveImportedMeasurement(
        type: String,
        value: Double,
        recordedAt: Long,
        healthConnectId: String
    ) {
        val existing = bodyCompositionDao.getMeasurementByHealthConnectId(
            healthConnectId
        )

        if (existing == null && value > 0 && value.isFinite()) {
            bodyCompositionDao.insertMeasurement(
                BodyCompositionEntity(
                    measurementType = type,
                    value = value,
                    recordedAt = recordedAt,
                    healthConnectRecordId = healthConnectId,
                    source = "HEALTH_CONNECT"
                )
            )
        }
    }

    private suspend fun syncMeasurementType(
        measurementName:String, syncAction: suspend ()-> Unit
    ){
        try {
            syncAction()
        }catch (e: CancellationException){
            throw e
        } catch (e: Exception){
            Log.e("BodyCompositionRepository", "$measurementName sync failed", e)
        }
    }

    suspend fun updateMeasurement(measurement: BodyCompositionEntity){
        bodyCompositionDao.updateMeasurement(measurement)
    }
    suspend fun deleteMeasurement(measurementId:Long){
        bodyCompositionDao.deleteMeasurement(measurementId)
    }

}

object BodyMeasurementType {
    const val HEIGHT = "HEIGHT"
    const val BODY_FAT = "BODY_FAT"
    const val LEAN_BODY_MASS = "LEAN_BODY_MASS"
    const val BODY_WATER_MASS = "BODY_WATER_MASS"
    const val BONE_MASS = "BONE_MASS"
    const val BASAL_METABOLIC_RATE = "BASAL_METABOLIC_RATE"
}
