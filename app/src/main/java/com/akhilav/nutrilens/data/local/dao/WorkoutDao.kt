package com.akhilav.nutrilens.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.akhilav.nutrilens.data.local.entity.WorkoutEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertWorkout(workout: WorkoutEntity): Long

    @Update
    suspend fun updateWorkout(workout: WorkoutEntity)

    @Delete
    suspend fun deleteWorkout(workout: WorkoutEntity)

    @Query("""
        SELECT * FROM workout_sessions
        ORDER BY startTime DESC
    """)
    fun getAllWorkouts(): Flow<List<WorkoutEntity>>

    @Query("""
        SELECT * FROM workout_sessions
        WHERE id = :workoutId
        LIMIT 1
    """)
    suspend fun getWorkoutById(workoutId: Long): WorkoutEntity?

    @Query("""
        SELECT * FROM workout_sessions
        WHERE startTime >= :startTime
        AND startTime < :endTime
        ORDER BY startTime DESC
    """)
    suspend fun getWorkoutsBetween(startTime: Long, endTime: Long): List<WorkoutEntity>

    @Query("""
        UPDATE workout_sessions
        SET healthConnectRecordId = :recordId
        WHERE id = :workoutId
    """)
    suspend fun updateHealthConnectRecordId(workoutId: Long, recordId: String)

    @Query(""" SELECT * FROM workout_sessions WHERE healthConnectRecordId IS NULL
        AND source = 'MANUAL' AND startTime >= :startTime AND startTime < :endTime """)
    suspend fun getUnsyncedWorkoutsBetween(startTime: Long, endTime: Long): List<WorkoutEntity>

    @Query("""SELECT * FROM workout_sessions WHERE healthConnectRecordId = :recordId LIMIT 1""")
    suspend fun getWorkoutByHealthConnectId(recordId: String): WorkoutEntity?

    @Query(""" SELECT * FROM workout_sessions
    WHERE startTime < :dayEnd AND endTime > :dayStart ORDER BY startTime ASC""")
    suspend fun getWorkoutsOverlappingDay(dayStart: Long, dayEnd: Long): List<WorkoutEntity>
}