package com.akhilav.nutrilens.viewmodels.HealthConnect

import android.util.Log
import androidx.health.connect.client.HealthConnectFeatures
import androidx.health.connect.client.HealthConnectFeatures.Companion.FEATURE_ACTIVITY_INTENSITY
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.ActivityIntensityRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.akhilav.nutrilens.data.repository.local.FitnessGoalSyncManager
import com.akhilav.nutrilens.utils.healthConnect.HealthConnectManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.Instant
import javax.inject.Inject
@HiltViewModel
class HealthConnectViewModel @Inject constructor(private val healthConnectManager: HealthConnectManager,
    private val fitnessGoalSyncManager: FitnessGoalSyncManager): ViewModel() {
    private val _isAvailable = MutableStateFlow(false)
    val isAvailable = _isAvailable.asStateFlow()
    private var isSyncing = false
    private val _isRefreshingRunningDistance = MutableStateFlow(false)
    val isRefreshingRunningDistance = _isRefreshingRunningDistance.asStateFlow()
    private val _grantedPermissions = MutableStateFlow<Set<String>>(emptySet())
    val grantedPermissions = _grantedPermissions.asStateFlow()
    val readPermissions: Set<String> get() = healthConnectManager.healthReadPermissions
    val fitnessGoalPermissions: Set<String>
        get() {
            val permissions = healthConnectManager.fitnessGoalReadPermissions
            return if (isActivityIntensitySupported()) {
                permissions
            } else {
                permissions - HealthPermission.getReadPermission(ActivityIntensityRecord::class)
            }
        }
    val permissionsToRequest: Set<String> get() = healthConnectManager.allHealthPermissions

    init {
        refreshPermissions()
    }

    fun syncFitnessGoals() {
        if (isSyncing) return

        viewModelScope.launch {
            isSyncing = true

            try {
                if (!healthConnectManager.isHealthConnectAvailable()) {
                    return@launch
                }

                fitnessGoalSyncManager.detectFitnessGoalChanges()

            } catch (e: Exception) {
                Log.e(
                    "HealthConnectViewModel",
                    "Fitness goal sync failed",
                    e
                )
            } finally {
                isSyncing = false
            }
        }
    }

    fun refreshPermissions() {
        viewModelScope.launch {
            _isAvailable.value = healthConnectManager.isHealthConnectAvailable()
            if (_isAvailable.value) {
                _grantedPermissions.value = healthConnectManager.healthConnectClientPermissions()
            }
        }
    }

    fun refreshDailySteps() {
        if (isSyncing) return
        viewModelScope.launch {
            isSyncing = true
            try {
                if (!healthConnectManager.isHealthConnectAvailable()) {
                    return@launch
                }
                fitnessGoalSyncManager.recalculateDailyStepsGoals()
            } catch (e: Exception) {
                Log.e("HealthConnectViewModel", "Daily steps refresh failed", e)
            } finally {
                isSyncing = false
            }
        }
    }

    fun onPermissionsResult(grantedPermissions: Set<String>) {
        _grantedPermissions.value = grantedPermissions
        refreshPermissions()
    }

    fun isActivityIntensitySupported(): Boolean {
        return healthConnectManager.healthConnectClient.features.getFeatureStatus(
            HealthConnectFeatures.FEATURE_ACTIVITY_INTENSITY
        ) == HealthConnectFeatures.FEATURE_STATUS_AVAILABLE
    }

    fun refreshRunningDistance() {
        if (isSyncing) return
        viewModelScope.launch {
            try {
                if(!healthConnectManager.isHealthConnectAvailable()){
                    return@launch
                }
                fitnessGoalSyncManager.recalculateRunningDistanceGoals()
            }catch (e: Exception){
                Log.e("HealthConnectViewModel", "Running distance refresh failed", e)
            } finally {
                isSyncing = false
            }
        }
    }

    fun refreshRunningDistance1() {
        if (_isRefreshingRunningDistance.value) return

        _isRefreshingRunningDistance.value = true

        viewModelScope.launch {
            try {
                if (!healthConnectManager.isHealthConnectAvailable()) {
                    return@launch
                }

                fitnessGoalSyncManager.recalculateRunningDistanceGoals()

            } catch (e: Exception) {
                Log.e(
                    "HealthConnectViewModel",
                    "Running distance refresh failed",
                    e
                )
            } finally {
                _isRefreshingRunningDistance.value = false
            }
        }
    }
}