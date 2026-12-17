package com.akhilav.nutrilens.ui.screens.FitnessGoals

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.akhilav.nutrilens.ui.component.FitnessGoalSheet
import com.akhilav.nutrilens.ui.component.FitnessGoalToastHandler
import com.akhilav.nutrilens.ui.component.GlassCard
import com.akhilav.nutrilens.ui.screens.weightTrack.WeightHeroCard
import com.akhilav.nutrilens.ui.screens.weightTrack.WeightTrendChart
import com.akhilav.nutrilens.ui.theme.BrandOceanTeal
import com.akhilav.nutrilens.viewmodels.fitnessGoal.FitnessGoalViewModel
import com.akhilav.nutrilens.viewmodels.weightEntry.WeightViewModel
import java.util.Locale

@Composable
fun WeightLossScreen(
    weightViewModel: WeightViewModel = hiltViewModel(),
){
    val fitnessGoalViewModel: FitnessGoalViewModel = hiltViewModel()

    FitnessGoalToastHandler(fitnessGoalViewModel)
    LaunchedEffect(Unit) {
        weightViewModel.syncWeightFromHealthConnect(fitnessGoalViewModel)
    }


    val weightHistory by weightViewModel.weightHistory.collectAsStateWithLifecycle()
    val latestWeight by weightViewModel.latestWeight.collectAsStateWithLifecycle()
    val fitnessGoals by fitnessGoalViewModel.fitnessGoals.collectAsStateWithLifecycle()

    val weightLossGoal = fitnessGoals.firstOrNull {
        it.goalType == "Weight Loss"  && !it.isCompleted
    }

    val currentWeight = latestWeight?.weightKg

    val startingWeight = weightLossGoal?.startingWeightKg ?: 0.0
    val targetWeight = weightLossGoal?.targetValue ?: 0.0
    val lostWeight = weightLossGoal?.currentValue ?: 0.0

    val totalWeightToLose = (startingWeight - targetWeight).coerceAtLeast(0.0)

    val remainingWeight = (totalWeightToLose - lostWeight).coerceAtLeast(0.0)

    val progress = if (totalWeightToLose > 0.0) { (lostWeight / totalWeightToLose).coerceIn(0.0, 1.0).toFloat()
        } else { 0f }

    val weightChartMeasurements = remember(weightHistory) {
        weightHistory.sortedBy { it.recordedAt }.map { it.recordedAt to it.weightKg } }
    var showCreateGoalSheet by rememberSaveable { mutableStateOf(false) }
    var showEditGoalSheet by rememberSaveable { mutableStateOf(false)}

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        item {
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Weight Loss",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Small steps. Consistent progress. A healthier you.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            WeightHeroCard(
                currentWeight = currentWeight, previousWeight = weightHistory.sortedByDescending { it.recordedAt }
                    .getOrNull(1)?.weightKg)
        }

        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Your Weight Loss Goal",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    if (weightLossGoal == null) {
                        Text(
                            text = "You haven't created a weight loss goal yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = {
                                showCreateGoalSheet=true
                                showEditGoalSheet = false
                            }, modifier = Modifier.fillMaxWidth()

                        ) {Text("Create Weight Loss Goal") }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Starting weight",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Text(
                                    text = String.format(
                                        Locale.getDefault(),
                                        "%.1f kg",
                                        startingWeight
                                    ),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Column(
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = "Target weight",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Text(
                                    text = String.format(
                                        Locale.getDefault(),
                                        "%.1f kg",
                                        targetWeight
                                    ),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = BrandOceanTeal
                                )
                            }
                        }

                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(50)),
                            color = BrandOceanTeal,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = String.format(
                                    Locale.getDefault(),
                                    "%.1f kg lost",
                                    lostWeight
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = BrandOceanTeal
                            )

                            Text(
                                text = String.format(
                                    Locale.getDefault(),
                                    "%.1f kg remaining",
                                    remainingWeight
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Text(
                            text = "${(progress * 100).toInt()}% completed",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                      Button(
                          onClick = {showEditGoalSheet = true
                                    showCreateGoalSheet = false
                          },
                          modifier = Modifier.fillMaxWidth()
                      ) { Text("Edit Goal")}

                    }
                }
            }
        }

        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Weight Journey",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Your recorded weight changes over time",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (weightChartMeasurements.isNotEmpty()) {
                        WeightTrendChart(measurements = weightChartMeasurements, unit = "kg")
                    } else {
                        Text(
                            text = "Your weight chart will appear after your first measurement.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if(showCreateGoalSheet){
        FitnessGoalSheet(
            initialGoalType = "Weight Loss",
            allowGoalTypeSelection = false,
            onDismiss = {showCreateGoalSheet=false},
            onSave = {goal ->
                fitnessGoalViewModel.addGoal(goal)
            }
        )
    }
    if(showEditGoalSheet && weightLossGoal != null){
        FitnessGoalSheet(initialGoalType = "Weight Loss", allowGoalTypeSelection = false,
            existingGoal = weightLossGoal, onDismiss = {showEditGoalSheet = false},
            onSave = {updatedGoal ->
                fitnessGoalViewModel.updateGoal(updatedGoal)
            })
    }

}