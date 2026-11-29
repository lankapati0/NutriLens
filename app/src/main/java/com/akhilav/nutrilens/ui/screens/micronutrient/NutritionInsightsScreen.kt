package com.akhilav.nutrilens.ui.screens.micronutrient

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.akhilav.nutrilens.viewmodels.micro_nutrient.MicronutrientViewModel
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.compose.cartesian.data.columnModel
import com.patrykandpatrick.vico.compose.cartesian.layer.LineCartesianLayer.LineProvider.Companion.series
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberColumnCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import com.patrykandpatrick.vico.compose.pie.PieChartHost
import com.patrykandpatrick.vico.compose.pie.rememberPieChart
import com.patrykandpatrick.vico.compose.pie.data.PieChartModelProducer
import com.patrykandpatrick.vico.compose.pie.data.pieModel

@Composable
fun NutritionInsightsScreen(
    foodViewModel: MicronutrientViewModel = hiltViewModel(),
){
    val nutrition by foodViewModel.todayNutrition.collectAsStateWithLifecycle()
    val microNutrients by foodViewModel.todayMicronutrients.collectAsStateWithLifecycle()
    val weeklyTrends by foodViewModel.weeklyNutritionTrends.collectAsStateWithLifecycle()

    val weeklyChartModelProducer = remember { CartesianChartModelProducer() }

    LaunchedEffect(weeklyTrends) {
        if (weeklyTrends.isNotEmpty()) {
            weeklyChartModelProducer.runTransaction {
                columnModel {
                    series(
                        weeklyTrends.map {it.date.dayOfWeek.value.toFloat()},
                        weeklyTrends.map { it.calories.toFloat() }
                    )
                }
            }
        }
    }

    val pieModelProducer = remember {
        PieChartModelProducer()
    }

    LaunchedEffect(nutrition) {
        val protein = nutrition.protein ?: 0.0
        val carbs = nutrition.carbohydrates ?: 0.0
        val fat = nutrition.fat ?: 0.0

        if (
            nutrition.protein != null &&
            nutrition.carbohydrates != null &&
            nutrition.fat != null &&
            protein + carbs + fat > 0.0
        ) {
            pieModelProducer.runTransaction {
                pieModel {
                    series(
                        protein.toFloat(),
                        carbs.toFloat(),
                        fat.toFloat()
                    )
                }
            }
        }
    }

    LazyColumn(modifier = Modifier
        .fillMaxSize()
        .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Header
        item{
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {

                Text(
                    text = "Understand your daily nutrition and eating habits",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = LocalDate.now().format(
                        DateTimeFormatter.ofPattern("EEEE, dd MMMM")
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        //Daily Nutrition
        item{
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Daily Nutrition",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = nutrition.calories?.let {
                            "${it.toInt()} kcal"
                        } ?: "-- kcal",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = "Calories consumed today",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    HorizontalDivider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        NutritionMacroValue(
                            label = "Protein",
                            value = nutrition.protein,
                            unit = "g"
                        )

                        NutritionMacroValue(
                            label = "Carbs",
                            value = nutrition.carbohydrates,
                            unit = "g"
                        )

                        NutritionMacroValue(
                            label = "Fat",
                            value = nutrition.fat,
                            unit = "g"
                        )
                    }
                }
            }
        }
        // Macro Distribution Pie Chart
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Macro Distribution",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    if (
                        nutrition.protein != null &&
                        nutrition.carbohydrates != null &&
                        nutrition.fat != null &&
                        (nutrition.protein!! + nutrition.carbohydrates!! + nutrition.fat!!) > 0.0
                    ) {
                        PieChartHost(chart = rememberPieChart(),
                            modelProducer = pieModelProducer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            val totalMacros =
                                (nutrition.protein ?: 0.0) +
                                        (nutrition.carbohydrates ?: 0.0) +
                                        (nutrition.fat ?: 0.0)
                            MacroLegendItem(
                                label = "Protein",
                                color = Color(0xFF4CAF50),
                                value = nutrition.protein,
                                total = totalMacros
                            )

                            MacroLegendItem(
                                label = "Carbs",
                                color = Color(0xFFFF9800),
                                value = nutrition.carbohydrates,
                                total = totalMacros
                            )

                            MacroLegendItem(
                                label = "Fat",
                                color = Color(0xFF2196F3),
                                value = nutrition.fat,
                                total = totalMacros
                            )
                        }
                    } else {
                        Text(
                            text = "Not enough nutrition data to show the chart.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        // Micronutrient Highlights
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Micronutrient Highlights",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    MicroNutrientHighlight(
                        label = "Vitamin C",
                        value = microNutrients.vitaminC,
                        unit = "mg"
                    )

                    MicroNutrientHighlight(
                        label = "Vitamin D",
                        value = microNutrients.vitaminD,
                        unit = "µg"
                    )

                    MicroNutrientHighlight(
                        label = "Calcium",
                        value = microNutrients.calcium,
                        unit = "mg"
                    )

                    MicroNutrientHighlight(
                        label = "Iron",
                        value = microNutrients.iron,
                        unit = "mg"
                    )

                    MicroNutrientHighlight(
                        label = "Magnesium",
                        value = microNutrients.magnesium,
                        unit = "mg"
                    )
                }
            }
        }
        // Daily Nutrition Summary
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Your Nutrition Summary",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = if (nutrition.calories != null) {
                            "You've consumed ${nutrition.calories!!.toInt()} kcal today. Keep tracking your meals to understand your nutrition habits better."
                        } else {
                            "Start adding your food consumption to see your daily nutrition insights here."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }
        // Weekly Calorie Trend
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Weekly Calorie Trends",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    if (weeklyTrends.isNotEmpty()) {
                        CartesianChartHost(
                            chart = rememberCartesianChart(
                                rememberColumnCartesianLayer(),
                                startAxis = VerticalAxis.rememberStart(
                                    title = { "Calories (kcal)" }
                                ),
                                bottomAxis = HorizontalAxis.rememberBottom(
                                    valueFormatter = { _, value, _ ->
                                        when (value.toInt()) {
                                            1 -> "Mon"
                                            2 -> "Tue"
                                            3 -> "Wed"
                                            4 -> "Thu"
                                            5 -> "Fri"
                                            6 -> "Sat"
                                            7 -> "Sun"
                                            else -> ""
                                        }
                                    }
                                )
                            ),
                            modelProducer = weeklyChartModelProducer,
                            modifier = Modifier.fillMaxWidth().height(220.dp)
                        )
                    } else {
                        Text(
                            text = "No nutrition records available for this week.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}


@Composable
private fun NutritionMacroValue(
    label: String,
    value: Double?,
    unit: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = value?.let {
                "${"%.1f".format(it)} $unit"
            } ?: "--",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun MacroLegendItem(
    label: String,
    color: Color,
    value: Double?,
    total: Double
) {

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(color)
            )

            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium
            )
        }

        Text(
            text = value?.let {
                if (total > 0) {
                    "${(it / total * 100).toInt()}%"
                } else {
                    "--"
                }
            } ?: "--",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = value?.let {
                "${"%.1f".format(it)} g"
            } ?: "--",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun MicroNutrientHighlight(
    label: String,
    value: Double?,
    unit: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )

        Text(
            text = value?.let {
                "${"%.2f".format(it)} $unit"
            } ?: "--",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}