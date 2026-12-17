package com.akhilav.nutrilens.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.akhilav.nutrilens.data.local.entity.WaterIntakeEntity
import kotlinx.coroutines.flow.Flow


@Dao
interface WaterIntakeDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertWaterIntake(intake: WaterIntakeEntity): Long

    @Update
    suspend fun updateWaterIntake(intake: WaterIntakeEntity)

    @Delete
    suspend fun deleteWaterIntake(intake: WaterIntakeEntity)

    @Query("""
        SELECT * FROM water_intake
        WHERE consumedAt >= :startTime
        AND consumedAt < :endTime
        AND healthConnectSyncStatus != 'DELETE_PENDING'
        ORDER BY consumedAt DESC
    """)
    fun getTodayWaterIntake(
        startTime: Long,
        endTime: Long
    ): Flow<List<WaterIntakeEntity>>

    @Query("""
        SELECT COALESCE(SUM(amountMl), 0)
        FROM water_intake
        WHERE consumedAt >= :startTime
        AND consumedAt < :endTime
        AND healthConnectSyncStatus != 'DELETE_PENDING'
    """)
    fun getTodayTotalWater(
        startTime: Long,
        endTime: Long
    ): Flow<Int>

    @Query("""
        SELECT * FROM water_intake
        WHERE consumedAt >= :startTime
        AND consumedAt < :endTime
        AND healthConnectSyncStatus != 'DELETE_PENDING'
        ORDER BY consumedAt ASC
    """)
    fun getWaterIntakeBetween(
        startTime: Long,
        endTime: Long
    ): Flow<List<WaterIntakeEntity>>

    @Query("""SELECT * FROM water_intake WHERE source = 'MANUAL' AND healthConnectSyncStatus = 'NOT_SYNCED' ORDER BY consumedAt ASC""")
    suspend fun getPendingWaterEntries(): List<WaterIntakeEntity>

    @Query("""SELECT * FROM water_intake WHERE source = 'MANUAL' AND healthConnectRecordId IS NOT NULL AND healthConnectSyncStatus = 'DELETE_PENDING'
        ORDER BY consumedAt ASC""")
    suspend fun getPendingWaterDeletions(): List<WaterIntakeEntity>
}
