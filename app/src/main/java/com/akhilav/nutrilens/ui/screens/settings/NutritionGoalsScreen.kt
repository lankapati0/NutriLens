package com.akhilav.nutrilens.ui.screens.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.akhilav.nutrilens.viewmodels.micro_nutrient.MicronutrientViewModel
import com.akhilav.nutrilens.viewmodels.settings.SettingsViewModel
import com.akhilav.nutrilens.viewmodels.watertracker.WaterTrackerViewModel
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun NutritionGoalsScreen(
    settingsViewModel: SettingsViewModel = hiltViewModel()
){
    val micronutrientViewModel: MicronutrientViewModel = hiltViewModel()
    val waterTrackerViewModel: WaterTrackerViewModel = hiltViewModel()
    val calorieTarget by settingsViewModel.dailyCalorieTarget.collectAsStateWithLifecycle()
    val proteinTarget by settingsViewModel.dailyProteinTarget.collectAsStateWithLifecycle()
    val carbsTarget by settingsViewModel.dailyCarbsTarget.collectAsStateWithLifecycle()
    val fatTarget by settingsViewModel.dailyFatTarget.collectAsStateWithLifecycle()
    val waterTarget by settingsViewModel.dailyWaterTarget.collectAsStateWithLifecycle()
    val todayNutrition by micronutrientViewModel.todayNutrition.collectAsStateWithLifecycle()
    val todayTotalWater by waterTrackerViewModel.todayTotalWater.collectAsStateWithLifecycle()
    val waterProgress = if (waterTarget > 0) {
        (todayTotalWater.toFloat() / waterTarget).coerceIn(0f, 1f)
    } else { 0f }
    val animatedWaterProgress by animateFloatAsState(
        targetValue = waterProgress,
        animationSpec = tween(
            durationMillis = 1200,
            easing = FastOutSlowInEasing
        ),
        label = "waterProgress"
    )
    val remainingWater = (waterTarget - todayTotalWater).coerceAtLeast(0)
    val consumedCalories = todayNutrition.calories ?: 0.0
    val calorieProgress = if (calorieTarget > 0) {
        (consumedCalories / calorieTarget).toFloat().coerceIn(0f, 1f)
    } else { 0f }
    val animatedCalorieProgress by animateFloatAsState(
        targetValue = calorieProgress,
        animationSpec = tween(
            durationMillis = 1200,
            easing = FastOutSlowInEasing
        ),
        label = "calorieProgress"
    )
    val remainingCalories = (calorieTarget - consumedCalories).coerceAtLeast(0.0)

    val proteinProgress = if (proteinTarget > 0) {
        ((todayNutrition.protein ?: 0.0) / proteinTarget)
            .toFloat()
            .coerceIn(0f, 1f)
    } else 0f

    val carbsProgress = if (carbsTarget > 0) {
        ((todayNutrition.carbohydrates ?: 0.0) / carbsTarget)
            .toFloat()
            .coerceIn(0f, 1f)
    } else 0f

    val fatProgress = if (fatTarget > 0) {
        ((todayNutrition.fat ?: 0.0) / fatTarget)
            .toFloat()
            .coerceIn(0f, 1f) } else 0f
    val overallGoalProgress = (calorieProgress + proteinProgress + carbsProgress + fatProgress + waterProgress) / 5f
    val animatedOverallProgress by animateFloatAsState(
        targetValue = overallGoalProgress,
        animationSpec = tween(
            durationMillis = 1200,
            easing = FastOutSlowInEasing
        ),
        label = "overallGoalProgress"
    )
    val goalProgressList = listOf(
        "Calories" to calorieProgress,
        "Protein" to proteinProgress,
        "Carbohydrates" to carbsProgress,
        "Fat" to fatProgress,
        "Water" to waterProgress
    )
    val lowestProgressGoal = goalProgressList.minByOrNull { it.second }
    val completedGoals = goalProgressList.count { it.second >= 1f }


    var editingGoal by remember { mutableStateOf<String?>(null) }
    var goalInput by remember { mutableStateOf("") }

    var showCalories by remember { mutableStateOf(true) }
    var showInsights by remember { mutableStateOf(true) }
    var showMacros by remember { mutableStateOf(true) }
    var showWater by remember { mutableStateOf(false) }
    var showBreakdown by remember { mutableStateOf(false) }
    var showNutritionTarget by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        showInsights = true
    }
    LaunchedEffect(Unit) {
        delay(150.milliseconds)
        showBreakdown = true
    }

    LaunchedEffect(Unit) {
        delay(300.milliseconds)
        showCalories = true
    }
    LaunchedEffect(Unit) {
        delay(450.milliseconds)
        showMacros = true
    }
    LaunchedEffect(Unit) {
        delay(600.milliseconds)
        showWater = true
    }
    LaunchedEffect(Unit) {
        delay(750.milliseconds)
        showNutritionTarget = true
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Goal Completion Summary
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(
                                    Color(0xFFE1F2FF),
                                    RoundedCornerShape(14.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = "Goal completion",
                                tint = Color(0xFF3488C9),
                                modifier = Modifier.size(25.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = "Goal Completion",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "Your overall daily progress",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Overall progress",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            text = "${(animatedOverallProgress * 100).toInt()}%",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    LinearProgressIndicator(
                        progress = { animatedOverallProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        strokeCap = StrokeCap.Round
                    )

                    Text(
                        text = when {
                            animatedOverallProgress >= 1f -> "Amazing! All daily targets reached."
                            animatedOverallProgress >= 0.75f -> "Great progress! You're almost there."
                            animatedOverallProgress >= 0.4f -> "Good work! Keep building your progress."
                            else -> "Every small step counts. Keep going!"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        // Nutrition Goal Insights
        item {
            AnimatedVisibility(
                visible = showInsights,
                enter = fadeIn(
                    animationSpec = tween (700)
                ) + slideInVertically(
                    initialOffsetY = { it / 4 },
                    animationSpec = tween (700)
                )
            ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lightbulb,
                            contentDescription = "Nutrition insights",
                            tint = Color(0xFFE5A02E),
                            modifier = Modifier.size(26.dp)
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        Text(
                            text = "Nutrition Goal Insights",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    HorizontalDivider()

                    Text(
                        text = if (completedGoals == 5) {
                            "Amazing! You've reached all five daily nutrition goals."
                        } else {
                            "You've completed $completedGoals out of 5 daily goals."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (completedGoals < 5 && lowestProgressGoal != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    MaterialTheme.colorScheme.secondaryContainer,
                                    RoundedCornerShape(16.dp)
                                )
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.TrendingUp,
                                contentDescription = "Goal to improve",
                                tint = Color(0xFFE5A02E),
                                modifier = Modifier.size(24.dp)
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            Column {
                                Text(
                                    text = "Needs more attention",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )

                                Text(
                                    text = lowestProgressGoal.first,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = "${(lowestProgressGoal.second * 100).toInt()}% completed",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "Keep maintaining your healthy daily routine!",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
        }
        // Daily Goal Breakdown
        item {
            AnimatedVisibility(
                visible = showBreakdown,
                enter = fadeIn(tween(700)) + slideInVertically(
                    initialOffsetY = { it / 4 },
                    animationSpec = tween(700)
                )
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Text(
                            text = "Daily Goal Breakdown",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Track your progress across all five daily goals",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        NutritionGoalProgressRow(
                            title = "Calories",
                            consumed = consumedCalories,
                            target = calorieTarget,
                            unit = "kcal",
                            color = MaterialTheme.colorScheme.primary
                        )

                        HorizontalDivider()

                        NutritionGoalProgressRow(
                            title = "Protein",
                            consumed = todayNutrition.protein ?: 0.0,
                            target = proteinTarget,
                            unit = "g",
                            color = MaterialTheme.colorScheme.primary
                        )

                        HorizontalDivider()

                        NutritionGoalProgressRow(
                            title = "Carbohydrates",
                            consumed = todayNutrition.carbohydrates ?: 0.0,
                            target = carbsTarget,
                            unit = "g",
                            color = MaterialTheme.colorScheme.tertiary
                        )

                        HorizontalDivider()

                        NutritionGoalProgressRow(
                            title = "Fat",
                            consumed = todayNutrition.fat ?: 0.0,
                            target = fatTarget,
                            unit = "g",
                            color = MaterialTheme.colorScheme.secondary
                        )

                        HorizontalDivider()

                        NutritionGoalProgressRow(
                            title = "Water",
                            consumed = todayTotalWater.toDouble(),
                            target = waterTarget.toDouble(),
                            unit = "ml",
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
        // Daily Nutrition Goals
        item {
            Text(
                text = "Daily Nutrition Goals",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Set your daily targets and stay on track with your health goals.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        // Daily Calories Overview
        item {
            AnimatedVisibility(
                visible = showCalories,
                enter = fadeIn(
                    animationSpec = tween(700)
                ) + slideInVertically(
                    initialOffsetY = { it / 4 },
                    animationSpec = tween(700)
                )
            ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Daily Calories Overview",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    val arcColor = MaterialTheme.colorScheme.surfaceVariant
                    Box(
                        modifier = Modifier.size(190.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(
                            modifier = Modifier.fillMaxSize()
                        ) {
                            val strokeWidth = 14.dp.toPx()

                            drawArc(
                                color = arcColor,
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(
                                    width = strokeWidth,
                                    cap = StrokeCap.Round
                                )
                            )

                            drawArc(
                                color = Color(0xFF16A085),
                                startAngle = -90f,
                                sweepAngle = 360f * animatedCalorieProgress,
                                useCenter = false,
                                style = Stroke(
                                    width = strokeWidth,
                                    cap = StrokeCap.Round
                                )
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = consumedCalories.toInt().toString(),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "kcal consumed",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${(calorieProgress * 100).toInt()}% of goal",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = "${calorieTarget.toInt()} kcal daily target",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = if (consumedCalories >= calorieTarget) {
                            "Daily calorie goal reached!"
                        } else {
                            "${remainingCalories.toInt()} kcal remaining"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                }
            }
        }
        // Macronutrient Overview
        item {
            AnimatedVisibility(
                visible = showMacros,
                enter = fadeIn(tween(700)) + slideInVertically(
                    initialOffsetY = { it / 4 },
                    animationSpec = tween(700)
                )
            ) {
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
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Text(
                        text = "Macronutrient Overview",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Today's intake compared with your daily goals",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    NutritionGoalProgressRow(
                        title = "Protein",
                        consumed = todayNutrition.protein ?: 0.0,
                        target = proteinTarget,
                        unit = "g",
                        color = Color(0xFF3488C9)
                    )

                    NutritionGoalProgressRow(
                        title = "Carbohydrates",
                        consumed = todayNutrition.carbohydrates ?: 0.0,
                        target = carbsTarget,
                        unit = "g",
                        color = Color(0xFFE5A02E)
                    )

                    NutritionGoalProgressRow(
                        title = "Fat",
                        consumed = todayNutrition.fat ?: 0.0,
                        target = fatTarget,
                        unit = "g",
                        color = Color(0xFF9563C7)
                    )
                }
            }
            }
        }
        // Daily Water Goal
        item {
            AnimatedVisibility(
                visible = showWater,
                enter = fadeIn(tween(700)) + slideInVertically(
                    initialOffsetY = { it / 4 },
                    animationSpec = tween(700)
                )
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .background(
                                        Color(0xFFDDF5F2),
                                        RoundedCornerShape(14.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WaterDrop,
                                    contentDescription = "Water",
                                    tint = Color(0xFF16A085),
                                    modifier = Modifier.size(23.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Text(
                                text = "Daily Water Goal",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))
                        val arcColor = MaterialTheme.colorScheme.surfaceVariant
                        Box(
                            modifier = Modifier.size(170.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val strokeWidth = 13.dp.toPx()

                                drawArc(
                                    color = arcColor,
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(
                                        width = strokeWidth,
                                        cap = StrokeCap.Round
                                    )
                                )

                                drawArc(
                                    color = Color(0xFF16A085),
                                    startAngle = -90f,
                                    sweepAngle = 360f * animatedWaterProgress,
                                    useCenter = false,
                                    style = Stroke(
                                        width = strokeWidth,
                                        cap = StrokeCap.Round
                                    )
                                )
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "${todayTotalWater} ml",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = "${(animatedWaterProgress * 100).toInt()}% completed",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )

                                Text(
                                    text = "water consumed",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Text(
                            text = "${waterTarget} ml daily target",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = if (todayTotalWater >= waterTarget) {
                                "Daily water goal reached!"
                            } else {
                                "$remainingWater ml remaining"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        // Nutrition Target
        item {
            AnimatedVisibility(
                visible = showNutritionTarget,
                enter = fadeIn(tween(700)) + slideInVertically(
                    initialOffsetY = { it / 4 },
                    animationSpec = tween(700)
                )
            ) {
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
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "Nutrition Targets",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = "Your recommended daily intake",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit goals",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(15.dp)
                                )

                                Text(
                                    text = "Editable",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFFFFE8D6)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocalFireDepartment,
                                    contentDescription = "Calories",
                                    tint = Color(0xFFE87528),
                                    modifier = Modifier.size(25.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Box(modifier = Modifier.weight(1f)) {
                                GoalRow(
                                    title = "Calories",
                                    value = "${calorieTarget.toInt()} kcal",
                                    onEdit = {
                                        editingGoal = "Calories"
                                        goalInput = calorieTarget.toInt().toString()
                                    }
                                )
                            }
                        }

                        HorizontalDivider()

                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFFE1F2FF)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FitnessCenter,
                                    contentDescription = "Protein",
                                    tint = Color(0xFF3488C9),
                                    modifier = Modifier.size(25.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Box(modifier = Modifier.weight(1f)) {
                                GoalRow(
                                    title = "Protein",
                                    value = "${proteinTarget.toInt()} g",
                                    onEdit = {
                                        editingGoal = "Protein"
                                        goalInput = proteinTarget.toInt().toString()
                                    }
                                )
                            }
                        }

                        HorizontalDivider()

                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFFFFF0D9)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Grain,
                                    contentDescription = "Carbohydrates",
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(25.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Box(modifier = Modifier.weight(1f)) {
                                GoalRow(
                                    title = "Carbohydrates",
                                    value = "${carbsTarget.toInt()} g",
                                    onEdit = {
                                        editingGoal = "Carbohydrates"
                                        goalInput = carbsTarget.toInt().toString()
                                    }
                                )
                            }
                        }

                        HorizontalDivider()

                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFFF0E5FF)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Opacity,
                                    contentDescription = "Fat",
                                    tint = Color(0xFF9563C7),
                                    modifier = Modifier.size(25.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Box(modifier = Modifier.weight(1f)) {
                                GoalRow(
                                    title = "Fat",
                                    value = "${fatTarget.toInt()} g",
                                    onEdit = {
                                        editingGoal = "Fat"
                                        goalInput = fatTarget.toInt().toString()
                                    }
                                )
                            }
                        }

                        HorizontalDivider()

                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFFDDF5F2)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WaterDrop,
                                    contentDescription = "Water",
                                    tint = Color(0xFF16A085),
                                    modifier = Modifier.size(25.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Box(modifier = Modifier.weight(1f)) {
                                GoalRow(
                                    title = "Water",
                                    value = "$waterTarget ml",
                                    onEdit = {
                                        editingGoal = "Water"
                                        goalInput = waterTarget.toString()
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (editingGoal != null) {
        AlertDialog(
            onDismissRequest = {
                editingGoal = null
            },
            title = {
                Text("Edit $editingGoal Goal")
            },
            text = {
                OutlinedTextField(
                    value = goalInput,
                    onValueChange = { goalInput = it },
                    singleLine = true,
                    label = {
                        Text("Daily target")
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = if (editingGoal == "Water") {
                            KeyboardType.Number
                        } else {
                            KeyboardType.Decimal
                        }
                    )
                )
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        editingGoal = null
                    }
                ) {
                    Text("Cancel")
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        when (editingGoal) {
                            "Calories" ->
                                settingsViewModel.saveCalorieTarget(goalInput.toDouble())

                            "Protein" ->
                                settingsViewModel.saveProteinTarget(goalInput.toDouble())

                            "Carbohydrates" ->
                                settingsViewModel.saveCarbsTarget(goalInput.toDouble())

                            "Fat" ->
                                settingsViewModel.saveFatTarget(goalInput.toDouble())

                            "Water" ->
                                settingsViewModel.saveWaterTarget(goalInput.toInt())
                        }

                        editingGoal = null
                    },
                    enabled = if (editingGoal == "Water") {
                        (goalInput.toIntOrNull() ?: 0) > 0
                    } else {
                        (goalInput.toDoubleOrNull() ?: 0.0) > 0.0
                    }
                ) {
                    Text("Save")
                }
            }
        )
    }
}


@Composable
private fun NutritionGoalProgressRow(
    title: String,
    consumed: Double,
    target: Double,
    unit: String,
    color: Color
) {
    val targetProgress = if (target > 0) {
        (consumed / target).toFloat().coerceIn(0f, 1f)
    } else {
        0f
    }

    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(
            durationMillis = 1000,
            easing = FastOutSlowInEasing
        ),
        label = "nutritionGoalProgress"
    )

    val goalStatus = when {
        animatedProgress >= 1f -> "Completed"
        consumed > 0 -> "In progress"
        else -> "Not started"
    }

    val statusColor = when {
        animatedProgress >= 1f -> MaterialTheme.colorScheme.primary
        consumed > 0 -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val remaining = target - consumed
    val remainingText = when {
        remaining > 0 -> "${remaining.toInt()} $unit remaining"
        remaining < 0 -> "${(-remaining).toInt()} $unit over target"
        else -> "Target reached"
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = goalStatus,
                    style = MaterialTheme.typography.labelSmall,
                    color = statusColor,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Text(
                text = "${consumed.toInt()} / ${target.toInt()} $unit",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(9.dp),
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            strokeCap = StrokeCap.Round
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${(animatedProgress * 100).toInt()}% of daily goal",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = remainingText,
                style = MaterialTheme.typography.labelSmall,
                color = statusColor,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
