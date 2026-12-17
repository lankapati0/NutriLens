package com.akhilav.nutrilens.data.repository.local

import android.util.Log
import androidx.health.connect.client.HealthConnectFeatures
import androidx.health.connect.client.changes.Change
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.ActivityIntensityRecord
import androidx.health.connect.client.records.DistanceRecord
import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.StepsRecord
import com.akhilav.nutrilens.data.local.datastore.NutritionPreferences
import com.akhilav.nutrilens.data.local.entity.FitnessGoalEntity
import com.akhilav.nutrilens.utils.healthConnect.HealthConnectManager
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.reflect.KClass
import androidx.datastore.preferences.core.Preferences
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

private data class FitnessGoalChangesResult(val changes: List<Change>, val nextToken: String, val requiresFullSync: Boolean = false)

@Singleton
class FitnessGoalSyncManager @Inject constructor(
    private val healthConnectManager: HealthConnectManager,
    private val fitnessGoalRepository: FitnessGoalRepository,
){
    private val workoutTokenKey = NutritionPreferences.WORKOUT_CHANGES_TOKEN
    private val stepsTokenKey = NutritionPreferences.STEPS_CHANGES_TOKEN
    private val distanceTokenKey = NutritionPreferences.DISTANCE_CHANGES_TOKEN
    private val activityIntensityTokenKey = NutritionPreferences.ACTIVITY_INTENSITY_CHANGES_TOKEN
    private val healthConnectGoalTypes = listOf( "Workout Sessions", "Active Minutes", "Running Distance", "Daily Steps")

    suspend fun getHealthConnectGoals(): List<FitnessGoalEntity> {
        return fitnessGoalRepository.getActiveGoalsByTypes(healthConnectGoalTypes)
    }

    private suspend fun getFitnessGoalChanges(recordType: String, tokenKey: Preferences.Key<String>): FitnessGoalChangesResult {
        val isInitialSync =
            healthConnectManager.getFitnessGoalChangesToken(tokenKey) == null

        val token = when (recordType) {
            "Workout Sessions" ->
                healthConnectManager.getOrCreateFitnessGoalChangesToken(
                    ExerciseSessionRecord::class, tokenKey
                )

            "Daily Steps" ->
                healthConnectManager.getOrCreateFitnessGoalChangesToken(
                    StepsRecord::class, tokenKey
                )

            "Running Distance" ->
                healthConnectManager.getOrCreateFitnessGoalChangesToken(
                    DistanceRecord::class, tokenKey
                )

            "Active Minutes" ->
                healthConnectManager.getOrCreateFitnessGoalChangesToken(
                    ActivityIntensityRecord::class, tokenKey
                )

            else -> throw IllegalArgumentException(
                "Unsupported fitness goal type"
            )
        }

        return try {
            val result = healthConnectManager.readAllFitnessGoalChanges(token)
            FitnessGoalChangesResult(changes = result.first, nextToken = result.second, requiresFullSync = isInitialSync)

        } catch (e: IllegalStateException) {
            if (e.message?.contains("token expired", ignoreCase = true) == true) {

                val newToken = when (recordType) {
                    "Workout Sessions" ->
                        healthConnectManager.resetFitnessGoalChangesToken(
                            ExerciseSessionRecord::class, tokenKey
                        )

                    "Daily Steps" ->
                        healthConnectManager.resetFitnessGoalChangesToken(
                            StepsRecord::class, tokenKey
                        )

                    "Running Distance" ->
                        healthConnectManager.resetFitnessGoalChangesToken(
                            DistanceRecord::class, tokenKey
                        )

                    "Active Minutes" ->
                        healthConnectManager.resetFitnessGoalChangesToken(
                            ActivityIntensityRecord::class, tokenKey
                        )

                    else -> throw IllegalArgumentException(
                        "Unsupported fitness goal type"
                    )
                }

                FitnessGoalChangesResult(changes = emptyList(), nextToken = newToken, requiresFullSync = true)
            } else {
                throw e
            }
        }
    }

    private suspend fun saveProcessedChangesToken(tokenKey: Preferences.Key<String>, result: FitnessGoalChangesResult){
        healthConnectManager.saveFitnessGoalChangesToken(tokenKey,result.nextToken)
    }


    suspend fun detectFitnessGoalChanges(): Set<String> {
        val grantedPermissions =
            healthConnectManager.healthConnectClient.permissionController
                .getGrantedPermissions()

        val changedGoalTypes = mutableSetOf<String>()

        Log.d("HC_SYNC", "Starting fitness goal sync")
        Log.d("HC_SYNC", "Granted permissions: $grantedPermissions")

        suspend fun checkChanges(
            goalType: String,
            permission: String,
            tokenKey: Preferences.Key<String>
        ) {
            if (permission !in grantedPermissions) {
                Log.d("HC_SYNC", "$goalType: Permission not granted")
                return
            }

            try {
                Log.d("HC_SYNC", "$goalType: Checking changes")

                val result = getFitnessGoalChanges(goalType, tokenKey)

                Log.d(
                    "HC_SYNC",
                    "$goalType: Changes=${result.changes.size}, FullSync=${result.requiresFullSync}"
                )

                if (
                    result.changes.isNotEmpty() ||
                    result.requiresFullSync ||
                    goalType == "Daily Steps"
                ) {
                    when (goalType) {
                        "Workout Sessions" -> {
                            recalculateWorkoutSessionGoals()
                            recalculateRunningDistanceGoals()
                        }

                        "Daily Steps" -> {
                            ensureDailyStepsGoalExists()
                            recalculateDailyStepsGoals()
                        }

                        "Running Distance" -> recalculateRunningDistanceGoals()

                        "Active Minutes" -> recalculateActiveMinutesGoals()
                    }

                    changedGoalTypes.add(goalType)

                    Log.d("HC_SYNC", "$goalType: Recalculation completed")
                }

                saveProcessedChangesToken(tokenKey, result)

                Log.d("HC_SYNC", "$goalType: Changes token saved")

            } catch (e: Exception) {
                Log.e("HC_SYNC", "$goalType: Sync failed", e)
                throw e
            }
        }

        checkChanges(
            "Workout Sessions",
            HealthPermission.getReadPermission(ExerciseSessionRecord::class),
            workoutTokenKey
        )

        checkChanges(
            "Daily Steps",
            HealthPermission.getReadPermission(StepsRecord::class),
            stepsTokenKey
        )

        checkChanges(
            "Running Distance",
            HealthPermission.getReadPermission(DistanceRecord::class),
            distanceTokenKey
        )

        if (
            healthConnectManager.healthConnectClient.features.getFeatureStatus(
                HealthConnectFeatures.FEATURE_ACTIVITY_INTENSITY
            ) == HealthConnectFeatures.FEATURE_STATUS_AVAILABLE
        ) {
            checkChanges(
                "Active Minutes",
                HealthPermission.getReadPermission(ActivityIntensityRecord::class),
                activityIntensityTokenKey
            )
        } else {
            Log.d("HC_SYNC", "Active Minutes: Feature not available")
        }

        Log.d("HC_SYNC", "Sync finished. Changed goals: $changedGoalTypes")

        return changedGoalTypes
    }


    suspend fun recalculateWorkoutSessionGoals(){
        val goals = fitnessGoalRepository.getActiveGoalsByTypes(listOf("Workout Sessions"))
        val now = Instant.now()
        for (goal in goals) {
            val startTime = Instant.ofEpochMilli(goal.startDate)
            val targetEndTime = Instant.ofEpochMilli(goal.targetDate)
            val endTime = minOf(targetEndTime, now)

            if (endTime <= startTime) continue

            val sessions = healthConnectManager.readExerciseSessions(startTime, endTime)

            val currentValue = sessions.size.toDouble()

            fitnessGoalRepository.updateGoal(goal.copy(currentValue = currentValue,
                isCompleted = currentValue >= goal.targetValue))
        }
    }

    suspend fun recalculateDailyStepsGoals() {
        val goals = fitnessGoalRepository.getActiveGoalByType(
            "Daily Steps"
        )?.let {listOf(it)} ?: emptyList()
        val now = Instant.now()
        val zone = ZoneId.systemDefault()
        val todayStart = LocalDate.now(zone).atStartOfDay(zone).toInstant()

        for (goal in goals) {
            val goalStart = Instant.ofEpochMilli(goal.startDate)
            val goalEnd = Instant.ofEpochMilli(goal.targetDate)

            if (now > goalEnd) continue

            val startTime = todayStart
            val endTime = minOf(now, goalEnd)

            if (endTime <= startTime) continue

            val steps = healthConnectManager.readStepsRecords(startTime, endTime)
            Log.d("STEPS_DEBUG", "Records count = ${steps.size}")
            steps.forEach {
                Log.d(
                    "STEPS_DEBUG",
                    "Steps=${it.count}, Start=${it.startTime}, End=${it.endTime}, Package=${it.metadata.dataOrigin.packageName}"
                )
            }

            val currentValue = steps.sumOf { it.count }.toDouble()
            Log.d("STEPS_DEBUG", "Total steps = $currentValue")
            fitnessGoalRepository.updateGoal(
                goal.copy(
                    currentValue = currentValue,
                    isCompleted = currentValue >= goal.targetValue
                )
            )
        }
    }

    suspend fun recalculateActiveMinutesGoals() {
        val goals = fitnessGoalRepository.getActiveGoalsByTypes(
            listOf("Active Minutes")
        )

        val now = Instant.now()
        for (goal in goals) {
            val startTime = Instant.ofEpochMilli(goal.startDate)
            val targetEndTime = Instant.ofEpochMilli(goal.targetDate)
            val endTime = minOf(targetEndTime, now)

            if (endTime <= startTime) continue

            val records = healthConnectManager.readActivityIntensityRecords(startTime, endTime)

            // Count actual elapsed minutes, without double-weighting vigorous activity.
            val currentValue = records.sumOf { record ->
                Duration.between(record.startTime, record.endTime).toMinutes()
            }.toDouble()

            fitnessGoalRepository.updateGoal(
                goal.copy(
                    currentValue = currentValue,
                    isCompleted = currentValue >= goal.targetValue
                )
            )
        }
    }

    suspend fun recalculateRunningDistanceGoals() {
        val goals = fitnessGoalRepository.getActiveGoalsByTypes(listOf("Running Distance"))
        val now = Instant.now()

        for (goal in goals) {
            val startTime = Instant.ofEpochMilli(goal.startDate)
            val targetEndTime = Instant.ofEpochMilli(goal.targetDate)
            val endTime = minOf(targetEndTime, now)

            if (endTime <= startTime) continue

            // 1. Read running sessions from Health Connect
            val sessions = healthConnectManager.readExerciseSessions(startTime, endTime).filter { session ->
                    session.exerciseType == ExerciseSessionRecord.EXERCISE_TYPE_RUNNING ||
                    session.exerciseType == ExerciseSessionRecord.EXERCISE_TYPE_RUNNING_TREADMILL
                }

            // 2. Read Health Connect distance records
            val distanceRecords = healthConnectManager.readDistanceRecords(startTime, endTime)

            val healthConnectDistanceMeters = distanceRecords
                .filter { distance ->
                    sessions.any { session ->
                        distance.startTime < session.endTime &&
                                distance.endTime > session.startTime
                    }
                }.sumOf { it.distance.inMeters }

            // 3. Read NutriLens runs not synced to Health Connect
            val unsyncedRuns = fitnessGoalRepository.getUnsyncedRunsBetween(startTime.toEpochMilli(), endTime.toEpochMilli())

            val localDistanceMeters = unsyncedRuns.sumOf { it.distanceMeters }

            // 4. Combine both distances and convert to kilometres
            val currentValue = (healthConnectDistanceMeters + localDistanceMeters) / 1000.0

            fitnessGoalRepository.updateGoal(
                goal.copy(currentValue = currentValue, isCompleted = currentValue >= goal.targetValue)
            )
        }
    }

    suspend fun recalculateAllHealthConnectGoals() {
        recalculateWorkoutSessionGoals()
        recalculateDailyStepsGoals()
        recalculateRunningDistanceGoals()
        recalculateActiveMinutesGoals()
    }

    private suspend fun ensureDailyStepsGoalExists(){
        val existingGoal = fitnessGoalRepository.getActiveGoalByType(
            "Daily Steps"
        )

        if (existingGoal != null) {
            return
        }

        val startDate = System.currentTimeMillis()
        val thirtyDays = 30L * 24L * 60L * 60L * 1000L

        val goal = FitnessGoalEntity(
            title = "Daily Steps",
            goalType = "Daily Steps",
            targetValue = 10000.0,
            currentValue = 0.0,
            unit = "steps",
            startDate = startDate,
            targetDate = startDate + thirtyDays
        )

        fitnessGoalRepository.insertGoal(goal)
    }

}