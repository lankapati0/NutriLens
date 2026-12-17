package com.akhilav.nutrilens.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.akhilav.nutrilens.data.local.entity.RunningEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RunningDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRun(run: RunningEntity): Long

    @Query("SELECT * FROM running_sessions ORDER BY startTime DESC")
    fun getAllRuns(): Flow<List<RunningEntity>>
    @Query("SELECT * FROM running_sessions WHERE id = :runId")
    suspend fun getRunById(runId: Long): RunningEntity?

    @Query("SELECT * FROM running_sessions WHERE startTime >= :startTime AND startTime < :endTime ORDER BY startTime DESC")
    fun getRunsBetween(startTime: Long, endTime: Long): Flow<List<RunningEntity>>

    @Delete
    suspend fun deleteRun(run: RunningEntity)

    @Query("""UPDATE running_sessions SET healthConnectSessionId = :sessionId WHERE id = :runId""")
    suspend fun updateHealthConnectSessionId(runId:Long, sessionId:String)
    @Query("""SELECT * FROM running_sessions WHERE startTime >= :startTime AND startTime < :endTime 
                AND healthConnectSessionId IS NULL""")
    suspend fun getUnsyncedRunsBetween(startTime: Long, endTime: Long): List<RunningEntity>
}