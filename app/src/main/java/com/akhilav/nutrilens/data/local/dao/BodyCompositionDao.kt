package com.akhilav.nutrilens.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.akhilav.nutrilens.data.local.entity.BodyCompositionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BodyCompositionDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMeasurement(measurement: BodyCompositionEntity): Long

    @Query("""SELECT * FROM body_measurements ORDER BY recordedAt DESC""")
    fun getAllMeasurements(): Flow<List<BodyCompositionEntity>>

    @Query(""" SELECT * FROM body_measurements WHERE measurementType = :type ORDER BY recordedAt DESC""")
    fun getMeasurementsByType(type: String): Flow<List<BodyCompositionEntity>>

    @Query(""" SELECT * FROM body_measurements WHERE healthConnectRecordId = :recordId LIMIT 1 """)
    suspend fun getMeasurementByHealthConnectId(recordId: String): BodyCompositionEntity?

    @Query(""" UPDATE body_measurements SET healthConnectRecordId = :recordId WHERE id = :measurementId """)
    suspend fun updateHealthConnectRecordId(measurementId: Long, recordId:String)

    @Update
    suspend fun updateMeasurement(measurement: BodyCompositionEntity)
    @Query("DELETE FROM body_measurements WHERE id = :measurementId")
    suspend fun deleteMeasurement(measurementId: Long)

}