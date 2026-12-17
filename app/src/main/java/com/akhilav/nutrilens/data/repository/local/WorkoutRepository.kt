package com.akhilav.nutrilens.data.repository.local

import com.akhilav.nutrilens.data.local.dao.WorkoutDao
import com.akhilav.nutrilens.data.local.entity.WorkoutEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WorkoutRepository @Inject constructor(
    private val workoutDao: WorkoutDao
) {
    suspend fun insertWorkout(workout: WorkoutEntity): Long {
        return workoutDao.insertWorkout(workout)
    }

    suspend fun updateWorkout(workout: WorkoutEntity) {
        workoutDao.updateWorkout(workout)
    }

    suspend fun deleteWorkout(workout: WorkoutEntity) {
        workoutDao.deleteWorkout(workout)
    }

    fun getAllWorkouts(): Flow<List<WorkoutEntity>> {
        return workoutDao.getAllWorkouts()
    }

    suspend fun getWorkoutById(workoutId: Long): WorkoutEntity? {
        return workoutDao.getWorkoutById(workoutId)
    }

    suspend fun getWorkoutsBetween(startTime: Long, endTime: Long): List<WorkoutEntity> {
        return workoutDao.getWorkoutsBetween(startTime, endTime)
    }

    suspend fun updateHealthConnectRecordId(workoutId: Long, recordId: String) {
        workoutDao.updateHealthConnectRecordId(workoutId, recordId)
    }

    suspend fun getUnsyncedWorkoutsBetween(startTime: Long, endTime: Long): List<WorkoutEntity> {
        return workoutDao.getUnsyncedWorkoutsBetween(startTime, endTime)
    }

    suspend fun getWorkoutByHealthConnectId(recordId: String): WorkoutEntity? {
        return workoutDao.getWorkoutByHealthConnectId(recordId)
    }

    suspend fun getWorkoutsOverlappingDay(
        dayStart: Long,
        dayEnd: Long
    ): List<WorkoutEntity> {
        return workoutDao.getWorkoutsOverlappingDay(
            dayStart = dayStart,
            dayEnd = dayEnd
        )
    }


}