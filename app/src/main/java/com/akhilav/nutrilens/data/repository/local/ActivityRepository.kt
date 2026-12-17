package com.akhilav.nutrilens.data.repository.local

import com.akhilav.nutrilens.data.local.dao.ActivityDao
import com.akhilav.nutrilens.data.local.entity.ActivityEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ActivityRepository @Inject constructor(
    private val activityDao: ActivityDao
){
    fun getAllActivities(): Flow<List<ActivityEntity>> =
        activityDao.getAllActivities()

    fun getActivitiesByDate(date: String): Flow<List<ActivityEntity>> =
        activityDao.getActivitiesByDate(date)

    suspend fun insertActivity(activity: ActivityEntity) {
        activityDao.insertActivity(activity)
    }

    suspend fun updateActivity(activity: ActivityEntity) {
        activityDao.updateActivity(activity)
    }

    suspend fun deleteActivity(activity: ActivityEntity) {
        activityDao.deleteActivity(activity)
    }
}