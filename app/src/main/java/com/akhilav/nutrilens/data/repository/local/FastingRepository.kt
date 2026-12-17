package com.akhilav.nutrilens.data.repository.local

import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.HydrationRecord
import androidx.health.connect.client.records.NutritionRecord
import com.akhilav.nutrilens.data.local.dao.FastingSessionDao
import com.akhilav.nutrilens.data.local.entity.FastingSessionEntity
import com.akhilav.nutrilens.utils.healthConnect.HealthConnectManager
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class FastingRepository @Inject constructor(
    private val fastingSessionDao: FastingSessionDao,
    private val healthConnectManager: HealthConnectManager
){
    fun getActiveSession(): Flow<FastingSessionEntity?>{
        return fastingSessionDao.getActiveSession()
    }

    fun getAllSessions(): Flow<List<FastingSessionEntity>>{
        return fastingSessionDao.getAllSessions()
    }

    suspend fun startFast(targetHours:Int){
        fastingSessionDao.insertSession(
            FastingSessionEntity(startTime = System.currentTimeMillis(), targetHours=targetHours)
        )
    }

    suspend fun endFast(session: FastingSessionEntity){
        fastingSessionDao.updateSession(session.copy(endTime = System.currentTimeMillis()))
    }

    suspend fun getTodayNutritionRecord(): List<NutritionRecord> {
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)

        val startTime = today.atStartOfDay(zone).toInstant()
        val endTime = today.plusDays(1).atStartOfDay(zone).toInstant()
        return healthConnectManager.readNutritionRecords(startTime=startTime,endTime=endTime)
    }

    suspend fun getTodayNutritionInsights(): FastingNutritionInsights {
        val records = getTodayNutritionRecord().sortedBy { it.startTime }

        return FastingNutritionInsights(
            firstMealTime = records.firstOrNull()?.startTime,
            lastMealTime = records.lastOrNull()?.startTime,
            mealCount = records.size
        )
    }

    suspend fun getNutritionConnectionStatus(): NutritionConnectionStatus {
        if (!healthConnectManager.isHealthConnectAvailable()) {
            return NutritionConnectionStatus.UNAVAILABLE
        }

        val grantedPermissions = healthConnectManager.healthConnectClientPermissions()
        val nutritionReadPermission = HealthPermission.getReadPermission(NutritionRecord::class)

        return if(nutritionReadPermission in grantedPermissions){
            NutritionConnectionStatus.CONNECTED
        } else {
            NutritionConnectionStatus.PERMISSION_REQUIRED
        }

    }

}

data class FastingNutritionInsights(
    val firstMealTime: Instant?= null,
    val lastMealTime: Instant?= null,
    val mealCount: Int = 0
)

enum class NutritionConnectionStatus {
    CONNECTED, PERMISSION_REQUIRED, NO_RECORD, UNAVAILABLE
}