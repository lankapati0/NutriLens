package com.akhilav.nutrilens.ui.screens.ActivityHistory

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.akhilav.nutrilens.data.local.entity.ActivityEntity
import com.akhilav.nutrilens.viewmodels.ActivityHistory.ActivityViewModel
import java.time.LocalDate
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.IconButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityHistoryScreen() {

    val activityViewModel: ActivityViewModel = hiltViewModel()
    val activities by activityViewModel.activities.collectAsStateWithLifecycle()
    val totalSteps = activities.sumOf { it.steps }

    val totalDistance = activities.sumOf { it.distanceKm }
    val totalCalories = activities.sumOf { it.caloriesBurned }
    val totalDuration = activities.sumOf { it.durationMinutes }
    val totalActivities = activities.size

    var showAddActivitySheet by remember { mutableStateOf(false) }
    var activityType by remember { mutableStateOf("") }
    var activityDuration by remember { mutableStateOf("") }
    var activitySteps by remember { mutableStateOf("") }
    var activityDistance by remember { mutableStateOf("") }
    var activityCalories by remember { mutableStateOf("") }
    var activityDate by remember { mutableStateOf(LocalDate.now().toString()) }
    var activityNotes by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Track your movement and daily progress",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        // Activity Overview
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = "Activity Overview",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "Total Activities",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    Text(
                        text = totalActivities.toString(),
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Steps")
                            Text(
                                text = "%,d".format(totalSteps),
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Column {
                            Text("Distance")
                            Text(
                                text = "%.2f km".format(totalDistance),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Calories")
                            Text(
                                text = "%.0f kcal".format(totalCalories),
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Column {
                            Text("Duration")
                            Text(
                                text = "$totalDuration min",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
        // Quick statistics
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = null,
                            tint = Color(0xFFFF7043)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "%.0f".format(totalCalories),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Calories Burned",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = null,
                            tint = Color(0xFF42A5F5)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "$totalDuration",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Active Minutes",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        // Recent Activities
        item {
            Text(
                text = "Recent Activities",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        if (activities.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.DirectionsWalk,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "No Activities Yet",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Your recorded activities will appear here.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(activities) { activity ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = activity.activityType,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = activity.date,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Text(
                                text = "${activity.durationMinutes} min",
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("👣 ${activity.steps} steps")
                            Text("📍 ${activity.distanceKm} km")
                            Text("🔥 ${activity.caloriesBurned.toInt()} kcal")
                        }

                        if (!activity.notes.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = activity.notes,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }


        }

        // Add activity button
        item {
            Button(
                onClick = {
                    showAddActivitySheet = true
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "Add Activity",
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }


    if (showAddActivitySheet) {
        ModalBottomSheet(
            onDismissRequest = {
                showAddActivitySheet = false
            }
        ) {
            var activityTypeExpanded by remember {
                mutableStateOf(false)
            }

            var activityFormError by remember {
                mutableStateOf<String?>(null)
            }

            val activityTypes = listOf(
                "Walking",
                "Running",
                "Cycling",
                "Gym",
                "Yoga",
                "Swimming",
                "Other"
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 700.dp)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Text(
                    text = "Add Activity",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Record your daily physical activity",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Activity Type Dropdown
                Box(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = activityType,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Activity Type") },
                        placeholder = { Text("Select activity") },
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    activityTypeExpanded = !activityTypeExpanded
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = "Select activity"
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                activityTypeExpanded = true
                            },
                        singleLine = true
                    )

                    DropdownMenu(
                        expanded = activityTypeExpanded,
                        onDismissRequest = {
                            activityTypeExpanded = false
                        }
                    ) {
                        activityTypes.forEach { type ->
                            DropdownMenuItem(
                                text = {
                                    Text(type)
                                },
                                onClick = {
                                    activityType = type
                                    activityTypeExpanded = false
                                    activityFormError = null
                                }
                            )
                        }
                    }
                }

                // Duration
                OutlinedTextField(
                    value = activityDuration,
                    onValueChange = {
                        activityDuration = it
                        activityFormError = null
                    },
                    label = { Text("Duration (minutes)") },
                    placeholder = { Text("e.g. 30") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // Steps
                OutlinedTextField(
                    value = activitySteps,
                    onValueChange = {
                        activitySteps = it
                        activityFormError = null
                    },
                    label = { Text("Steps") },
                    placeholder = { Text("e.g. 5000") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // Distance
                OutlinedTextField(
                    value = activityDistance,
                    onValueChange = {
                        activityDistance = it
                        activityFormError = null
                    },
                    label = { Text("Distance (km)") },
                    placeholder = { Text("e.g. 3.5") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // Calories
                OutlinedTextField(
                    value = activityCalories,
                    onValueChange = {
                        activityCalories = it
                        activityFormError = null
                    },
                    label = { Text("Calories Burned") },
                    placeholder = { Text("e.g. 150") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // Date
                OutlinedTextField(
                    value = activityDate,
                    onValueChange = {
                        activityDate = it
                        activityFormError = null
                    },
                    label = { Text("Date") },
                    placeholder = { Text("YYYY-MM-DD") },
                    supportingText = {
                        Text("Format: YYYY-MM-DD")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // Notes
                OutlinedTextField(
                    value = activityNotes,
                    onValueChange = {
                        activityNotes = it
                    },
                    label = { Text("Notes (Optional)") },
                    placeholder = { Text("Add some details...") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 4
                )

                // Validation Error
                activityFormError?.let { error ->
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                // Save Button
                Button(
                    onClick = {
                        val duration = activityDuration.toIntOrNull()
                        val steps = activitySteps.toIntOrNull()
                        val distance = activityDistance.toDoubleOrNull()
                        val calories = activityCalories.toDoubleOrNull()

                        val dateIsValid = runCatching {
                            LocalDate.parse(activityDate)
                        }.isSuccess

                        val error = when {
                            activityType.isBlank() ->
                                "Please select an activity type."

                            duration == null || duration <= 0 ->
                                "Enter a valid duration greater than 0."

                            steps == null || steps < 0 ->
                                "Enter valid steps (0 or more)."

                            distance == null || !distance.isFinite() || distance < 0 ->
                                "Enter a valid distance."

                            calories == null || !calories.isFinite() || calories < 0 ->
                                "Enter valid calories burned."

                            !dateIsValid ->
                                "Enter a valid date in YYYY-MM-DD format."

                            else -> null
                        }

                        if (error != null) {
                            activityFormError = error
                        } else {
                            activityViewModel.addActivity(
                                ActivityEntity(
                                    activityType = activityType,
                                    durationMinutes = duration!!,
                                    steps = steps!!,
                                    distanceKm = distance!!,
                                    caloriesBurned = calories!!,
                                    date = activityDate,
                                    notes = activityNotes.ifBlank { null }
                                )
                            )

                            // Reset form
                            activityType = ""
                            activityDuration = ""
                            activitySteps = ""
                            activityDistance = ""
                            activityCalories = ""
                            activityDate = LocalDate.now().toString()
                            activityNotes = ""
                            activityFormError = null

                            showAddActivitySheet = false
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Save,
                        contentDescription = null
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "Save Activity",
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }



}