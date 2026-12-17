package com.akhilav.nutrilens.domain

import javax.inject.Inject
import android.location.Location
import android.os.SystemClock
import android.util.Log
import com.akhilav.nutrilens.data.local.entity.ActiveRunningSessionEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import javax.inject.Singleton
import kotlin.let

data class RunningLiveState(
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val distanceMeters: Double = 0.0,
    val locations: List<Location> = emptyList(),
    val startTimeMillis: Long = 0L,
    val elapsedSeconds: Long = 0L,
    val pauseStartedAtMillis: Long? = null,
    val totalPausedMillis: Long = 0L,
    val currentPaceSecondsPerKm: Double = 0.0,
    val caloriesBurned: Double = 0.0
)
@Singleton
class RunningTrackingManager @Inject constructor() {

    private val _state = MutableStateFlow(RunningLiveState())
    val state: StateFlow<RunningLiveState> = _state.asStateFlow()
    private val recentPaceSegments = mutableListOf<Pair<Double,Double>>()

    fun startRun() {
        recentPaceSegments.clear()
        _state.value = RunningLiveState(
            isRunning = true,
            startTimeMillis = System.currentTimeMillis()
        )
    }

    fun pauseRun() {
        val current = _state.value

        if (!current.isRunning || current.isPaused) return

        _state.value = current.copy(
            isPaused = true,
            pauseStartedAtMillis = System.currentTimeMillis()
        )
    }

    fun resumeRun() {
        val current = _state.value

        if (!current.isRunning || !current.isPaused) return

        val pausedAt = current.pauseStartedAtMillis ?: return

        val pausedDuration = System.currentTimeMillis() - pausedAt
        recentPaceSegments.clear()
        // Reset GPS time baseline after pause
        val updatedLocations = current.locations.toMutableList()
        updatedLocations.lastOrNull()?.let { lastLocation ->
            val updatedLocation = Location(lastLocation).apply {
                elapsedRealtimeNanos = SystemClock.elapsedRealtimeNanos()
            }
            updatedLocations[updatedLocations.lastIndex] = updatedLocation
        }
        _state.value = current.copy(
            isPaused = false,
            pauseStartedAtMillis = null,
            totalPausedMillis = current.totalPausedMillis + pausedDuration,
            locations = updatedLocations,
            currentPaceSecondsPerKm = 0.0
        )
    }

    fun restoreFromSession(session: ActiveRunningSessionEntity) {
        val restoredLocations = mutableListOf<Location>()

        try {
            val routeArray = JSONArray(session.routePoints)

            for (i in 0 until routeArray.length()) {
                val point = routeArray.getJSONArray(i)

                val location = Location("restored").apply {
                    latitude = point.getDouble(0)
                    longitude = point.getDouble(1)
                }

                restoredLocations.add(location)
            }
        } catch (exception: Exception) {
            restoredLocations.clear()
        }

        // Reset the last point's elapsed time so the next GPS
        // reading can be compared safely after process recovery.
        restoredLocations.lastOrNull()?.elapsedRealtimeNanos =
            SystemClock.elapsedRealtimeNanos()

        _state.value = RunningLiveState(
            isRunning = true,
            isPaused = session.isPaused,
            distanceMeters = session.distanceMeters,
            locations = restoredLocations,
            startTimeMillis = session.startTimeMillis,
            pauseStartedAtMillis = session.pauseStartedAtMillis,
            totalPausedMillis = session.totalPausedMillis
        )
    }

    fun addLocation(location: Location) {

        val current = _state.value

        if (!current.isRunning || current.isPaused) return

        // Reject inaccurate GPS
        if (location.hasAccuracy() && location.accuracy > 25f) return
        if (location.hasAccuracy() && location.accuracy > 25f) {
            Log.e("RunningGPS", "REJECTED: Poor accuracy = ${location.accuracy}")
            return
        }

        val previous = current.locations.lastOrNull()

        if (previous == null) {
            Log.e("RunningGPS", "FIRST LOCATION ACCEPTED")
            _state.value = current.copy(
                locations = listOf(location)
            )
            return
        }

        val distance = previous.distanceTo(location).toDouble()

        // Ignore tiny GPS movements
        if (distance < 3.0){
            Log.e("RunningGPS", "REJECTED: Distance = $distance")
            return
        }

        val timeDifference = (location.elapsedRealtimeNanos - previous.elapsedRealtimeNanos) / 1_000_000_000.0

        if (timeDifference <= 0) {
            Log.e("RunningGPS", "REJECTED: Invalid time = $timeDifference")
            return
        }

        val speed = distance / timeDifference

        // Reject unrealistic GPS jumps
        if (speed > 10.0) {
            Log.e("RunningGPS", "REJECTED: Speed = $speed")
            return
        }
        Log.e("RunningGPS", "LOCATION ACCEPTED: distance=$distance, speed=$speed")
        val segmentPace = (timeDifference / distance) * 1000.0

        // Accept realistic running/walking pace
        if (segmentPace in 120.0..1800.0) {

            recentPaceSegments.add(
                distance to timeDifference
            )

            // Keep only the latest five segments
            if (recentPaceSegments.size > 5) {
                recentPaceSegments.removeAt(0)
            }
        }

        val recentDistance =
            recentPaceSegments.sumOf { it.first }

        val recentTime =
            recentPaceSegments.sumOf { it.second }

        val livePace =
            if (recentDistance >= 20.0 && recentTime > 0) {
                (recentTime / recentDistance) * 1000.0
            } else {
                0.0
            }

        _state.value = current.copy(distanceMeters = current.distanceMeters + distance,
            locations = current.locations + location, currentPaceSecondsPerKm = livePace)
    }

    fun getElapsedSeconds(): Long {
        val current = _state.value

        if (!current.isRunning) return 0L

        val now = if (current.isPaused) {
            current.pauseStartedAtMillis
                ?: System.currentTimeMillis()
        } else {
            System.currentTimeMillis()
        }

        val totalTime = now - current.startTimeMillis
        val activeTime = totalTime - current.totalPausedMillis

        return (activeTime / 1000L).coerceAtLeast(0L)
    }

    fun getCurrentPaceSecondsPerKm(): Double {
        return _state.value.currentPaceSecondsPerKm
    }

    fun calculateCalories(weightKg: Double = 70.0): Double {
        val distanceKm = _state.value.distanceMeters / 1000.0

        return distanceKm * weightKg
    }

    fun resetRun() {
        recentPaceSegments.clear()
        _state.value = RunningLiveState()
    }
}