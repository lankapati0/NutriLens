package com.akhilav.nutrilens.utils

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Process
import android.provider.Settings
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
data class PhoneInactivityPeriod(val startTime:Long, val endTime:Long){
    val durationMinutes:Long get() = (endTime - startTime) / 60_000L
}
@Singleton
class PhoneSleepEstimateManager @Inject constructor(
    @ApplicationContext private val context: Context
){
    fun hasUsageAccess():Boolean {
        val appOpsManager = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager

        val mode = appOpsManager.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(),
            context.packageName)
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun getUsageAccessSettingsIntent(): Intent {
        return Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
    }

    fun getPhoneInactivityPeriods(startTime: Long,endTime: Long): List<PhoneInactivityPeriod> {
        if (!hasUsageAccess() || Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            return emptyList()
        }

        val usageStatsManager =
            context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager

        val events = usageStatsManager.queryEvents(startTime, endTime)
        val event = UsageEvents.Event()
        val periods = mutableListOf<PhoneInactivityPeriod>()
        var screenOffTime: Long? = null

        while (events.hasNextEvent()) {
            events.getNextEvent(event)

            when (event.eventType) {
                UsageEvents.Event.SCREEN_NON_INTERACTIVE -> {
                    screenOffTime = event.timeStamp
                }

                UsageEvents.Event.SCREEN_INTERACTIVE -> {
                    val offTime = screenOffTime

                    if (offTime != null && event.timeStamp > offTime) {
                        periods.add(
                            PhoneInactivityPeriod(
                                startTime = offTime,
                                endTime = event.timeStamp
                            )
                        )
                    }

                    screenOffTime = null
                }
            }
        }
        return periods
    }


    fun findPotentialSleepPeriod(
        startTime: Long, endTime: Long, minimumDurationMinutes: Long = 180): PhoneInactivityPeriod? {
        return getPhoneInactivityPeriods(startTime, endTime).filter { it.durationMinutes >= minimumDurationMinutes }
            .maxByOrNull { it.durationMinutes }
    }



}