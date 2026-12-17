package com.akhilav.nutrilens.viewmodels.fasting

import androidx.health.connect.client.records.NutritionRecord
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.akhilav.nutrilens.data.local.entity.FastingSessionEntity
import com.akhilav.nutrilens.data.repository.local.FastingNutritionInsights
import com.akhilav.nutrilens.data.repository.local.FastingRepository
import com.akhilav.nutrilens.data.repository.local.NutritionConnectionStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FastingTrackerViewModel @Inject constructor(
    private val repository: FastingRepository
): ViewModel(){
    val activeSession = repository.getActiveSession()
    val allSessions = repository.getAllSessions()
    private val _nutritionInsights = MutableStateFlow(FastingNutritionInsights())
    val nutritionInsights: StateFlow<FastingNutritionInsights> = _nutritionInsights.asStateFlow()

    private val _nutritionConnectionStatus = MutableStateFlow(NutritionConnectionStatus.UNAVAILABLE)
    val nutritionConnectionStatus = _nutritionConnectionStatus.asStateFlow()

    fun startFast(targetHours:Int){
        viewModelScope.launch {
            repository.startFast(targetHours)
        }
    }

    fun endFast(session: FastingSessionEntity){
        viewModelScope.launch {
            repository.endFast(session)
        }
    }

    fun loadTodayNutritionInsights(){
        viewModelScope.launch {
            try {
                _nutritionInsights.value = repository.getTodayNutritionInsights()
            }catch (e: Exception){
                Log.e("FastingTrackerViewModel", "Failed to load nutrition insights", e)
                _nutritionInsights.value = FastingNutritionInsights()

            }
        }
    }

    fun loadNutritionConnectionStatus(){
        viewModelScope.launch {
            _nutritionConnectionStatus.value = repository.getNutritionConnectionStatus()
        }
    }

}