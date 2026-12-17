package com.akhilav.nutrilens.utils.healthConnect

import android.content.Context
import android.health.connect.datatypes.MealType
import android.location.Location
import android.os.Build
import android.os.ext.SdkExtensions
import android.util.Log
import androidx.activity.result.contract.ActivityResultContract
import androidx.annotation.RequiresExtension
import androidx.datastore.preferences.core.Preferences
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.ActiveCaloriesBurnedRecord
import androidx.health.connect.client.records.ActivityIntensityRecord
import androidx.health.connect.client.records.BasalMetabolicRateRecord
import androidx.health.connect.client.records.BloodGlucoseRecord
import androidx.health.connect.client.records.BloodPressureRecord
import androidx.health.connect.client.records.BodyFatRecord
import androidx.health.connect.client.records.BodyTemperatureRecord
import androidx.health.connect.client.records.BodyWaterMassRecord
import androidx.health.connect.client.records.BoneMassRecord
import androidx.health.connect.client.records.DistanceRecord
import androidx.health.connect.client.records.ElevationGainedRecord
import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.FloorsClimbedRecord
import androidx.health.connect.client.records.HeartRateRecord
import androidx.health.connect.client.records.HeartRateVariabilityRmssdRecord
import androidx.health.connect.client.records.HeightRecord
import androidx.health.connect.client.records.HydrationRecord
import androidx.health.connect.client.records.LeanBodyMassRecord
import androidx.health.connect.client.records.MindfulnessSessionRecord
import androidx.health.connect.client.records.Record
import androidx.health.connect.client.records.NutritionRecord
import androidx.health.connect.client.records.OxygenSaturationRecord
import androidx.health.connect.client.records.RespiratoryRateRecord
import androidx.health.connect.client.records.RestingHeartRateRecord
import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.records.SpeedRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.records.TotalCaloriesBurnedRecord
import androidx.health.connect.client.records.Vo2MaxRecord
import androidx.health.connect.client.records.WeightRecord
import androidx.health.connect.client.records.metadata.Device
import androidx.health.connect.client.records.metadata.Metadata
import androidx.health.connect.client.request.ChangesTokenRequest
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.response.ChangesResponse
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import androidx.health.connect.client.time.TimeRangeFilter
import androidx.health.connect.client.units.Length
import androidx.health.connect.client.units.Mass
import androidx.health.connect.client.units.Power
import androidx.health.connect.client.units.Volume
import androidx.health.connect.client.units.grams
import androidx.health.connect.client.units.kilocalories
import com.akhilav.nutrilens.data.local.datastore.NutritionPreferences
import java.time.Instant
import java.time.ZoneId
import kotlin.collections.emptyList
import kotlin.reflect.KClass
import androidx.health.connect.client.changes.Change
import androidx.health.connect.client.records.ExerciseRoute

@Singleton
class HealthConnectManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val nutritionPreferences: NutritionPreferences
){
    val healthConnectClient by lazy { HealthConnectClient.getOrCreate(context) }
    val sleepPermissions: Set<String> = setOf(
        HealthPermission.getReadPermission(SleepSessionRecord::class)
    )
    val sleepWritePermissions:Set<String> = setOf(
        HealthPermission.getWritePermission(SleepSessionRecord::class)
    )

    val healthReadPermissions:Set<String> = setOf(
        // Weight and body measurements
        HealthPermission.getReadPermission(WeightRecord::class),
        HealthPermission.getReadPermission(HeightRecord::class),
        HealthPermission.getReadPermission(LeanBodyMassRecord::class),
        HealthPermission.getReadPermission(BodyWaterMassRecord::class),
        HealthPermission.getReadPermission(BoneMassRecord::class),
        HealthPermission.getReadPermission(BasalMetabolicRateRecord::class),

        // Activity
        HealthPermission.getReadPermission(StepsRecord::class),
        HealthPermission.getReadPermission(DistanceRecord::class),
        HealthPermission.getReadPermission(ExerciseSessionRecord::class),
        HealthPermission.getReadPermission(TotalCaloriesBurnedRecord::class),
        HealthPermission.getReadPermission(ActiveCaloriesBurnedRecord::class),

        // Body measurements
        HealthPermission.getReadPermission(BodyFatRecord::class),
        HealthPermission.getWritePermission(BasalMetabolicRateRecord::class),

        // Nutrition and hydration
        HealthPermission.getReadPermission(NutritionRecord::class),
        HealthPermission.getReadPermission(HydrationRecord::class),

        // Heart health
        HealthPermission.getReadPermission(HeartRateRecord::class),
        HealthPermission.getReadPermission(RestingHeartRateRecord::class),
        HealthPermission.getReadPermission(HeartRateVariabilityRmssdRecord::class),

        // Activity and fitness
        HealthPermission.getReadPermission(FloorsClimbedRecord::class),
        HealthPermission.getReadPermission(ElevationGainedRecord::class),
        HealthPermission.getReadPermission(SpeedRecord::class),
        HealthPermission.getReadPermission(Vo2MaxRecord::class),
        // Vitals for wellness and health reports
        HealthPermission.getReadPermission(BloodPressureRecord::class),
        HealthPermission.getReadPermission(BloodGlucoseRecord::class),
        HealthPermission.getReadPermission(OxygenSaturationRecord::class),
        HealthPermission.getReadPermission(RespiratoryRateRecord::class),
        HealthPermission.getReadPermission(BodyTemperatureRecord::class),

        // Wellness
        HealthPermission.getReadPermission(MindfulnessSessionRecord::class)
    )

    val healthWritePermissions:Set<String> = setOf(
        // Weight and body measurements
        HealthPermission.getWritePermission(WeightRecord::class),
        HealthPermission.getWritePermission(HeightRecord::class),
        HealthPermission.getWritePermission(BodyFatRecord::class),
        HealthPermission.getWritePermission(LeanBodyMassRecord::class),
        HealthPermission.getWritePermission(BodyWaterMassRecord::class),
        HealthPermission.getWritePermission(BoneMassRecord::class),

        // Nutrition and water tracking
        HealthPermission.getWritePermission(NutritionRecord::class),
        HealthPermission.getWritePermission(HydrationRecord::class),

        // Exercise sessions logged in NutriLens
        HealthPermission.getWritePermission(ExerciseSessionRecord::class),
        // Running distance
        HealthPermission.getWritePermission(DistanceRecord::class),
        HealthPermission.PERMISSION_WRITE_EXERCISE_ROUTE
        )
    val bodyCompositionReadPermissions: Set<String> = setOf(
        HealthPermission.getReadPermission(HeightRecord::class),
        HealthPermission.getReadPermission(BodyFatRecord::class),
        HealthPermission.getReadPermission(LeanBodyMassRecord::class),
        HealthPermission.getReadPermission(BodyWaterMassRecord::class),
        HealthPermission.getReadPermission(BoneMassRecord::class),
        HealthPermission.getReadPermission(BasalMetabolicRateRecord::class)
    )
    val bodyCompositionWritePermissions: Set<String> = setOf(
        HealthPermission.getWritePermission(HeightRecord::class),
        HealthPermission.getWritePermission(BodyFatRecord::class),
        HealthPermission.getWritePermission(LeanBodyMassRecord::class),
        HealthPermission.getWritePermission(BodyWaterMassRecord::class),
        HealthPermission.getWritePermission(BoneMassRecord::class),
        HealthPermission.getWritePermission(BasalMetabolicRateRecord::class)
    )

    val hydrationReadPermissions:Set<String> = setOf(
        HealthPermission.getReadPermission(HydrationRecord::class)
    )
    val hydrationWritePermissions:Set<String> = setOf(
        HealthPermission.getWritePermission(HydrationRecord::class)
    )
    suspend fun hasHydrationReadPermission(): Boolean {
        return hydrationReadPermissions.all {
            it in healthConnectClient.permissionController.getGrantedPermissions()
        }
    }
    suspend fun hasHydrationWritePermission(): Boolean{
        return hydrationWritePermissions.all {
            it in healthConnectClient.permissionController.getGrantedPermissions()
        }
    }

    suspend fun getGrantedHydrationPermissions():Set<String> {
        return healthConnectClient.permissionController.getGrantedPermissions()
            .intersect(hydrationReadPermissions + hydrationWritePermissions)
    }

    val allHealthPermissions: Set<String> = healthReadPermissions + healthWritePermissions
    val fitnessGoalReadPermissions: Set<String> = setOf(
        HealthPermission.getReadPermission(WeightRecord::class),
        HealthPermission.getReadPermission(StepsRecord::class),
        HealthPermission.getReadPermission(DistanceRecord::class),
        HealthPermission.getReadPermission(ExerciseSessionRecord::class),
        HealthPermission.getReadPermission(ActivityIntensityRecord::class)
    )

    fun isHealthConnectAvailable(): Boolean{
        val availability = HealthConnectClient.getSdkStatus(context)
        return availability == HealthConnectClient.SDK_AVAILABLE
    }
    fun isBodyCompositionHealthConnectSupported():Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE &&
                SdkExtensions.getExtensionVersion(
                    Build.VERSION_CODES.UPSIDE_DOWN_CAKE
                ) >= 7
    }
    suspend fun hasSleepPermission(): Boolean {
        return healthConnectClient.permissionController.getGrantedPermissions().containsAll(sleepPermissions)
    }
    suspend fun hasSleepWritePermission(): Boolean {
        return healthConnectClient.permissionController.getGrantedPermissions().containsAll(sleepWritePermissions)
    }

    suspend fun hasHealthReadPermissions():Boolean {
        return healthConnectClient.permissionController.getGrantedPermissions().containsAll(healthReadPermissions)
    }
    suspend fun getGrantedHealthReadPermissions(): Set<String> {
        return healthConnectClient.permissionController.getGrantedPermissions()
            .intersect(healthReadPermissions)
    }

    suspend fun getGrantedHealthWritePermissions(): Set<String> {
        return healthConnectClient.permissionController.getGrantedPermissions()
            .intersect(healthWritePermissions)
    }

    fun requestPermissionsActivityContract(): ActivityResultContract<Set<String>, Set<String>> {
        return PermissionController.createRequestPermissionResultContract()
    }

    suspend fun readSleepSessions(startTime: Instant, endTime: Instant): List<SleepSessionRecord> {
        if(!hasSleepPermission()){
            return emptyList()
        }

        val response = healthConnectClient.readRecords(
            ReadRecordsRequest(
                recordType = SleepSessionRecord::class,
                timeRangeFilter = TimeRangeFilter.between(startTime= startTime,endTime=endTime)
            )
        )
        return response.records
    }

    suspend fun writeSleepSession(
        startTime: Instant,
        endTime: Instant
    ): String? {
        if (!hasSleepWritePermission()) return null

        if (!endTime.isAfter(startTime)) return null

        return try {
            val response = healthConnectClient.insertRecords(
                listOf(
                    SleepSessionRecord(
                        startTime = startTime,
                        endTime = endTime,
                        startZoneOffset = ZoneId.systemDefault()
                            .rules.getOffset(startTime),
                        endZoneOffset = ZoneId.systemDefault()
                            .rules.getOffset(endTime),
                        metadata = Metadata.manualEntry(
                            device = Device(type = Device.TYPE_PHONE)
                        )
                    )
                )
            )
            response.recordIdsList.firstOrNull()
        } catch (e: Exception) {
            Log.e("HealthConnectManager", "Failed to write sleep session", e)
            null
        }
    }

    // Read Hydration Records
    suspend fun readHydrationRecords(startTime: Instant,endTime: Instant): List<HydrationRecord>{

        if (!hasHydrationReadPermission()) {
            return emptyList()
        }

        val allRecords = mutableListOf<HydrationRecord>()
        var pageToken: String? = null

        do{
            val response = healthConnectClient.readRecords(
                ReadRecordsRequest(
                    recordType = HydrationRecord::class,
                    timeRangeFilter = TimeRangeFilter.between(startTime,endTime),pageToken=pageToken
                )
            )
            allRecords.addAll(response.records)
            pageToken = response.pageToken
        }while(!pageToken.isNullOrBlank())
        return allRecords
    }
    // Write Hydration Record
    suspend fun writeHydrationRecord(amountMl: Int, consumedAtMillis: Long): String? {
        if (amountMl <= 0 || amountMl > 100_000) return null
        if (!hasHydrationWritePermission()) return null
        return try {
            val startTime = Instant.ofEpochMilli(consumedAtMillis)
            val endTime = startTime.plusMillis(1)
            val zoneOffset = ZoneId.systemDefault().rules.getOffset(startTime)

            val record = HydrationRecord(startTime,zoneOffset,endTime, endZoneOffset =zoneOffset,
                volume = Volume.liters(amountMl/1000.0),
                metadata = Metadata.manualEntry(device = Device(type = Device.TYPE_PHONE)))

            val response = healthConnectClient.insertRecords(listOf(record))
            response.recordIdsList.firstOrNull()
        }catch (e: Exception){
            Log.e("HealthConnectManager","Failed to write hydration record",e)
            null
        }
    }

        suspend fun deleteSleepSession(recordId:String): Boolean{
        return try {
            if(!hasSleepWritePermission()){
                return false
            }
            healthConnectClient.deleteRecords(SleepSessionRecord::class,
                recordIdsList = listOf(recordId),
                clientRecordIdsList = emptyList())
            true
        } catch (e: Exception){
            Log.e("HealthConnectManager", "Failed to delete sleep session", e)
            false
        }
    }

    suspend fun healthConnectClientPermissions(): Set<String>{
        return  healthConnectClient.permissionController.getGrantedPermissions()
    }

    //  Read Weight
    suspend fun readWeightRecords(startTime: Instant, endTime: Instant): List<WeightRecord>{
        val readPermission = HealthPermission.getReadPermission(WeightRecord::class)
        val grantedPermissions = healthConnectClient.permissionController.getGrantedPermissions()

        if(readPermission !in grantedPermissions){
            throw SecurityException("Weight read permission not granted")
        }
        val allRecords = mutableListOf<WeightRecord>()
        var pageToken: String? = null

        do{
            val response = healthConnectClient.readRecords(
                ReadRecordsRequest(
                    recordType = WeightRecord::class,
                    timeRangeFilter = TimeRangeFilter.between(startTime,endTime), pageToken= pageToken)
            )
            allRecords.addAll(response.records)
            pageToken = response.pageToken
        } while (!pageToken.isNullOrBlank())
        return allRecords
    }

    // Write weight operation
    suspend fun writeWeightRecord(weightKg:Double, recordedAtMillis: Long): String? {
        if (weightKg <= 0.0) return null

        val writePermission = HealthPermission.getWritePermission(WeightRecord::class)
        val grantedPermissions = healthConnectClient.permissionController.getGrantedPermissions()
        if (writePermission !in grantedPermissions) {
            throw SecurityException("Weight write permission not granted")
        }
        val recordTime = Instant.ofEpochMilli(recordedAtMillis)
        val zoneOffset = ZoneId.systemDefault().rules.getOffset(recordTime)
        val weightRecord = WeightRecord(weight= Mass.kilograms(weightKg), time=recordTime,
            zoneOffset = zoneOffset, metadata = Metadata.manualEntry(device =Device( Device.TYPE_PHONE)))

        val response = healthConnectClient.insertRecords(listOf(weightRecord))

        return response.recordIdsList.firstOrNull()
    }

    private suspend inline fun <reified T:Record> readBodyRecords(startTime: Instant, endTime: Instant): List<T>{
        val readPermission = HealthPermission.getReadPermission(T::class)
        val grantedPermission = healthConnectClient.permissionController.getGrantedPermissions()

        if(readPermission !in grantedPermission){
            throw SecurityException("Body measurement read permission not granted")
        }

        val allRecords = mutableListOf<T>()
        var pageToken: String? = null
        do{
            val response = healthConnectClient.readRecords(
                ReadRecordsRequest(
                    recordType = T::class,
                    timeRangeFilter = TimeRangeFilter.between(startTime, endTime),
                    pageToken = pageToken
                )
            )
            allRecords.addAll(response.records)
            pageToken = response.pageToken
        }while(!pageToken.isNullOrBlank())

        return allRecords
    }

    suspend fun readHeightRecords(startTime: Instant,endTime: Instant):
            List<HeightRecord> = readBodyRecords(startTime,endTime)

    suspend fun readBodyFatRecords(startTime: Instant,endTime: Instant)
                    : List<BodyFatRecord> = readBodyRecords(startTime,endTime)

    suspend fun readLeanBodyMassRecords(startTime: Instant,endTime: Instant):
            List<LeanBodyMassRecord> = readBodyRecords(startTime,endTime)

    suspend fun readBodyWaterMassRecords(startTime: Instant,endTime: Instant):
            List<BodyWaterMassRecord> = readBodyRecords(startTime,endTime)

    suspend fun readBoneMassRecords(startTime: Instant,endTime: Instant):
            List<BoneMassRecord> = readBodyRecords(startTime,endTime)

    suspend fun readBasalMetabolicRateRecords(startTime: Instant,endTime: Instant):
            List<BasalMetabolicRateRecord> = readBodyRecords(startTime,endTime)

    suspend fun writeHeightRecord(heightCm: Double, recordedAtMillis: Long): String? {
        if (heightCm <= 0 || heightCm > 300) return null
        val permission = HealthPermission.getWritePermission(HeightRecord::class)
        if (permission !in healthConnectClient.permissionController.getGrantedPermissions()) {
            throw SecurityException("Height write permission not granted")
        }
        val time = Instant.ofEpochMilli(recordedAtMillis)

        val record = HeightRecord(
            time = time,
            zoneOffset = ZoneId.systemDefault().rules.getOffset(time),
            height = Length.meters(heightCm / 100.0),
            metadata = Metadata.manualEntry(
                device = Device(type = Device.TYPE_PHONE)
            )
        )
        return healthConnectClient.insertRecords(listOf(record)).recordIdsList.firstOrNull()
    }


    // Write Body Fat
    @RequiresExtension(extension = Build.VERSION_CODES.UPSIDE_DOWN_CAKE, version = 7)
    suspend fun writeBodyFatRecord(bodyFatPercentage: Double, recordedAtMillis: Long): String?{
        if (bodyFatPercentage <= 0 || bodyFatPercentage > 100) return null
        val permission = HealthPermission.getWritePermission(BodyFatRecord::class)
        if (permission !in healthConnectClient.permissionController.getGrantedPermissions()) {
            throw SecurityException("Body fat write permission not granted")
        }

        val time = Instant.ofEpochMilli(recordedAtMillis)
        val record = BodyFatRecord(
            time = time,
            zoneOffset = ZoneId.systemDefault().rules.getOffset(time),
            percentage = androidx.health.connect.client.units.Percentage(bodyFatPercentage),
            metadata = Metadata.manualEntry(
                device = Device(type = Device.TYPE_PHONE)
            )
        )
        return healthConnectClient.insertRecords(listOf(record)).recordIdsList.firstOrNull()
    }

    // Write Lean Body Mass
    suspend fun writeLeanBodyMassRecord(massKg: Double, recordedAtMillis: Long): String? {
        if (massKg <= 0 || massKg > 1000) return null

        val permission = HealthPermission.getWritePermission(LeanBodyMassRecord::class)
        if (permission !in healthConnectClient.permissionController.getGrantedPermissions()) {
            throw SecurityException("Lean body mass write permission not granted")
        }

        val time = Instant.ofEpochMilli(recordedAtMillis)
        val record = LeanBodyMassRecord(
            time = time,
            zoneOffset = ZoneId.systemDefault().rules.getOffset(time),
            mass = Mass.kilograms(massKg),
            metadata = Metadata.manualEntry(
                device = Device(type = Device.TYPE_PHONE)
            )
        )

        return healthConnectClient.insertRecords(listOf(record)).recordIdsList.firstOrNull()
    }

    // Write Body Water Mass
    suspend fun writeBodyWaterMassRecord(massKg: Double, recordedAtMillis: Long):String?{
        if (massKg <= 0 || massKg > 1000) return null

        val permission = HealthPermission.getWritePermission(BodyWaterMassRecord::class)
        if (permission !in healthConnectClient.permissionController.getGrantedPermissions()) {
            throw SecurityException("Body water mass write permission not granted")
        }

        val time = Instant.ofEpochMilli(recordedAtMillis)
        val record = BodyWaterMassRecord(
            time = time,
            zoneOffset = ZoneId.systemDefault().rules.getOffset(time),
            mass = Mass.kilograms(massKg),
            metadata = Metadata.manualEntry(
                device = Device(type = Device.TYPE_PHONE)
            )
        )

        return healthConnectClient.insertRecords(listOf(record)).recordIdsList.firstOrNull()
    }

    // Write Bone Mass
    suspend fun writeBoneMassRecord(
        massKg: Double,
        recordedAtMillis: Long
    ): String? {
        if (massKg <= 0 || massKg > 1000) return null

        val permission = HealthPermission.getWritePermission(BoneMassRecord::class)
        if (permission !in healthConnectClient.permissionController.getGrantedPermissions()) {
            throw SecurityException("Bone mass write permission not granted")
        }

        val time = Instant.ofEpochMilli(recordedAtMillis)

        val record = BoneMassRecord(
            time = time,
            zoneOffset = ZoneId.systemDefault().rules.getOffset(time),
            mass = Mass.kilograms(massKg),
            metadata = Metadata.manualEntry(
                device = Device(type = Device.TYPE_PHONE)
            )
        )

        return healthConnectClient.insertRecords(listOf(record)).recordIdsList.firstOrNull()
    }

    // Write Basal Metabolic Rate
    suspend fun writeBasalMetabolicRateRecord(
        kcalPerDay: Double,
        recordedAtMillis: Long
    ): String? {
        if (kcalPerDay <= 0 || kcalPerDay > 10000) return null

        val permission =
            HealthPermission.getWritePermission(BasalMetabolicRateRecord::class)

        if (permission !in healthConnectClient.permissionController.getGrantedPermissions()) {
            throw SecurityException("BMR write permission not granted")
        }

        val time = Instant.ofEpochMilli(recordedAtMillis)

        val record = BasalMetabolicRateRecord(
            time = time,
            zoneOffset = ZoneId.systemDefault().rules.getOffset(time),
            basalMetabolicRate = Power.kilocaloriesPerDay(kcalPerDay),
            metadata = Metadata.manualEntry(
                device = Device(type = Device.TYPE_PHONE)
            )
        )

        return healthConnectClient.insertRecords(listOf(record))
            .recordIdsList.firstOrNull()
    }

    suspend fun getGrantedBodyCompositionPermissions(): Set<String> {
        return healthConnectClient.permissionController.getGrantedPermissions()
            .intersect(bodyCompositionReadPermissions + bodyCompositionWritePermissions)
    }

    suspend fun deleteHydrationRecord(recordId: String):Boolean {
        if (!hasHydrationWritePermission()) return false

        return try {
            healthConnectClient.deleteRecords(recordType = HydrationRecord::class, recordIdsList = listOf(recordId), clientRecordIdsList = emptyList())
            true
        }catch (e: Exception){
            Log.e("HealthConnectManager", "Failed to delete hydration record", e)
            false
        }
    }

    suspend fun readNutritionRecords(startTime: Instant,endTime: Instant): List<NutritionRecord>{
        val readPermission = HealthPermission.getReadPermission(
            NutritionRecord::class
        )

        val grantedPermissions =
            healthConnectClient.permissionController.getGrantedPermissions()

        if (readPermission !in grantedPermissions) {
            return emptyList()
        }
        return try {
            val allRecords = mutableListOf<NutritionRecord>()
            var pageToken: String? = null
            do{
                val records = healthConnectClient.readRecords(ReadRecordsRequest(
                    recordType = NutritionRecord::class,pageToken=pageToken,
                    timeRangeFilter = TimeRangeFilter.between(startTime,endTime)
                ))
                allRecords.addAll(records.records)
                pageToken = records.pageToken
            }while (!pageToken.isNullOrBlank())
            allRecords
        }catch (e: Exception){
            Log.e("HealthConnectManager", "Failed to read nutrition records", e)
            emptyList()
        }
    }

    suspend fun writeNutritionRecords(name:String, calories:Double?, protein:Double?, carbohydrates: Double?,
                                      fat: Double?,consumedAtMillis:Long, mealType:String,
                                      clientRecordId: String): String?{
        val writePermission = HealthPermission.getWritePermission(NutritionRecord::class)
        val grantedPermissions = healthConnectClient.permissionController.getGrantedPermissions()
        if (writePermission !in grantedPermissions) {
            return null
        }
        return try {
            val startTime = Instant.ofEpochMilli(consumedAtMillis)
            val endTime = startTime.plusMillis(1)
            val zoneOffset = ZoneId.systemDefault().rules.getOffset(startTime)
            val healthConnectMealType = when(mealType.trim().lowercase()){
                "breakfast" -> MealType.MEAL_TYPE_BREAKFAST
                "lunch" -> MealType.MEAL_TYPE_LUNCH
                "dinner" -> MealType.MEAL_TYPE_DINNER
                "snacks", "snack" -> MealType.MEAL_TYPE_SNACK
                else -> MealType.MEAL_TYPE_UNKNOWN
            }
            val record = NutritionRecord(
                startTime,zoneOffset,endTime, zoneOffset,name=name, mealType = healthConnectMealType,
                energy =calories?.takeIf { it.isFinite() && it >=0 }?.kilocalories,
                protein=protein?.takeIf { it.isFinite() && it >=0 }?.grams,
                totalCarbohydrate = carbohydrates?.takeIf { it.isFinite() && it>=0 }?.grams,
                totalFat = fat?.takeIf { it.isFinite() && it>=0 }?.grams,
                metadata = Metadata.manualEntry(device = Device(type = Device.TYPE_PHONE),
                    clientRecordId = clientRecordId, clientRecordVersion = 1
                )
            )
            val response = healthConnectClient.insertRecords(
                listOf(record)
            )
            response.recordIdsList.firstOrNull()
        }catch (e: Exception){
            Log.e("HealthConnectManager", "Failed to write nutrition record", e)
            null
        }
    }

    suspend fun writeRunningSession(runId:Long, startTimeMillis:Long,endTimeMillis:Long,
                                    distanceMeters:Double, locations:List<Location>): String?{
        if (endTimeMillis <= startTimeMillis || distanceMeters <= 0.0) {
            return null
        }
        return try{
            val grantedPermissions =
                healthConnectClient.permissionController.getGrantedPermissions()

            val sessionPermission = HealthPermission.getWritePermission(ExerciseSessionRecord::class)

            val distancePermission =
                HealthPermission.getWritePermission(DistanceRecord::class)

            if (sessionPermission !in grantedPermissions) {
                Log.w("HealthConnectManager", "Exercise session permission not granted")
                return null
            }
            if (distancePermission !in grantedPermissions) {
                Log.w("HealthConnectManager", "Distance write permission not granted")
                return null
            }
            val startTime = Instant.ofEpochMilli(startTimeMillis)
            val endTime = Instant.ofEpochMilli(endTimeMillis)

            val zoneId = ZoneId.systemDefault()
            val startOffset = zoneId.rules.getOffset(startTime)
            val endOffset = zoneId.rules.getOffset(endTime)

            // Build GPS route only when route permission is granted.
            val exerciseRoute = if (
                HealthPermission.PERMISSION_WRITE_EXERCISE_ROUTE in grantedPermissions
            ) {
                val routeLocations = locations.filter {
                        it.time >= startTimeMillis &&
                                it.time < endTimeMillis
                    }
                    .sortedBy { it.time }
                    .map { location ->
                        ExerciseRoute.Location(
                            time = Instant.ofEpochMilli(location.time),
                            latitude = location.latitude,
                            longitude = location.longitude,
                            horizontalAccuracy = if (location.hasAccuracy()) {
                                Length.meters(location.accuracy.toDouble())
                            } else null
                        )
                    }

                if (routeLocations.size >= 2) {
                    ExerciseRoute(routeLocations)
                } else {
                    null
                }
            } else {
                null
            }

            val records = mutableListOf<Record>()
            records.add(
                ExerciseSessionRecord(
                    startTime = startTime,
                    startZoneOffset = startOffset,
                    endTime = endTime,
                    endZoneOffset = endOffset,
                    exerciseType = ExerciseSessionRecord.EXERCISE_TYPE_RUNNING,
                    title = "NutriLens Running Session",
                    exerciseRoute = exerciseRoute,
                    metadata = Metadata.manualEntry(
                        device = Device(type = Device.TYPE_PHONE),
                        clientRecordId = "nutrilens_running_session_$runId"
                    )
                )
            )

            // Add distance separately so Fitness Goals can read it.
            records.add(
                DistanceRecord(
                    startTime = startTime,
                    startZoneOffset = startOffset,
                    endTime = endTime,
                    endZoneOffset = endOffset,
                    distance = Length.meters(distanceMeters),
                    metadata = Metadata.manualEntry(
                        device = Device(type = Device.TYPE_PHONE),
                        clientRecordId = "nutrilens_running_distance_$runId"
                    )
                )
            )

            val response = healthConnectClient.insertRecords(records)

            response.recordIdsList.firstOrNull()
        } catch (e: Exception){
            Log.e("HealthConnectManager", "Failed to write running session", e)
            null
        }
    }
    suspend fun deleteRunningSession(
        sessionId: String,
        runId: Long
    ): Boolean {
        return try {
            val grantedPermissions =
                healthConnectClient.permissionController.getGrantedPermissions()

            val sessionPermission =
                HealthPermission.getWritePermission(ExerciseSessionRecord::class)

            val distancePermission =
                HealthPermission.getWritePermission(DistanceRecord::class)

            if (
                sessionPermission !in grantedPermissions ||
                distancePermission !in grantedPermissions
            ) {
                Log.w(
                    "HealthConnectManager",
                    "Running session delete permissions not granted"
                )
                return false
            }

            // Delete the exercise session using its actual Health Connect ID.
            healthConnectClient.deleteRecords(
                recordType = ExerciseSessionRecord::class,
                recordIdsList = listOf(sessionId),
                clientRecordIdsList = emptyList()
            )

            // Delete the associated distance record using its client record ID.
            healthConnectClient.deleteRecords(
                recordType = DistanceRecord::class,
                recordIdsList = emptyList(),
                clientRecordIdsList = listOf("nutrilens_running_distance_$runId")
            )

            true

        } catch (e: Exception) {
            Log.e(
                "HealthConnectManager",
                "Failed to delete running session from Health Connect",
                e
            )
            false
        }
    }

    suspend fun writeWorkoutSession(workoutId: Long, startTimeMillis: Long, endTimeMillis: Long, exerciseType: Int, title: String): String? {

        if (endTimeMillis <= startTimeMillis) {
            return null
        }

        return try {
            val grantedPermissions = healthConnectClient.permissionController.getGrantedPermissions()

            val sessionPermission = HealthPermission.getWritePermission(ExerciseSessionRecord::class)

            if (sessionPermission !in grantedPermissions) {
                Log.w("HealthConnectManager", "Exercise session write permission not granted")
                return null
            }

            val startTime = Instant.ofEpochMilli(startTimeMillis)
            val endTime = Instant.ofEpochMilli(endTimeMillis)

            val zoneId = ZoneId.systemDefault()

            val record = ExerciseSessionRecord(
                startTime = startTime,
                startZoneOffset = zoneId.rules.getOffset(startTime),
                endTime = endTime,
                endZoneOffset = zoneId.rules.getOffset(endTime),
                exerciseType = exerciseType,
                title = title,
                metadata = Metadata.manualEntry(
                    device = Device(type = Device.TYPE_PHONE),
                    clientRecordId = "nutrilens_workout_$workoutId"
                )
            )
            val existingRecords = healthConnectClient.readRecords(
                ReadRecordsRequest(
                    recordType = ExerciseSessionRecord::class,
                    timeRangeFilter = TimeRangeFilter.between(
                        startTime.minusSeconds(60),
                        endTime.plusSeconds(60)
                    )
                )
            )

            val existingRecord = existingRecords.records.firstOrNull {
                it.metadata.clientRecordId == "nutrilens_workout_$workoutId"
            }

            if (existingRecord != null) {
                return existingRecord.metadata.id
            }

            val response = healthConnectClient.insertRecords(
                listOf(record)
            )

            response.recordIdsList.firstOrNull()

        } catch (e: Exception) {
            Log.e("HealthConnectManager", "Failed to write workout session", e)
            null
        }
    }

    suspend fun deleteNutritionRecord(recordId: String): Boolean {
        val deletePermission = HealthPermission.getWritePermission(NutritionRecord::class)
        val grantedPermissions =
            healthConnectClient.permissionController.getGrantedPermissions()

        if (deletePermission !in grantedPermissions) {
            return false
        }
        return try {
            healthConnectClient.deleteRecords(NutritionRecord::class, listOf(recordId),
                emptyList())
            true
        }catch (e: Exception){
            Log.e("HealthConnectManager", "Failed to delete nutrition record", e)
            false
        }
    }

    suspend fun readStepsRecords(startTime: Instant,endTime:Instant):List<StepsRecord> {
        val permission = HealthPermission.getReadPermission(StepsRecord::class)
        val grantedPermissions = healthConnectClient.permissionController.getGrantedPermissions()

        if (permission !in grantedPermissions) {
            return emptyList()
        }

        return try {
            val allRecords = mutableListOf<StepsRecord>()
            var pageTokens: String? = null
            do{
                val response = healthConnectClient.readRecords(
                    ReadRecordsRequest(
                        recordType = StepsRecord::class,
                        timeRangeFilter = TimeRangeFilter.between(startTime, endTime),
                        pageToken = pageTokens
                    )
                )
                allRecords.addAll(response.records)
                pageTokens = response.pageToken
            }while(!pageTokens.isNullOrBlank())
            allRecords
        }catch (e: Exception){
            Log.e("HealthConnectManager","Failed to read steps records",e)
            emptyList()
        }
    }

    suspend fun readDistanceRecords(startTime: Instant,endTime: Instant): List<DistanceRecord> {
        val permission = HealthPermission.getReadPermission(DistanceRecord::class)
        val grantedPermissions = healthConnectClient.permissionController.getGrantedPermissions()

        if (permission !in grantedPermissions) {
            return emptyList()
        }
        return try{
            val allRecords = mutableListOf<DistanceRecord>()
            var pageToken:String? = null
            do{
                val response = healthConnectClient.readRecords(
                    ReadRecordsRequest(
                        recordType = DistanceRecord::class,
                        timeRangeFilter = TimeRangeFilter.between(startTime,endTime),
                        pageToken=pageToken
                    )
                )
                allRecords.addAll(response.records)
                pageToken = response.pageToken
            }while(!pageToken.isNullOrBlank())
            allRecords
        }catch (e: Exception){
            Log.e("HealthConnectManager", "Failed to read distance records", e)
            emptyList()
        }
    }

    suspend fun readExerciseSessions(startTime: Instant,endTime: Instant): List<ExerciseSessionRecord> {
        val permission = HealthPermission.getReadPermission(ExerciseSessionRecord::class)
        val grantedPermissions = healthConnectClient.permissionController.getGrantedPermissions()

        if (permission !in grantedPermissions) {
            return emptyList()
        }

        return try {
            val allRecords = mutableListOf<ExerciseSessionRecord>()
            var pageToken:String? = null
            do{
                val response = healthConnectClient.readRecords(
                    ReadRecordsRequest(
                        recordType = ExerciseSessionRecord::class,
                        timeRangeFilter = TimeRangeFilter.between(startTime, endTime),
                        pageToken=pageToken
                    )
                )
                allRecords.addAll(response.records)
                pageToken = response.pageToken
            }while(!pageToken.isNullOrBlank())
            allRecords
        }catch (e: Exception){
            Log.e("HealthConnectManager", "Failed to read exercise sessions", e)
            emptyList()
        }
    }


    suspend fun readActivityIntensityRecords(
        startTime: Instant,
        endTime: Instant
    ): List<ActivityIntensityRecord> {

        val permission = HealthPermission.getReadPermission(
            ActivityIntensityRecord::class
        )

        val grantedPermissions =
            healthConnectClient.permissionController.getGrantedPermissions()

        if (permission !in grantedPermissions) {
            return emptyList()
        }

        return try {
            val allRecords = mutableListOf<ActivityIntensityRecord>()
            var pageToken: String? = null

            do {
                val response = healthConnectClient.readRecords(
                    ReadRecordsRequest(recordType = ActivityIntensityRecord::class, timeRangeFilter = TimeRangeFilter.between(
                            startTime,endTime),
                        pageToken = pageToken
                    )
                )

                allRecords.addAll(response.records)
                pageToken = response.pageToken

            } while (!pageToken.isNullOrEmpty())
            allRecords

        } catch (e: Exception) {
            Log.e("HealthConnectManager", "Failed to read activity intensity records", e)
            emptyList()
        }
    }


    suspend fun getFitnessGoalChangesToken(recordType: KClass<out Record>):String {
        return healthConnectClient.getChangesToken(ChangesTokenRequest(recordTypes = setOf(recordType)))
    }

    suspend fun saveFitnessGoalChangesToken(key: Preferences.Key<String>,token:String){
        nutritionPreferences.saveFitnessGoalChangesToken(key,token)
    }

    suspend fun getFitnessGoalChangesToken(key: Preferences.Key<String>):String? {
        return nutritionPreferences.getFitnessGoalChangesToken(key = key)
    }

    suspend fun readFitnessGoalChanges(changesToken:String): ChangesResponse {
        return healthConnectClient.getChanges(changesToken)
    }

    suspend fun updateFitnessGoalChangesToken(key: Preferences.Key<String>,changesResponse: ChangesResponse){
        saveFitnessGoalChangesToken(key, changesResponse.nextChangesToken)
    }
    suspend fun readAllFitnessGoalChanges(initialToken:String): Pair<List<Change>, String>{
        val allChanges = mutableListOf<Change>()
        var currentToken = initialToken
        do{
            val response = readFitnessGoalChanges(currentToken)
            if (response.changesTokenExpired) {
                throw IllegalStateException("Fitness goal changes token expired")
            }
            allChanges.addAll(response.changes)
            currentToken = response.nextChangesToken
        } while (response.hasMore)
        return Pair(allChanges,currentToken)
    }

    suspend fun getOrCreateFitnessGoalChangesToken(recordType: KClass<out Record>, key: Preferences.Key<String>): String {
        val savedToken = getFitnessGoalChangesToken(key)

        if (savedToken != null) {
            return savedToken
        }

        return healthConnectClient.getChangesToken(
            ChangesTokenRequest(recordTypes = setOf<KClass<out Record>>(recordType))
        )
    }

    suspend fun resetFitnessGoalChangesToken(recordType: KClass<out Record>, key: Preferences.Key<String>): String {
        return healthConnectClient.getChangesToken(
            ChangesTokenRequest(recordTypes = setOf<KClass<out Record>>(recordType))
        )
    }

    suspend fun readFitnessGoalRecords(recordType: KClass<*>, startTime: Instant,endTime: Instant):List<Record>{
        return when(recordType){
            ExerciseSessionRecord::class -> readExerciseSessions(startTime,endTime)
            StepsRecord::class -> readStepsRecords(startTime,endTime)
            DistanceRecord::class -> readDistanceRecords(startTime,endTime)
            ActivityIntensityRecord::class -> readActivityIntensityRecords(startTime,endTime)
            else -> emptyList()
        }
    }



}