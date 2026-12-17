package com.akhilav.nutrilens.data.repository.local

import com.akhilav.nutrilens.data.local.dao.RunningDao
import com.akhilav.nutrilens.data.local.entity.RunningEntity
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import javax.inject.Inject

class RunningRepository @Inject constructor(
    private val runningDao: RunningDao
) {
    suspend fun saveRun(run: RunningEntity): Long{
        return runningDao.insertRun(run)
    }
    suspend fun deleteRun(run: RunningEntity){
        runningDao.deleteRun(run)
    }
    fun getAllRuns(): Flow<List<RunningEntity>> {
        return runningDao.getAllRuns()
    }
    suspend fun getRunById(runId: Long): RunningEntity? {
        return runningDao.getRunById(runId)
    }
    fun getRunsBetween(startTime: Long, endTime: Long): Flow<List<RunningEntity>>{
        return runningDao.getRunsBetween(startTime,endTime)
    }

    suspend fun updateHealthConnectSessionId(runId: Long, sessionId: String){
        runningDao.updateHealthConnectSessionId(runId, sessionId)
    }
    suspend fun getUnsyncedRunsBetween(startTime: Long, endTime: Long): List<RunningEntity> {
        return runningDao.getUnsyncedRunsBetween(startTime, endTime)
    }
}