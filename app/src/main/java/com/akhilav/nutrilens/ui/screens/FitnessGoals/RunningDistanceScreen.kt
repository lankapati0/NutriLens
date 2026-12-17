package com.akhilav.nutrilens.ui.screens.FitnessGoals

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.akhilav.nutrilens.ui.component.FitnessGoalSheet
import com.akhilav.nutrilens.ui.component.FitnessGoalToastHandler
import com.akhilav.nutrilens.ui.component.GlassCard
import com.akhilav.nutrilens.viewmodels.HealthConnect.HealthConnectViewModel
import com.akhilav.nutrilens.viewmodels.fitnessGoal.FitnessGoalViewModel


@Composable
fun RunningDistanceScreen(
    healthConnectViewModel: HealthConnectViewModel
) {
    val fitnessGoalViewModel: FitnessGoalViewModel = hiltViewModel()
    FitnessGoalToastHandler(fitnessGoalViewModel)
    val fitnessGoals by fitnessGoalViewModel.fitnessGoals.collectAsStateWithLifecycle()
    val isRefreshing by healthConnectViewModel.isRefreshingRunningDistance.collectAsStateWithLifecycle()

    var showCreateGoalSheet by rememberSaveable() { mutableStateOf(false) }
    var showEditGoalSheet by rememberSaveable() { mutableStateOf(false) }

    val runningGoal = fitnessGoals.firstOrNull {
        it.goalType == "Running Distance"
    }
    val completedDistance = runningGoal?.currentValue ?: 0.0
    val targetDistance = runningGoal?.targetValue ?: 0.0

    val progress = if (targetDistance > 0) {
        (completedDistance / targetDistance).coerceIn(0.0, 1.0)
    } else {
        0.0
    }

    val remainingDistance = (targetDistance - completedDistance).coerceAtLeast(0.0)
    val lifeCycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifeCycleOwner,healthConnectViewModel) {
        val observer = LifecycleEventObserver{_,event ->
            if(event == Lifecycle.Event.ON_RESUME){
                healthConnectViewModel.refreshRunningDistance()
            }
        }
        lifeCycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifeCycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        item {
            GlassCard (
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Running Goal",
                        style = MaterialTheme.typography.titleLarge
                    )

                    if (runningGoal != null) {
                        Text(
                            text = "${"%.2f".format(completedDistance)} km",
                            style = MaterialTheme.typography.headlineLarge
                        )

                        Text(
                            text = "of ${"%.2f".format(targetDistance)} km completed"
                        )

                        LinearProgressIndicator(
                            progress = { progress.toFloat() },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(
                            text = if (runningGoal.isCompleted) {
                                "Running goal completed!"
                            } else {
                                "${"%.2f".format(remainingDistance)} km remaining"
                            }
                        )

                        OutlinedButton(
                            onClick = {
                                healthConnectViewModel.refreshRunningDistance1()
                            },
                            enabled = !isRefreshing,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (isRefreshing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp
                                )

                                Spacer(modifier = Modifier.width(8.dp))

                                Text("Refreshing...")
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = null
                                )

                                Spacer(modifier = Modifier.width(8.dp))

                                Text("Refresh Progress")
                            }
                        }
                    } else {
                        Text("You haven't created a running goal yet.")

                        Button(
                            onClick = {
                                showCreateGoalSheet = true
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Create Running Goal")
                        }
                    }
                }
            }
        }

        if (runningGoal != null) {
            item {
                Button(
                    onClick = {
                        showEditGoalSheet = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Edit Goal")
                }
            }
        }
    }

    if (showCreateGoalSheet) {
        FitnessGoalSheet(initialGoalType = "Running Distance", allowGoalTypeSelection = false,
            onDismiss = {
                showCreateGoalSheet = false
            },
            onSave = { goal ->
                fitnessGoalViewModel.addGoal(goal)
            }
        )
    }
    if (showEditGoalSheet && runningGoal != null) {
        FitnessGoalSheet(
            initialGoalType = "Running Distance",
            allowGoalTypeSelection = false,
            existingGoal = runningGoal,
            onDismiss = {
                showEditGoalSheet = false
            },
            onSave = { updatedGoal ->
                fitnessGoalViewModel.updateGoal(updatedGoal)
            }
        )
    }
}
