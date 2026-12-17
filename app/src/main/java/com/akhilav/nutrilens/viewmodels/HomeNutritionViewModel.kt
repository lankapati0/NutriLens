package com.akhilav.nutrilens.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.akhilav.nutrilens.data.local.dao.DailyMicronutritionSummary
import com.akhilav.nutrilens.data.local.dao.DailyNutritionSummary
import com.akhilav.nutrilens.data.local.datastore.NutritionPreferences
import com.akhilav.nutrilens.data.local.entity.FoodConsumptionEntity
import com.akhilav.nutrilens.data.repository.local.FoodConsumptionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.collections.emptyList

@HiltViewModel
class HomeNutritionViewModel @Inject constructor(
    private val repository: FoodConsumptionRepository,
    private val nutritionPreferences: NutritionPreferences
): ViewModel(){
    init {
        Log.d("NutriLensFlow", "HomeNutritionViewModel created")
    }

    val dailyCaloriesTarget: StateFlow<Double> =
        nutritionPreferences.dailyCalorieTarget.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 2000.0
        )

    val dailyProteinTarget: StateFlow<Double> =
        nutritionPreferences.dailyProteinTarget.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 50.0
        )

    val dailyCarbsTarget: StateFlow<Double> =
        nutritionPreferences.dailyCarbsTarget.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 275.0
        )

    val dailyFatTarget: StateFlow<Double> =
        nutritionPreferences.dailyFatTarget.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 78.0
        )

    fun saveDailyCalorieTarget(target: Double){
        viewModelScope.launch {
            nutritionPreferences.saveDailyCalorieTarget(target)
        }
    }

    fun saveDailyProteinTarget(target: Double) {
        viewModelScope.launch {
            nutritionPreferences.saveDailyProteinTarget(target)
        }
    }

    fun saveDailyCarbsTarget(target: Double) {
        viewModelScope.launch {
            nutritionPreferences.saveDailyCarbsTarget(target)
        }
    }

    fun saveDailyFatTarget(target: Double) {
        viewModelScope.launch {
            nutritionPreferences.saveDailyFatTarget(target)
        }
    }

    val nutritionSummary: StateFlow<DailyNutritionSummary?> = repository.getTodayNutritionSummary()
        .onEach { summary ->

        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val todaysConsumption: StateFlow<List<FoodConsumptionEntity>> = repository.getTodayConsumptions()
        .stateIn(scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList())

    val weeklyConsumption: StateFlow<List<FoodConsumptionEntity>> =
        repository.getConsumptionsForLastDays(7).stateIn(
            scope= viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val montlyConsumption: StateFlow<List<FoodConsumptionEntity>> =
        repository.getConsumptionsForLastDays(30).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val micronutritionSummary: StateFlow<DailyMicronutritionSummary?> =
        repository.getTodayMicronutrientSummary().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )
}