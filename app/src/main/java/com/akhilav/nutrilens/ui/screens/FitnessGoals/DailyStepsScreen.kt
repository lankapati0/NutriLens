package com.akhilav.nutrilens.ui.screens.FitnessGoals

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.Text
import com.akhilav.nutrilens.ui.component.FitnessGoalSheet
import com.akhilav.nutrilens.ui.component.FitnessGoalToastHandler
import com.akhilav.nutrilens.ui.component.GlassCard
import com.akhilav.nutrilens.ui.theme.BrandDeepTeal
import com.akhilav.nutrilens.ui.theme.BrandOceanTeal
import com.akhilav.nutrilens.viewmodels.HealthConnect.HealthConnectViewModel
import com.akhilav.nutrilens.viewmodels.fitnessGoal.FitnessGoalViewModel

@Composable
fun DailyStepsScreen(healthConnectViewModel: HealthConnectViewModel){
    val fitnessGoalViewModel: FitnessGoalViewModel = hiltViewModel()
    FitnessGoalToastHandler(fitnessGoalViewModel)
    val fitnessGoals by fitnessGoalViewModel.fitnessGoals.collectAsStateWithLifecycle()
    var showCreateGoalSheet by rememberSaveable { mutableStateOf(false) }
    var showEditGoalSheet by rememberSaveable { mutableStateOf(false) }
    val lifecyclerOwner = LocalLifecycleOwner.current
    val dailyStepsGoal = fitnessGoals.firstOrNull {
        it.goalType == "Daily Steps" && !it.isCompleted
    }

    DisposableEffect(lifecyclerOwner,healthConnectViewModel) {
        val observer = LifecycleEventObserver{_,event ->
            if(event == Lifecycle.Event.ON_RESUME){
                healthConnectViewModel.refreshDailySteps()
            }
        }
        lifecyclerOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecyclerOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(fitnessGoals) {
        fitnessGoals.forEach { goal ->
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Daily Step Goal",
                        style = MaterialTheme.typography.titleLarge
                    )

                    if (dailyStepsGoal != null) {
                        Text("steps per day")

                        Text(
                            text = "${dailyStepsGoal.currentValue.toInt()} / ${dailyStepsGoal.targetValue.toInt()} steps",
                            style = MaterialTheme.typography.titleMedium
                        )

                        LinearProgressIndicator(
                            progress = {
                                if (dailyStepsGoal.targetValue > 0) {
                                    (dailyStepsGoal.currentValue / dailyStepsGoal.targetValue).toFloat().coerceIn(0f, 1f)
                                } else {
                                    0f
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            color = BrandOceanTeal
                        )

                        Text("Your daily step progress")
                    } else {
                        Text("You haven't created a daily step goal yet.")

                        Button(
                            onClick = {
                                showCreateGoalSheet = true
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors=ButtonDefaults.buttonColors(
                                containerColor = BrandOceanTeal,
                                contentColor = Color.White
                            )
                        ) {
                            Text("Create Daily Steps Goal")
                        }
                    }
                }
            }
        }

        if (dailyStepsGoal != null) {
            item {
                Button(
                    onClick = {
                        showEditGoalSheet = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors=ButtonDefaults.buttonColors(
                        containerColor = BrandDeepTeal,
                        contentColor = Color.White
                    )
                ) {
                    Text("Edit Goal")
                }
            }
        }
    }

    if (showCreateGoalSheet) {
        FitnessGoalSheet(initialGoalType = "Daily Steps", allowGoalTypeSelection = false,
            onDismiss = {
                showCreateGoalSheet = false
            },
            onSave = { goal ->
                fitnessGoalViewModel.addGoal(goal)
            }
        )
    }
    if (showEditGoalSheet && dailyStepsGoal != null) {
        FitnessGoalSheet(initialGoalType = "Daily Steps", allowGoalTypeSelection = false,
            onDismiss = {
                showEditGoalSheet = false
            },
            existingGoal = dailyStepsGoal,
            onSave = { goal ->
                fitnessGoalViewModel.updateGoal(goal)
            }
        )
    }


}