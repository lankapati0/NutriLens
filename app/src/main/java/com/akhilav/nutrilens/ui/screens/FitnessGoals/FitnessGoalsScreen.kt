package com.akhilav.nutrilens.ui.screens.FitnessGoals

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.akhilav.nutrilens.data.local.entity.FitnessGoalEntity
import com.akhilav.nutrilens.viewmodels.fitnessGoal.FitnessGoalViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FitnessGoalsScreen(
    viewModel: FitnessGoalViewModel = hiltViewModel()
){
    val fitnessGoals by viewModel.fitnessGoals.collectAsStateWithLifecycle()
    var showGoalSheet by remember { mutableStateOf(false) }
    var showProgressSheet by remember { mutableStateOf(false) }
    var selectedGoal by remember { mutableStateOf<FitnessGoalEntity?>(null) }
    var updatedProgress by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ){
        item {
            Text(
                text = "Set your goals and track your progress",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        // Fitness Overview
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 2.dp
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Fitness Overview",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Your fitness journey starts with a goal.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Active Goals")
                        Text(
                            text = fitnessGoals.count { !it.isCompleted }.toString(),
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Completed Goals")
                        Text(
                            text = fitnessGoals.count { it.isCompleted }.toString(),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
        // Your Fitness Goals
        item {
            if (fitnessGoals.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(
                            alpha = 0.4f
                        )
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Flag,
                            contentDescription = null,
                            modifier = Modifier.size(40.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )

                        Text(
                            text = "No Goals Yet",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Create your first fitness goal and start tracking your progress.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
        // Saved Fitness Goals
        items(fitnessGoals) { goal ->

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = goal.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "${goal.targetValue} ${goal.unit}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Text(
                                text = "Target date: ${
                                    SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                                        .format(Date(goal.targetDate))
                                }",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        IconButton(
                            onClick = {
                                viewModel.deleteGoal(goal)
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Delete goal",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }

                    val progress = if (goal.targetValue > 0) {
                        (goal.currentValue / goal.targetValue)
                            .toFloat()
                            .coerceIn(0f, 1f)
                    } else {
                        0f
                    }

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    if (goal.isCompleted) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF2E9D65),
                                modifier = Modifier.size(18.dp)
                            )

                            Text(
                                text = "Completed",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2E9D65)
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            selectedGoal = goal
                            updatedProgress = goal.currentValue.toString()
                            showProgressSheet = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Text("Update Progress")
                    }


                    Text(
                        text = "${goal.currentValue} / ${goal.targetValue} ${goal.unit}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        // Create Fitness Goal
        item {
            Button(
                onClick = {showGoalSheet = true},
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "Create Fitness Goal",
                    fontWeight = FontWeight.SemiBold
                )
            }
        }


    }



    if(showGoalSheet){
        ModalBottomSheet(
            onDismissRequest = {
                showGoalSheet = false
            }
        ) {
            var selectedGoalType by remember {
                mutableStateOf("Weight Loss")
            }
            var targetValue by remember {
                mutableStateOf("")
            }
            var targetDate by remember {
                mutableStateOf(System.currentTimeMillis())
            }
            val goalUnit = when (selectedGoalType) {
                "Weight Loss", "Weight Gain" -> "kg"
                "Daily Steps" -> "steps"
                "Workout Sessions" -> "sessions"
                "Running Distance" -> "km"
                "Active Minutes" -> "minutes"
                else -> ""
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Create Fitness Goal",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Set a personal fitness target and track your progress.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = "Goal Type",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "Weight Loss",
                        "Weight Gain",
                        "Daily Steps",
                        "Workout Sessions",
                        "Running Distance",
                        "Active Minutes"
                    ).forEach { goal ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (selectedGoalType == goal)
                                        MaterialTheme.colorScheme.primaryContainer
                                    else
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                )
                                .clickable {
                                    selectedGoalType = goal
                                }
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedGoalType == goal,
                                onClick = {
                                    selectedGoalType = goal
                                }
                            )

                            Text(
                                text = goal,
                                modifier = Modifier.padding(start = 8.dp),
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = targetValue,
                    onValueChange = {
                        targetValue = it
                    },
                    label = {
                        Text("Target ($goalUnit)")
                    },
                    placeholder = {
                        Text("Enter your target")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    )
                )
                var showDatePicker by remember {
                    mutableStateOf(false)
                }
                OutlinedButton(
                    onClick = {
                        showDatePicker = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Choose Target Date"
                    )
                }
                if (showDatePicker) {
                    val datePickerState = rememberDatePickerState(
                        initialSelectedDateMillis = targetDate
                    )

                    DatePickerDialog(
                        onDismissRequest = {
                            showDatePicker = false
                        },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    datePickerState.selectedDateMillis?.let {
                                        targetDate = it
                                    }
                                    showDatePicker = false
                                }
                            ) {
                                Text("Confirm")
                            }
                        },
                        dismissButton = {
                            TextButton(
                                onClick = {
                                    showDatePicker = false
                                }
                            ) {
                                Text("Cancel")
                            }
                        }
                    ) {
                        DatePicker(state = datePickerState)
                    }
                }

                Button(
                    onClick = {
                        val value = targetValue.toDoubleOrNull()

                        if (value != null && value > 0) {
                            viewModel.addGoal(
                                FitnessGoalEntity(
                                    title = selectedGoalType,
                                    goalType = selectedGoalType,
                                    targetValue = value,
                                    currentValue = 0.0,
                                    unit = goalUnit,
                                    startDate = System.currentTimeMillis(),
                                    targetDate = targetDate,
                                    isCompleted = false
                                )
                            )

                            showGoalSheet = false
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    enabled = (targetValue.toDoubleOrNull() ?: 0.0) > 0,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = "Save Fitness Goal",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

    }

    if (showProgressSheet && selectedGoal != null) {
        ModalBottomSheet(
            onDismissRequest = {
                showProgressSheet = false
                selectedGoal = null
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Update Progress",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "${selectedGoal!!.title} — Target: ${selectedGoal!!.targetValue} ${selectedGoal!!.unit}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = updatedProgress,
                    onValueChange = { updatedProgress = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text("Current Progress (${selectedGoal!!.unit})")
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    )
                )

                Button(
                    onClick = {
                        val value = updatedProgress.toDoubleOrNull()

                        if (value != null && value >= 0) {
                            val goal = selectedGoal!!

                            viewModel.updateGoal(
                                goal.copy(
                                    currentValue = value,
                                    isCompleted = value >= goal.targetValue
                                )
                            )

                            showProgressSheet = false
                            selectedGoal = null
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    enabled = (updatedProgress.toDoubleOrNull() ?: -1.0) >= 0,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = "Save Progress",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}