package com.akhilav.nutrilens.viewmodels.weightEntry

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.akhilav.nutrilens.data.repository.local.WeightRepository
import com.akhilav.nutrilens.viewmodels.fitnessGoal.FitnessGoalViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.Instant
import javax.inject.Inject

@HiltViewModel
class WeightViewModel @Inject constructor(
    private val repository: WeightRepository
): ViewModel() {
    val weightHistory = repository
        .getWeightHistory()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    val latestWeight = repository
        .getLatestWeight()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            null
        )

    val weightGoal = repository
        .getWeightGoal()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            null
        )

    fun saveWeight(weightKg: Double,fitnessGoalViewModel: FitnessGoalViewModel){
        if(weightKg <=0) return
        viewModelScope.launch {
            repository.saveWeight(weightKg)
            fitnessGoalViewModel.refreshWeightGoals()
        }
    }

    fun syncWeightFromHealthConnect(fitnessGoalViewModel: FitnessGoalViewModel){
        viewModelScope.launch {
            val endTime = Instant.now()
            repository.syncWeightFromHealthConnect(endTime.minus(Duration.ofDays(30)), endTime)
            fitnessGoalViewModel.refreshWeightGoals()
        }
    }

    fun saveWeightGoal(targetWeightKg: Double){
        val currentWeight = latestWeight.value?.weightKg ?: return
        if(targetWeightKg<=0) return
        val startingWeight = weightGoal.value?.startingWeightKg ?: currentWeight

        viewModelScope.launch {
            repository.saveWeightGoal(targetWeightKg,startingWeight)
        }
    }

    fun resetWeightGoal(){
        viewModelScope.launch {
            repository.resetWeightGoal()
        }
    }
}