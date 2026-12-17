package com.akhilav.nutrilens.domain

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.akhilav.nutrilens.R
import com.akhilav.nutrilens.data.local.entity.ActiveRunningSessionEntity
import com.akhilav.nutrilens.data.repository.local.ActiveRunningSessionRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import org.json.JSONArray
import javax.inject.Inject

@AndroidEntryPoint
class RunningTrackingService: Service(){

    @Inject
    lateinit var activeSessionRepository: ActiveRunningSessionRepository
    @Inject
    lateinit var trackingManager: RunningTrackingManager
    @Inject
    lateinit var locationTracker: RunningLocationTracker
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var trackingJob: Job? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.e("RunningTracker", "onStartCommand called: ${intent?.action}")
        when (intent?.action) {
            ACTION_START -> startTracking()
            ACTION_PAUSE -> pauseTracking()
            ACTION_RESUME -> resumeTracking()
            ACTION_STOP -> stopTracking()
            null -> startTracking()
        }
        return START_STICKY
    }

    @SuppressLint("ForegroundServiceType")
    private fun startTracking(restoreSavedSession: Boolean = true) {
        if (trackingJob?.isActive == true) return

        val notification = createNotification()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
        Log.e("RunningTracker", "startTracking called")
        trackingJob = serviceScope.launch {
            if (restoreSavedSession) {
                val savedSession =
                    activeSessionRepository.getActiveSession()

                if (savedSession != null) {
                    trackingManager.restoreFromSession(savedSession)
                } else if (!trackingManager.state.value.isRunning) {
                    trackingManager.startRun()
                }
            } else if (!trackingManager.state.value.isRunning) {
                trackingManager.startRun()
            }
            Log.e("RunningTracker", "Session state: running=${trackingManager.state.value.isRunning}, " + "paused=${trackingManager.state.value.isPaused}")

            persistActiveSession()
            // Keep the restored session paused until the user resumes.
            if (trackingManager.state.value.isPaused) {
                return@launch
            }
            Log.e("RunningTracker", "Starting GPS location collection")
            locationTracker.trackLocation()
                .catch { exception ->
                    Log.e("RunningTracker","Location tracking failed",exception)
                    stopSelf()
                }.collect { location ->
                    trackingManager.addLocation(location)
                    persistActiveSession()
                    Log.d("RunningTracker", "Location: ${location.latitude}, ${location.longitude}")
                    Log.d("RunningTracker","GPS received: accuracy=${location.accuracy}m, " +
                                "lat=${location.latitude}, " + "lon=${location.longitude}")
                }
        }
    }


    private fun stopTracking(){
        trackingJob?.cancel()
        trackingJob = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun createNotification(): Notification {
        val openAppIntent = packageManager.getLaunchIntentForPackage(packageName)
        val pendingIntent = openAppIntent?.let {
            PendingIntent.getActivity(this,0,it, PendingIntent.FLAG_CANCEL_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE)
        }
        return NotificationCompat.Builder(this, CHANNEL_ID).setContentTitle("Running Tracker")
            .setContentText("Your run is being tracked").setSmallIcon(R.drawable.ic_launcher_foreground)
            .setOngoing(true).setContentIntent(pendingIntent).setPriority(NotificationCompat.PRIORITY_LOW).build()
    }

    private fun createNotificationChannel(){
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Running Tracker",
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }
    }

    private fun pauseTracking(){
        trackingJob?.cancel()
        trackingJob = null
        trackingManager.pauseRun()
        serviceScope.launch {
            persistActiveSession()
        }
    }

    private fun resumeTracking(){
        trackingManager.resumeRun()
        startTracking(restoreSavedSession = false)
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_START = "com.akhilav.nutrilens.RUNNING_START"
        const val ACTION_STOP = "com.akhilav.nutrilens.RUNNING_STOP"
        const val ACTION_PAUSE = "com.akhilav.nutrilens.RUNNING_PAUSE"
        const val ACTION_RESUME = "com.akhilav.nutrilens.RUNNING_RESUME"
        private const val CHANNEL_ID = "running_tracker_channel"
        private const val NOTIFICATION_ID = 2001

        fun start(context: Context){
            val intent = Intent(context, RunningTrackingService::class.java).apply {
                action = ACTION_START
            }
            ContextCompat.startForegroundService(context,intent)
        }
        fun stop(context: Context){
            val intent = Intent(context, RunningTrackingService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }

    private suspend fun persistActiveSession(){
        val state = trackingManager.state.value
        if(!state.isRunning) return
        val routeJson = JSONArray().apply {
            state.locations.forEach { location ->
                put(JSONArray().apply {
                    put(location.latitude)
                    put(location.longitude)
                })
            }
        }.toString()

        activeSessionRepository.saveSession(
            ActiveRunningSessionEntity(routePoints = routeJson,
                startTimeMillis = state.startTimeMillis,
                isPaused = state.isPaused,
                distanceMeters = state.distanceMeters,
                pauseStartedAtMillis = state.pauseStartedAtMillis,
                totalPausedMillis = state.totalPausedMillis)
        )
    }

}