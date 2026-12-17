package com.akhilav.nutrilens.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.akhilav.nutrilens.data.local.entity.ActiveRunningSessionEntity

@Dao
interface ActiveRunningSessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSession(session: ActiveRunningSessionEntity)

    @Query("SELECT * FROM active_running_session WHERE id = 1")
    suspend fun getActiveSession(): ActiveRunningSessionEntity?

    @Query("DELETE FROM active_running_session")
    suspend fun clearSession()
}