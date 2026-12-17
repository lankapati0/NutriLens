package com.akhilav.nutrilens.viewmodels.fitnessGoal

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.akhilav.nutrilens.data.local.entity.FitnessGoalEntity
import com.akhilav.nutrilens.data.repository.local.FitnessGoalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FitnessGoalViewModel @Inject constructor(
    private val repository: FitnessGoalRepository
): ViewModel(){

    private val _goalMessage = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val goalMessage = _goalMessage.asSharedFlow()

    val fitnessGoals = repository.getAllGoals()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    fun addGoal(goal: FitnessGoalEntity) {
        viewModelScope.launch {
            val existingGoal = repository.getActiveGoalByType(goal.goalType)
            if(existingGoal != null) {
                _goalMessage.emit("You already have an active ${goal.goalType} goal.")
                return@launch
            }
            val isWeightGoal = goal.goalType == "Weight Loss" || goal.goalType == "Weight Gain"

            val latestWeight = if (isWeightGoal) {
                repository.getLatestWeightKg() } else { null }

            if(isWeightGoal && latestWeight ==null){
                _goalMessage.emit("Please add your current weight before creating a weight goal.")
                return@launch
            }

            val goalToSave = when (goal.goalType) {
                "Weight Loss" -> goal.copy(startingWeightKg = latestWeight ?: 0.0, currentValue = 0.0)
                "Weight Gain" -> goal.copy(startingWeightKg = latestWeight ?: 0.0, currentValue = latestWeight ?: 0.0)
                else -> goal
            }
            repository.insertGoal(goalToSave)
        }
    }

    fun refreshWeightGoals(){
        viewModelScope.launch {
            val latestWeight = repository.getLatestWeightKg() ?: return@launch

            repository.getActiveWeightGoals().forEach { goal ->
                val updatedGoal = when(goal.goalType){
                    "Weight Loss" -> {
                        val progress = (goal.startingWeightKg - latestWeight).coerceAtLeast(0.0)

                        goal.copy(currentValue = progress, isCompleted = latestWeight <= goal.targetValue)
                    }

                    "Weight Gain" -> {
                        goal.copy(currentValue = latestWeight, isCompleted = latestWeight >= goal.targetValue)
                    }
                    else -> goal
                }
                repository.updateGoal(updatedGoal)
            }
        }
    }

    fun updateGoal(goal: FitnessGoalEntity) {
        viewModelScope.launch {

            val existingGoal = repository.getActiveGoalByType(goal.goalType)
            if (existingGoal != null && existingGoal.id != goal.id) {
                _goalMessage.emit("Another active ${goal.goalType} goal already exists.")
                return@launch
            }

            val updatedGoal = when (goal.goalType) {
                "Weight Loss" -> {
                    val latestWeight = repository.getLatestWeightKg() ?: return@launch
                    val progress = (goal.startingWeightKg - latestWeight).coerceAtLeast(0.0)
                    goal.copy(currentValue = progress, isCompleted = latestWeight <= goal.targetValue)
                }

                "Weight Gain" -> {
                    val latestWeight = repository.getLatestWeightKg() ?: return@launch
                    goal.copy(currentValue = latestWeight, isCompleted = latestWeight >= goal.targetValue)
                }

                else -> goal
            }
            repository.updateGoal(updatedGoal)
        }
    }

    fun deleteGoal(goal: FitnessGoalEntity) {
        viewModelScope.launch {
            repository.deleteGoal(goal)
        }
    }

}