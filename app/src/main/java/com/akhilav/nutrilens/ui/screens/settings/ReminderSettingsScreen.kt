package com.akhilav.nutrilens.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.akhilav.nutrilens.viewmodels.settings.SettingsViewModel
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderSettingsScreen(
    settingsViewModel: SettingsViewModel = hiltViewModel()
) {
    val notificationEnabled by settingsViewModel.notificationEnabled.collectAsStateWithLifecycle()
    val mealRemindersEnabled by settingsViewModel.mealRemindersEnabled.collectAsStateWithLifecycle()
    val waterRemindersEnabled by settingsViewModel.waterRemindersEnabled.collectAsStateWithLifecycle()

    val mealReminderHour by settingsViewModel.mealReminderHour.collectAsStateWithLifecycle()
    val mealReminderMinute by settingsViewModel.mealReminderMinute.collectAsStateWithLifecycle()

    val waterReminderHour by settingsViewModel.waterReminderHour.collectAsStateWithLifecycle()
    val waterReminderMinute by settingsViewModel.waterReminderMinute.collectAsStateWithLifecycle()

    var showMealTimePicker by remember { mutableStateOf(false) }
    var showWaterTimePicker by remember { mutableStateOf(false) }
    val mealTimePickerState = rememberTimePickerState(
        initialHour = mealReminderHour,
        initialMinute = mealReminderMinute,
        is24Hour = false
    )
    val waterTimePickerState = rememberTimePickerState(
        initialHour = waterReminderHour,
        initialMinute = waterReminderMinute,
        is24Hour = false
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Manage notifications and stay on track with your daily goals.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Push Notifications
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Push Notifications",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Receive reminders and updates from NutriLens",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Switch(
                        checked = notificationEnabled,
                        onCheckedChange = {
                            settingsViewModel.saveNotificationEnabled(it)
                        }
                    )
                }
            }
        }
        // Meal reminder
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Meal Reminders",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Get reminders to stay on track with your meals",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Switch(
                        checked = mealRemindersEnabled,
                        onCheckedChange = {
                            settingsViewModel.saveMealRemindersEnabled(it)
                        }
                    )
                }
            }
        }
        // Water reminder
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Water Reminders",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Get reminders to drink water throughout the day",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Switch(
                        checked = waterRemindersEnabled,
                        onCheckedChange = {
                            settingsViewModel.saveWaterRemindersEnabled(it)
                        }
                    )
                }
            }
        }
        // Meal Reminder time
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        showMealTimePicker = true
                    },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Meal Reminder Time",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Choose when you want your meal reminder",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text(
                        text = String.format(
                            java.util.Locale.getDefault(),
                            "%02d:%02d %s",
                            if (mealReminderHour % 12 == 0) 12 else mealReminderHour % 12,
                            mealReminderMinute,
                            if (mealReminderHour < 12) "AM" else "PM"
                        ),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
        // Water Reminder time
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        showWaterTimePicker = true
                    },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Water Reminder Time",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Choose when you want your water reminder",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text(
                        text = String.format(
                            java.util.Locale.getDefault(),
                            "%02d:%02d",
                            waterReminderHour,
                            waterReminderMinute
                        ),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // notification information card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(
                        alpha = 0.45f
                    )
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp)
                ) {
                    Text(
                        text = "Stay Consistent 💚",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Enable notifications to receive your meal and water reminders. You can change your reminder times whenever you need.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

    }

    // Meal Time BottomSheet
    if (showMealTimePicker) {
        ModalBottomSheet(
            onDismissRequest = {
                showMealTimePicker = false
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Meal Reminder Time",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(24.dp))

                TimePicker(
                    state = mealTimePickerState
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button (
                    onClick = {
                        settingsViewModel.saveMealRemindersTime(
                            mealTimePickerState.hour,
                            mealTimePickerState.minute
                        )
                        showMealTimePicker = false
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save Reminder Time")
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
    // Water Time Bottom Sheet
    if (showWaterTimePicker) {
        ModalBottomSheet(
            onDismissRequest = {
                showWaterTimePicker = false
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Water Reminder Time",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(24.dp))

                TimePicker(
                    state = waterTimePickerState
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        settingsViewModel.saveWaterReminderTime(
                            waterTimePickerState.hour,
                            waterTimePickerState.minute
                        )
                        showWaterTimePicker = false
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save Reminder Time")
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

}