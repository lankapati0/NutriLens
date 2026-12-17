package com.akhilav.nutrilens.viewmodels.watertracker

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.akhilav.nutrilens.data.local.datastore.NutritionPreferences
import com.akhilav.nutrilens.data.local.entity.WaterIntakeEntity
import com.akhilav.nutrilens.data.repository.local.WaterIntakeRepository
import com.akhilav.nutrilens.utils.healthConnect.HealthConnectManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.temporal.ChronoUnit
import javax.inject.Inject

@HiltViewModel
class WaterTrackerViewModel @Inject constructor(
    private val repository: WaterIntakeRepository,
    private val nutritionPreferences: NutritionPreferences,
    private val healthConnectManager: HealthConnectManager
): ViewModel(){

    private val _isHealthConnectAvailable = MutableStateFlow(false)
    val isHealthConnectAvailable: StateFlow<Boolean> = _isHealthConnectAvailable.asStateFlow()
    private val _hasHydrationReadPermission = MutableStateFlow(false)
    val hasHydrationReadPermission:StateFlow<Boolean> = _hasHydrationReadPermission.asStateFlow()
    private val _isHydrationSyncing = MutableStateFlow(false)
    val isHydrationSyncing: StateFlow<Boolean> = _isHydrationSyncing.asStateFlow()

    val hydrationReadPermission = healthConnectManager.hydrationReadPermissions
    val hydrationWritePermission = healthConnectManager.hydrationWritePermissions
    val todayWaterIntake = repository.getTodayWaterIntake().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val weeklyWaterIntake = repository.getWeeklyWaterIntake().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val todayTotalWater: StateFlow<Int> =
        repository.getTodayTotalWater()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = 0
            )

    val dailyWaterTarget = nutritionPreferences.dailyWaterTarget.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        2000
    )

    init {
        checkHealthConnectStatus()
    }

    fun checkHealthConnectStatus() {
        viewModelScope.launch {
            try {
                val available =
                    healthConnectManager.isHealthConnectAvailable()

                _isHealthConnectAvailable.value = available

                if (available) {
                    _hasHydrationReadPermission.value =
                        healthConnectManager.hasHydrationReadPermission()
                } else {
                    _hasHydrationReadPermission.value = false
                }

            } catch (e: Exception) {
                Log.e("WaterTrackerViewModel", "Failed to check Health Connect status",e)

                _isHealthConnectAvailable.value = false
                _hasHydrationReadPermission.value = false
            }
        }
    }

    fun refreshHydrationPermissions(){
        viewModelScope.launch {
            if (!healthConnectManager.isHealthConnectAvailable()) {
                _isHealthConnectAvailable.value = false
                _hasHydrationReadPermission.value = false
                return@launch
            }

            _hasHydrationReadPermission.value = healthConnectManager.hasHydrationReadPermission()
        }
    }
    fun syncHydrationFromHealthConnect() {
        if (_isHydrationSyncing.value) return
        viewModelScope.launch {
            _isHydrationSyncing.value = true
            try {
                val available = healthConnectManager.isHealthConnectAvailable()
                _isHealthConnectAvailable.value = available

                if (!available) {
                    _hasHydrationReadPermission.value = false
                    return@launch
                }
                val hasPermission = healthConnectManager.hasHydrationReadPermission()
                _hasHydrationReadPermission.value = hasPermission
                if (!hasPermission) return@launch
                val endTime = Instant.now()
                val startTime = endTime.minus(7, ChronoUnit.DAYS)
                repository.syncHydrationFromHealthConnect(startTime = startTime, endTime = endTime)
            } finally {
                _isHydrationSyncing.value = false
            }
        }
    }

    fun addWater(amountMl: Int){
        if(amountMl<=0) return
        viewModelScope.launch {
            repository.addWater(amountMl)
        }
    }
    fun deleteWaterIntake(intake: WaterIntakeEntity){
        viewModelScope.launch {
            repository.deleteWaterIntake(intake)
        }
    }

    fun retryPendingWaterEntries(){
        viewModelScope.launch { repository.retryPendingWaterEntries() }
    }
    fun retryPendingWaterDeletions(){
        viewModelScope.launch {
            repository.retryPendingWaterDeletions()
        }
    }

    fun saveDailyWaterTarget(target:Int){
        if(target<=0) return
        viewModelScope.launch {
            nutritionPreferences.saveDailyWaterTarget(target)
        }
    }

    fun healthConnectPermissionContract() = healthConnectManager.requestPermissionsActivityContract()
    suspend fun getGrantedHydrationPermissions():Set<String> {
        return healthConnectManager.getGrantedHydrationPermissions()
    }



}