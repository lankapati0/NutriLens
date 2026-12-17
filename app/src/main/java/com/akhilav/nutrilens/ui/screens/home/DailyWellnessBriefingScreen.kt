package com.akhilav.nutrilens.ui.screens.home

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.akhilav.nutrilens.ui.theme.BrandCoral
import com.akhilav.nutrilens.ui.theme.BrandDeepTeal
import com.akhilav.nutrilens.ui.theme.BrandMint
import com.akhilav.nutrilens.ui.theme.BrandOceanTeal
import com.akhilav.nutrilens.ui.theme.BrandSage
import com.akhilav.nutrilens.ui.theme.LightSurface
import com.akhilav.nutrilens.viewmodels.HomeNutritionViewModel
import com.akhilav.nutrilens.viewmodels.settings.SettingsViewModel
import com.akhilav.nutrilens.viewmodels.watertracker.WaterTrackerViewModel


@Composable
fun DailyWellnessBriefingScreen(
    onBackClick: () -> Unit,
    nutritionViewModel: HomeNutritionViewModel = hiltViewModel(),
    waterViewModel: WaterTrackerViewModel = hiltViewModel(),
    settingsViewModel: SettingsViewModel = hiltViewModel()
) {
    val backgroundColor = MaterialTheme.colorScheme.background
    val surfaceColor = MaterialTheme.colorScheme.surface
    val textColor = MaterialTheme.colorScheme.onSurface
    val secondaryTextColor = MaterialTheme.colorScheme.onSurfaceVariant

    val nutrition by nutritionViewModel.nutritionSummary.collectAsState()
    val micronutrients by nutritionViewModel.micronutritionSummary.collectAsState()
    val dietType by settingsViewModel.dietType.collectAsState()
    val glutenFreeEnabled by settingsViewModel.glutenFreeEnabled.collectAsState()
    val dairyFreeEnabled by settingsViewModel.dairyFreeEnabled.collectAsState()
    val nonVegRestrictedDays by settingsViewModel.nonVegRestrictedDays.collectAsState()

    val caloriesTarget by nutritionViewModel.dailyCaloriesTarget.collectAsState()
    val proteinTarget by nutritionViewModel.dailyProteinTarget.collectAsState()
    val carbsTarget by nutritionViewModel.dailyCarbsTarget.collectAsState()
    val fatTarget by nutritionViewModel.dailyFatTarget.collectAsState()

    val foodEntries by nutritionViewModel.todaysConsumption.collectAsState()

    val waterConsumed by waterViewModel.todayTotalWater.collectAsState()
    val waterTarget by waterViewModel.dailyWaterTarget.collectAsState()

    fun format(value: Double?): String {
        return value?.let { String.format("%.1f", it) } ?: "Not logged"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        Spacer(modifier = Modifier.height(20.dp))

        // Welcome section
        Text(
            text = "Your health, one day at a time!",
            style = MaterialTheme.typography.headlineMedium,
            color = BrandDeepTeal,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Here is your wellness overview for today.",
            color = secondaryTextColor,
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(24.dp))


        // Daily Wellness Summary
        val calorieProgress = if (nutrition?.calories != null && caloriesTarget > 0) {
            (nutrition!!.calories!! / caloriesTarget).coerceIn(0.0, 1.0)
        } else null

        val proteinProgress = if (nutrition?.protein != null && proteinTarget > 0) {
            (nutrition!!.protein!! / proteinTarget).coerceIn(0.0, 1.0)
        } else null

        val hydrationProgress = if (waterTarget > 0) {
            (waterConsumed.toDouble() / waterTarget).coerceIn(0.0, 1.0)
        } else null

        val availableScores = listOfNotNull(
            calorieProgress,
            proteinProgress,
            hydrationProgress
        )

        val wellnessScore = if (availableScores.isNotEmpty()) {
            (availableScores.average() * 100).toInt()
        } else null

        // Personalized Daily Insights
        val dailyInsights = buildList {

            val calories = nutrition?.calories
            if (calories != null && caloriesTarget > 0) {
                val progress = (calories / caloriesTarget * 100).toInt()
                val remaining = (caloriesTarget - calories).coerceAtLeast(0.0)

                add(
                    if (remaining > 0) {
                        "You've reached $progress% of your daily calorie target. ${remaining.toInt()} kcal remaining."
                    } else {
                        "You've reached your daily calorie target."
                    }
                )
            }

            val protein = nutrition?.protein
            if (protein != null && proteinTarget > 0) {
                val remaining = (proteinTarget - protein).coerceAtLeast(0.0)

                add(
                    if (remaining > 0) {
                        "You still need ${remaining.toInt()} g of protein to reach your daily target."
                    } else {
                        "Great! You've reached your daily protein target."
                    }
                )
            }

            if (waterTarget > 0) {
                val remaining = (waterTarget - waterConsumed).coerceAtLeast(0)

                add(
                    if (remaining > 0) {
                        "Drink ${remaining} ml more water to reach your hydration goal."
                    } else {
                        "Great! You've reached your daily hydration goal."
                    }
                )
            }
        }

        // Smart Nutrition Recommendations
        val nutritionRecommendations = buildList {

            val protein = nutrition?.protein

            if (protein != null && proteinTarget > 0) {
                val proteinProgress = protein / proteinTarget

                if (proteinProgress < 0.5) {
                    add(
                        "Include protein-rich foods like eggs, paneer, dal, tofu or Greek yogurt in your meals."
                    )
                } else if (proteinProgress < 1.0) {
                    add(
                        "You're getting closer to your protein goal. Consider adding some lentils, milk or nuts."
                    )
                }
            }

            val calories = nutrition?.calories

            if (calories != null && caloriesTarget > 0) {
                val calorieProgress = calories / caloriesTarget

                if (calorieProgress < 0.5) {
                    add(
                        "Your calorie intake is still below half of your daily target. Consider a balanced meal if you haven't eaten yet."
                    )
                }
            }

            if (waterTarget > 0) {
                val hydrationProgress = waterConsumed.toDouble() / waterTarget

                if (hydrationProgress < 0.5) {
                    add(
                        "Your water intake is below half of your daily goal. Try drinking a glass of water."
                    )
                }
            }

            if (foodEntries.isEmpty()) {
                add(
                    "Start by logging your meals to receive more useful nutrition recommendations."
                )
            }
        }

        WellnessScoreCard(
            score = wellnessScore,
            completedGoals = availableScores.count { it >= 1.0 },
            totalGoals = availableScores.size
        )

        // Nutrition overview
        CalorieProgressCard(
            consumed = nutrition?.calories,
            target = caloriesTarget
        )


        // Macronutrients
        Text(
            text = "Macronutrient Overview",
            style = MaterialTheme.typography.titleLarge,
            color = BrandDeepTeal,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        NutritionProgressCard(
            title = "Protein",
            consumed = nutrition?.protein,
            target = proteinTarget,
            unit = "g",
            color = BrandOceanTeal
        )

        NutritionProgressCard(
            title = "Carbohydrates",
            consumed = nutrition?.carbohydrates,
            target = carbsTarget,
            unit = "g",
            color = BrandSage
        )

        NutritionProgressCard(
            title = "Fat",
            consumed = nutrition?.fat,
            target = fatTarget,
            unit = "g",
            color = BrandCoral
        )

        Spacer(modifier = Modifier.height(12.dp))

        WellnessInfoCard(
            title = "Protein",
            description = "${format(nutrition?.protein)} g consumed\nTarget: ${format(proteinTarget)} g",
            icon = Icons.Default.FitnessCenter
        )

        WellnessInfoCard(
            title = "Carbohydrates",
            description = "${format(nutrition?.carbohydrates)} g consumed\nTarget: ${format(carbsTarget)} g",
            icon = Icons.Default.Grain
        )

        WellnessInfoCard(
            title = "Fat",
            description = "${format(nutrition?.fat)} g consumed\nTarget: ${format(fatTarget)} g",
            icon = Icons.Default.Opacity
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Micronutrients
        Text(
            text = "Vitamins & Minerals",
            style = MaterialTheme.typography.titleLarge,
            color = BrandDeepTeal,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Total amounts from foods logged today.",
            color = secondaryTextColor,
            style = MaterialTheme.typography.bodySmall
        )

        Spacer(modifier = Modifier.height(12.dp))

        WellnessInfoCard(
            title = "Vitamins",
            description = """
                Vitamin A: ${format(micronutrients?.vitaminA)}
                Vitamin C: ${format(micronutrients?.vitaminC)}
                Vitamin D: ${format(micronutrients?.vitaminD)}
                Vitamin B12: ${format(micronutrients?.vitaminB12)}
            """.trimIndent(),
            icon = Icons.Default.Medication
        )

        WellnessInfoCard(
            title = "Minerals",
            description = """
                Calcium: ${format(micronutrients?.calcium)}
                Iron: ${format(micronutrients?.iron)}
                Magnesium: ${format(micronutrients?.magnesium)}
                Potassium: ${format(micronutrients?.potassium)}
                Zinc: ${format(micronutrients?.zinc)}
            """.trimIndent(),
            icon = Icons.Default.Spa
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Hydration
        Text(
            text = "Hydration",
            style = MaterialTheme.typography.titleLarge,
            color = BrandDeepTeal,
            fontWeight = FontWeight.Bold
        )

        HydrationProgressCard(
            consumed = waterConsumed,
            target = waterTarget
        )



        // Food log
        Text(
            text = "Today's Food Log",
            style = MaterialTheme.typography.titleLarge,
            color = BrandDeepTeal,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (foodEntries.isEmpty()) {
            WellnessInfoCard(
                title = "No Food Logged Yet",
                description = "Scan and add your meals to see your daily nutrition here.",
                icon = Icons.Default.Restaurant
            )
        } else {
            foodEntries.take(10).forEach { food ->
                WellnessInfoCard(
                    title = food.productName,
                    description = """
                        Meal: ${food.mealType}
                        Quantity: ${format(food.quantityGrams)} g
                        Calories: ${format(food.calories)} kcal
                    """.trimIndent(),
                    icon = Icons.Default.Fastfood
                )
            }

            if (foodEntries.size > 10) {
                Text(
                    text = "Showing 10 of ${foodEntries.size} food entries.",
                    color = secondaryTextColor,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
// Personalized Daily Insights
        Text(
            text = "Your Daily Insights",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = BrandDeepTeal
        )

        if (dailyInsights.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = LightSurface
                )
            ) {
                Text(
                    text = "Start logging your meals and water intake to receive personalized daily insights.",
                    modifier = Modifier.padding(16.dp),
                    color = secondaryTextColor,
                    fontSize = 14.sp
                )
            }
        } else {
            dailyInsights.forEach { insight ->
                WellnessInfoCard(
                    title = "Daily Insight",
                    description = insight,
                    icon = Icons.Default.Lightbulb
                )
            }
        }
        // Daily guidance
        Text(
            text = "Your Daily Wellness Guide",
            style = MaterialTheme.typography.titleLarge,
            color = BrandDeepTeal,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        WellnessInfoCard(
            title = "Nutrition Tip",
            description = "Include different colored fruits and vegetables in your meals. They provide a variety of nutrients.",
            icon = Icons.Default.Eco
        )

        WellnessInfoCard(
            title = "Activity Challenge",
            description = "Try a 15-minute walk today. Start at a comfortable pace and increase gradually.",
            icon = Icons.Default.DirectionsWalk
        )

        WellnessInfoCard(
            title = "Sleep Reminder",
            description = "Try to maintain a regular sleep schedule and give yourself enough time to rest.",
            icon = Icons.Default.Bedtime
        )

        WellnessInfoCard(
            title = "Mindfulness",
            description = "Take five minutes to relax, breathe slowly, and give yourself a mental break.",
            icon = Icons.Default.SelfImprovement
        )

        WellnessInfoCard(
            title = "Healthy Habit",
            description = "Plan your next meal ahead of time and keep healthy snacks within reach.",
            icon = Icons.Default.CheckCircle
        )

        Spacer(modifier = Modifier.height(20.dp))
    }
}


@Composable
private fun WellnessInfoCard(
    title: String,
    description: String,
    icon: ImageVector
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = BrandOceanTeal,
                modifier = Modifier.size(32.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    color = BrandDeepTeal
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = description,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}


@Composable
private fun NutritionProgressCard(
    title: String,
    consumed: Double?,
    target: Double,
    unit: String,
    color: Color
) {
    val progress = if (consumed != null && target > 0) {
        (consumed / target).toFloat().coerceIn(0f, 1f)
    } else {
        0f
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    color = BrandDeepTeal
                )

                Text(
                    text = if (consumed != null && target > 0) {
                        "${(consumed / target * 100).toInt()}%"
                    } else {
                        "No data"
                    },
                    color = color,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(9.dp)
                    .clip(RoundedCornerShape(50.dp)),
                color = color,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${consumed?.let { String.format("%.1f", it) } ?: "Not logged"} $unit / ${String.format("%.1f", target)} $unit",
                color = Color.Gray,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}


@Composable
private fun CalorieProgressCard(
    consumed: Double?,
    target: Double
) {
    val progress = if (consumed != null && target > 0) {
        (consumed / target).toFloat().coerceIn(0f, 1f)
    } else {
        0f
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 20.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Daily Calorie Goal",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = BrandDeepTeal
            )

            Spacer(modifier = Modifier.height(20.dp))

            Box(
                modifier = Modifier.size(180.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxSize(),
                    strokeWidth = 13.dp,
                    color = BrandOceanTeal,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = consumed?.let {
                            String.format("%.0f", it)
                        } ?: "--",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandDeepTeal
                    )

                    Text(
                        text = "kcal consumed",
                        color = Color.Gray,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            val remaining = if (consumed != null) {
                (target - consumed).coerceAtLeast(0.0)
            } else {
                null
            }

            Text(
                text = if (remaining != null) {
                    "${String.format("%.0f", remaining)} kcal remaining"
                } else {
                    "No food logged yet"
                },
                color = BrandOceanTeal,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = "Daily target: ${String.format("%.0f", target)} kcal",
                color = Color.Gray,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}


@Composable
private fun HydrationProgressCard(
    consumed: Int,
    target: Int
) {
    val progress = if (target > 0) {
        (consumed.toFloat() / target).coerceIn(0f, 1f)
    } else {
        0f
    }

    val remaining = (target - consumed).coerceAtLeast(0)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.WaterDrop,
                    contentDescription = null,
                    tint = BrandOceanTeal,
                    modifier = Modifier.size(32.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "Daily Hydration",
                        fontWeight = FontWeight.Bold,
                        color = BrandDeepTeal,
                        style = MaterialTheme.typography.titleLarge
                    )

                    Text(
                        text = "Keep yourself hydrated",
                        color = Color.Gray,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "$consumed ml",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandDeepTeal
                    )

                    Text(
                        text = "Water consumed",
                        color = Color.Gray,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Text(
                    text = "$target ml goal",
                    color = BrandOceanTeal,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(RoundedCornerShape(50.dp)),
                color = BrandOceanTeal,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${(progress * 100).toInt()}% completed",
                    color = BrandOceanTeal,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = "$remaining ml remaining",
                    color = Color.Gray,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}



@Composable
private fun WellnessScoreCard(
    score: Int?,
    completedGoals: Int,
    totalGoals: Int
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 20.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = BrandDeepTeal
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "Your Daily Progress",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(100.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        progress = { (score ?: 0) / 100f },
                        modifier = Modifier.fillMaxSize(),
                        color = BrandMint,
                        trackColor = Color.White.copy(alpha = 0.2f),
                        strokeWidth = 9.dp
                    )

                    Text(
                        text = score?.let { "$it%" } ?: "--",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(20.dp))

                Column {
                    Text(
                        text = if (score != null) {
                            "Keep it going!"
                        } else {
                            "Start logging today"
                        },
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "$completedGoals of $totalGoals available goals completed",
                        color = Color.White.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Based on your logged calorie, protein and water progress.",
                color = Color.White.copy(alpha = 0.8f),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
