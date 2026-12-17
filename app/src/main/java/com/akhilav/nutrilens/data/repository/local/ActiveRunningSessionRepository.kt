package com.akhilav.nutrilens.data.repository.local

import com.akhilav.nutrilens.data.local.dao.ActiveRunningSessionDao
import com.akhilav.nutrilens.data.local.entity.ActiveRunningSessionEntity
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ActiveRunningSessionRepository @Inject constructor(
    private val activeRunningSessionDao: ActiveRunningSessionDao
) {
    suspend fun saveSession(session: ActiveRunningSessionEntity) {
        activeRunningSessionDao.saveSession(session)
    }

    suspend fun getActiveSession(): ActiveRunningSessionEntity? {
        return activeRunningSessionDao.getActiveSession()
    }

    suspend fun clearSession() {
        activeRunningSessionDao.clearSession()
    }
}