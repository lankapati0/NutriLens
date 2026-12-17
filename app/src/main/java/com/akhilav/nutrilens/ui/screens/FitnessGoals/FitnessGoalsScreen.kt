package com.akhilav.nutrilens.ui.screens.FitnessGoals

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.akhilav.nutrilens.data.local.entity.FitnessGoalEntity
import com.akhilav.nutrilens.ui.component.GlassCard
import com.akhilav.nutrilens.viewmodels.HealthConnect.HealthConnectViewModel
import com.akhilav.nutrilens.viewmodels.fitnessGoal.FitnessGoalViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FitnessGoalsScreen(
    viewModel: FitnessGoalViewModel = hiltViewModel(),
    onRequestHealthPermissions: () -> Unit,
    onWeightLossClick: () -> Unit,
    onWeightGainClick: () -> Unit,
    onDailyStepsClick: () -> Unit,
    onWorkoutSessionsClick: () -> Unit,
    onRunningDistanceClick: () -> Unit,
    onActiveMinutesClick: () -> Unit
) {
    val fitnessGoals by viewModel.fitnessGoals.collectAsStateWithLifecycle()

    val healthConnectViewModel: HealthConnectViewModel = hiltViewModel()
    val isHealthConnectAvailable by healthConnectViewModel.isAvailable.collectAsStateWithLifecycle()
    val grantedPermissions by healthConnectViewModel.grantedPermissions.collectAsStateWithLifecycle()

    val fitnessGoalPermissions = healthConnectViewModel.fitnessGoalPermissions
    val hasFitnessGoalPermissions =
        grantedPermissions.containsAll(fitnessGoalPermissions)

    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                healthConnectViewModel.refreshPermissions()
                viewModel.refreshWeightGoals()
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val activeGoals = fitnessGoals.count { !it.isCompleted }
    val completedGoals = fitnessGoals.count { it.isCompleted }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        item {
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Move. Grow. Achieve.",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Small steps today. Stronger you tomorrow.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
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
                        text = "Your Fitness Overview",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FitnessOverviewItem(
                            title = "Active Goals",
                            count = activeGoals,
                            modifier = Modifier.weight(1f),
                            accent = Color(0xFF18A878)
                        )

                        FitnessOverviewItem(
                            title = "Completed",
                            count = completedGoals,
                            modifier = Modifier.weight(1f),
                            accent = Color(0xFF8B68D8)
                        )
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
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = null,
                            tint = Color(0xFFE45C78)
                        )

                        Text(
                            text = "Health Connect",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    when {
                        !isHealthConnectAvailable -> {
                            Text(
                                text = "Health Connect is not available on this device.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        hasFitnessGoalPermissions -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = Color(0xFF2E9D65)
                                )

                                Spacer(Modifier.width(8.dp))

                                Text("Connected — fitness data access granted")
                            }
                        }

                        else -> {
                            Text(
                                text = "Connect Health Connect to automatically track your weight, steps, distance and workouts.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Button(
                                onClick = {
                                    onRequestHealthPermissions()
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Connect Health Connect")
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Daily Activity",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            FitnessActivityCard(
                title = "Daily Steps",
                subtitle = "Build a consistent walking habit",
                emoji = "👟",
                accent = Color(0xFF16A6A0),
                modifier = Modifier.fillMaxWidth(),
                onClick = onDailyStepsClick
            )
        }

        item {
            Text(
                text = "Body Goals",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FitnessActivityCard(
                    title = "Weight Loss",
                    subtitle = "Work towards a healthier weight",
                    emoji = "⚖️",
                    accent = Color(0xFFEA8B48),
                    modifier = Modifier.weight(1f),
                    onClick = onWeightLossClick
                )

                FitnessActivityCard(
                    title = "Weight Gain",
                    subtitle = "Build towards your target weight",
                    emoji = "💪",
                    accent = Color(0xFF8B70D6),
                    modifier = Modifier.weight(1f),
                    onClick = onWeightGainClick
                )
            }
        }

        item {
            Text(
                text = "Performance Goals",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FitnessActivityCard(
                    title = "Workouts",
                    subtitle = "Track your exercise sessions",
                    emoji = "🏋️",
                    accent = Color(0xFFE16B83),
                    modifier = Modifier.weight(1f),
                    onClick = onWorkoutSessionsClick
                )

                FitnessActivityCard(
                    title = "Running",
                    subtitle = "Improve your running distance",
                    emoji = "🏃",
                    accent = Color(0xFF438DCE),
                    modifier = Modifier.weight(1f),
                    onClick = onRunningDistanceClick
                )
            }
        }

        item {
            FitnessActivityCard(
                title = "Active Minutes",
                subtitle = "Make more time for movement every day",
                emoji = "⏱️",
                accent = Color(0xFF36A66C),
                modifier = Modifier.fillMaxWidth(),
                onClick = onActiveMinutesClick
            )
        }

        item {
            Spacer(Modifier.height(8.dp))
        }
    }
}


@Composable
private fun FitnessOverviewItem(title: String, count: Int, modifier: Modifier = Modifier, accent: Color){
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(accent.copy(alpha = 0.10f))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = accent
        )

        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
@Composable
private fun FitnessActivityCard(title: String, subtitle: String, emoji: String,
                                accent: Color, modifier: Modifier = Modifier, onClick: () -> Unit){
    GlassCard(
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = emoji,
                    style = MaterialTheme.typography.titleLarge
                )
            }

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = "Open $title",
                    tint = accent
                )
            }
        }
    }
}