package com.akhilav.nutrilens.data.repository.local

import com.akhilav.nutrilens.data.local.dao.ActiveSleepSessionDao
import com.akhilav.nutrilens.data.local.entity.ActiveSleepSessionEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ActiveSleepSessionRepository @Inject constructor(
    private val activeSleepSessionDao: ActiveSleepSessionDao
){
    fun getActiveSleepSession(): Flow<ActiveSleepSessionEntity?>{
        return activeSleepSessionDao.getActiveSleepSession()
    }

    suspend fun startSleepSession(session: ActiveSleepSessionEntity){
        activeSleepSessionDao.startSleepSession(session)
    }

    suspend fun clearActiveSleepSession(){
        activeSleepSessionDao.clearActiveSleepSession()
    }

    suspend fun updateActiveSleepSession(endTime: Long){
        activeSleepSessionDao.updateSleepEndTime(endTime)
    }
}