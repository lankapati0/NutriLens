package com.akhilav.nutrilens.viewmodels.micro_nutrient

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.akhilav.nutrilens.data.local.dao.DailyMicronutritionSummary
import com.akhilav.nutrilens.data.local.dao.DailyNutritionSummary
import com.akhilav.nutrilens.data.repository.local.FoodConsumptionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
data class DailyNutritionTrend(
    val date: LocalDate,
    val calories: Double,
    val protein: Double,
    val carbohydrates: Double,
    val fat: Double
)
@HiltViewModel
class MicronutrientViewModel @Inject constructor(
    private val repository: FoodConsumptionRepository
): ViewModel(){

    val todayMicronutrients = repository.getTodayMicronutrientSummary().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), DailyMicronutritionSummary(
            vitaminA = null,
            vitaminC = null,
            vitaminD = null, vitaminB12 = null,
            calcium = null, magnesium = null, potassium = null, iron = null, zinc = null
        )
    )

    val todayNutrition = repository.getTodayNutritionSummary().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), DailyNutritionSummary(
            calories = null,
            protein = null,
            carbohydrates = null,
            fat = null
        )
    )

    val weeklyNutritionTrends = repository.getConsumptionsForLastDays(7)
        .map { consumptions ->
            val zone = ZoneId.systemDefault()

            consumptions
                .groupBy {
                    Instant.ofEpochMilli(it.consumedAt)
                        .atZone(zone)
                        .toLocalDate()
                }
                .map { (date, entries) ->
                    DailyNutritionTrend(
                        date = date,
                        calories = entries.sumOf {
                            it.calories ?: 0.0
                        },
                        protein = entries.sumOf { it.protein ?: 0.0 },
                        carbohydrates = entries.sumOf { it.carbohydrates ?: 0.0 },
                        fat = entries.sumOf { it.fat ?: 0.0 }
                    )
                }
                .sortedBy { it.date }
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )
    val todayConsumptions = repository.getTodayConsumptions().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

}