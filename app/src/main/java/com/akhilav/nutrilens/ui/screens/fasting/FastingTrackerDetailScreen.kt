package com.akhilav.nutrilens.ui.screens.fasting

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Timelapse
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.akhilav.nutrilens.data.local.entity.FastingSessionEntity
import com.akhilav.nutrilens.viewmodels.fasting.FastingTrackerViewModel
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianValueFormatter
import com.patrykandpatrick.vico.compose.cartesian.data.lineSeries
import com.patrykandpatrick.vico.compose.cartesian.layer.LineCartesianLayer.LineProvider.Companion.series
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import kotlinx.coroutines.delay
import kotlin.collections.emptyList

@Composable
fun FastingTrackerDetailScreen(
    viewModel: FastingTrackerViewModel = hiltViewModel()
){
    val activeSession by viewModel.activeSession.collectAsStateWithLifecycle(initialValue = null)
    val allSessions by viewModel.allSessions.collectAsStateWithLifecycle(initialValue = emptyList())
    val completedSessions = allSessions.filter { it.endTime != null }
    val totalCompletedFasts = completedSessions.size
    val totalFastingSeconds = completedSessions.sumOf { ((it.endTime ?: it.startTime) - it.startTime).coerceAtLeast(0L) / 1000L }
    val averageFastingSeconds = if (totalCompletedFasts > 0) { totalFastingSeconds / totalCompletedFasts } else { 0L }
    val longestFastingSeconds = completedSessions.maxOfOrNull {
        ((it.endTime ?: it.startTime) - it.startTime).coerceAtLeast(0L) / 1000L } ?: 0L
    var currentTimeMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val totalFastingHours = totalFastingSeconds/3600L
    val averageFastingHours = averageFastingSeconds / 3600L
    val longestFastingHours = longestFastingSeconds / 3600L
    val sevenDaysAgo = System.currentTimeMillis() - (7L * 24 * 60 * 60 * 1000)

    val achievedTargetCount = completedSessions.count { session ->
        val durationSeconds =
            ((session.endTime ?: session.startTime) - session.startTime)
                .coerceAtLeast(0L) / 1000L

        durationSeconds >= session.targetHours * 3600L
    }
    val fastingSuccessRate = if (totalCompletedFasts > 0) {
        (achievedTargetCount * 100) / totalCompletedFasts
    } else { 0 }
    val weeklySessions = completedSessions.filter { session ->
        session.endTime != null && session.endTime >= sevenDaysAgo
    }

    val weeklyFastingSeconds = weeklySessions.sumOf { session ->
        ((session.endTime ?: session.startTime) - session.startTime)
            .coerceAtLeast(0L) / 1000L
    }

    val weeklyAverageSeconds = if (weeklySessions.isNotEmpty()) {
        weeklyFastingSeconds / weeklySessions.size
    } else {
        0L
    }

    val weeklyLongestSeconds = weeklySessions.maxOfOrNull { session ->
        ((session.endTime ?: session.startTime) - session.startTime)
            .coerceAtLeast(0L) / 1000L
    } ?: 0L

    val weeklyDailyHours = (6 downTo 0).map { daysAgo ->
        val calendar = java.util.Calendar.getInstance()
        calendar.add(java.util.Calendar.DAY_OF_YEAR, -daysAgo)

        val dayStart = calendar.apply {
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }.timeInMillis

        val dayEnd = dayStart + 24L * 60 * 60 * 1000

        val dailySeconds = weeklySessions.sumOf { session ->
            val start = maxOf(session.startTime, dayStart)
            val end = minOf(session.endTime ?: session.startTime, dayEnd)

            (end - start).coerceAtLeast(0L) / 1000L
        }

        dailySeconds / 3600f
    }
    val weeklyDayLabels = (6 downTo 0).map { daysAgo ->
        val calendar = java.util.Calendar.getInstance()
        calendar.add(java.util.Calendar.DAY_OF_YEAR, -daysAgo)

        java.text.SimpleDateFormat(
            "EEE",
            java.util.Locale.getDefault()
        ).format(calendar.time)
    }
    LaunchedEffect(activeSession?.startTime) {
        if (activeSession != null) {
            while (true) {
                currentTimeMillis = System.currentTimeMillis()
                delay(1000L)
            }
        }
    }

    val elapsedFastingSeconds = activeSession?.let { ((currentTimeMillis - it.startTime) / 1000L).coerceAtLeast(0L) } ?: 0L

    val activeTargetSeconds = (activeSession?.targetHours ?: 16) * 3600L
    val activeFastingProgress = (elapsedFastingSeconds.toFloat() / activeTargetSeconds.toFloat()).coerceIn(0f, 1f)
    val modelProducer = remember {
        CartesianChartModelProducer()
    }

    LaunchedEffect(weeklyDailyHours) {
        modelProducer.runTransaction {
            lineSeries {
                series(weeklyDailyHours)
            }
        }
    }


    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Understand your fasting journey",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        // Current Fasting Session
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Current Fasting Session",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Surface(
                            shape = RoundedCornerShape(50.dp),
                            color = if (activeSession != null) {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            }
                        ) {
                            Text(
                                text = if (activeSession != null) "ACTIVE" else "INACTIVE",
                                modifier = Modifier.padding(
                                    horizontal = 12.dp,
                                    vertical = 6.dp
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (activeSession != null) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }

                    if (activeSession != null) {
                        Text(
                            text = "You're currently fasting",
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            FastingInsightProgressRing(
                                progress = activeFastingProgress,
                                elapsedSeconds = elapsedFastingSeconds,
                                targetHours = activeSession!!.targetHours
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Target: ${activeSession!!.targetHours}h")

                            Text(
                                text = if (elapsedFastingSeconds >= activeTargetSeconds) {
                                    "Target reached!"
                                } else {
                                    "Remaining: ${(activeTargetSeconds - elapsedFastingSeconds) / 3600}h ${(activeTargetSeconds - elapsedFastingSeconds) % 3600 / 60}m"
                                }
                            )
                        }
                    } else {
                        Text(
                            text = "No active fast",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Start a fasting session to see your live progress here.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
        // Fasting Statistics
        item {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Your Fasting Statistics",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FastingStatCard(
                        title = "Completed Fasts",
                        value = if(totalCompletedFasts == 0) "0" else totalCompletedFasts.toString(),
                        icon = Icons.Outlined.CheckCircle,
                        modifier = Modifier.weight(1f)
                    )

                    FastingStatCard(
                        title = "Total Hours",
                        value = totalFastingHours.toString(),
                        icon = Icons.Outlined.Schedule,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FastingStatCard(
                        title = "Average Fast",
                        value = "${averageFastingHours}h",
                        icon = Icons.Outlined.Timelapse,
                        modifier = Modifier.weight(1f)
                    )

                    FastingStatCard(
                        title = "Longest Fast",
                        value = "${longestFastingHours}h",
                        icon = Icons.Outlined.EmojiEvents,
                        modifier = Modifier.weight(1f)
                    )
                }
                FastingStatCard(
                    title = "Target Success Rate",
                    value = "$fastingSuccessRate%",
                    icon = Icons.Outlined.EmojiEvents,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        // This Week
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "This Week",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text =  if (weeklySessions.isEmpty()) {
                            "No completed fasts this week yet"
                        } else {
                            "${weeklySessions.size} completed fasts"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    val weeklyTargetSeconds = weeklySessions.sumOf {
                        it.targetHours.toLong() * 3600L
                    }

                    val weeklyTargetProgress = if (weeklyTargetSeconds > 0L) {
                        (weeklyFastingSeconds.toFloat() / weeklyTargetSeconds.toFloat())
                            .coerceIn(0f, 1f)
                    } else {
                        0f
                    }
                    HorizontalDivider()
                    Text(
                        text = "Weekly Target Progress",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )

                    LinearProgressIndicator(
                        progress = { weeklyTargetProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                    )

                    Text(
                        text = "${(weeklyTargetProgress * 100).toInt()}% of planned fasting time",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    WeeklyFastingStatRow(
                        title = "Total fasting time",
                        value = "${weeklyFastingSeconds / 3600}h ${(weeklyFastingSeconds % 3600) / 60}m"
                    )

                    WeeklyFastingStatRow(
                        title = "Average fasting time",
                        value = "${weeklyAverageSeconds / 3600}h ${(weeklyAverageSeconds % 3600) / 60}m"
                    )

                    WeeklyFastingStatRow(
                        title = "Longest fast",
                        value = "${weeklyLongestSeconds / 3600}h ${(weeklyLongestSeconds % 3600) / 60}m"
                    )
                }
            }
        }
        // Weekly Fasting Trends
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Weekly Fasting Trend",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Daily fasting hours over the last 7 days",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    CartesianChartHost(
                        chart = rememberCartesianChart(
                            rememberLineCartesianLayer(),
                            startAxis = VerticalAxis.rememberStart(),
                            bottomAxis = HorizontalAxis.rememberBottom(
                                valueFormatter = CartesianValueFormatter { _, value, _ ->
                                    weeklyDayLabels.getOrNull(value.toInt()) ?: ""
                                }
                            )
                        ),
                        modelProducer = modelProducer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                    )
                }
            }
        }
        // Completed Fasts
        item {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Completed Fasts",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                if (completedSessions.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(
                            text = "No completed fasting sessions yet.",
                            modifier = Modifier.padding(20.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    completedSessions.take(10).forEach { session ->
                        FastingHistoryDetailCard(session = session)
                    }
                }
            }
        }
    }
}

@Composable
private fun FastingStatCard(
    title: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(10.dp)
                )
            }

            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun WeeklyFastingStatRow(
    title: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun FastingHistoryDetailCard(
    session: FastingSessionEntity
) {
    val durationSeconds = (
            (session.endTime ?: session.startTime) - session.startTime
            ).coerceAtLeast(0L) / 1000L

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${durationSeconds / 3600}h ${(durationSeconds % 3600) / 60}m",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Target: ${session.targetHours}h",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (durationSeconds >= session.targetHours * 3600L) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.EmojiEvents,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(18.dp)
                    )

                    Text(
                        text = "Target achieved",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.tertiary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Text(
                text = "Started: ${java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a", java.util.Locale.getDefault()).format(java.util.Date(session.startTime))}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = "Ended: ${java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a", java.util.Locale.getDefault()).format(java.util.Date(session.endTime ?: session.startTime))}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FastingInsightProgressRing(
    progress: Float,
    elapsedSeconds: Long,
    targetHours: Int
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 900),
        label = "fasting_progress"
    )
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val textColor = MaterialTheme.colorScheme.onSurface

    Box(
        modifier = Modifier.size(210.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 15.dp.toPx()

            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(
                    width = strokeWidth,
                    cap = StrokeCap.Round
                )
            )

            drawArc(
                color = primaryColor,
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                style = Stroke(
                    width = strokeWidth,
                    cap = StrokeCap.Round
                )
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "FASTING TIME",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = "${elapsedSeconds / 3600}h ${(elapsedSeconds % 3600) / 60}m",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = textColor
            )

            Text(
                text = "of ${targetHours}h target",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${(progress * 100).toInt()}% completed",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}