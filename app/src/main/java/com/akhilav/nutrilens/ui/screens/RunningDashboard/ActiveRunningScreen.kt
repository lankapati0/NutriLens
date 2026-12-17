package com.akhilav.nutrilens.ui.screens.RunningDashboard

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationSearching
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.akhilav.nutrilens.ui.component.GlassCard
import com.akhilav.nutrilens.ui.theme.BrandOceanTeal
import com.akhilav.nutrilens.utils.RunningMapLibre
import com.akhilav.nutrilens.viewmodels.RunningTracker.RunningTrackingViewModel
import kotlinx.coroutines.delay
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import java.util.Locale

@Composable
fun ActiveRunningScreen(
    onFinish:()-> Unit, viewModel: RunningTrackingViewModel = hiltViewModel()
){
    val runningState by viewModel.runningState.collectAsState()
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        if(!runningState.isPaused){
            viewModel.startRun(context)
        }
    }
    var currentTime by remember { mutableLongStateOf(0L) }
    var isLocked by remember { mutableStateOf(false) }
    var showFinishConfirmation by remember {mutableStateOf(false)}

    LaunchedEffect(runningState.startTimeMillis, runningState.isPaused) {
        while (true) {
            currentTime = viewModel.getElapsedSeconds()
            delay(1000)
        }
    }

    val distanceKm = runningState.distanceMeters / 1000.0
    val hasRoutePoints = runningState.locations.isNotEmpty()
    val pace = runningState.currentPaceSecondsPerKm
    val calories = viewModel.getCalories()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 22.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "RUNNING NOW",
                color = BrandOceanTeal,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )

            IconButton(onClick = { isLocked = !isLocked }) {
                Icon(Icons.Default.Lock, contentDescription = "Lock running controls")
            }
        }

        Spacer(Modifier.height(34.dp))

        if(runningState.isPaused){
            Text(text="RUN PAUSED",
                color = MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp)
        }

        Text(
            "DISTANCE",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            letterSpacing = 3.sp
        )

        Text(
            String.format(Locale.getDefault(), "%.2f", distanceKm),
            fontSize = 76.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            "KM",
            color = BrandOceanTeal,
            fontWeight = FontWeight.Bold,
            letterSpacing = 4.sp
        )

        Spacer(Modifier.height(38.dp))

        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                RunningMapLibre(
                    modifier = Modifier.fillMaxSize(),
                    locations = runningState.locations,
                    isPaused = runningState.isPaused
                )

                if (!hasRoutePoints) {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.LocationSearching,
                            contentDescription = null,
                            tint = BrandOceanTeal
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            "Waiting for GPS signal",
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            "Your route will appear here",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            RunningMetric("TIME", formatRunTime(currentTime))
            RunningMetric(
                "PACE",
                if (pace > 0) formatRunPace(pace) else "--:--"
            )
            RunningMetric("KCAL", calories.toInt().toString())
        }

        Spacer(Modifier.weight(1f))

        if (isLocked) {
            Text(
                "Controls locked",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            OutlinedButton(onClick = { isLocked = false }) {
                Icon(Icons.Default.Lock, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Unlock")
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalButton(
                    onClick = {
                        if (runningState.isPaused) {
                            viewModel.resumeRun(context)
                        } else {
                            viewModel.pauseRun(context)
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        if (runningState.isPaused)
                            Icons.Default.PlayArrow
                        else
                            Icons.Default.Pause,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (runningState.isPaused) "Resume" else "Pause")
                }

                Button(
                    onClick = {showFinishConfirmation = true},
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(Icons.Default.Stop, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Finish")
                }
            }
        }
    }


    if(showFinishConfirmation){
        AlertDialog(
            onDismissRequest = {
                showFinishConfirmation = false
            },
            title = {
                Text("Finish your run?")
            },
            text = {
                Text("Are you sure you want to finish and save this running session?")
            },
            confirmButton = {
                TextButton (
                    onClick = {
                        showFinishConfirmation = false
                        viewModel.finishRun(context) {
                            onFinish()
                        }
                    }
                ) { Text("Finish Run") }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showFinishConfirmation = false
                    }
                ) { Text("Continue Running") }
            }
        )
    }


}

@Composable
private fun RunningMetric(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp,
            letterSpacing = 1.sp
        )
        Spacer(Modifier.height(6.dp))
        Text(
            value,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

private fun formatRunTime(seconds: Long): String {
    val hours = seconds / 3600
    val minutes = (seconds % 3600) / 60
    val remainingSeconds = seconds % 60

    return if (hours > 0) {
        String.format("%d:%02d:%02d", hours, minutes, remainingSeconds)
    } else {
        String.format("%02d:%02d", minutes, remainingSeconds)
    }
}

private fun formatRunPace(secondsPerKm: Double): String {
    val totalSeconds = secondsPerKm.toInt()
    return String.format("%d:%02d", totalSeconds / 60, totalSeconds % 60)

}