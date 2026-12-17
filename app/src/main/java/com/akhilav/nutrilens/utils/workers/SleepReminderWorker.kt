package com.akhilav.nutrilens.utils.workers

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.akhilav.nutrilens.utils.NotificationHelper

class SleepReminderWorker(context: Context,workerParams: WorkerParameters): Worker(context, workerParams){
    override fun doWork(): Result {

        val reminderType = inputData.getString("reminderType") ?: return Result.failure()

        val hour = inputData.getInt("hour", 22)
        val minute = inputData.getInt("minute", 0)

        when (reminderType) {
            "BEDTIME" -> {
                NotificationHelper.showNotification(
                    applicationContext,
                    title = "NutriLens Bedtime Reminder",
                    message = "It's time to prepare for sleep. Give yourself some rest!"
                )
            }

            "WAKE_UP" -> {
                NotificationHelper.showNotification(
                    applicationContext,
                    title = "NutriLens Wake-up Reminder",
                    message = "Good morning! Time to wake up and start your day."
                )
            }

            else -> return Result.failure()
        }

        SleepReminderScheduler.scheduleNext(
            applicationContext,
            reminderType,
            hour,
            minute
        )

        return Result.success()
    }
}