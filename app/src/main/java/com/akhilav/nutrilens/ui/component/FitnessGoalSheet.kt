package com.akhilav.nutrilens.ui.component

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.akhilav.nutrilens.data.local.entity.FitnessGoalEntity
import com.akhilav.nutrilens.viewmodels.weightEntry.WeightViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FitnessGoalSheet(initialGoalType: String? = null, allowGoalTypeSelection: Boolean = true, onDismiss: () -> Unit,
                     existingGoal: FitnessGoalEntity?=null, onSave: (FitnessGoalEntity) -> Unit,
                     weightViewModel: WeightViewModel = hiltViewModel()){
    val goalTypes = listOf(
        "Weight Loss",
        "Weight Gain",
        "Daily Steps",
        "Workout Sessions",
        "Running Distance",
        "Active Minutes"
    )

    val latestWeight by weightViewModel.latestWeight.collectAsStateWithLifecycle()
    var validationMessage by rememberSaveable { mutableStateOf("") }

    val units = mapOf(
        "Weight Loss" to "kg",
        "Weight Gain" to "kg",
        "Daily Steps" to "steps",
        "Workout Sessions" to "sessions",
        "Running Distance" to "km",
        "Active Minutes" to "minutes"
    )
    var selectedGoalType by rememberSaveable {
        mutableStateOf(existingGoal?.goalType ?: initialGoalType ?: goalTypes.first())
    }

    var targetValue by rememberSaveable {
        mutableStateOf(existingGoal?.targetValue?.toString() ?: "")
    }

    var durationDays by rememberSaveable {
        mutableStateOf(
            existingGoal?.let {
                val remaining = it.targetDate - System.currentTimeMillis()
                ((remaining / (24L * 60L * 60L * 1000L)).coerceAtLeast(1L)).toString()
            } ?: "30"
        )
    }

    var expanded by remember {
        mutableStateOf(false)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = if(existingGoal == null){
                    "Create Fitness Goal"
                } else {
                    "Edit Fitness Goal"
                },
                style = MaterialTheme.typography.headlineSmall
            )

            Text(
                text = "Choose your goal and set a target.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (allowGoalTypeSelection) {
                Box {
                    OutlinedTextField(
                        value = selectedGoalType,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Goal Type") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(
                                expanded = expanded
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expanded = true }
                    )

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        goalTypes.forEach { type ->
                            DropdownMenuItem(
                                text = { Text(type) },
                                onClick = {
                                    selectedGoalType = type
                                    targetValue = ""
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            } else {
                Text(
                    text = selectedGoalType,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            OutlinedTextField(
                value = targetValue,
                onValueChange = { input ->
                    if (input.isEmpty() || input.toDoubleOrNull() != null) {
                        targetValue = input
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                label = {
                    Text(
                        when (selectedGoalType) {
                            "Weight Loss" -> "Weight to lose (kg)"
                            "Weight Gain" -> "Target body weight (kg)"
                            "Daily Steps" -> "Daily step target"
                            "Workout Sessions" -> "Target sessions"
                            "Running Distance" -> "Target distance (km)"
                            else -> "Target active minutes"
                        }
                    )
                },
                suffix = {
                    Text(units[selectedGoalType] ?: "")
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal
                )
            )

            OutlinedTextField(
                value = durationDays,
                onValueChange = { input ->
                    if (input.all { it.isDigit() }) {
                        durationDays = input
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Goal duration") },
                suffix = { Text("days") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                )
            )

            if(validationMessage.isNotEmpty()){
                Text(
                    text = validationMessage,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            val currentWeight = latestWeight?.weightKg
            val startingWeight = existingGoal?.startingWeightKg?.takeIf { it>0.0 } ?: currentWeight ?: 0.0
            Button(
                onClick = {
                    val target = targetValue.toDoubleOrNull()
                    val days = durationDays.toIntOrNull()
                    if (target != null && target > 0 &&
                        target.isFinite() &&
                        days != null && days > 0
                    ) {
                        val isWeightGoal =
                            selectedGoalType == "Weight Loss" ||
                                    selectedGoalType == "Weight Gain"

                        validationMessage = when {
                            isWeightGoal && currentWeight == null ->
                                "Please add your current weight first."
                            selectedGoalType == "Weight Loss" && target >= (currentWeight ?: startingWeight) ->
                                "Weight to lose must be less than your starting weight."
                            selectedGoalType == "Weight Gain" &&
                                    target <= (if (existingGoal != null) startingWeight else currentWeight ?: startingWeight) ->
                                "Target weight must be greater than your starting weight."

                            else -> ""
                        }
                    }

                    if (target != null && target > 0 &&
                        target.isFinite() &&
                        days != null && days > 0 && validationMessage.isEmpty()
                    ) {
                        val startDate = System.currentTimeMillis()

                        val goal = FitnessGoalEntity(
                            id = existingGoal?.id ?: 0,
                            title = selectedGoalType,
                            goalType = selectedGoalType,
                            targetValue = target,
                            currentValue = existingGoal?.currentValue ?: 0.0,
                            startingWeightKg = if (selectedGoalType == "Weight Loss" || selectedGoalType == "Weight Gain") {
                                startingWeight
                            } else {
                                existingGoal?.startingWeightKg ?: 0.0
                            },
                            unit = units[selectedGoalType] ?: "",
                            startDate = existingGoal?.startDate ?: startDate,
                            targetDate = startDate +
                                    (days * 24L * 60L * 60L * 1000L),
                            isCompleted = false
                        )

                        onSave(goal)
                        onDismiss()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Create Goal")
            }
        }
    }
}