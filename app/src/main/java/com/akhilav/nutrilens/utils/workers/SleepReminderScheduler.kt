package com.akhilav.nutrilens.utils.workers

import android.content.Context
import android.util.Log
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequest
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.util.Calendar
import java.util.concurrent.TimeUnit

object SleepReminderScheduler {
    private fun workName(reminderType: String) =
        "daily_sleep_reminder_$reminderType"

    fun schedule(
        context: Context,
        reminderType: String,
        hour: Int,
        minute: Int
    ) {
        val now = Calendar.getInstance()

        val reminderTime = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)

            if (timeInMillis <= now.timeInMillis) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        val request = createRequest(
            reminderType,
            hour,
            minute,
            reminderTime.timeInMillis - now.timeInMillis
        )

        WorkManager.getInstance(context).enqueueUniqueWork(
            workName(reminderType),
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    fun cancel(context: Context, reminderType: String) {
        WorkManager.getInstance(context)
            .cancelUniqueWork(workName(reminderType))
    }

    fun scheduleNext(
        context: Context,
        reminderType: String,
        hour: Int,
        minute: Int
    ) {
        val nextReminder = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val delay = nextReminder.timeInMillis - System.currentTimeMillis()

        val request = createRequest(reminderType, hour, minute, delay)

        WorkManager.getInstance(context).enqueueUniqueWork(
            workName(reminderType),
            ExistingWorkPolicy.APPEND_OR_REPLACE,
            request
        )
    }

    private fun createRequest(
        reminderType: String,
        hour: Int,
        minute: Int,
        delay: Long
    ): OneTimeWorkRequest {

        val inputData = Data.Builder()
            .putString("reminderType", reminderType)
            .putInt("hour", hour)
            .putInt("minute", minute)
            .build()

        return OneTimeWorkRequestBuilder<SleepReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(inputData)
            .build()
    }
}