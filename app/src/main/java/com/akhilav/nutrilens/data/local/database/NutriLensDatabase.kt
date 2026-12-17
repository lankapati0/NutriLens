package com.akhilav.nutrilens.data.local.database

import android.util.Log
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.akhilav.nutrilens.data.local.dao.ActiveRunningSessionDao
import com.akhilav.nutrilens.data.local.dao.ActiveSleepSessionDao
import com.akhilav.nutrilens.data.local.dao.ActivityDao
import com.akhilav.nutrilens.data.local.dao.BodyCompositionDao
import com.akhilav.nutrilens.data.local.dao.FastingSessionDao
import com.akhilav.nutrilens.data.local.dao.FitnessGoalDao
import com.akhilav.nutrilens.data.local.dao.FoodConsumptionDao
import com.akhilav.nutrilens.data.local.dao.MealPlanDao
import com.akhilav.nutrilens.data.local.dao.ProductDao
import com.akhilav.nutrilens.data.local.dao.RunningDao
import com.akhilav.nutrilens.data.local.dao.ScanHistoryDao
import com.akhilav.nutrilens.data.local.dao.SleepDao
import com.akhilav.nutrilens.data.local.dao.UserProfileDao
import com.akhilav.nutrilens.data.local.dao.WaterIntakeDao
import com.akhilav.nutrilens.data.local.dao.WeightEntryDao
import com.akhilav.nutrilens.data.local.dao.WeightGoalDao
import com.akhilav.nutrilens.data.local.dao.WorkoutDao
import com.akhilav.nutrilens.data.local.entity.ActiveRunningSessionEntity
import com.akhilav.nutrilens.data.local.entity.ActiveSleepSessionEntity
import com.akhilav.nutrilens.data.local.entity.ActivityEntity
import com.akhilav.nutrilens.data.local.entity.BodyCompositionEntity
import com.akhilav.nutrilens.data.local.entity.FastingSessionEntity
import com.akhilav.nutrilens.data.local.entity.FitnessGoalEntity
import com.akhilav.nutrilens.data.local.entity.FoodConsumptionEntity
import com.akhilav.nutrilens.data.local.entity.MealPlanEntity
import com.akhilav.nutrilens.data.local.entity.ProductEntity
import com.akhilav.nutrilens.data.local.entity.RunningEntity
import com.akhilav.nutrilens.data.local.entity.ScanHistoryEntity
import com.akhilav.nutrilens.data.local.entity.SleepEntity
import com.akhilav.nutrilens.data.local.entity.UserProfileEntity
import com.akhilav.nutrilens.data.local.entity.WaterIntakeEntity
import com.akhilav.nutrilens.data.local.entity.WeightEntryEntity
import com.akhilav.nutrilens.data.local.entity.WeightGoalEntity
import com.akhilav.nutrilens.data.local.entity.WorkoutEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Database(
    entities = [ProductEntity::class, FoodConsumptionEntity::class, ScanHistoryEntity::class, MealPlanEntity::class,
        WaterIntakeEntity::class, UserProfileEntity::class, WeightEntryEntity::class,
        FastingSessionEntity::class, SleepEntity::class, WeightGoalEntity::class, FitnessGoalEntity::class,
        ActivityEntity::class, ActiveSleepSessionEntity::class, BodyCompositionEntity::class, RunningEntity::class,
        ActiveRunningSessionEntity::class, WorkoutEntity::class,
    ],
    version = 37,
    exportSchema = false
)
abstract class NutriLensDatabase : RoomDatabase(){
    abstract fun productDao(): ProductDao
    abstract fun foodConsumptionDao(): FoodConsumptionDao
    abstract fun scanHistoryDao(): ScanHistoryDao
    abstract fun mealPlanDao(): MealPlanDao
    abstract fun walterIntakeDao(): WaterIntakeDao
    abstract fun userProfileDao(): UserProfileDao
    abstract fun weightEntryDao(): WeightEntryDao
    abstract fun fastingSessionDao(): FastingSessionDao
    abstract fun sleepDao(): SleepDao
    abstract fun weightGoalDao(): WeightGoalDao
    abstract fun fitnessGoalDao(): FitnessGoalDao
    abstract fun activityDao(): ActivityDao
    abstract fun activeSleepSessionDao(): ActiveSleepSessionDao
    abstract fun bodyCompositionDao(): BodyCompositionDao
    abstract fun runningDao(): RunningDao
    abstract fun activeRunningSessionDao(): ActiveRunningSessionDao
    abstract fun workoutDao(): WorkoutDao
    suspend fun clearAllUserData(){
        withContext(Dispatchers.IO){
            try {
                Log.d("AccountCleanup", "Calling clearAllTables()")
                clearAllTables()
                Log.d("AccountCleanup", "clearAllTables() completed")
            } catch (e: Exception) {
                Log.e("AccountCleanup", "Room clearAllTables failed", e)
                throw e
            }
        }
    }

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS food_consumption (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        barcode TEXT,
                        productName TEXT NOT NULL,
                        quantityGrams REAL NOT NULL,
                        calories REAL,
                        protein REAL,
                        carbohydrates REAL,
                        fat REAL,
                        consumedAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE products ADD COLUMN categories TEXT"
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
            CREATE TABLE IF NOT EXISTS scan_history (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                barcode TEXT NOT NULL,
                productName TEXT,
                scannedAt INTEGER NOT NULL
            )
            """.trimIndent()
                )
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE products ADD COLUMN isFavorite INTEGER NOT NULL DEFAULT 0"
                )
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
            CREATE TABLE IF NOT EXISTS meal_plans (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                mealName TEXT NOT NULL,
                mealType TEXT NOT NULL,
                plannedDate TEXT NOT NULL
            )
        """.trimIndent())
            }
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
            CREATE TABLE meal_plans_new (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                mealName TEXT NOT NULL,
                mealType TEXT NOT NULL,
                plannedDate TEXT NOT NULL
            )
            """.trimIndent()
                )

                db.execSQL(
                    """
            INSERT INTO meal_plans_new (id, mealName, mealType, plannedDate)
            SELECT id, mealName, mealType, plannedDate
            FROM meal_plans
            """.trimIndent()
                )

                db.execSQL("DROP TABLE meal_plans")
                db.execSQL("ALTER TABLE meal_plans_new RENAME TO meal_plans")
            }
        }
        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
            CREATE TABLE IF NOT EXISTS water_intake (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                amountMl INTEGER NOT NULL,
                consumedAt INTEGER NOT NULL
            )
            """.trimIndent()
                )
            }
        }

        val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
            CREATE TABLE IF NOT EXISTS user_profile (
                id INTEGER NOT NULL PRIMARY KEY,
                displayName TEXT NOT NULL,
                dateOfBirth TEXT,
                heightCm REAL,
                weightKg REAL,
                profileImageUrl TEXT,
                measurementSystem TEXT NOT NULL
            )
            """.trimIndent()
                )
            }
        }
        val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user_profile ADD COLUMN bmrSex TEXT")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN activityLevel TEXT")
            }
        }
        val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE food_consumption ADD COLUMN mealType TEXT NOT NULL DEFAULT 'Other'"
                )
            }
        }
        val MIGRATION_11_12 = object : Migration(11, 12) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
            CREATE TABLE IF NOT EXISTS weight_entries (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                weightKg REAL NOT NULL,
                recordedAt INTEGER NOT NULL
            )
            """.trimIndent()
                )
            }
        }
        val MIGRATION_12_13 = object : Migration(12, 13) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE food_consumption ADD COLUMN vitaminA REAL")
                db.execSQL("ALTER TABLE food_consumption ADD COLUMN vitaminC REAL")
                db.execSQL("ALTER TABLE food_consumption ADD COLUMN vitaminD REAL")
                db.execSQL("ALTER TABLE food_consumption ADD COLUMN vitaminB12 REAL")
                db.execSQL("ALTER TABLE food_consumption ADD COLUMN calcium REAL")
                db.execSQL("ALTER TABLE food_consumption ADD COLUMN iron REAL")
                db.execSQL("ALTER TABLE food_consumption ADD COLUMN potassium REAL")
                db.execSQL("ALTER TABLE food_consumption ADD COLUMN magnesium REAL")
                db.execSQL("ALTER TABLE food_consumption ADD COLUMN zinc REAL")
            }
        }
        val MIGRATION_13_14 = object : Migration(13, 14) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE products ADD COLUMN vitaminA REAL")
                db.execSQL("ALTER TABLE products ADD COLUMN vitaminC REAL")
                db.execSQL("ALTER TABLE products ADD COLUMN vitaminD REAL")
                db.execSQL("ALTER TABLE products ADD COLUMN vitaminB12 REAL")
                db.execSQL("ALTER TABLE products ADD COLUMN calcium REAL")
                db.execSQL("ALTER TABLE products ADD COLUMN iron REAL")
                db.execSQL("ALTER TABLE products ADD COLUMN potassium REAL")
                db.execSQL("ALTER TABLE products ADD COLUMN magnesium REAL")
                db.execSQL("ALTER TABLE products ADD COLUMN zinc REAL")
            }
        }

        val MIGRATION_14_15 = object : Migration(14,15) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE products ADD COLUMN fatLevel TEXT")
                db.execSQL("ALTER TABLE products ADD COLUMN saturatedFatLevel TEXT")
                db.execSQL("ALTER TABLE products ADD COLUMN sugarLevel TEXT")
                db.execSQL("ALTER TABLE products ADD COLUMN saltLevel TEXT")

                db.execSQL("ALTER TABLE products ADD COLUMN additivesCount INTEGER")
                db.execSQL("ALTER TABLE products ADD COLUMN additivesTags TEXT")
                db.execSQL("ALTER TABLE products ADD COLUMN allergens TEXT")
                db.execSQL("ALTER TABLE products ADD COLUMN allergensTags TEXT")
                db.execSQL("ALTER TABLE products ADD COLUMN tracesTags TEXT")
                db.execSQL("ALTER TABLE products ADD COLUMN ingredientsAnalysisTags TEXT")
                db.execSQL("ALTER TABLE products ADD COLUMN labelsTags TEXT")
                db.execSQL("ALTER TABLE products ADD COLUMN ecoScoreGrade TEXT")
            }
        }
        val MIGRATION_15_16 = object : Migration(15, 16) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
            CREATE TABLE IF NOT EXISTS fasting_sessions (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                startTime INTEGER NOT NULL,
                endTime INTEGER,
                targetHours INTEGER NOT NULL
            )
            """.trimIndent()
                )
            }
        }
        val MIGRATION_16_17 = object : Migration(16, 17) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
            CREATE TABLE IF NOT EXISTS sleep_records (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                date TEXT NOT NULL,
                bedtime TEXT NOT NULL,
                wakeUpTime TEXT NOT NULL,
                totalSleepMinutes INTEGER NOT NULL,
                awakeMinutes INTEGER NOT NULL,
                remMinutes INTEGER NOT NULL,
                lightMinutes INTEGER NOT NULL,
                deepMinutes INTEGER NOT NULL,
                sleepScore INTEGER NOT NULL,
                sleepGoalMinutes INTEGER NOT NULL
            )
            """.trimIndent()
                )
            }
        }
        val MIGRATION_17_18 = object : Migration(17,18) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
            CREATE TABLE IF NOT EXISTS weight_goal (
                id INTEGER NOT NULL PRIMARY KEY,
                targetWeightKg REAL NOT NULL,
                updatedAt INTEGER NOT NULL
            )
            """.trimIndent()
                )
            }
        }
        val MIGRATION_18_19 = object : Migration(18, 19) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE weight_goal ADD COLUMN startingWeightKg REAL NOT NULL DEFAULT 0"
                )
                db.execSQL(
                            """UPDATE weight_goal
                    SET startingWeightKg = (SELECT weightKg FROM weight_entries ORDER BY recordedAt DESC LIMIT 1)
                    WHERE startingWeightKg = 0 AND EXISTS (SELECT 1 FROM weight_entries)
                    """.trimIndent())
            }
        }
        val MIGRATION_19_20 = object : Migration(19, 20) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
            CREATE TABLE IF NOT EXISTS fitness_goals (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                title TEXT NOT NULL,
                goalType TEXT NOT NULL,
                targetValue REAL NOT NULL,
                currentValue REAL NOT NULL DEFAULT 0.0,
                unit TEXT NOT NULL,
                startDate INTEGER NOT NULL,
                targetDate INTEGER NOT NULL,
                isCompleted INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
                )
            }
        }
        val MIGRATION_20_21 = object : Migration(20, 21) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE food_consumption ADD COLUMN categories TEXT"
                )
            }
        }
        val MIGRATION_21_22 = object : Migration(21, 22) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
            CREATE TABLE IF NOT EXISTS activity_history (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                activityType TEXT NOT NULL,
                durationMinutes INTEGER NOT NULL,
                steps INTEGER NOT NULL,
                distanceKm REAL NOT NULL,
                caloriesBurned REAL NOT NULL,
                date TEXT NOT NULL,
                notes TEXT,
                createdAt INTEGER NOT NULL
            )
            """.trimIndent()
                )
            }
        }

        val MIGRATION_22_23 = object : Migration(22, 23) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE user_profile ADD COLUMN gender TEXT"
                )

                db.execSQL(
                    "ALTER TABLE user_profile ADD COLUMN onboardingCompleted INTEGER NOT NULL DEFAULT 0"
                )
            }
        }

        val MIGRATION_23_24 = object : Migration(23, 24) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE sleep_records ADD COLUMN source TEXT NOT NULL DEFAULT 'MANUAL'"
                )

                db.execSQL(
                    "ALTER TABLE sleep_records ADD COLUMN healthConnectRecordId TEXT"
                )

                db.execSQL(
                    """
            CREATE UNIQUE INDEX IF NOT EXISTS index_sleep_records_healthConnectRecordId
            ON sleep_records(healthConnectRecordId)
            """
                )
            }
        }
        val MIGRATION_24_25 = object : Migration(24, 25) {
            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    "ALTER TABLE sleep_records ADD COLUMN unclassifiedSleepMinutes INTEGER NOT NULL DEFAULT 0"
                )

                db.execSQL(
                    "ALTER TABLE sleep_records ADD COLUMN hasSleepStageData INTEGER NOT NULL DEFAULT 1"
                )

                db.execSQL(
                    "ALTER TABLE sleep_records ADD COLUMN hasSleepScore INTEGER NOT NULL DEFAULT 1"
                )

                db.execSQL(
                    "ALTER TABLE sleep_records ADD COLUMN hasSleepGoal INTEGER NOT NULL DEFAULT 1"
                )
            }
        }
        val MIGRATION_25_26 = object : Migration(25, 26) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                       CREATE TABLE IF NOT EXISTS active_sleep_session (
                       id INTEGER NOT NULL PRIMARY KEY, startTime INTEGER NOT NULL, endTime INTEGER NOT NULL
            )
            """.trimIndent()
                )
            }
        }
        val MIGRATION_26_27 = object : Migration(26, 27) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    """
            ALTER TABLE sleep_records
            ADD COLUMN healthConnectSyncStatus TEXT NOT NULL
            DEFAULT 'NOT_SYNCED'
            """.trimIndent()
                )

                // Existing records already linked to Health Connect
                // should be marked as synced.
                database.execSQL(
                    """
            UPDATE sleep_records
            SET healthConnectSyncStatus = 'SYNCED'
            WHERE healthConnectRecordId IS NOT NULL
            """.trimIndent()
                )
            }
        }

        val MIGRATION_27_28 = object : Migration(27, 28) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
            ALTER TABLE weight_entries
            ADD COLUMN healthConnectRecordId TEXT DEFAULT NULL
            """.trimIndent()
                )

                db.execSQL(
                    """
            ALTER TABLE weight_entries
            ADD COLUMN source TEXT NOT NULL DEFAULT 'NUTRILENS'
            """.trimIndent()
                )
                db.execSQL(
                    """
    CREATE UNIQUE INDEX IF NOT EXISTS
    index_weight_entries_healthConnectRecordId
    ON weight_entries(healthConnectRecordId)
    """.trimIndent()
                )
            }
        }

        val MIGRATION_28_29 = object : Migration(28, 29) {

            override fun migrate(database: SupportSQLiteDatabase) {

                database.execSQL("""
            CREATE TABLE IF NOT EXISTS body_measurements (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                measurementType TEXT NOT NULL,
                value REAL NOT NULL,
                recordedAt INTEGER NOT NULL,
                healthConnectRecordId TEXT,
                source TEXT NOT NULL
            )
        """)

                database.execSQL("""
            CREATE UNIQUE INDEX IF NOT EXISTS
            index_body_measurements_healthConnectRecordId
            ON body_measurements (healthConnectRecordId)
        """)
            }
        }
        val MIGRATION_29_30 = object : Migration(29, 30) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""ALTER TABLE water_intake ADD COLUMN source TEXT NOT NULL DEFAULT 'MANUAL'""".trimIndent())
                db.execSQL("""ALTER TABLE water_intake ADD COLUMN healthConnectRecordId TEXT""".trimIndent())
                db.execSQL("""ALTER TABLE water_intake ADD COLUMN healthConnectSyncStatus TEXT NOT NULL DEFAULT 'NOT_SYNCED'
            """.trimIndent())
                db.execSQL("""CREATE UNIQUE INDEX IF NOT EXISTS index_water_intake_healthConnectRecordId 
                        ON water_intake(healthConnectRecordId)""".trimIndent())
            }
        }
        val MIGRATION_30_31 = object : Migration(30, 31) {
            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL("""ALTER TABLE food_consumption ADD COLUMN healthConnectRecordId TEXT""".trimIndent())

                db.execSQL("""ALTER TABLE food_consumption ADD COLUMN healthConnectSyncStatus TEXT NOT NULL DEFAULT
                         'NOT_TRACKED'""".trimIndent())

                db.execSQL("""CREATE UNIQUE INDEX IF NOT EXISTS index_food_consumption_healthConnectRecordId 
                        ON food_consumption(healthConnectRecordId)""".trimIndent())
            }
        }
        val MIGRATION_31_32 = object : Migration(31, 32) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""ALTER TABLE food_consumption
                                ADD COLUMN healthConnectClientRecordId TEXT NOT NULL DEFAULT ''""".trimIndent())
            }
        }
        val MIGRATION_32_33 = object : Migration(32, 33) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
            ALTER TABLE fitness_goals
            ADD COLUMN startingWeightKg REAL NOT NULL DEFAULT 0.0
            """.trimIndent()
                )
            }
        }

        val MIGRATION_33_34 = object : Migration(33, 34) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
            CREATE TABLE IF NOT EXISTS running_sessions (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                startTime INTEGER NOT NULL,
                endTime INTEGER NOT NULL,
                distanceMeters REAL NOT NULL,
                durationSeconds INTEGER NOT NULL,
                averagePaceSecondsPerKm REAL NOT NULL,
                caloriesBurned REAL NOT NULL,
                routePoints TEXT NOT NULL,
                createdAt INTEGER NOT NULL
            )
            """.trimIndent()
                )
            }
        }
        val MIGRATION_34_35 = object : Migration(34, 35) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
            CREATE TABLE IF NOT EXISTS active_running_session (
                id INTEGER NOT NULL PRIMARY KEY,
                startTimeMillis INTEGER NOT NULL,
                distanceMeters REAL NOT NULL,
                routePoints TEXT NOT NULL,
                isPaused INTEGER NOT NULL,
                pauseStartedAtMillis INTEGER,
                totalPausedMillis INTEGER NOT NULL
            )
            """.trimIndent()
                )
            }
        }
        val MIGRATION_35_36 = object : Migration(35, 36) {
            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    """
            ALTER TABLE running_sessions
            ADD COLUMN healthConnectSessionId TEXT
            """.trimIndent()
                )

                db.execSQL(
                    """
            CREATE UNIQUE INDEX IF NOT EXISTS
            index_running_sessions_healthConnectSessionId
            ON running_sessions(healthConnectSessionId)
            """.trimIndent()
                )
            }
        }
        val MIGRATION_36_37 = object : Migration(36, 37) {
            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    """
            CREATE TABLE IF NOT EXISTS workout_sessions (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                title TEXT NOT NULL,
                exerciseType INTEGER NOT NULL,
                startTime INTEGER NOT NULL,
                endTime INTEGER NOT NULL,
                caloriesBurned REAL,
                notes TEXT NOT NULL,
                source TEXT NOT NULL,
                healthConnectRecordId TEXT,
                createdAt INTEGER NOT NULL
            )
            """.trimIndent()
                )

                db.execSQL(
                    """
            CREATE UNIQUE INDEX IF NOT EXISTS
            index_workout_sessions_healthConnectRecordId
            ON workout_sessions(healthConnectRecordId)
            """.trimIndent()
                )
            }
        }

    }
}