package com.akhilav.nutrilens.viewmodels.fitnessGoal.workout

import android.util.Log
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.runtime.rememberCoroutineScope
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.akhilav.nutrilens.data.local.entity.WorkoutEntity
import com.akhilav.nutrilens.data.repository.local.WorkoutRepository
import com.akhilav.nutrilens.utils.healthConnect.HealthConnectManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton
data class DailyActiveMinutes(val date: LocalDate, val minutes: Int)
@HiltViewModel
class WorkoutViewModel @Inject constructor(
    private val workoutRepository: WorkoutRepository,
    private val healthConnectManager: HealthConnectManager
): ViewModel() {
    val workouts = workoutRepository.getAllWorkouts()
    private var isSavingWorkout = false
    private val _todayActiveMinutes = MutableStateFlow(0)
    val todayActiveMinutes: StateFlow<Int> = _todayActiveMinutes.asStateFlow()
    private val _weeklyActiveMinutes = MutableStateFlow<List<DailyActiveMinutes>>(emptyList())
    val weeklyActiveMinutes: StateFlow<List<DailyActiveMinutes>> = _weeklyActiveMinutes.asStateFlow()
    val workoutReadPermission:String = HealthPermission.getReadPermission(ExerciseSessionRecord::class)
    val workoutWritePermission: String = HealthPermission.getWritePermission(ExerciseSessionRecord::class)
    fun requestWorkoutPermissionActivityContract(): ActivityResultContract<Set<String>, Set<String>> {
        return healthConnectManager.requestPermissionsActivityContract()
    }

    fun saveWorkout(title: String, exerciseType: Int, startTime: Long, endTime: Long, caloriesBurned: Double? = null,
                    notes: String = "", onSaved: () -> Unit){
        if (isSavingWorkout) return
        if (title.isBlank() || endTime <= startTime) return
        isSavingWorkout = true

        viewModelScope.launch {
            try {
                // 1. Save workout locally first.
                val workoutId = workoutRepository.insertWorkout(
                    WorkoutEntity(title = title.trim(), exerciseType = exerciseType, startTime = startTime,
                        endTime = endTime, caloriesBurned = caloriesBurned, notes = notes.trim(), source = "MANUAL")
                )

                if (workoutId == -1L) {
                    return@launch
                }
                // 2. Sync with Health Connect.
                try {
                    val recordId = healthConnectManager.writeWorkoutSession(workoutId = workoutId, startTimeMillis = startTime,
                        endTimeMillis = endTime, exerciseType = exerciseType,title = title.trim())

                    // 3. Save Health Connect ID in Room.
                    if (recordId != null) {
                        workoutRepository.updateHealthConnectRecordId(workoutId = workoutId, recordId = recordId)
                    }

                } catch (exception: Exception) {
                    Log.e("WorkoutViewModel",
                        "Health Connect sync failed; local workout is saved", exception)
                }
                onSaved()
            }catch (e: Exception){
                Log.e("WorkoutViewModel", "Failed to save workout", e)
            } finally {
                isSavingWorkout = false
            }
        }
    }

    fun importWorkouts(startTime: Instant, endTime: Instant, onComplete: (Int) -> Unit) {
        viewModelScope.launch {
            try {
                // 1. Read exercise sessions from Health Connect.
                val healthWorkouts = healthConnectManager.readExerciseSessions(startTime = startTime,endTime = endTime)

                var importedCount = 0

                // 2. Process each workout.
                healthWorkouts.forEach { record ->
                    val recordId = record.metadata.id
                    // 3. Prevent duplicate imports.
                    val existingWorkout = workoutRepository.getWorkoutByHealthConnectId(recordId)

                    if (existingWorkout != null) {
                        return@forEach
                    }

                    // 4. Save imported workout in Room.
                    val workoutId = workoutRepository.insertWorkout(
                        WorkoutEntity(title = record.title
                                ?.takeIf { it.isNotBlank() }
                                ?: "Workout",
                            exerciseType = record.exerciseType, startTime = record.startTime.toEpochMilli(),
                            endTime = record.endTime.toEpochMilli(), source = "HEALTH_CONNECT", healthConnectRecordId = recordId)
                    )

                    if (workoutId != -1L) {
                        importedCount++
                    }
                }
                onComplete(importedCount)
            }catch (exception: Exception){
                Log.e("WorkoutViewModel", "Failed to import workouts from Health Connect", exception)
                onComplete(0)
            }
        }
    }

    fun syncPendingWorkouts(startTime: Long, endTime: Long, onComplete: (Int) -> Unit) {
        viewModelScope.launch {
            var syncedCount = 0
            try {
                val pendingWorkouts = workoutRepository.getUnsyncedWorkoutsBetween(startTime = startTime, endTime = endTime)
                for (workout in pendingWorkouts) {
                    try {
                        val recordId = healthConnectManager.writeWorkoutSession(workoutId = workout.id,
                                startTimeMillis = workout.startTime,endTimeMillis = workout.endTime,
                                exerciseType = workout.exerciseType, title = workout.title)

                        if (recordId != null) {
                            workoutRepository.updateHealthConnectRecordId(workoutId = workout.id, recordId = recordId)
                            syncedCount++
                        }
                    } catch (exception: Exception) {
                        Log.e("WorkoutViewModel", "Failed to sync workout ${workout.id}", exception)
                    }
                }

                onComplete(syncedCount)
            }catch (e: Exception){
                Log.e("WorkoutViewModel", "Failed to load pending workouts", e)
                onComplete(syncedCount)
            }
        }
    }

    fun refreshTodayActiveMinutes() {
        viewModelScope.launch {
            try {
                val today = LocalDate.now()
                val zoneId = ZoneId.systemDefault()

                val dayStart = today.atStartOfDay(zoneId).toInstant().toEpochMilli()

                val dayEnd = today.plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli()
                val todayWorkouts = workoutRepository
                    .getWorkoutsOverlappingDay(dayStart, dayEnd)

                // Keep only the time intervals inside today.
                val intervals = todayWorkouts.mapNotNull { workout ->
                    val start = maxOf(workout.startTime, dayStart)
                    val end = minOf(workout.endTime, dayEnd)

                    if (end > start) start to end else null
                }.sortedBy { it.first }

                // Merge overlapping intervals to avoid double-counting.
                var totalMillis = 0L
                var currentStart: Long? = null
                var currentEnd = 0L

                intervals.forEach { (start, end) ->
                    if (currentStart == null) {
                        currentStart = start
                        currentEnd = end
                    } else if (start <= currentEnd) {
                        currentEnd = maxOf(currentEnd, end)
                    } else {
                        totalMillis += currentEnd - currentStart!!
                        currentStart = start
                        currentEnd = end
                    }
                }

                if (currentStart != null) {
                    totalMillis += currentEnd - currentStart!!
                }

                _todayActiveMinutes.value =
                    (totalMillis / 60_000L).toInt()

            } catch (e: Exception) {
                Log.e(
                    "WorkoutViewModel",
                    "Failed to calculate today's active minutes",
                    e
                )
            }
        }
    }
    fun refreshWeeklyActiveMinutes() {
        viewModelScope.launch {
            try {
                val today = LocalDate.now()
                val zoneId = ZoneId.systemDefault()

                val weeklyData = (6 downTo 0).map { daysAgo ->
                    val date = today.minusDays(daysAgo.toLong())

                    val dayStart = date.atStartOfDay(zoneId)
                        .toInstant()
                        .toEpochMilli()

                    val dayEnd = date.plusDays(1)
                        .atStartOfDay(zoneId)
                        .toInstant()
                        .toEpochMilli()

                    val workouts = workoutRepository
                        .getWorkoutsOverlappingDay(dayStart, dayEnd)

                    val intervals = workouts.mapNotNull { workout ->
                        val start = maxOf(workout.startTime, dayStart)
                        val end = minOf(workout.endTime, dayEnd)

                        if (end > start) start to end else null
                    }.sortedBy { it.first }

                    var totalMillis = 0L
                    var currentStart: Long? = null
                    var currentEnd = 0L

                    intervals.forEach { (start, end) ->
                        if (currentStart == null) {
                            currentStart = start
                            currentEnd = end
                        } else if (start <= currentEnd) {
                            currentEnd = maxOf(currentEnd, end)
                        } else {
                            totalMillis += currentEnd - currentStart!!
                            currentStart = start
                            currentEnd = end
                        }
                    }

                    if (currentStart != null) {
                        totalMillis += currentEnd - currentStart!!
                    }

                    DailyActiveMinutes(
                        date = date,
                        minutes = (totalMillis / 60_000L).toInt()
                    )
                }

                _weeklyActiveMinutes.value = weeklyData

            } catch (e: Exception) {
                Log.e(
                    "WorkoutViewModel",
                    "Failed to calculate weekly active minutes",
                    e
                )
            }
        }
    }

}