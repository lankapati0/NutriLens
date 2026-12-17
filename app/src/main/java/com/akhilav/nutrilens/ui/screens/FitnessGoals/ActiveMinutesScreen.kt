package com.akhilav.nutrilens.ui.screens.FitnessGoals

import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.health.connect.client.PermissionController
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.akhilav.nutrilens.ui.component.AppToastType
import com.akhilav.nutrilens.ui.component.FitnessGoalSheet
import com.akhilav.nutrilens.ui.component.FitnessGoalToastHandler
import com.akhilav.nutrilens.ui.component.GlassCard
import com.akhilav.nutrilens.ui.component.LocalAppToast
import com.akhilav.nutrilens.viewmodels.fitnessGoal.FitnessGoalViewModel
import com.akhilav.nutrilens.viewmodels.fitnessGoal.workout.WorkoutViewModel
import java.time.Instant
import java.time.temporal.ChronoUnit

@Composable
fun ActiveMinutesScreen(){
    val fitnessGoalViewModel: FitnessGoalViewModel = hiltViewModel()
    val workoutViewModel: WorkoutViewModel = hiltViewModel()
    val todayActiveMinutes by workoutViewModel.todayActiveMinutes.collectAsStateWithLifecycle()
    val toastController = LocalAppToast.current
    FitnessGoalToastHandler(fitnessGoalViewModel)

    val fitnessGoals by fitnessGoalViewModel.fitnessGoals.collectAsStateWithLifecycle()

    var showCreateGoalSheet by rememberSaveable { mutableStateOf(false) }
    var showEditGoalSheet by rememberSaveable { mutableStateOf(false) }
    val weeklyActiveMinutes by workoutViewModel.weeklyActiveMinutes.collectAsStateWithLifecycle()
    val activeMinutesGoal = fitnessGoals.firstOrNull {
        it.goalType == "Active Minutes" && !it.isCompleted
    }
    LaunchedEffect(Unit) {
        workoutViewModel.refreshTodayActiveMinutes()
        workoutViewModel.refreshWeeklyActiveMinutes()
    }

    var healthConnectMessage by rememberSaveable {
        mutableStateOf("")
    }
    var showWorkoutEntrySheet by rememberSaveable {
        mutableStateOf(false)
    }

    val workoutReadPermissionLauncher =
        rememberLauncherForActivityResult(
            contract = PermissionController.createRequestPermissionResultContract()
        ) { granted ->
            if (workoutViewModel.workoutReadPermission in granted) {
                val endTime = Instant.now()
                val startTime = endTime.minus(30, ChronoUnit.DAYS)

                workoutViewModel.importWorkouts(
                    startTime = startTime,
                    endTime = endTime
                ) { importedCount ->
                    healthConnectMessage =
                        "$importedCount workouts imported from Health Connect"

                    workoutViewModel.refreshTodayActiveMinutes()
                    workoutViewModel.refreshWeeklyActiveMinutes()
                }
            }
        }

    val workoutWritePermissionLauncher =
        rememberLauncherForActivityResult(
            contract = PermissionController.createRequestPermissionResultContract()
        ) { granted ->
            if (workoutViewModel.workoutWritePermission in granted) {
                val endTime = System.currentTimeMillis()
                val startTime = Instant.now()
                    .minus(30, ChronoUnit.DAYS)
                    .toEpochMilli()

                workoutViewModel.syncPendingWorkouts(
                    startTime = startTime,
                    endTime = endTime
                ) { syncedCount ->
                    healthConnectMessage =
                        "$syncedCount workouts synced to Health Connect"

                    workoutViewModel.refreshTodayActiveMinutes()
                    workoutViewModel.refreshWeeklyActiveMinutes()
                }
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
                        text = "Active Minutes Goal",
                        style = MaterialTheme.typography.titleLarge
                    )

                    if (activeMinutesGoal != null) {
                        val targetMinutes = activeMinutesGoal.targetValue
                            .toInt()
                            .coerceAtLeast(1)

                        val progress = (
                                todayActiveMinutes.toFloat() / targetMinutes
                                ).coerceIn(0f, 1f)

                        val remainingMinutes = (
                                targetMinutes - todayActiveMinutes
                                ).coerceAtLeast(0)

                        Text(
                            text = "$todayActiveMinutes / $targetMinutes",
                            style = MaterialTheme.typography.headlineLarge
                        )

                        Text("active minutes today")

                        LinearProgressIndicator(progress = { progress },modifier = Modifier.fillMaxWidth())

                        if (remainingMinutes > 0) {
                            Text("$remainingMinutes minutes remaining to reach your goal.")
                        } else {
                            Text(
                                text = "Daily goal completed!",
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                    } else {
                        Text(
                            text = "$todayActiveMinutes minutes",
                            style = MaterialTheme.typography.headlineLarge
                        )

                        Text("active minutes today")

                        Text("You haven't created an active minutes goal yet.")

                        Button(
                            onClick = {
                                showCreateGoalSheet = true
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Create Active Minutes Goal")
                        }
                    }
                }
            }
        }
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Weekly Activity",
                        style = MaterialTheme.typography.titleLarge
                    )

                    val totalWeeklyMinutes = weeklyActiveMinutes.sumOf {
                        it.minutes
                    }

                    Text(
                        text = "$totalWeeklyMinutes minutes",
                        style = MaterialTheme.typography.headlineMedium
                    )

                    Text(
                        text = "Total active time in the last 7 days",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    val maxMinutes = weeklyActiveMinutes
                        .maxOfOrNull { it.minutes }
                        ?.coerceAtLeast(1) ?: 1

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        weeklyActiveMinutes.forEach { day ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = day.minutes.toString(),
                                    style = MaterialTheme.typography.labelSmall
                                )

                                Box(
                                    modifier = Modifier
                                        .width(20.dp)
                                        .height(
                                            (day.minutes.toFloat() / maxMinutes * 100f)
                                                .coerceAtLeast(
                                                    if (day.minutes > 0) 6f else 0f
                                                ).dp
                                        )
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(
                                            MaterialTheme.colorScheme.primary
                                        )
                                )

                                Text(
                                    text = day.date.dayOfWeek
                                        .name
                                        .take(3),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                }
            }
        }
        // Log Activity
        item {
            Button(
                onClick = {
                    showWorkoutEntrySheet = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Log Activity")
            }
        }

        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Health Connect",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Button(
                        onClick = {
                            workoutReadPermissionLauncher.launch(
                                setOf(workoutViewModel.workoutReadPermission)
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Import from Health Connect")
                    }

                    OutlinedButton(
                        onClick = {
                            workoutWritePermissionLauncher.launch(
                                setOf(workoutViewModel.workoutWritePermission)
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Sync to Health Connect")
                    }

                    if (healthConnectMessage.isNotEmpty()) {
                        toastController.show(healthConnectMessage, AppToastType.SUCCESS)
/*                        Text(
                            text = healthConnectMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )*/
                    }
                }
            }
        }

        if (activeMinutesGoal != null) {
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
        FitnessGoalSheet(
            initialGoalType = "Active Minutes",
            allowGoalTypeSelection = false,
            onDismiss = {
                showCreateGoalSheet = false
            },
            onSave = { goal ->
                fitnessGoalViewModel.addGoal(goal)
            }
        )
    }
    if (showEditGoalSheet && activeMinutesGoal != null) {
        FitnessGoalSheet(
            initialGoalType = "Active Minutes",
            allowGoalTypeSelection = false,
            existingGoal = activeMinutesGoal,
            onDismiss = {
                showEditGoalSheet = false
            },
            onSave = { updatedGoal ->
                fitnessGoalViewModel.updateGoal(updatedGoal)
            }
        )
    }

    if (showWorkoutEntrySheet) {
        WorkoutEntrySheet(
            onDismiss = {
                showWorkoutEntrySheet = false
            },
            onSave = { title, exerciseType, startTime, endTime, calories, notes ->

                workoutViewModel.saveWorkout(
                    title = title,
                    exerciseType = exerciseType,
                    startTime = startTime,
                    endTime = endTime,
                    caloriesBurned = calories,
                    notes = notes,
                    onSaved = {workoutViewModel.refreshTodayActiveMinutes()}
                )

                showWorkoutEntrySheet = false

                workoutViewModel.refreshTodayActiveMinutes()
                workoutViewModel.refreshWeeklyActiveMinutes()
            }
        )
    }

}