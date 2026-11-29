package com.akhilav.nutrilens.viewmodels.fitnessGoal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.akhilav.nutrilens.data.local.entity.FitnessGoalEntity
import com.akhilav.nutrilens.data.repository.FitnessGoalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FitnessGoalViewModel @Inject constructor(
    private val repository: FitnessGoalRepository
): ViewModel(){
    val fitnessGoals = repository.getAllGoals()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    fun addGoal(goal: FitnessGoalEntity) {
        viewModelScope.launch {
            repository.insertGoal(goal)
        }
    }

    fun updateGoal(goal: FitnessGoalEntity) {
        viewModelScope.launch {
            repository.updateGoal(goal)
        }
    }

    fun deleteGoal(goal: FitnessGoalEntity) {
        viewModelScope.launch {
            repository.deleteGoal(goal)
        }
    }
}