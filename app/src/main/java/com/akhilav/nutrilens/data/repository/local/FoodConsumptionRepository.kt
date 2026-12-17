package com.akhilav.nutrilens.data.repository.local

import com.akhilav.nutrilens.data.local.dao.DailyMicronutritionSummary
import com.akhilav.nutrilens.data.local.dao.DailyNutritionSummary
import com.akhilav.nutrilens.data.local.dao.FoodConsumptionDao
import com.akhilav.nutrilens.data.local.entity.FoodConsumptionEntity
import com.akhilav.nutrilens.utils.healthConnect.HealthConnectManager
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FoodConsumptionRepository @Inject constructor(
    private val foodConsumptionDao: FoodConsumptionDao,
    private val healthConnectManager: HealthConnectManager
){
    suspend fun addConsumption(consumption: FoodConsumptionEntity): Long{
        return foodConsumptionDao.insertConsumption(consumption)
    }

    suspend fun getPendingHealthConnectUploads(): List<FoodConsumptionEntity>{
        return foodConsumptionDao.getPendingHealthConnectUploads()
    }
    suspend fun markFoodAsSynced(id:Long, recordId: String){
        foodConsumptionDao.markFoodAsSynced(id,recordId)
    }
    suspend fun markFoodSyncFailed(id:Long){
        foodConsumptionDao.markFoodSyncFailed(id)
    }

    suspend fun markFoodDeletionPending(id:Long){
        foodConsumptionDao.markFoodDeletePending(id)
    }
    suspend fun getPendingHealthConnectDeletion(): List<FoodConsumptionEntity> {
        return  foodConsumptionDao.getPendingHealthConnectDeletions()
    }
    suspend fun permanentlyDeleteConsumption(id:Long){
        foodConsumptionDao.permanentlyDeleteConsumption(id)
    }

    fun getTodayNutritionSummary(): Flow<DailyNutritionSummary> {
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        val startTime = today.atStartOfDay(zone).toInstant().toEpochMilli()
        val endTime = today.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()

        return foodConsumptionDao.getDailyNutritionSummary(startTime, endTime)
    }

    fun getNutritionSummaryForDate(date: LocalDate): Flow<DailyNutritionSummary>{
        val zone = ZoneId.systemDefault()
        val startTime = date.atStartOfDay(zone).toInstant().toEpochMilli()
        val endTime = date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()

        return foodConsumptionDao.getDailyNutritionSummary(startTime,endTime)
    }

    fun getConsumptionsForDate(date: LocalDate): Flow<List<FoodConsumptionEntity>> {
        val zone = ZoneId.systemDefault()
        val startTime = date.atStartOfDay(zone).toInstant().toEpochMilli()
        val endTime = date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()

        return foodConsumptionDao.getTodayConsumptions(startTime,endTime)
    }

    fun getTodayMicronutrientSummary(): Flow<DailyMicronutritionSummary>{
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now()
        val startTime = today.atStartOfDay(zone).toInstant().toEpochMilli()
        val endTime = today.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()

        return foodConsumptionDao.getDailyMicronutrientSummary(startTime,endTime)
    }

    fun getTodayConsumptions(): Flow<List<FoodConsumptionEntity>> {
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)

        val startTime = today.atStartOfDay(zone)
            .toInstant().toEpochMilli()

        val endTime = today.plusDays(1).atStartOfDay(zone)
            .toInstant().toEpochMilli()

        return foodConsumptionDao.getTodayConsumptions(startTime, endTime)
    }

    fun getConsumptionsForLastDays(days:Long): Flow<List<FoodConsumptionEntity>> {
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)

        val startTime = today.minusDays(days - 1).atStartOfDay(zone).toInstant().toEpochMilli()

        val endTime = today.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()

        return foodConsumptionDao.getTodayConsumptions(startTime,endTime)
    }

    fun getFoodConsumptionByMeal(startTime: Long, endTime:Long,mealType:String): Flow<List<FoodConsumptionEntity>>{
        return foodConsumptionDao.getConsumptionsByMeal(startTime,endTime,mealType)
    }

    suspend fun deleteFoodConsumption(id: Long){
        val food = foodConsumptionDao.getConsumptionsById(id) ?: return
        val recordId = food.healthConnectRecordId
        // No Health Connect record exists: delete locally.
        if(recordId.isNullOrBlank()){
            foodConsumptionDao.permanentlyDeleteConsumption(id)
            return
        }
        // Mark pending before attempting remote deletion.
        foodConsumptionDao.markFoodDeletePending(id)

        val deleted = healthConnectManager.deleteNutritionRecord(recordId)
        if(deleted){
            foodConsumptionDao.permanentlyDeleteConsumption(id)
        }
    }

    suspend fun retryPendingHealthConnectDeletions(){
        val pendingFoods = foodConsumptionDao.getPendingHealthConnectDeletions()
        pendingFoods.forEach { food ->
            val recordId = food.healthConnectRecordId ?: return@forEach
            val deleted = healthConnectManager.deleteNutritionRecord(recordId)
            if(deleted){
                foodConsumptionDao.permanentlyDeleteConsumption(food.id)
            }
        }
    }

}