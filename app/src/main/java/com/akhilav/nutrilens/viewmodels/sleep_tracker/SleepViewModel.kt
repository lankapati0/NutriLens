package com.akhilav.nutrilens.viewmodels.sleep_tracker

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.health.connect.client.records.SleepSessionRecord
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.akhilav.nutrilens.data.healthConnect.SleepSessionMapper
import com.akhilav.nutrilens.data.local.datastore.NutritionPreferences
import com.akhilav.nutrilens.data.local.entity.ActiveSleepSessionEntity
import com.akhilav.nutrilens.data.local.entity.SleepEntity
import com.akhilav.nutrilens.data.repository.local.ActiveSleepSessionRepository
import com.akhilav.nutrilens.data.repository.local.SleepRepository
import com.akhilav.nutrilens.utils.PhoneInactivityPeriod
import com.akhilav.nutrilens.utils.PhoneSleepEstimateManager
import com.akhilav.nutrilens.utils.healthConnect.HealthConnectManager
import com.akhilav.nutrilens.utils.workers.SleepReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import javax.inject.Inject
@HiltViewModel
class SleepViewModel @Inject constructor(
    private val sleepRepository: SleepRepository,
    private val healthConnectManager: HealthConnectManager,
    private val activeSleepSessionRepository: ActiveSleepSessionRepository,
    private val phoneSleepEstimateManager: PhoneSleepEstimateManager,
    private val nutritionPreferences: NutritionPreferences,
    @ApplicationContext private val context: Context
): ViewModel(){
    val sleepRecords: StateFlow<List<SleepEntity>> =
        sleepRepository.getAllSleepRecords().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
    )
    val activeSleepSession = activeSleepSessionRepository.getActiveSleepSession().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null
    )

    val sleepBedtimeReminderEnabled =
        nutritionPreferences.sleepBedtimeReminderEnabled.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false
    )

    val sleepBedtimeReminderHour =
        nutritionPreferences.sleepBedtimeReminderHour.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = 22
    )
    val sleepBedtimeReminderMinute =
        nutritionPreferences.sleepBedtimeReminderMinute.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = 0
    )

    val sleepWakeupReminderMinute =
        nutritionPreferences.sleepWakeupReminderMinute.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = 0
    )
    val sleepWakeupReminderEnabled =
        nutritionPreferences.sleepWakeupReminderEnabled.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false
    )

    val sleepWakeupReminderHour =
        nutritionPreferences.sleepWakeupReminderHour.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = 7
    )

    private val _recentPhoneSleepEstimate =
        MutableStateFlow<PhoneInactivityPeriod?>(null)

    val recentPhoneSleepEstimate = _recentPhoneSleepEstimate.asStateFlow()
    fun addSleepRecord(sleep: SleepEntity){
        viewModelScope.launch {
            sleepRepository.insertSleepRecord(sleep)
        }
    }
    fun updateSleepRecord(sleep: SleepEntity){
        viewModelScope.launch {
            sleepRepository.updateSleepRecord(sleep)
        }
    }
    fun deleteSleepRecord(sleepId: Int) {
        viewModelScope.launch {
            val sleepRecord = sleepRepository.getSleepRecordById(sleepId)
                ?: return@launch

            // Delete from Health Connect only if NutriLens created it
            if (
                sleepRecord.source == "PHONE" &&
                sleepRecord.healthConnectRecordId != null
            ) {
                healthConnectManager.deleteSleepSession(
                    sleepRecord.healthConnectRecordId
                )
            }

            // Delete from local Room database
            sleepRepository.deleteSleepRecord(sleepId)
        }
    }

    fun deleteAllSleepRecord(){
        viewModelScope.launch { sleepRepository.deleteAllSleepRecords() }
    }

    suspend fun getSleepRecordByDate(date:String): List<SleepEntity> {
        return sleepRepository.getSleepRecordByDate(date)
    }

    suspend fun getSleepRecordByHealthConnectId(recordId:String): SleepEntity? {
        return sleepRepository.getSleepRecordByHealthConnectId(recordId)
    }

    suspend fun importHealthConnectSleep(record: SleepSessionRecord){
        val recordId = record.metadata.id
        val existingRecord = sleepRepository.getSleepRecordByHealthConnectId(recordId)
        val sleepEntity = SleepSessionMapper.toEntity(record)
        if(existingRecord == null){
            sleepRepository.insertSleepRecord(sleepEntity)
        } else {
            sleepRepository.updateSleepRecord(sleepEntity.copy(id = existingRecord.id))
        }
    }

    fun isHealthConnectAvailable(): Boolean {
        return healthConnectManager.isHealthConnectAvailable()
    }

    suspend fun hasHealthConnectSleepPermission():Boolean {
        return healthConnectManager.hasSleepPermission()
    }

    suspend fun hasHealthConnectSleepWritePermission():Boolean {
        return healthConnectManager.hasSleepWritePermission()
    }
    suspend fun writeHealthConnectSleep(startTime: Instant, endTime: Instant): String?{
        return healthConnectManager.writeSleepSession(startTime,endTime)
    }
    fun requestSleepPermissionActivityContract() = healthConnectManager.requestPermissionsActivityContract()

    val sleepPermissions get() = healthConnectManager.sleepPermissions
    val sleepWritePermissions get() = healthConnectManager.sleepWritePermissions
    suspend fun readHealthConnectSleep(startTime: Instant, endTime:Instant): List<SleepSessionRecord>{
        return healthConnectManager.readSleepSessions(startTime,endTime)
    }

    fun startSleep(){
        viewModelScope.launch {
            val existingSession = activeSleepSessionRepository.getActiveSleepSession().first()
            if(existingSession == null){
                activeSleepSessionRepository.startSleepSession(ActiveSleepSessionEntity(startTime = System.currentTimeMillis()))
            }
        }
    }

    fun wakeUp(){
        viewModelScope.launch {
            val session = activeSleepSessionRepository.getActiveSleepSession().first() ?: return@launch
            val wakeTime = System.currentTimeMillis()
            activeSleepSessionRepository.updateActiveSleepSession(wakeTime)
            val durationMinutes = ((wakeTime - session.startTime) / 60_000).toInt()
            if (durationMinutes <= 0) return@launch

            val zone = ZoneId.systemDefault()

            val bedtime = Instant.ofEpochMilli(session.startTime).atZone(zone)

            val wakeUp = Instant.ofEpochMilli(wakeTime).atZone(zone)
            val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
            val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

            val sleepRecord = SleepEntity(
                date = bedtime.format(dateFormatter),
                bedtime = bedtime.format(timeFormatter),
                wakeUpTime = wakeUp.format(timeFormatter),
                totalSleepMinutes = durationMinutes,
                awakeMinutes = 0,
                remMinutes = 0,
                lightMinutes = 0,
                deepMinutes = 0,
                sleepScore = 0,
                sleepGoalMinutes = 0,
                source = "PHONE",
                hasSleepStageData = false,
                hasSleepScore = false,
                hasSleepGoal = false
            )
            // Save locally first
            val roomId = sleepRepository.insertSleepRecord(sleepRecord).toInt()

            // Also save to Health Connect
            if (
                healthConnectManager.isHealthConnectAvailable() &&
                healthConnectManager.hasSleepWritePermission()
            ) {
                val startInstant = Instant.ofEpochMilli(session.startTime)
                val endInstant = Instant.ofEpochMilli(wakeTime)

                val healthConnectId = writeHealthConnectSleep(
                    startTime = startInstant,
                    endTime = endInstant
                )

                if (healthConnectId != null) {
                    sleepRepository.updateSleepRecord(
                        sleepRecord.copy(
                            id = roomId,
                            healthConnectRecordId = healthConnectId,
                            healthConnectSyncStatus = "SYNCED"
                        )
                    )
                } else {
                    sleepRepository.updateSleepRecord(
                        sleepRecord.copy(
                            id = roomId,
                            healthConnectSyncStatus = "FAILED"
                        )
                    )
                }
            }

            // Clear the active session
            activeSleepSessionRepository.clearActiveSleepSession()
        }
    }

    fun hasPhoneUsageAccess(): Boolean{
        return phoneSleepEstimateManager.hasUsageAccess()
    }

    fun getPhoneUsageAccessSettingsIntent(): Intent {
        return phoneSleepEstimateManager.getUsageAccessSettingsIntent()
    }
    fun findPotentialPhoneSleepPeriod(startTime: Long, endTime: Long): PhoneInactivityPeriod? {
        return phoneSleepEstimateManager.findPotentialSleepPeriod(startTime = startTime, endTime = endTime)
    }
    fun getRecentPhoneSleepEstimate(): PhoneInactivityPeriod? {
        val endTime = System.currentTimeMillis()
        val startTime = endTime - (24 * 60 * 60 * 1000L)

        return findPotentialPhoneSleepPeriod(startTime = startTime, endTime = endTime)
    }
    fun loadRecentPhoneSleepEstimate() {
        viewModelScope.launch {
            _recentPhoneSleepEstimate.value = withContext(Dispatchers.IO) {
                getRecentPhoneSleepEstimate()
            }
        }
    }

    fun setBedtimeReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            nutritionPreferences.saveSleepBedtimeReminderEnabled(enabled)

            if (enabled) {
                SleepReminderScheduler.schedule(
                    context = context,
                    reminderType = "BEDTIME",
                    hour = sleepBedtimeReminderHour.value,
                    minute = sleepBedtimeReminderMinute.value
                )
            } else {
                SleepReminderScheduler.cancel(
                    context = context,
                    reminderType = "BEDTIME"
                )
            }
        }
    }


    fun setWakeupReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            nutritionPreferences.saveSleepWakeupReminderEnabled(enabled)

            if (enabled) {
                SleepReminderScheduler.schedule(
                    context = context,
                    reminderType = "WAKE_UP",
                    hour = sleepWakeupReminderHour.value,
                    minute = sleepWakeupReminderMinute.value
                )
            } else {
                SleepReminderScheduler.cancel(
                    context = context,
                    reminderType = "WAKE_UP"
                )
            }
        }
    }


    fun setBedtimeReminderHour(hour: Int) {
        viewModelScope.launch {
            nutritionPreferences.saveSleepBedtimeReminderHour(hour)

            if (sleepBedtimeReminderEnabled.value) {
                SleepReminderScheduler.schedule(
                    context = context,
                    reminderType = "BEDTIME",
                    hour = hour,
                    minute = sleepBedtimeReminderMinute.value
                )
            }
        }
    }
    fun setBedtimeReminderMinute(minute: Int) {
        viewModelScope.launch {
            nutritionPreferences.saveSleepBedtimeReminderMinute(minute)

            if (sleepBedtimeReminderEnabled.value) {
                SleepReminderScheduler.schedule(
                    context = context,
                    reminderType = "BEDTIME",
                    hour = sleepBedtimeReminderHour.value,
                    minute = minute
                )
            }
        }
    }

    fun setWakeupReminderMinute(minute: Int) {
        viewModelScope.launch {
            nutritionPreferences.saveSleepWakeupReminderMinute(minute)

            if (sleepWakeupReminderEnabled.value) {
                SleepReminderScheduler.schedule(
                    context = context,
                    reminderType = "WAKE_UP",
                    hour = sleepWakeupReminderHour.value,
                    minute = minute
                )
            }
        }
    }
    fun setWakeupReminderHour(hour: Int) {
        viewModelScope.launch {
            nutritionPreferences.saveSleepWakeupReminderHour(hour)

            if (sleepWakeupReminderEnabled.value) {
                SleepReminderScheduler.schedule(
                    context = context,
                    reminderType = "WAKE_UP",
                    hour = hour,
                    minute = sleepWakeupReminderMinute.value
                )
            }
        }
    }

    fun syncPendingSleepRecords() {
        viewModelScope.launch {
            if (!healthConnectManager.isHealthConnectAvailable()) {
                return@launch
            }

            if (!healthConnectManager.hasSleepWritePermission()) {
                return@launch
            }

            val pendingRecords = sleepRepository.getPendingHealthConnectSyncRecords()

            val zone = ZoneId.systemDefault()

            pendingRecords.forEach { record ->
                try {
                    val sleepDate = LocalDate.parse(record.date)

                    val bedtime = LocalTime.parse(record.bedtime)
                    val wakeUpTime = LocalTime.parse(record.wakeUpTime)

                    val startDateTime = sleepDate.atTime(bedtime)

                    var endDateTime = sleepDate.atTime(wakeUpTime)

                    if (!endDateTime.isAfter(startDateTime)) {
                        endDateTime = endDateTime.plusDays(1)
                    }

                    val startTime = startDateTime.atZone(zone).toInstant()
                    val endTime = endDateTime.atZone(zone).toInstant()

                    val healthConnectId = writeHealthConnectSleep(startTime = startTime, endTime = endTime)

                    if (healthConnectId != null) {
                        sleepRepository.updateSleepRecord(
                            record.copy(healthConnectRecordId = healthConnectId, healthConnectSyncStatus = "SYNCED")
                        )
                    } else {
                        sleepRepository.updateSleepRecord(
                            record.copy(healthConnectSyncStatus = "FAILED")
                        )
                    }
                } catch (e: Exception) {
                    Log.e("SleepViewModel", "Failed to sync sleep record ${record.id}", e)

                    sleepRepository.updateSleepRecord(
                        record.copy(healthConnectSyncStatus = "FAILED")
                    )
                }
            }
        }
    }



}