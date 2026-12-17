package com.akhilav.nutrilens.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.akhilav.nutrilens.data.local.entity.WeightEntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WeightEntryDao {

    @Insert
    suspend fun insertWeight(entry: WeightEntryEntity): Long

    @Query("""SELECT * FROM weight_entries ORDER BY recordedAt DESC    """)
    fun getAllWeightEntries(): Flow<List<WeightEntryEntity>>

    @Query("""SELECT * FROM weight_entries ORDER BY recordedAt DESC, id DESC LIMIT 1""")
    fun getLatestWeight(): Flow<WeightEntryEntity?>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertHealthConnectWeight(entry: WeightEntryEntity): Long

    @Query(""" SELECT * FROM weight_entries WHERE healthConnectRecordId = :recordId LIMIT 1""")
    suspend fun getWeightByHealthConnectId(recordId: String): WeightEntryEntity?

    @Query(""" UPDATE weight_entries SET healthConnectRecordId = :recordId WHERE id = :weightId""")
    suspend fun updateHealthConnectRecordId(weightId: Long,recordId: String)

    @Query("""SELECT * FROM weight_entries ORDER BY recordedAt DESC, id DESC LIMIT 1""")
    suspend fun getLatestWeightOnce(): WeightEntryEntity?
}
