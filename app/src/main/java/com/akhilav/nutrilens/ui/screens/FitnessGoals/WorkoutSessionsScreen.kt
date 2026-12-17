package com.akhilav.nutrilens.ui.screens.FitnessGoals

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.akhilav.nutrilens.ui.component.FitnessGoalSheet
import com.akhilav.nutrilens.ui.component.FitnessGoalToastHandler
import com.akhilav.nutrilens.ui.component.GlassCard
import com.akhilav.nutrilens.viewmodels.fitnessGoal.FitnessGoalViewModel
import com.akhilav.nutrilens.viewmodels.fitnessGoal.workout.WorkoutViewModel
import java.time.Instant
import java.time.temporal.ChronoUnit

@Composable
fun WorkoutSessionsScreen(){
    val fitnessGoalViewModel: FitnessGoalViewModel = hiltViewModel()
    val workoutViewModel: WorkoutViewModel = hiltViewModel()
    FitnessGoalToastHandler(fitnessGoalViewModel)
    val fitnessGoals by fitnessGoalViewModel.fitnessGoals.collectAsStateWithLifecycle()
    val coroutineScope = rememberCoroutineScope()
    val workouts by workoutViewModel.workouts.collectAsStateWithLifecycle(initialValue = emptyList())
    var showCreateGoalSheet by rememberSaveable { mutableStateOf(false) }
    var showEditGoalSheet by rememberSaveable { mutableStateOf(false) }
    var showAddWorkoutSheet by rememberSaveable {mutableStateOf(false)}
    var workoutImportMessage by rememberSaveable {mutableStateOf<String?>(null) }
    val workoutPermissionLauncher = rememberLauncherForActivityResult(
        contract = workoutViewModel.requestWorkoutPermissionActivityContract()
    ) { permissions ->

        if (workoutViewModel.workoutReadPermission in permissions) {

            val endTime = Instant.now()
            val startTime = endTime.minus(30, ChronoUnit.DAYS)

            workoutViewModel.importWorkouts(
                startTime = startTime,
                endTime = endTime
            ) { importedCount ->
                workoutImportMessage = if (importedCount > 0) {
                    "$importedCount workouts imported successfully."
                } else {
                    "No new workouts found in Health Connect."
                }
            }
        }
    }
    val workoutWritePermissionLauncher = rememberLauncherForActivityResult(
        contract = workoutViewModel.requestWorkoutPermissionActivityContract()
    ) { permissions ->

        if (workoutViewModel.workoutWritePermission in permissions) {

            val endTime = System.currentTimeMillis()
            val startTime = endTime - (30L * 24 * 60 * 60 * 1000)

            workoutViewModel.syncPendingWorkouts(
                startTime = startTime,
                endTime = endTime
            ) { syncedCount ->

                workoutImportMessage = if (syncedCount > 0) {
                    "$syncedCount workouts synced to Health Connect."
                } else {
                    "No pending workouts to sync."
                }
            }
        }
    }


    val workoutGoal = fitnessGoals.firstOrNull {
        it.goalType == "Workout Sessions" && !it.isCompleted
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
                        text = "Workout Goal",
                        style = MaterialTheme.typography.titleLarge
                    )

                    if (workoutGoal != null) {
                        Text(
                            text = workoutGoal.targetValue.toInt().toString(),
                            style = MaterialTheme.typography.headlineLarge
                        )
                        Text("workout sessions")
                        Text("Your workout target is set.")
                    } else {
                        Text("You haven't created a workout goal yet.")

                        Button(
                            onClick = {
                                showCreateGoalSheet = true
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Create Workout Goal")
                        }
                    }
                }
            }
        }

        if (workoutGoal != null) {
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

        item {
            Button(
                onClick = {
                    showAddWorkoutSheet = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Record Workout")
            }
        }
        // Import Workout from Health Connect
        item {
            OutlinedButton(
                onClick = {
                    workoutPermissionLauncher.launch(
                        setOf(workoutViewModel.workoutReadPermission)
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Sync,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Import from Health Connect")
            }
        }
        item {
            OutlinedButton(
                onClick = {
                    workoutWritePermissionLauncher.launch(
                        setOf(workoutViewModel.workoutWritePermission)
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.CloudUpload,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Sync to Health Connect")
            }
        }
        item {
            workoutImportMessage?.let { message ->
                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        // Workout History Heading
        item {
            Text(
                text = "Workout History",
                style = MaterialTheme.typography.titleLarge
            )
        }

        if (workouts.isEmpty()) {
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "No workouts yet",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            text = "Your recorded and imported workouts will appear here."
                        )
                    }
                }
            }
        } else {
            items(
                items = workouts,
                key = { it.id }
            ) { workout ->

                GlassCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = workout.title,
                            style = MaterialTheme.typography.titleMedium
                        )

                        val durationMinutes =
                            (workout.endTime - workout.startTime) / 60_000

                        Text("Duration: $durationMinutes minutes")

                        workout.caloriesBurned?.let { calories ->
                            Text("Calories: ${calories.toInt()} kcal")
                        }

                        Text(
                            text = if (workout.source == "HEALTH_CONNECT") {
                                "Imported from Health Connect"
                            } else {
                                "Recorded in NutriLens"
                            },
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }

    if (showCreateGoalSheet) {
        FitnessGoalSheet(initialGoalType = "Workout Sessions", allowGoalTypeSelection = false,
            onDismiss = {
                showCreateGoalSheet = false
            },
            onSave = { goal ->
                fitnessGoalViewModel.addGoal(goal)
            }
        )
    }
    if (showEditGoalSheet && workoutGoal != null) {
        FitnessGoalSheet(
            initialGoalType = "Workout Sessions",
            allowGoalTypeSelection = false,
            existingGoal = workoutGoal,
            onDismiss = {
                showEditGoalSheet = false
            },
            onSave = { updatedGoal ->
                fitnessGoalViewModel.updateGoal(updatedGoal)
            }
        )
    }
    if(showAddWorkoutSheet){
        WorkoutEntrySheet(
            onDismiss = {showAddWorkoutSheet = false},
            onSave = {title, exerciseType, startTime, endTime, calories, notes ->
                workoutViewModel.saveWorkout(title = title, exerciseType = exerciseType, startTime = startTime,
                    endTime = endTime, caloriesBurned = calories,notes = notes){
                    showAddWorkoutSheet = false
                }
            }
        )
    }

}



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutEntrySheet(
    onDismiss: () -> Unit,
    onSave: (title: String, exerciseType: Int, startTime: Long, endTime: Long, calories: Double?, notes: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("30") }
    var calories by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    var selectedExercise by remember { mutableStateOf("Running") }
    var exerciseMenuExpanded by remember { mutableStateOf(false) }

    val exerciseTypes = listOf("Running" to ExerciseSessionRecord.EXERCISE_TYPE_RUNNING,
        "Walking" to ExerciseSessionRecord.EXERCISE_TYPE_WALKING,
        "Cycling" to ExerciseSessionRecord.EXERCISE_TYPE_BIKING,
        "Strength Training" to ExerciseSessionRecord.EXERCISE_TYPE_STRENGTH_TRAINING,
        "Yoga" to ExerciseSessionRecord.EXERCISE_TYPE_YOGA,
        "Swimming" to ExerciseSessionRecord.EXERCISE_TYPE_SWIMMING_POOL,
        "Other" to ExerciseSessionRecord.EXERCISE_TYPE_OTHER_WORKOUT
    )

    val durationValue = duration.toIntOrNull()
    val isValid = title.isNotBlank() &&
            durationValue != null &&
            durationValue > 0

    ModalBottomSheet (
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Record Workout",
                style = MaterialTheme.typography.titleLarge
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Workout name") },
                placeholder = { Text("e.g. Morning Run") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Exercise Type",
                    style = MaterialTheme.typography.labelLarge
                )

                exerciseTypes.forEach { (name, _) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (selectedExercise == name)
                                    MaterialTheme.colorScheme.primaryContainer
                                else
                                    MaterialTheme.colorScheme.surface
                            )
                            .clickable {
                                selectedExercise = name
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedExercise == name,
                            onClick = {
                                selectedExercise = name
                            }
                        )

                        Text(
                            text = name,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
            }

            OutlinedTextField(
                value = duration,
                onValueChange = {
                    duration = it.filter(Char::isDigit)
                },
                label = { Text("Duration (minutes)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = calories,
                onValueChange = {
                    calories = it.filter { char ->
                        char.isDigit() || char == '.'
                    }
                },
                label = { Text("Calories burned (optional)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (optional)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )

            Button(
                onClick = {
                    val endTime = System.currentTimeMillis()
                    val startTime = endTime -
                            (durationValue!!.toLong() * 60_000L)

                    val exerciseType = exerciseTypes
                        .first { it.first == selectedExercise }
                        .second

                    onSave(
                        title.trim(),
                        exerciseType,
                        startTime,
                        endTime,
                        calories.toDoubleOrNull(),
                        notes.trim()
                    )
                },
                enabled = isValid,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Workout")
            }
        }
    }
}
