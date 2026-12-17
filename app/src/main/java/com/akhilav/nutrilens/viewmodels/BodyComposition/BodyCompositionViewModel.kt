package com.akhilav.nutrilens.viewmodels.BodyComposition

import android.os.Build
import androidx.annotation.RequiresExtension
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.akhilav.nutrilens.data.local.entity.BodyCompositionEntity
import com.akhilav.nutrilens.data.repository.local.BodyCompositionRepository
import com.akhilav.nutrilens.utils.healthConnect.HealthConnectManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.Instant
import javax.inject.Inject

@HiltViewModel
class BodyCompositionViewModel @Inject constructor(
    private val repository: BodyCompositionRepository,
    private val healthConnectManager: HealthConnectManager
): ViewModel(){
    val measurements = repository.getAllMeasurements().stateIn(viewModelScope,
        SharingStarted.WhileSubscribed(5000),emptyList())

    val bodyCompositionReadPermission = healthConnectManager.bodyCompositionReadPermissions
    val bodyCompositionWritePermission = healthConnectManager.bodyCompositionWritePermissions
    val bodyCompositionPermissions = bodyCompositionReadPermission + bodyCompositionWritePermission

    fun healthConnectPermissionContract() = healthConnectManager.requestPermissionsActivityContract()

    fun isHealthConnectAvailable(): Boolean = healthConnectManager.isHealthConnectAvailable()

    fun isBodyCompositionHealthConnectSupported(): Boolean {
        return healthConnectManager.isBodyCompositionHealthConnectSupported()
    }

    fun getMeasurementsByType(type:String) = repository.getMeasurementsByType(type)

    suspend fun getGrantedBodyCompositionPermissions(): Set<String>{
        return healthConnectManager.getGrantedBodyCompositionPermissions()
    }
    @RequiresExtension(extension = Build.VERSION_CODES.UPSIDE_DOWN_CAKE, version = 7)
    fun saveMeasurement(measurementType:String, value: Double){
        if (value <= 0 || !value.isFinite()) return
        viewModelScope.launch {
            repository.saveMeasurement(measurementType,value)
        }
    }

    fun syncBodyCompositionFromHealthConnect(){
        viewModelScope.launch {
            val endTime = Instant.now()
            val startTime = endTime.minus(Duration.ofDays(30))

            repository.syncBodyCompositionFromHealthConnect(startTime,endTime)
        }
    }

    fun updateMeasurement(measurement: BodyCompositionEntity){
        viewModelScope.launch {
            repository.updateMeasurement(measurement)
        }
    }
    fun deleteMeasurement(measurementId:Long){
        viewModelScope.launch {
            repository.deleteMeasurement(measurementId)
        }
    }
}