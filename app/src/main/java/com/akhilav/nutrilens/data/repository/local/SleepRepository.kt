package com.akhilav.nutrilens.data.repository.local

import com.akhilav.nutrilens.data.local.dao.SleepDao
import com.akhilav.nutrilens.data.local.entity.SleepEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SleepRepository @Inject constructor(
    private val sleepDao: SleepDao
) {
    fun getAllSleepRecords(): Flow<List<SleepEntity>>{
        return sleepDao.getAllSleepRecords()
    }
    suspend fun insertSleepRecord(sleep: SleepEntity): Long{
        return sleepDao.insertSleepRecord(sleep)
    }

    suspend fun updateSleepRecord(sleep: SleepEntity){
        sleepDao.updateSleepRecord(sleep)
    }
    suspend fun getSleepRecordByDate(date:String): List<SleepEntity> {
        return sleepDao.getSleepRecordByDate(date)
    }
    suspend fun deleteAllSleepRecords(){
        sleepDao.deleteAllSleepRecords()
    }
    suspend fun deleteSleepRecord(sleepId:Int){
        sleepDao.deleteSleepRecord(sleepId)
    }
    suspend fun getSleepRecordById(sleepId: Int): SleepEntity? {
        return sleepDao.getSleepRecordById(sleepId)
    }
    suspend fun getSleepRecordByHealthConnectId(recordId:String): SleepEntity?{
        return sleepDao.getSleepRecordByHealthConnectId(recordId)
    }
    suspend fun getPendingHealthConnectSyncRecords(): List<SleepEntity> {
        return sleepDao.getPendingHealthConnectSyncRecords()
    }


}