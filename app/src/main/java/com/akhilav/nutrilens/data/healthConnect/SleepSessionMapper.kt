package com.akhilav.nutrilens.data.healthConnect

import androidx.health.connect.client.records.SleepSessionRecord
import com.akhilav.nutrilens.data.local.entity.SleepEntity
import java.time.Duration
import java.time.ZoneId
import java.time.format.DateTimeFormatter


object SleepSessionMapper {
    private val zoneId = ZoneId.systemDefault()
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    private enum class StageKind(val priority: Int) {
        UNCLASSIFIED(1),
        LIGHT(2),
        REM(3),
        DEEP(4),
        AWAKE(5)
    }

    private data class StageInterval(
        val start: java.time.Instant,
        val end: java.time.Instant,
        val kind: StageKind
    )

    fun toEntity(record: SleepSessionRecord): SleepEntity {

        var awakeMillis = 0L
        var remMillis = 0L
        var lightMillis = 0L
        var deepMillis = 0L
        var unclassifiedMillis = 0L

        val hasStageData = record.stages.isNotEmpty()

        if (hasStageData) {

            // Keep only valid intervals inside the sleep session.
            val intervals = record.stages.mapNotNull { stage ->

                val start = maxOf(stage.startTime, record.startTime)
                val end = minOf(stage.endTime, record.endTime)

                if (!start.isBefore(end)) {
                    null
                } else {

                    val kind = when (stage.stage) {

                        SleepSessionRecord.STAGE_TYPE_AWAKE,
                        SleepSessionRecord.STAGE_TYPE_AWAKE_IN_BED,
                        SleepSessionRecord.STAGE_TYPE_OUT_OF_BED ->
                            StageKind.AWAKE

                        SleepSessionRecord.STAGE_TYPE_REM ->
                            StageKind.REM

                        SleepSessionRecord.STAGE_TYPE_LIGHT ->
                            StageKind.LIGHT

                        SleepSessionRecord.STAGE_TYPE_DEEP ->
                            StageKind.DEEP

                        SleepSessionRecord.STAGE_TYPE_SLEEPING,
                        SleepSessionRecord.STAGE_TYPE_UNKNOWN ->
                            StageKind.UNCLASSIFIED

                        else -> StageKind.UNCLASSIFIED
                    }

                    StageInterval(start, end, kind)
                }
            }

            // Split the timeline at every stage boundary.
            val boundaries = intervals
                .flatMap { listOf(it.start, it.end) }
                .distinct()
                .sorted()

            for (index in 0 until boundaries.lastIndex) {

                val segmentStart = boundaries[index]
                val segmentEnd = boundaries[index + 1]

                val activeStages = intervals.filter {
                    !it.start.isAfter(segmentStart) &&
                            !it.end.isBefore(segmentEnd)
                }

                // Count overlapping time only once.
                val selectedStage = activeStages.maxByOrNull {
                    it.kind.priority
                } ?: continue

                val durationMillis = Duration.between(
                    segmentStart,
                    segmentEnd
                ).toMillis()

                when (selectedStage.kind) {

                    StageKind.AWAKE ->
                        awakeMillis += durationMillis

                    StageKind.REM ->
                        remMillis += durationMillis

                    StageKind.LIGHT ->
                        lightMillis += durationMillis

                    StageKind.DEEP ->
                        deepMillis += durationMillis

                    StageKind.UNCLASSIFIED ->
                        unclassifiedMillis += durationMillis
                }
            }

        } else {

            // No stages: use the complete session as unclassified sleep.
            unclassifiedMillis = Duration.between(
                record.startTime,
                record.endTime
            ).toMillis().coerceAtLeast(0L)
        }

        // Convert accumulated milliseconds only once.
        val awakeMinutes = (awakeMillis / 60_000L).toInt()
        val remMinutes = (remMillis / 60_000L).toInt()
        val lightMinutes = (lightMillis / 60_000L).toInt()
        val deepMinutes = (deepMillis / 60_000L).toInt()
        val unclassifiedMinutes = (unclassifiedMillis / 60_000L).toInt()

        val totalSleepMinutes =
            remMinutes +
                    lightMinutes +
                    deepMinutes +
                    unclassifiedMinutes

        val startDateTime = record.startTime.atZone(zoneId)
        val endDateTime = record.endTime.atZone(zoneId)

        return SleepEntity(
            date = endDateTime.toLocalDate().toString(),

            bedtime = startDateTime.format(timeFormatter),
            wakeUpTime = endDateTime.format(timeFormatter),

            totalSleepMinutes = totalSleepMinutes,
            awakeMinutes = awakeMinutes,
            remMinutes = remMinutes,
            lightMinutes = lightMinutes,
            deepMinutes = deepMinutes,

            sleepScore = 0,
            sleepGoalMinutes = 0,

            source = "HEALTH_CONNECT",
            healthConnectRecordId = record.metadata.id,

            unclassifiedSleepMinutes = unclassifiedMinutes,
            hasSleepStageData = hasStageData,
            hasSleepScore = false,
            hasSleepGoal = false
        )
    }
}