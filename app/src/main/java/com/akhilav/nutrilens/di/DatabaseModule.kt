package com.akhilav.nutrilens.di

import android.content.Context
import androidx.room.Room
import androidx.work.impl.Migration_15_16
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
import com.akhilav.nutrilens.data.local.database.NutriLensDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): NutriLensDatabase{
        return Room.databaseBuilder(context,
            NutriLensDatabase::class.java, "nutrilens_database")
            .addMigrations(NutriLensDatabase.MIGRATION_1_2, NutriLensDatabase.MIGRATION_2_3,
                NutriLensDatabase.MIGRATION_3_4, NutriLensDatabase.MIGRATION_4_5,
                NutriLensDatabase.MIGRATION_5_6, NutriLensDatabase.MIGRATION_6_7,
                NutriLensDatabase.MIGRATION_7_8, NutriLensDatabase.MIGRATION_8_9,
                NutriLensDatabase.MIGRATION_9_10,NutriLensDatabase.MIGRATION_10_11,
                NutriLensDatabase.MIGRATION_11_12, NutriLensDatabase.MIGRATION_12_13,
                NutriLensDatabase.MIGRATION_13_14, NutriLensDatabase.MIGRATION_14_15,
                NutriLensDatabase.MIGRATION_15_16, NutriLensDatabase.MIGRATION_16_17,
                NutriLensDatabase.MIGRATION_17_18, NutriLensDatabase.MIGRATION_18_19,
                NutriLensDatabase.MIGRATION_19_20, NutriLensDatabase.MIGRATION_20_21,
                NutriLensDatabase.MIGRATION_21_22, NutriLensDatabase.MIGRATION_22_23,
                NutriLensDatabase.MIGRATION_23_24,NutriLensDatabase.MIGRATION_24_25,
                NutriLensDatabase.MIGRATION_25_26, NutriLensDatabase.MIGRATION_26_27,
                NutriLensDatabase.MIGRATION_27_28, NutriLensDatabase.MIGRATION_28_29,
                NutriLensDatabase.MIGRATION_29_30, NutriLensDatabase.MIGRATION_30_31,
                NutriLensDatabase.MIGRATION_31_32, NutriLensDatabase.MIGRATION_32_33,
                NutriLensDatabase.MIGRATION_33_34, NutriLensDatabase.MIGRATION_34_35,
                NutriLensDatabase.MIGRATION_35_36, NutriLensDatabase.MIGRATION_36_37,
                )

            .build()
    }

    @Provides
    @Singleton
    fun provideProductDao(database: NutriLensDatabase): ProductDao {
        return database.productDao()
    }

    @Provides
    @Singleton
    fun provideScanHistoryDao(database: NutriLensDatabase): ScanHistoryDao {
        return database.scanHistoryDao()
    }

    @Provides
    @Singleton
    fun provideFoodConsumptionDao(database: NutriLensDatabase): FoodConsumptionDao = database.foodConsumptionDao()

    @Provides
    @Singleton
    fun provideMealPlanDao(database: NutriLensDatabase): MealPlanDao = database.mealPlanDao()

    @Provides
    @Singleton
    fun provideWaterIntakeDao(database: NutriLensDatabase): WaterIntakeDao = database.walterIntakeDao()

    @Provides
    @Singleton
    fun provideUserProfileDao(database: NutriLensDatabase): UserProfileDao = database.userProfileDao()

    @Provides
    @Singleton
    fun provideWeightEntryDao(database: NutriLensDatabase): WeightEntryDao = database.weightEntryDao()

    @Provides
    @Singleton
    fun provideFastingSessionDao(database: NutriLensDatabase): FastingSessionDao = database.fastingSessionDao()

    @Provides
    @Singleton
    fun provideSleepDao(database: NutriLensDatabase): SleepDao = database.sleepDao()

    @Provides
    @Singleton
    fun provideWeightGoalDao(database: NutriLensDatabase): WeightGoalDao = database.weightGoalDao()

    @Provides
    @Singleton
    fun provideFitnessGoalDao(database: NutriLensDatabase): FitnessGoalDao = database.fitnessGoalDao()

    @Provides
    @Singleton
    fun provideActivityDao(database: NutriLensDatabase): ActivityDao = database.activityDao()

    @Provides
    @Singleton
    fun provideActiveSleepSessionDao(database: NutriLensDatabase): ActiveSleepSessionDao = database.activeSleepSessionDao()

    @Provides
    @Singleton
    fun provideBodyCompositionDao(database: NutriLensDatabase): BodyCompositionDao = database.bodyCompositionDao()
    @Provides
    @Singleton
    fun provideRunningDao(database: NutriLensDatabase): RunningDao = database.runningDao()
    @Provides
    @Singleton
    fun provideActiveRunningSessionDao(database: NutriLensDatabase): ActiveRunningSessionDao = database.activeRunningSessionDao()

    @Provides
    @Singleton
    fun provideWorkoutDao(database: NutriLensDatabase): WorkoutDao = database.workoutDao()
}