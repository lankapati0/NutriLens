package com.akhilav.nutrilens.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.akhilav.nutrilens.data.local.entity.ActiveSleepSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ActiveSleepSessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun startSleepSession(session: ActiveSleepSessionEntity)

    @Query("SELECT * FROM active_sleep_session WHERE id = 1 LIMIT 1")
    fun getActiveSleepSession(): Flow<ActiveSleepSessionEntity?>

    @Query("DELETE FROM active_sleep_session WHERE id = 1")
    suspend fun clearActiveSleepSession()

    @Query("UPDATE active_sleep_session SET endTime = :endTime WHERE id = 1")
    suspend fun updateSleepEndTime(endTime:Long)
}