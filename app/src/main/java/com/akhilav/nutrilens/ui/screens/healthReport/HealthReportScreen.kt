package com.akhilav.nutrilens.ui.screens.healthReport

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.remote.creation.dsl.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.akhilav.nutrilens.viewmodels.micro_nutrient.MicronutrientViewModel
import com.akhilav.nutrilens.viewmodels.sleep_tracker.SleepViewModel
import com.akhilav.nutrilens.viewmodels.watertracker.WaterTrackerViewModel
import com.akhilav.nutrilens.viewmodels.weightEntry.WeightViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun HealthReportScreen(){
    var selectedPeriod by remember { mutableStateOf("This Week") }

    val nutritionViewModel: MicronutrientViewModel = hiltViewModel()
    val weightViewModel: WeightViewModel = hiltViewModel()
    val waterViewModel: WaterTrackerViewModel = hiltViewModel()
    val sleepViewModel: SleepViewModel = hiltViewModel()

    val todayNutrition by nutritionViewModel.todayNutrition.collectAsStateWithLifecycle()
    val weeklyNutritionTrend by nutritionViewModel.weeklyNutritionTrends.collectAsStateWithLifecycle()
    val weightHistory by weightViewModel.weightHistory.collectAsStateWithLifecycle()
    val latestWeight by weightViewModel.latestWeight.collectAsStateWithLifecycle()
    val weeklyWeightRecords = weightHistory
        .groupBy { record ->
            java.time.Instant.ofEpochMilli(record.recordedAt)
                .atZone(java.time.ZoneId.systemDefault())
                .toLocalDate()
        }
        .map { (_, records) ->
            records.maxByOrNull { it.recordedAt }!!
        }
        .sortedBy { it.recordedAt }
        .takeLast(7)
    val weightGoal by weightViewModel.weightGoal.collectAsStateWithLifecycle()

    val todayTotalWater by waterViewModel.todayTotalWater.collectAsStateWithLifecycle()
    val dailyWaterTarget by waterViewModel.dailyWaterTarget.collectAsStateWithLifecycle()
    val weeklyWaterIntake by waterViewModel.weeklyWaterIntake.collectAsStateWithLifecycle()
    val weeklyWaterDailyTotals = weeklyWaterIntake.groupBy {
        Instant.ofEpochMilli(it.consumedAt).atZone(ZoneId.systemDefault()).toLocalDate()
    }.mapValues { (_,entries) -> entries.sumOf { it.amountMl }}
    val waterChartData = (6 downTo 0).map { daysAgo ->
        val date = LocalDate.now().minusDays(daysAgo.toLong())
        date to (weeklyWaterDailyTotals[date] ?: 0)
    }

    val sleepRecords by sleepViewModel.sleepRecords.collectAsStateWithLifecycle()
    val latestSleep = sleepRecords.maxByOrNull { it.date }
    val weeklySleepRecords = sleepRecords.sortedBy { it.date }.takeLast(7)

    val progressColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Health Report Title
        item {
            Text(
                text = "Your Health Reports",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Track your health progress and understand your trends.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        // Filter Chips of time
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("This Week", "This Month", "3 Months").forEach { period ->
                    FilterChip(
                        selected = selectedPeriod == period,
                        onClick = {
                            selectedPeriod = period
                        },
                        label = {
                            Text(period)
                        }
                    )
                }
            }
        }
        // Health Overview
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Health Overview",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Your health journey at a glance",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Selected Period",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Text(
                                text = selectedPeriod,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Icon(
                            imageVector = Icons.Default.MonitorHeart,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }
            }
        }
        // Nutrition Report
        item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    var selectedNutritionDayIndex by remember { mutableStateOf<Int?>(null) }
                    val selectedNutritionRecord = selectedNutritionDayIndex?.let { index ->
                        weeklyNutritionTrend.getOrNull(index)
                    }
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Nutrition Report",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )

                            Icon(
                                imageVector = Icons.Default.Restaurant,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }

                        Text(
                            text = "Today's nutrition intake",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        AnimatedVisibility(
                            visible = selectedNutritionRecord != null,
                            enter = fadeIn() + slideInVertically(
                                initialOffsetY = { it / 2 }
                            ),
                            exit = fadeOut() + slideOutVertically(
                                targetOffsetY = { it / 2 }
                            )
                        ) {
                            selectedNutritionRecord?.let { record ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 8.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Nutrition Details",
                                                modifier = Modifier.weight(1f),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )

                                            IconButton(
                                                onClick = {
                                                    selectedNutritionDayIndex = null
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Close,
                                                    contentDescription = "Close"
                                                )
                                            }
                                        }

                                        Text(text = "Date: ${record.date}")
                                        Text(text = "Calories: ${record.calories.toInt()} kcal")
                                        Text(text = "Protein: ${record.protein} g")
                                        Text(text = "Carbs: ${record.carbohydrates} g")
                                        Text(text = "Fat: ${record.fat} g")
                                    }
                                }
                            }
                        }
                        // Legends
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Calories",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Text(
                                    text = todayNutrition.calories?.toInt()?.toString() ?: "--",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = "kcal",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Protein: ${todayNutrition.protein ?: "--"} g"
                                )

                                Text(
                                    text = "Carbs: ${todayNutrition.carbohydrates ?: "--"} g"
                                )

                                Text(
                                    text = "Fat: ${todayNutrition.fat ?: "--"} g"
                                )
                            }
                        }


                            HorizontalDivider()

                            Text(
                                text = "Weekly Nutrition Trends",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )

                            Text(
                                text = "Track your daily nutrition over the last 7 days",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            val lineColors = listOf(
                                Color(0xFFFF9800), // Calories
                                Color(0xFF2196F3), // Protein
                                Color(0xFF4CAF50), // Carbs
                                Color(0xFFE91E63)  // Fat
                            )
                        val gridLineColor = MaterialTheme.colorScheme.outlineVariant
                        val animatedNutritionChartProgress = remember { Animatable(0f) }
                        var selectedMacroIndex by remember { mutableStateOf<Int?>(null) }
                        val proteinValue = todayNutrition.protein ?: 0.0
                        val carbsValue = todayNutrition.carbohydrates ?: 0.0
                        val fatValue = todayNutrition.fat ?: 0.0

                        // Calories contributed by each macro
                        val proteinCalories = proteinValue * 4
                        val carbsCalories = carbsValue * 4
                        val fatCalories = fatValue * 9

                        val totalMacroCalories =
                            proteinCalories + carbsCalories + fatCalories

                        val proteinPercentage =
                            if (totalMacroCalories > 0) proteinCalories / totalMacroCalories else 0.0

                        val carbsPercentage =
                            if (totalMacroCalories > 0) carbsCalories / totalMacroCalories else 0.0

                        val fatPercentage =
                            if (totalMacroCalories > 0) fatCalories / totalMacroCalories else 0.0

                        val animatedMacroProgress = remember { Animatable(0f) }


                        LaunchedEffect(weeklyNutritionTrend) {
                            animatedNutritionChartProgress.animateTo(
                                targetValue = 1f,
                                animationSpec = tween(1200)
                            )
                        }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(240.dp)
                            ) {
                                Canvas(
                                    modifier = Modifier.fillMaxWidth().height(200.dp).pointerInput(weeklyNutritionTrend) {
                                        detectTapGestures { offset ->
                                            if (weeklyNutritionTrend.isNotEmpty()) {
                                                val index = if (weeklyNutritionTrend.size == 1) {
                                                    0
                                                } else {
                                                    (
                                                            (offset.x - 12.dp.toPx()) /
                                                                    ((size.width - 24.dp.toPx()) /
                                                                            (weeklyNutritionTrend.size - 1))
                                                            ).roundToInt()
                                                        .coerceIn(0, weeklyNutritionTrend.lastIndex)
                                                }

                                                selectedNutritionDayIndex = index
                                            }
                                        }
                                    }
                                ) {
                                    val chartValues = listOf(
                                        weeklyNutritionTrend.map { it.calories },
                                        weeklyNutritionTrend.map { it.protein },
                                        weeklyNutritionTrend.map { it.carbohydrates },
                                        weeklyNutritionTrend.map { it.fat }
                                    )

                                    val maxValue = chartValues
                                        .flatten()
                                        .maxOrNull()
                                        ?.coerceAtLeast(1.0) ?: 1.0

                                    val chartWidth = size.width
                                    val chartHeight = size.height

                                    val horizontalPadding = 12.dp.toPx()
                                    val verticalPadding = 16.dp.toPx()

                                    val drawableWidth = chartWidth - (horizontalPadding * 2)
                                    val drawableHeight = chartHeight - (verticalPadding * 2)

                                    val xStep = if (weeklyNutritionTrend.size > 1) {
                                        drawableWidth / (weeklyNutritionTrend.size - 1)
                                    } else { 0f }
                                    for (i in 0..4) {
                                        val y = verticalPadding +
                                                (drawableHeight * i / 4)

                                        drawLine(
                                            color = gridLineColor,
                                            start = Offset(horizontalPadding, y),
                                            end = Offset(chartWidth - horizontalPadding, y),
                                            strokeWidth = 1.dp.toPx()
                                        )
                                    }
                                    chartValues.forEachIndexed { index, values ->

                                        if (values.size > 1) {

                                            val points = values.mapIndexed { pointIndex, value ->

                                                val x = horizontalPadding + (xStep * pointIndex)

                                                val seriesMax = values.maxOrNull()
                                                    ?.coerceAtLeast(1.0) ?: 1.0

                                                val y = verticalPadding +
                                                        drawableHeight -
                                                        ((value / seriesMax) * drawableHeight).toFloat() *
                                                        animatedNutritionChartProgress.value
                                                Offset(x, y)
                                            }

                                            val path = Path().apply {
                                                moveTo(points.first().x, points.first().y)

                                                for (i in 1 until points.size) {
                                                    val previous = points[i - 1]
                                                    val current = points[i]

                                                    val controlX = (previous.x + current.x) / 2

                                                    cubicTo(
                                                        controlX, previous.y,
                                                        controlX, current.y,
                                                        current.x, current.y
                                                    )
                                                }
                                            }

                                            drawPath(
                                                path = path,
                                                color = lineColors[index],
                                                style = Stroke(
                                                    width = 3.dp.toPx(),
                                                    cap = StrokeCap.Round
                                                )
                                            )
                                        }
                                    }
                                    chartValues.forEachIndexed { index, values ->

                                        values.forEachIndexed { pointIndex, value ->

                                            val x = horizontalPadding + (xStep * pointIndex)

                                            val seriesMax = values.maxOrNull()
                                                ?.coerceAtLeast(1.0) ?: 1.0

                                            val y = verticalPadding +
                                                    drawableHeight -
                                                    ((value / seriesMax) * drawableHeight).toFloat() *
                                                    animatedNutritionChartProgress.value

                                            drawCircle(
                                                color = lineColors[index],
                                                radius = 4.dp.toPx(),
                                                center = Offset(x, y)
                                            )
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .align(Alignment.BottomCenter)
                                        .padding(horizontal = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    weeklyNutritionTrend.forEach { trend ->
                                        Text(
                                            text = trend.date.dayOfWeek
                                                .getDisplayName(
                                                    TextStyle.SHORT,
                                                    Locale.getDefault()
                                                ),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val labels = listOf("Calories", "Protein", "Carbs", "Fat")

                            labels.forEachIndexed { index, label ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .background(lineColors[index], CircleShape)
                                    )

                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                        }

                        HorizontalDivider()


                        Text(
                            text = "Macro Composition",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            text = "Today's calorie distribution",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        LaunchedEffect(proteinPercentage, carbsPercentage, fatPercentage) {
                            animatedMacroProgress.snapTo(0f)
                            animatedMacroProgress.animateTo(
                                targetValue = 1f,
                                animationSpec = tween(1200)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(240.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(
                                modifier = Modifier
                                    .size(190.dp)
                                    .pointerInput(
                                        proteinPercentage,
                                        carbsPercentage,
                                        fatPercentage
                                    ) {
                                        detectTapGestures { offset ->

                                            val centerX = size.width / 2f
                                            val centerY = size.height / 2f

                                            val dx = offset.x - centerX
                                            val dy = offset.y - centerY

                                            val distance = kotlin.math.sqrt(dx * dx + dy * dy)

                                            val outerRadius = minOf(size.width, size.height) / 2f
                                            val innerRadius = outerRadius - 28.dp.toPx()

                                            if (distance in innerRadius..outerRadius) {

                                                var angle = Math.toDegrees(
                                                    kotlin.math.atan2(dy, dx).toDouble()
                                                ).toFloat() + 90f

                                                if (angle < 0f) angle += 360f

                                                val proteinAngle =
                                                    (proteinPercentage * 360).toFloat()

                                                val carbsAngle =
                                                    (carbsPercentage * 360).toFloat()

                                                selectedMacroIndex = when {
                                                    angle < proteinAngle -> 0
                                                    angle < proteinAngle + carbsAngle -> 1
                                                    else -> 2
                                                }
                                            }
                                        }
                                    }
                            ) {
                                val macroColors = listOf(
                                    Color(0xFF2196F3), // Protein
                                    Color(0xFF4CAF50), // Carbs
                                    Color(0xFFE91E63)  // Fat
                                )

                                val percentages = listOf(
                                    proteinPercentage,
                                    carbsPercentage,
                                    fatPercentage
                                )

                                var startAngle = -90f

                                percentages.forEachIndexed { index, percentage ->

                                    val sweepAngle =
                                        (percentage * 360).toFloat() *
                                                animatedMacroProgress.value

                                    drawArc(
                                        color = macroColors[index],
                                        startAngle = startAngle,
                                        sweepAngle = sweepAngle,
                                        useCenter = false,
                                        style = Stroke(
                                            width = 28.dp.toPx(),
                                            cap = StrokeCap.Butt
                                        )
                                    )

                                    startAngle += sweepAngle
                                }
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = todayNutrition.calories?.toInt()?.toString() ?: "--",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = "kcal",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Selected macro details
                        AnimatedVisibility(
                            visible = selectedMacroIndex != null,
                            enter = fadeIn() + slideInVertically(
                                initialOffsetY = { it / 2 }
                            ),
                            exit = fadeOut() + slideOutVertically(
                                targetOffsetY = { it / 2 }
                            )
                        ) {
                            val macroName = when (selectedMacroIndex) {
                                0 -> "Protein"
                                1 -> "Carbs"
                                2 -> "Fat"
                                else -> ""
                            }

                            val macroValue = when (selectedMacroIndex) {
                                0 -> proteinValue
                                1 -> carbsValue
                                2 -> fatValue
                                else -> 0.0
                            }

                            val macroPercentage = when (selectedMacroIndex) {
                                0 -> proteinPercentage
                                1 -> carbsPercentage
                                2 -> fatPercentage
                                else -> 0.0
                            }

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 8.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "$macroName Details",
                                            modifier = Modifier.weight(1f),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )

                                        IconButton(
                                            onClick = {
                                                selectedMacroIndex = null
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Close"
                                            )
                                        }
                                    }

                                    Text(
                                        text = "Amount: ${"%.1f".format(macroValue)} g"
                                    )

                                    Text(
                                        text = "Composition: ${"%.1f".format(macroPercentage * 100)}%"
                                    )
                                }
                            }
                        }

// Macro legend
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            MacroLegendItem(
                                label = "Protein",
                                value = proteinValue,
                                percentage = proteinPercentage,
                                color = Color(0xFF2196F3)
                            )

                            MacroLegendItem(
                                label = "Carbs",
                                value = carbsValue,
                                percentage = carbsPercentage,
                                color = Color(0xFF4CAF50)
                            )

                            MacroLegendItem(
                                label = "Fat",
                                value = fatValue,
                                percentage = fatPercentage,
                                color = Color(0xFFE91E63)
                            )
                        }

                    }
                }

        }
        // Weekly Calorie Trend chart
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Weekly Calorie Trend",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Your daily calorie intake over the last 7 days",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (weeklyNutritionTrend.isEmpty()) {
                        Text(
                            text = "No nutrition data available yet.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        val chartColor = MaterialTheme.colorScheme.primary
                        var selectedCalorieIndex by remember {
                            mutableStateOf<Int?>(null)
                        }

                        val animatedCalorieChartProgress = remember {
                            Animatable(0f)
                        }

                        LaunchedEffect(weeklyNutritionTrend) {
                            animatedCalorieChartProgress.animateTo(
                                targetValue = 1f,
                                animationSpec = tween(1200)
                            )
                        }
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp) .pointerInput(weeklyNutritionTrend) {
                                    detectTapGestures { offset ->
                                        val index = if (weeklyNutritionTrend.size == 1) {
                                            0
                                        } else {
                                            (offset.x / (size.width / (weeklyNutritionTrend.size - 1)))
                                                .roundToInt()
                                                .coerceIn(0, weeklyNutritionTrend.lastIndex)
                                        }

                                        selectedCalorieIndex = index
                                    }
                                }
                        ) {
                            val values = weeklyNutritionTrend.map { it.calories }
                            val maxCalories = (values.maxOrNull() ?: 1.0)
                                .coerceAtLeast(1.0)

                            val points = values.mapIndexed { index, value ->
                                Offset(
                                    x = if (values.size == 1) {
                                        size.width / 2f
                                    } else {
                                        index * size.width / (values.size - 1)
                                    },
                                    y = size.height -
                                            (value / maxCalories).toFloat() *
                                            (size.height * 0.85f) * animatedCalorieChartProgress.value       )
                            }

                            for (index in 0 until points.size - 1) {
                                drawLine(
                                    color = chartColor,
                                    start = points[index],
                                    end = points[index + 1],
                                    strokeWidth = 4.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }

                            points.forEach { point ->
                                drawCircle(
                                    color = chartColor,
                                    radius = 5.dp.toPx(),
                                    center = point
                                )
                            }
                        }
                        val selectedCalorieRecord = selectedCalorieIndex?.let {
                            weeklyNutritionTrend.getOrNull(it)
                        }

                        AnimatedVisibility(
                            visible = selectedCalorieRecord != null
                        ) {
                            selectedCalorieRecord?.let { record ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp, horizontal = 8.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Calorie Details",
                                                modifier = Modifier.weight(1f),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )

                                            IconButton(
                                                onClick = { selectedCalorieIndex = null }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Close,
                                                    contentDescription = "Close"
                                                )
                                            }
                                        }

                                        Text("Date: ${record.date}")

                                        Text(
                                            text = "Calories: ${record.calories.toInt()} kcal"
                                        )
                                    }
                                }
                            }
                        }
                        val averageCalories = weeklyNutritionTrend
                            .map { it.calories }
                            .average()

                        if (weeklyNutritionTrend.isNotEmpty()) {
                            Text(
                                text = "Average: ${averageCalories.toInt()} kcal / day",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
        // Weight Report card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Weight Report",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )

                        Icon(
                            imageVector = Icons.Default.MonitorWeight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    if (latestWeight == null) {
                        Text(
                            text = "No weight records available yet.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        val currentWeight = latestWeight!!.weightKg

                        val previousWeight = weightHistory
                            .filter { it.id != latestWeight!!.id }
                            .maxByOrNull { it.recordedAt }

                        val weightChange = previousWeight?.let {
                            currentWeight - it.weightKg
                        }

                        Text(
                            text = "Current Weight",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Text(
                            text = String.format(
                                Locale.getDefault(),
                                "%.1f kg",
                                currentWeight
                            ),
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold
                        )

                        if (weightChange != null) {
                            Text(
                                text = String.format(
                                    Locale.getDefault(),
                                    "%+.1f kg since previous record",
                                    weightChange
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Divider()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Starting Weight",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Text(
                                    text = weightGoal?.let {
                                        "${it.startingWeightKg} kg"
                                    } ?: "--",
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Column {
                                Text(
                                    text = "Target Weight",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Text(
                                    text = weightGoal?.let {
                                        "${it.targetWeightKg} kg"
                                    } ?: "--",
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
                HorizontalDivider()
                Text(
                    text = "Weekly Weight Trend",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                if (weeklyWeightRecords.isEmpty()) {
                    Text(
                        text = "No weight history available.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    val weightChartColor = MaterialTheme.colorScheme.primary
                    var selectedWeightIndex by remember { mutableStateOf<Int?>(null) }
                    val animatedWeightChartProgress = remember { Animatable(0f) }

                    LaunchedEffect(weeklyWeightRecords) {
                        animatedWeightChartProgress.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(1200)
                        )
                    }
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth().padding(horizontal = 8.dp)
                            .height(160.dp).pointerInput(weeklyWeightRecords) {
                                detectTapGestures { offset ->
                                    val index = if (weeklyWeightRecords.size == 1) {
                                        0
                                    } else {
                                        (offset.x / (size.width / (weeklyWeightRecords.size - 1)))
                                            .roundToInt()
                                            .coerceIn(0, weeklyWeightRecords.lastIndex)
                                    }

                                    selectedWeightIndex = index
                                }
                            }
                    ) {
                        val minWeight = weeklyWeightRecords.minOf {
                            it.weightKg
                        }

                        val maxWeight = weeklyWeightRecords.maxOf {
                            it.weightKg
                        }

                        val range = (maxWeight - minWeight).coerceAtLeast(1.0)

                        val points = weeklyWeightRecords.mapIndexed { index, record ->
                            Offset(
                                x = if (weeklyWeightRecords.size == 1) {
                                    size.width / 2f
                                } else {
                                    index * size.width / (weeklyWeightRecords.size - 1)
                                },
                                y = size.height -
                                        ((record.weightKg - minWeight) / range).toFloat() *
                                        (size.height * 0.85f) * animatedWeightChartProgress.value)
                        }

                        for (index in 0 until points.size - 1) {
                            drawLine(
                                color = weightChartColor,
                                start = points[index],
                                end = points[index + 1],
                                strokeWidth = 4.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }

                        points.forEach { point ->
                            drawCircle(
                                color = weightChartColor,
                                radius = 5.dp.toPx(),
                                center = point
                            )
                        }
                    }
                    val selectedWeightRecord = selectedWeightIndex?.let {
                        weeklyWeightRecords.getOrNull(it)
                    }

                    AnimatedVisibility(
                        visible = selectedWeightRecord != null
                    ) {
                        selectedWeightRecord?.let { record ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp, horizontal = 20.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Weight Details",
                                            modifier = Modifier.weight(1f),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )

                                        IconButton(
                                            onClick = { selectedWeightIndex = null }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Close"
                                            )
                                        }
                                    }

                                    Text(
                                        text = "Date: ${
                                            java.time.Instant.ofEpochMilli(record.recordedAt)
                                                .atZone(java.time.ZoneId.systemDefault())
                                                .toLocalDate()
                                        }"
                                    )

                                    Text(
                                        text = String.format(
                                            Locale.getDefault(),
                                            "Weight: %.1f kg",
                                            record.weightKg
                                        )
                                    )
                                }
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp, horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        weeklyWeightRecords.forEach { record ->
                            Text(
                                text = java.time.Instant
                                    .ofEpochMilli(record.recordedAt)
                                    .atZone(java.time.ZoneId.systemDefault())
                                    .dayOfWeek
                                    .name
                                    .take(3)
                                    .lowercase()
                                    .replaceFirstChar { it.uppercase() },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
        // Water Intake Report card
        item {
            val waterProgress = if (dailyWaterTarget > 0) {
                (todayTotalWater.toFloat() / dailyWaterTarget)
                    .coerceIn(0f, 1f)
            } else { 0f }
            val animatedWaterProgress = remember {
                Animatable(0f)
            }

            LaunchedEffect(waterProgress) {
                animatedWaterProgress.animateTo(
                    targetValue = waterProgress,
                    animationSpec = tween(1000)
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Water Intake Report",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )

                        Icon(
                            imageVector = Icons.Default.WaterDrop,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    Text(
                        text = "Today's Hydration",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "${todayTotalWater} ml",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "of ${dailyWaterTarget} ml daily goal",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Text(
                            text = "${(waterProgress * 100).toInt()}%",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    var showWaterRingDetails by remember {
                        mutableStateOf(false)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {

                        Box(
                            modifier = Modifier.size(150.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(
                                modifier = Modifier.fillMaxSize().clickable {
                                    showWaterRingDetails = !showWaterRingDetails
                                }
                            ) {
                                drawArc(
                                    color = trackColor,
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = 14.dp.toPx())
                                )

                                drawArc(
                                    color = progressColor,
                                    startAngle = -90f,
                                    sweepAngle = 360f * animatedWaterProgress.value,
                                    useCenter = false,
                                    style = Stroke(
                                        width = 14.dp.toPx(),
                                        cap = StrokeCap.Round
                                    )
                                )
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WaterDrop,
                                    contentDescription = null,
                                    tint = progressColor,
                                    modifier = Modifier.size(24.dp)
                                )

                                Text(
                                    text = "${(waterProgress * 100).toInt()}%",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Completed",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Text(
                        text = if (waterProgress >= 1f) {
                            "Daily water goal completed!"
                        } else {
                            "${dailyWaterTarget - todayTotalWater} ml remaining to reach your goal"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    AnimatedVisibility(
                        visible = showWaterRingDetails
                    ) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Today's Hydration Details",
                                        modifier = Modifier.weight(1f),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )

                                    IconButton(
                                        onClick = { showWaterRingDetails = false }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Close"
                                        )
                                    }
                                }

                                Text("Consumed: ${todayTotalWater} ml")
                                Text("Daily Goal: ${dailyWaterTarget} ml")
                                Text(
                                    "Remaining: ${dailyWaterTarget - todayTotalWater.coerceAtMost(dailyWaterTarget)} ml"
                                )
                            }
                        }
                    }

                    Divider()

                    Text(
                        text = "Weekly Water Intake",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        text = "Total: ${weeklyWaterIntake.sumOf { it.amountMl }} ml",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Recorded entries: ${weeklyWaterIntake.size}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Daily Water Intake",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    var selectedWaterIndex by remember { mutableStateOf<Int?>(null) }
                    val waterChartAnimation = remember { Animatable(0f) }
                    LaunchedEffect(Unit) {
                        waterChartAnimation.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(1000)
                        )
                    }
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .pointerInput(waterChartData) {
                                detectTapGestures { offset ->
                                    val spacing = size.width.toFloat() / waterChartData.size

                                    val index = (offset.x / spacing).toInt()
                                        .coerceIn(0, waterChartData.lastIndex)

                                    selectedWaterIndex = index
                                }
                            }
                    ) {
                        val maxWater = (waterChartData.maxOfOrNull { it.second } ?: 0)
                            .coerceAtLeast(1) * 1.2f
                        val barWidth = 22.dp.toPx()
                        val chartHeight = size.height - 50.dp.toPx()
                        val spacing = size.width / waterChartData.size

                        waterChartData.forEachIndexed { index, entry ->
                            val barHeight =
                                (entry.second.toFloat() / maxWater) *
                                        chartHeight * waterChartAnimation.value

                            val left = spacing * index + (spacing - barWidth) / 2
                            val top = chartHeight - barHeight

                            drawRoundRect(
                                color = Color(0xFF2196F3),
                                topLeft = Offset(left, top),
                                size = Size(barWidth, barHeight),
                                cornerRadius = CornerRadius(10.dp.toPx())
                            )
                            drawContext.canvas.nativeCanvas.drawText(
                                entry.second.toString(),
                                left + barWidth / 2,
                                (top - 8.dp.toPx()).coerceAtLeast(12.dp.toPx()),
                                android.graphics.Paint().apply {
                                    color = android.graphics.Color.GRAY
                                    textSize = 10.dp.toPx()
                                    textAlign = android.graphics.Paint.Align.CENTER
                                    isAntiAlias = true
                                }
                            )
                        }
                    }
                    AnimatedVisibility(
                        visible = selectedWaterIndex != null
                    ) {
                        val selectedEntry = selectedWaterIndex?.let {
                            waterChartData.getOrNull(it)
                        }

                        selectedEntry?.let { entry ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                text = entry.first.dayOfWeek.name
                                                    .take(3)
                                                    .lowercase()
                                                    .replaceFirstChar { it.uppercase() },
                                                style = MaterialTheme.typography.labelMedium
                                            )

                                            Text(
                                                text = "${entry.second} ml",
                                                style = MaterialTheme.typography.titleLarge,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        IconButton(
                                            onClick = { selectedWaterIndex = null }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Close"
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        waterChartData.forEach { entry ->
                            Text(
                                text = entry.first.dayOfWeek.name
                                    .take(3)
                                    .lowercase()
                                    .replaceFirstChar { it.uppercase() },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }


                }
            }
        }
        //  Sleep Report
        item{
            // Sleep Report
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Sleep Report",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    if (latestSleep == null) {
                        Text(
                            text = "No sleep records available yet.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Text(
                            text = "Latest Sleep",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            text = latestSleep.date,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Text(
                            text = "${latestSleep.totalSleepMinutes / 60}h ${latestSleep.totalSleepMinutes % 60}m",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Sleep Score: ${latestSleep.sleepScore}/100",
                            style = MaterialTheme.typography.bodyLarge
                        )

                        Text(
                            text = "Sleep Goal: ${latestSleep.sleepGoalMinutes / 60}h ${latestSleep.sleepGoalMinutes % 60}m",
                            style = MaterialTheme.typography.bodyMedium
                        )

                        val sleepProgress = if (latestSleep.sleepGoalMinutes > 0) {
                            (latestSleep.totalSleepMinutes.toFloat() /
                                    latestSleep.sleepGoalMinutes).coerceIn(0f, 1f)
                        } else {
                            0f
                        }

                        val animatedSleepProgress = remember {
                            Animatable(0f)
                        }

                        LaunchedEffect(sleepProgress) {
                            animatedSleepProgress.animateTo(
                                targetValue = sleepProgress,
                                animationSpec = tween(1000)
                            )
                        }

                        val sleepProgressColor = MaterialTheme.colorScheme.primary
                        val sleepTrackColor = MaterialTheme.colorScheme.surfaceVariant
                        var showSleepRingDetails by remember { mutableStateOf(false) }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {


                            Box(
                                modifier = Modifier.size(140.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize().clickable {
                                    showSleepRingDetails = !showSleepRingDetails
                                }) {
                                    drawArc(
                                        color = sleepTrackColor,
                                        startAngle = -90f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        style = Stroke(width = 14.dp.toPx())
                                    )

                                    drawArc(
                                        color = sleepProgressColor,
                                        startAngle = -90f,
                                        sweepAngle = 360f * animatedSleepProgress.value,
                                        useCenter = false,
                                        style = Stroke(
                                            width = 14.dp.toPx(),
                                            cap = StrokeCap.Round
                                        )
                                    )
                                }

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "${(sleepProgress * 100).toInt()}%",
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Text(
                                        text = "Goal",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                        AnimatedVisibility(
                            visible = showSleepRingDetails
                        ) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Sleep Details",
                                            modifier = Modifier.weight(1f),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )

                                        IconButton(
                                            onClick = { showSleepRingDetails = false }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Close"
                                            )
                                        }
                                    }

                                    Text(
                                        "Actual Sleep: ${latestSleep.totalSleepMinutes / 60}h ${latestSleep.totalSleepMinutes % 60}m"
                                    )

                                    Text(
                                        "Sleep Goal: ${latestSleep.sleepGoalMinutes / 60}h ${latestSleep.sleepGoalMinutes % 60}m"
                                    )

                                    Text("Sleep Score: ${latestSleep.sleepScore}/100")

                                    Text(
                                        "Remaining: ${(latestSleep.sleepGoalMinutes - latestSleep.totalSleepMinutes).coerceAtLeast(0)} minutes"
                                    )
                                }
                            }
                        }
                        Text(
                            text = "Sleep Stages",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )

                        val sleepStages = listOf(
                            "Deep Sleep" to latestSleep.deepMinutes,
                            "Light Sleep" to latestSleep.lightMinutes,
                            "REM Sleep" to latestSleep.remMinutes,
                            "Awake" to latestSleep.awakeMinutes
                        )

                        sleepStages.forEach { (stage, minutes) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = stage,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Text(
                                    text = "${minutes / 60}h ${minutes % 60}m",
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                    }
                    HorizontalDivider()
                    Text(
                        text = "Weekly Sleep Trend",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    if (weeklySleepRecords.isEmpty()) {
                        Text(
                            text = "No weekly sleep data available.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        val sleepChartColor = MaterialTheme.colorScheme.primary
                        var selectedSleepIndex by remember { mutableStateOf<Int?>(null) }

                        val animatedSleepChartProgress = remember { Animatable(0f) }

                        LaunchedEffect(weeklySleepRecords) {
                            animatedSleepChartProgress.animateTo(
                                targetValue = 1f,
                                animationSpec = tween(1200)
                            )
                        }

                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp) .pointerInput(weeklySleepRecords) {
                                    detectTapGestures { offset ->
                                        val index = if (weeklySleepRecords.size == 1) {
                                            0
                                        } else {
                                            (offset.x / (size.width / (weeklySleepRecords.size - 1)))
                                                .roundToInt()
                                                .coerceIn(0, weeklySleepRecords.lastIndex)
                                        }

                                        selectedSleepIndex = index
                                    }
                                }
                        ) {
                            val maxMinutes = (weeklySleepRecords.maxOfOrNull {
                                it.totalSleepMinutes
                            } ?: 1).coerceAtLeast(1)

                            val points = weeklySleepRecords.mapIndexed { index, record ->
                                Offset(
                                    x = if (weeklySleepRecords.size == 1) {
                                        size.width / 2f
                                    } else {
                                        index * size.width / (weeklySleepRecords.size - 1)
                                    },
                                    y = size.height -
                                            (record.totalSleepMinutes.toFloat() / maxMinutes) *
                                            (size.height * 0.85f) * animatedSleepChartProgress.value)
                            }

                            for (index in 0 until points.size - 1) {
                                drawLine(
                                    color = sleepChartColor,
                                    start = points[index],
                                    end = points[index + 1],
                                    strokeWidth = 4.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }

                            points.forEach { point ->
                                drawCircle(
                                    color = sleepChartColor,
                                    radius = 5.dp.toPx(),
                                    center = point
                                )
                            }
                        }
                        val selectedSleepRecord = selectedSleepIndex?.let {
                            weeklySleepRecords.getOrNull(it)
                        }

                        AnimatedVisibility(
                            visible = selectedSleepRecord != null
                        ) {
                            selectedSleepRecord?.let { record ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Sleep Details",
                                                modifier = Modifier.weight(1f),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )

                                            IconButton(
                                                onClick = { selectedSleepIndex = null }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Close,
                                                    contentDescription = "Close"
                                                )
                                            }
                                        }

                                        Text("Date: ${record.date}")

                                        Text(
                                            "Sleep Duration: ${record.totalSleepMinutes / 60}h ${record.totalSleepMinutes % 60}m"
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            weeklySleepRecords.forEach { record ->
                                Text(
                                    text = try {
                                        java.time.LocalDate.parse(record.date)
                                            .dayOfWeek
                                            .name
                                            .take(3)
                                            .lowercase()
                                            .replaceFirstChar { it.uppercase() }
                                    } catch (e: Exception) {
                                        record.date
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                    }
                    if (weeklySleepRecords.isNotEmpty()) {
                        val averageSleepMinutes = weeklySleepRecords
                            .map { it.totalSleepMinutes }
                            .average()
                            .toInt()

                        Text(
                            text = "Average Sleep: ${averageSleepMinutes / 60}h ${averageSleepMinutes % 60}m per day",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }



                }
            }
        }

    }
}

@Composable
private fun MacroLegendItem(
    label: String,
    value: Double,
    percentage: Double,
    color: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .background(color, CircleShape)
        )

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium
        )

        Text(
            text = "${"%.1f".format(value)} g",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = "${(percentage * 100).toInt()}%",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}