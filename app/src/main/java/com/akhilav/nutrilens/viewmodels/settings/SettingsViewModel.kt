package com.akhilav.nutrilens.viewmodels.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.akhilav.nutrilens.data.local.datastore.NutritionPreferences
import com.akhilav.nutrilens.data.worker.MealReminderScheduler
import com.akhilav.nutrilens.utils.workers.WaterReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val nutritionPreferences: NutritionPreferences,
    @ApplicationContext private val context: Context
): ViewModel(){
    val dailyCalorieTarget: StateFlow<Double> =
        nutritionPreferences.dailyCalorieTarget.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            2000.0
        )

    val dailyProteinTarget: StateFlow<Double> =
        nutritionPreferences.dailyProteinTarget.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            50.0
        )

    val dailyCarbsTarget: StateFlow<Double> =
        nutritionPreferences.dailyCarbsTarget.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            275.0
        )

    val dailyFatTarget: StateFlow<Double> =
        nutritionPreferences.dailyFatTarget.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            78.0
        )

    val dailyWaterTarget: StateFlow<Int> =
        nutritionPreferences.dailyWaterTarget.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            2000
    )

    val mealRemindersEnabled = nutritionPreferences.mealRemindersEnabled
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            false
        )

    val mealReminderHour = nutritionPreferences.mealReminderHour
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            13
        )

    val mealReminderMinute = nutritionPreferences.mealReminderMinute
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            0
    )

    val waterRemindersEnabled = nutritionPreferences.waterRemindersEnabled.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), false
    )
    val heightUnit = nutritionPreferences.heightUnit
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            "cm"
        )

    val weightUnit = nutritionPreferences.weightUnit
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            "kg"
        )
    val waterReminderHour =
        nutritionPreferences.waterReminderHour.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), 10)

    val waterReminderMinute =
        nutritionPreferences.waterReminderMinute.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val notificationEnabled = nutritionPreferences.notificationsEnabled.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000),true)
    val dietType = nutritionPreferences.dietType.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), "NOT_SET")
    val veganEnabled = nutritionPreferences.veganEnabled.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000),false
    )
    val vegetarianEnabled = nutritionPreferences.vegetarianEnabled.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000),false
    )
    val glutenFreeEnabled = nutritionPreferences.glutenFreeEnabled.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000),false
    )
    val dairyFreeEnabled = nutritionPreferences.dairyFreeEnabled.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000),false
    )
    val eggetarianEnabled = nutritionPreferences.eggetarianEnabled.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        false
    )

    val nonVegRestrictedDays = nutritionPreferences.nonVegRestrictedDays.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptySet()
    )
    fun saveCalorieTarget(value: Double) {
        viewModelScope.launch {
            nutritionPreferences.saveDailyCalorieTarget(value)
        }
    }

    fun saveProteinTarget(value: Double) {
        viewModelScope.launch {
            nutritionPreferences.saveDailyProteinTarget(value)
        }
    }

    fun saveCarbsTarget(value: Double) {
        viewModelScope.launch {
            nutritionPreferences.saveDailyCarbsTarget(value)
        }
    }

    fun saveFatTarget(value: Double) {
        viewModelScope.launch {
            nutritionPreferences.saveDailyFatTarget(value)
        }
    }

    fun saveWaterTarget(value: Int) {
        viewModelScope.launch {
            nutritionPreferences.saveDailyWaterTarget(value)
        }
    }

    fun saveMealRemindersEnabled(enabled:Boolean){
        viewModelScope.launch {
            nutritionPreferences.saveMealRemindersEnabled(enabled)

            if(enabled){
                val hour = nutritionPreferences.mealReminderHour.first()
                val minute = nutritionPreferences.mealReminderMinute.first()
                MealReminderScheduler.schedule(context,hour,minute)
            } else {
                MealReminderScheduler.cancel(context)
            }
        }
    }

    fun saveMealRemindersTime(hour:Int, minute:Int){
        viewModelScope.launch {
            nutritionPreferences.saveMealReminderTime(hour, minute )
            val enabled = nutritionPreferences.mealRemindersEnabled.first()

            if(enabled){
                MealReminderScheduler.schedule(context,hour,minute)
            }
        }
    }

    fun saveWaterRemindersEnabled(enabled: Boolean){
        viewModelScope.launch {
            nutritionPreferences.saveWaterRemindersEnabled(enabled)

            if(enabled){
                val hour = nutritionPreferences.waterReminderHour.first()
                val minute = nutritionPreferences.waterReminderMinute.first()
                WaterReminderScheduler.schedule(context,hour,minute)
            } else {
                WaterReminderScheduler.cancel(context)
            }
        }
    }

    fun saveWaterReminderTime(hour: Int,minute: Int){
        viewModelScope.launch {
            nutritionPreferences.saveWaterReminderTime(hour,minute)

            val enabled = nutritionPreferences.waterRemindersEnabled.first()
            if(enabled){
                WaterReminderScheduler.schedule(context,hour,minute)
            }
        }
    }

    fun saveNotificationEnabled(enabled: Boolean){
        viewModelScope.launch {
            nutritionPreferences.saveNotificationEnabled(enabled)
            if(enabled){
                val mealEnabled = nutritionPreferences.mealRemindersEnabled.first()
                val waterEnabled = nutritionPreferences.waterRemindersEnabled.first()
                if(mealEnabled){
                    val hour = nutritionPreferences.mealReminderHour.first()
                    val minute = nutritionPreferences.mealReminderMinute.first()
                    MealReminderScheduler.schedule(context,hour,minute)
                }
                if(waterEnabled){
                    val hour = nutritionPreferences.waterReminderHour.first()
                    val minute = nutritionPreferences.waterReminderMinute.first()
                    WaterReminderScheduler.schedule(context,hour,minute)
                }
            } else {
                MealReminderScheduler.cancel(context)
                WaterReminderScheduler.cancel(context)
            }
        }
    }

    fun saveVeganEnabled(enabled: Boolean){
        viewModelScope.launch {
            nutritionPreferences.saveVeganEnabled(enabled)
        }
    }
    fun saveEggetarianEnabled(enabled: Boolean) {
        viewModelScope.launch {
            nutritionPreferences.saveEggetarianEnabled(enabled)
        }
    }

    fun saveNonVegRestrictedDays(days: Set<String>) {
        viewModelScope.launch {
            nutritionPreferences.saveNonVegRestrictedDays(days)
        }
    }
    fun saveVegetarianEnabled(enabled: Boolean){
        viewModelScope.launch {
            nutritionPreferences.saveVegetarianEnabled(enabled)
        }
    }

    fun saveGlutenFreeEnabled(enabled: Boolean){
        viewModelScope.launch {
            nutritionPreferences.saveGlutenFreeEnabled(enabled)
        }
    }

    fun saveDairyFreeEnabled(enabled: Boolean){
        viewModelScope.launch {
            nutritionPreferences.saveDairyFreeEnabled(enabled)
        }
    }

    fun saveHeightUnit(unit: String) {
        viewModelScope.launch {
            nutritionPreferences.saveHeightUnit(unit)
        }
    }

    fun saveWeightUnit(unit: String) {
        viewModelScope.launch {
            nutritionPreferences.saveWeightUnit(unit)
        }
    }

    fun saveDietType(type:String){
        viewModelScope.launch {
            nutritionPreferences.saveDietType(type)
        }
    }

}