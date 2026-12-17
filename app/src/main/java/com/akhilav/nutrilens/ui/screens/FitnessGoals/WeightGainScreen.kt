package com.akhilav.nutrilens.ui.screens.FitnessGoals

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.akhilav.nutrilens.ui.component.FitnessGoalSheet
import com.akhilav.nutrilens.ui.component.FitnessGoalToastHandler
import com.akhilav.nutrilens.ui.component.GlassCard
import com.akhilav.nutrilens.ui.screens.weightTrack.WeightTrendChart
import com.akhilav.nutrilens.viewmodels.fitnessGoal.FitnessGoalViewModel
import com.akhilav.nutrilens.viewmodels.weightEntry.WeightViewModel

@Composable
fun WeightGainScreen(
    weightViewModel: WeightViewModel = hiltViewModel(),
){
    val fitnessGoalViewModel: FitnessGoalViewModel = hiltViewModel()

    LaunchedEffect(Unit) {
        weightViewModel.syncWeightFromHealthConnect(fitnessGoalViewModel)
    }
    FitnessGoalToastHandler(fitnessGoalViewModel)
    val latestWeight by weightViewModel.latestWeight.collectAsStateWithLifecycle()
    val weightHistory by weightViewModel.weightHistory.collectAsStateWithLifecycle()
    val fitnessGoals by fitnessGoalViewModel.fitnessGoals.collectAsStateWithLifecycle()

    var showCreateGoalSheet by rememberSaveable { mutableStateOf(false) }
    var showEditGoalSheet by rememberSaveable { mutableStateOf(false) }

    val weightGainGoal = fitnessGoals.firstOrNull {
        it.goalType == "Weight Gain" && !it.isCompleted
    }

    val currentWeight = latestWeight?.weightKg
    val weightChartMeasurements = remember(weightHistory) { weightHistory.sortedBy { it.recordedAt }
        .map { it.recordedAt to it.weightKg } }

    val startingWeight = weightGainGoal?.startingWeightKg ?: 0.0
    val targetWeight = weightGainGoal?.targetValue ?: 0.0

    val gainedWeight = if (currentWeight != null && startingWeight > 0) {
        (currentWeight - startingWeight).coerceAtLeast(0.0)
    } else 0.0

    val remainingWeight = if (currentWeight != null) {
        (targetWeight - currentWeight).coerceAtLeast(0.0)
    } else 0.0

    val progress = if (targetWeight > startingWeight && currentWeight != null) {
        ((currentWeight - startingWeight) /
                (targetWeight - startingWeight))
            .coerceIn(0.0, 1.0).toFloat()
    } else 0f

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Current Weight")
                    Text(
                        text = currentWeight?.let { "$it kg" } ?: "-- kg",
                        style = MaterialTheme.typography.headlineLarge
                    )
                }
            }
        }

        item {
            if (weightGainGoal != null) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            "Your Weight Gain Goal",
                            style = MaterialTheme.typography.titleLarge
                        )

                        Text("Starting weight: $startingWeight kg")
                        Text("Target weight: $targetWeight kg")
                        Text("Weight gained: $gainedWeight kg")
                        Text("Remaining: $remainingWeight kg")

                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text("${(progress * 100).toInt()}% completed")
                    }
                    Button(
                        onClick = {showEditGoalSheet = true},
                        modifier = Modifier.fillMaxWidth().padding( 8.dp)
                    ) { Text("Edit Goal") }
                }

            } else {
                GlassCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            "No active weight gain goal",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text("Create a target weight to start tracking your progress.")

                        Button(
                            onClick = {
                                showCreateGoalSheet = true
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Create Weight Gain Goal")
                        }
                    }
                }
            }
        }
        item {
            GlassCard(modifier =Modifier.fillMaxWidth()){
                Column(modifier=Modifier.padding(18.dp),verticalArrangement = Arrangement.spacedBy(12.dp)){
                    Text(
                        text = "Weight Journey",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = "Your recorded weight changes over time",
                        style = MaterialTheme.typography.bodySmall
                    )

                    if (weightChartMeasurements.isNotEmpty()) {
                        WeightTrendChart(
                            measurements = weightChartMeasurements,
                            unit = "kg"
                        )
                    } else {
                        Text(
                            text = "Your weight chart will appear after your first measurement."
                        )
                    }
                }
            }
        }
    }

    if (showCreateGoalSheet) {
        FitnessGoalSheet(initialGoalType = "Weight Gain", allowGoalTypeSelection = false,
            onDismiss = {
                showCreateGoalSheet = false
            },
            onSave = { goal ->
                fitnessGoalViewModel.addGoal(goal)
            }
        )
    }
    if(showEditGoalSheet && weightGainGoal != null){
        FitnessGoalSheet(
            initialGoalType = "Weight Gain",
            allowGoalTypeSelection = false,
            existingGoal = weightGainGoal,
            onDismiss = {
                showEditGoalSheet = false
            },
            onSave = { updatedGoal ->
                fitnessGoalViewModel.updateGoal(updatedGoal)
            }
        )
    }

}