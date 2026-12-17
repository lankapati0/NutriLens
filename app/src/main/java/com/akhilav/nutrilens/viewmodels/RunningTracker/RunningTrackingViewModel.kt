package com.akhilav.nutrilens.viewmodels.RunningTracker

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.akhilav.nutrilens.data.local.entity.RunningEntity
import com.akhilav.nutrilens.data.repository.local.ActiveRunningSessionRepository
import com.akhilav.nutrilens.data.repository.local.RunningRepository
import com.akhilav.nutrilens.domain.RunningLiveState
import com.akhilav.nutrilens.domain.RunningLocationTracker
import com.akhilav.nutrilens.domain.RunningTrackingManager
import com.akhilav.nutrilens.domain.RunningTrackingService
import com.akhilav.nutrilens.utils.healthConnect.HealthConnectManager
import com.google.android.gms.common.api.ResolvableApiException
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.json.JSONArray
import javax.inject.Inject
@HiltViewModel
class RunningTrackingViewModel @Inject constructor(
    private val runningTrackingManager: RunningTrackingManager,
    private val runningRepository: RunningRepository,
    private val activeSessionRepository: ActiveRunningSessionRepository,
    private val locationTracker: RunningLocationTracker,
    private val healthConnectManager: HealthConnectManager,
): ViewModel(){
    val runningState: StateFlow<RunningLiveState> = runningTrackingManager.state
    val savedRuns = runningRepository.getAllRuns()
    private var isFinishingRun = false

    fun startRun(context: Context){
        RunningTrackingService.start(context)
    }
    fun pauseRun(context: Context){
        sendServiceAction(context, RunningTrackingService.ACTION_PAUSE)
    }
    fun resumeRun(context: Context){
        sendServiceAction(context, RunningTrackingService.ACTION_RESUME)
    }

    private fun sendServiceAction(context: Context, action: String){
        val intent = Intent(context, RunningTrackingService::class.java)
            .apply { this.action = action }
        context.startService(intent)
    }

    fun getElapsedSeconds():Long {
        return runningTrackingManager.getElapsedSeconds()
    }
    fun getCurrentPace(): Double{
        return runningTrackingManager.getCurrentPaceSecondsPerKm()
    }
    fun getCalories(): Double {
        return runningTrackingManager.calculateCalories()
    }


    fun finishRun(context: Context, onSaved: () -> Unit) {
        val state = runningState.value
        if (!state.isRunning || isFinishingRun) return

        isFinishingRun = true

        val endTime = System.currentTimeMillis()
        val duration = runningTrackingManager.getElapsedSeconds()
        val distance = state.distanceMeters
        val pace = runningTrackingManager.getCurrentPaceSecondsPerKm()
        val calories = runningTrackingManager.calculateCalories()

        val routeJson = JSONArray().apply {
            state.locations.forEach { location ->
                put(
                    JSONArray().put(location.latitude).put(location.longitude)
                )
            }
        }.toString()

        viewModelScope.launch {
            try {
                // 1. Save the run locally first.
                val runId = runningRepository.saveRun(
                    RunningEntity(
                        startTime = state.startTimeMillis,
                        endTime = endTime,
                        distanceMeters = distance,
                        durationSeconds = duration,
                        averagePaceSecondsPerKm = pace,
                        caloriesBurned = calories,
                        routePoints = routeJson
                    )
                )

                // 2. Upload to Health Connect.
                try {
                    val healthConnectSessionId =
                        healthConnectManager.writeRunningSession(
                            runId = runId,
                            startTimeMillis = state.startTimeMillis,
                            endTimeMillis = endTime,
                            distanceMeters = distance,
                            locations = state.locations
                        )

                    // 3. Save the Health Connect session ID in Room.
                    if (healthConnectSessionId != null) {
                        runningRepository.updateHealthConnectSessionId(
                            runId = runId,
                            sessionId = healthConnectSessionId
                        )
                    }
                } catch (exception: Exception) {
                    Log.e(
                        "RunningTracking",
                        "Health Connect sync failed; local run is saved",
                        exception
                    )
                }

                // 4. Finish the local running session.
                activeSessionRepository.clearSession()
                RunningTrackingService.stop(context)
                runningTrackingManager.resetRun()

                isFinishingRun = false
                onSaved()

            } catch (exception: Exception) {
                isFinishingRun = false
                Log.e("RunningTracking", "Failed to save run", exception)
            }
        }
    }


    fun checkLocationSettings(activity: Activity, onEnabled: () -> Unit, onResolutionRequired: (ResolvableApiException) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        locationTracker.checkLocationSettings(
            activity,
            onEnabled,
            onResolutionRequired,
            onFailure
        )
    }

    fun deleteRun(run: RunningEntity, onResult:(Boolean)-> Unit) {
        viewModelScope.launch {
            try {
                // Delete from Health Connect if this run was synced.
                if (run.healthConnectSessionId != null) {
                    val healthConnectDeleted = healthConnectManager.deleteRunningSession(runId=run.id,
                        sessionId = run.healthConnectSessionId)

                    if (!healthConnectDeleted) {
                        onResult(false)
                        return@launch
                    }
                }

                // Delete from Room.
                runningRepository.deleteRun(run)
                onResult(true)

            } catch (e: Exception) {
                Log.e("RunningTracking", "Failed to delete run", e)
                onResult(false)
            }

        }
    }

}

