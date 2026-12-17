package com.akhilav.nutrilens.ui.screens.RunningDashboard

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.material.Text
import com.akhilav.nutrilens.data.local.entity.RunningEntity
import com.akhilav.nutrilens.ui.component.AppToastType
import com.akhilav.nutrilens.ui.component.GlassCard
import com.akhilav.nutrilens.ui.component.LocalAppToast
import com.akhilav.nutrilens.ui.theme.BrandOceanTeal
import com.akhilav.nutrilens.utils.RunningRoutePolygonMap
import com.akhilav.nutrilens.viewmodels.RunningTracker.RunningTrackingViewModel
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.maplibre.android.geometry.LatLng
import java.time.LocalTime
import java.util.Calendar
import java.util.Locale

@Composable
fun RunningDashboardScreen(
    onStartRun:()-> Unit,
){
    val context = LocalContext.current
    val viewModel: RunningTrackingViewModel = hiltViewModel()
    val savedRuns by viewModel.savedRuns.collectAsState(initial = emptyList())
    val latestRoute = savedRuns.firstOrNull()?.routePoints.orEmpty()
    val hasLocationPermission = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(context,
                    Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    var checkDeviceLocation: (() -> Unit)? = null
    val toastController = LocalAppToast.current
    val locationPermissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                        permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

            if (granted) {
                checkDeviceLocation?.invoke()
            }
        }

    val locationSettingsLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.StartIntentSenderForResult()
        ) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                onStartRun()
            } else {

                Toast.makeText(
                    context,
                    "Please enable location to start your run.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

    checkDeviceLocation = {
        val activity = context as? Activity
        if(activity != null){
            viewModel.checkLocationSettings(
                activity = activity,
                onEnabled = {
                    onStartRun()
                },
                onResolutionRequired = { exception ->
                    val request = IntentSenderRequest.Builder(
                        exception.resolution
                    ).build()

                    locationSettingsLauncher.launch(request)
                },
                onFailure = { exception ->
                    Toast.makeText(
                        context,
                        exception.message ?: "Unable to check GPS settings",
                        Toast.LENGTH_LONG
                    ).show()
                }
            )
        }
    }
    val currentHour = LocalTime.now().hour

    val greeting = when (currentHour) {
        in 5..11 -> "Good morning!"
        in 12..16 -> "Good afternoon!"
        in 17..20 -> "Good evening!"
        else -> "Good night!"
    }
    fun startRunWithChecks() {
        if (hasLocationPermission) {
            checkDeviceLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {

        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {

                    Text(
                        greeting,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )

                    Text(
                        "Ready for your next run?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(onClick = { }) {
                    Icon(
                        Icons.Default.Settings,
                        contentDescription = "Settings"
                    )
                }
            }
        }
        // Main distance card
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "YOUR RUN",
                        style = MaterialTheme.typography.labelLarge,
                        color = BrandOceanTeal
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        "0.00",
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.displayLarge,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Text(
                        "KILOMETRES",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(Modifier.height(20.dp))
                    HorizontalDivider()
                    Spacer(Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        DashboardMetric("DURATION", "00:00")
                        DashboardMetric("AVG. PACE", "--:--")
                        DashboardMetric("CALORIES", "0 kcal")
                    }

                    Spacer(Modifier.height(22.dp))

                    Button(
                        onClick = {
                            startRunWithChecks()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandOceanTeal
                        )
                    ) {
                        Icon(
                            Icons.Default.DirectionsRun,
                            contentDescription = null
                        )

                        Spacer(Modifier.width(10.dp))

                        Text(
                            "START RUN",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
        item(key = "running_route_map"){ RunningRoutePreview(routeJson = latestRoute) }
        // Distance Ring
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "YOUR NEXT RUN",
                                color = BrandOceanTeal,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                "Every step moves you forward",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = BrandOceanTeal.copy(alpha = 0.12f)
                        ) {
                            Text(
                                "GPS RUN",
                                modifier = Modifier.padding(
                                    horizontal = 12.dp,
                                    vertical = 7.dp
                                ),
                                color = BrandOceanTeal,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    RunningDistanceRing()

                    Spacer(Modifier.height(20.dp))

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant
                            .copy(alpha = 0.5f)
                    )

                    Spacer(Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        DashboardMetric("DURATION", "00:00")
                        DashboardMetric("AVG. PACE", "--:--")
                        DashboardMetric("CALORIES", "0 kcal")
                    }

                    Spacer(Modifier.height(22.dp))

                    Button(
                        onClick = { startRunWithChecks() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandOceanTeal
                        )
                    ) {
                        Icon(
                            Icons.Default.DirectionsRun,
                            contentDescription = null
                        )

                        Spacer(Modifier.width(10.dp))

                        Text(
                            "START RUN",
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    Text(
                        "Outdoor GPS tracking",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        // Performance heading
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.FitnessCenter,
                    contentDescription = null,
                    tint = BrandOceanTeal
                )

                Spacer(Modifier.width(10.dp))

                Text(
                    "Performance",
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        // Achievements heading
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = BrandOceanTeal
                )

                Spacer(Modifier.width(10.dp))

                Text(
                    "Achievements",
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        // Achievements card
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Your running milestones will appear here.",
                    modifier = Modifier.padding(18.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        // Performance card
        item{ WeeklyRunningChart(distances = getWeeklyRunningDistances(savedRuns)) }
        // Recent Run Sections
        item {
            RecentRunsSection(
                runs = savedRuns,
                onDeleteRun = { run ->
                    viewModel.deleteRun(run) { success ->
                        toastController.show(if (success) "Run deleted successfully"
                        else "Failed to delete run from Health Connect",type= AppToastType.SUCCESS)
                    }
                }
            )
        }
    }
}

//Dashboard Metric
@Composable
private fun DashboardMetric(label: String, value: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(5.dp))

        Text(
            value,
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }

}
// Distance Ring
@Composable
private fun RunningDistanceRing(distanceKm: Float = 0f, goalKm: Float = 5f) {
    val progress = (distanceKm / goalKm).coerceIn(0f, 1f)
    val colorScheme = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)

    Box(
        modifier = Modifier.size(210.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 13.dp.toPx()
            val diameter = size.minDimension - strokeWidth
            val topLeft = Offset(
                (size.width - diameter) / 2,
                (size.height - diameter) / 2
            )

            drawArc(
                color = colorScheme,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = androidx.compose.ui.geometry.Size(
                    diameter,
                    diameter
                ),
                style = Stroke(strokeWidth, cap = StrokeCap.Round)
            )

            drawArc(
                color = BrandOceanTeal,
                startAngle = -90f,
                sweepAngle = progress * 360f,
                useCenter = false,
                topLeft = topLeft,
                size = androidx.compose.ui.geometry.Size(
                    diameter,
                    diameter
                ),
                style = Stroke(strokeWidth, cap = StrokeCap.Round)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "DISTANCE",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                String.format("%.2f", distanceKm),
                fontSize = 43.sp,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.ExtraBold
            )

            Text(
                "KM",
                color = BrandOceanTeal,
                fontWeight = FontWeight.Bold
            )

            Text(
                "Goal: ${goalKm.toInt()} km",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
@Composable
private fun RunningRoutePreview(routeJson: String){
    val routePoints = remember(routeJson){ parseRunningRoute(routeJson) }
    GlassCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "YOUR RUNNING ROUTE",
                        color = BrandOceanTeal,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "Explore your previous route",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Icon(
                    Icons.Default.DirectionsRun,
                    contentDescription = null,
                    tint = BrandOceanTeal
                )
            }

            if (routePoints.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(190.dp).background(
                            MaterialTheme.colorScheme.surfaceVariant,
                            RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.DirectionsRun,
                            contentDescription = null,
                            tint = BrandOceanTeal,
                            modifier = Modifier.size(36.dp)
                        )

                        Text(
                            "Your route starts here",
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            "Complete your first run to see your GPS route.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                RunningRoutePolygonMap(modifier = Modifier.fillMaxWidth().height(190.dp), routePoints = routePoints)
            }

            Text(
                "${routePoints.size} GPS points recorded",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

}
// Weekly Running Chart
@Composable
private fun WeeklyRunningChart(distances: List<Float>) {
    val totalDistance = distances.sum()
    val maxDistance = distances.maxOrNull()?.coerceAtLeast(0.1f) ?: 0.1f

    val days = listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")

    val today = (Calendar.getInstance().get(Calendar.DAY_OF_WEEK) + 5) % 7

    GlassCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        "WEEKLY DISTANCE",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            String.format(Locale.getDefault(), "%.2f", totalDistance),
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(5.dp))
                        Text("km",
                            color = BrandOceanTeal
                        )
                    }
                }

                Icon(
                    Icons.Default.TrendingUp,
                    contentDescription = null,
                    tint = BrandOceanTeal,
                    modifier = Modifier.size(30.dp)
                )
            }
            val colorScheme = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp)
            ) {
                val barWidth = 17.dp.toPx()
                val gap = (size.width - barWidth * 7) / 6
                val chartHeight = size.height - 12.dp.toPx()

                distances.forEachIndexed { index, distance ->
                    val barHeight =
                        (distance / maxDistance) * chartHeight

                    val x = index * (barWidth + gap)
                    val y = chartHeight - barHeight

                    drawLine(
                        color = colorScheme,
                        start = Offset(x + barWidth / 2, 0f),
                        end = Offset(x + barWidth / 2, chartHeight),
                        strokeWidth = 1.dp.toPx()
                    )

                    drawLine(
                        color = if (index == today) {
                            BrandOceanTeal
                        } else {
                            BrandOceanTeal.copy(alpha = 0.38f)
                        },
                        start = Offset(x + barWidth / 2, chartHeight),
                        end = Offset(x + barWidth / 2, y),
                        strokeWidth = barWidth,
                        cap = StrokeCap.Round
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                days.forEachIndexed { index, day ->
                    Text(day,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (index == today) {
                            BrandOceanTeal
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        fontWeight = if (index == today) {
                            FontWeight.Bold
                        } else {
                            FontWeight.Normal
                        }
                    )
                }
            }

            HorizontalDivider()

            val bestDay = distances.indexOfFirst {
                it == distances.maxOrNull()
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Best day",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    if (totalDistance > 0f) {
                        "${days[bestDay]} · ${
                            String.format(Locale.getDefault(), "%.2f km", distances[bestDay])
                        }"
                    } else {
                        "No runs this week"
                    },
                    color = BrandOceanTeal,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun RecentRunsSection(runs: List<RunningEntity>,onDeleteRun:(RunningEntity)-> Unit) {
    var runPendingDelete by remember { mutableStateOf<RunningEntity?>(null) }
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Recent Runs",
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Text(
                "${runs.size} runs",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (runs.isEmpty()) {
            GlassCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Default.DirectionsRun,
                        contentDescription = null,
                        tint = BrandOceanTeal,
                        modifier = Modifier.size(34.dp)
                    )

                    Spacer(Modifier.height(10.dp))

                    Text(
                        "Your running journey starts here",
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        "Complete your first run to see it here.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        } else {
            runs.take(5).forEach { run ->
                GlassCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Distance and date
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = BrandOceanTeal.copy(alpha = 0.12f)
                            ) {
                                Icon(
                                    Icons.Default.DirectionsRun,
                                    contentDescription = null,
                                    tint = BrandOceanTeal,
                                    modifier = Modifier
                                        .padding(12.dp)
                                        .size(25.dp)
                                )
                            }

                            Spacer(Modifier.width(12.dp))

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    String.format(
                                        Locale.getDefault(),
                                        "%.2f km",
                                        run.distanceMeters / 1000.0
                                    ),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Text(
                                    java.text.SimpleDateFormat(
                                        "dd MMM yyyy",
                                        Locale.getDefault()
                                    ).format(java.util.Date(run.startTime)),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ){
                                Text(
                                    "COMPLETED",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrandOceanTeal,
                                    fontWeight = FontWeight.Bold
                                )
                                TextButton(
                                    onClick = {
                                        runPendingDelete = run
                                    },
                                    colors = ButtonDefaults.textButtonColors(
                                        contentColor = MaterialTheme.colorScheme.error
                                    )
                                ) {
                                    Icon(
                                        Icons.Default.DeleteOutline,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }


                            }

                        }

                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant
                                .copy(alpha = 0.5f)
                        )

                        // Run statistics
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            RunningHistoryMetric(
                                icon = Icons.Default.Timer,
                                label = "Duration",
                                value = String.format(
                                    Locale.getDefault(),
                                    "%02d:%02d",
                                    run.durationSeconds / 60,
                                    run.durationSeconds % 60
                                )
                            )

                            RunningHistoryMetric(
                                icon = Icons.Default.Speed,
                                label = "Avg Pace",
                                value = String.format(
                                    Locale.getDefault(),
                                    "%.2f min/km",
                                    run.averagePaceSecondsPerKm / 60.0
                                )
                            )

                            RunningHistoryMetric(
                                icon = Icons.Default.LocalFireDepartment,
                                label = "Calories",
                                value = String.format(
                                    Locale.getDefault(),
                                    "%.0f kcal",
                                    run.caloriesBurned
                                )
                            )
                        }
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )


                    }
                }
            }
        }

        runPendingDelete?.let { selectedRun ->

            AlertDialog(
                onDismissRequest = {
                    runPendingDelete = null
                },
                title = {
                    Text("Delete Run?")
                },
                text = {
                    Text(
                        "Are you sure you want to delete this running session? " +
                                "It will also be removed from Health Connect if it was synced."
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            onDeleteRun(selectedRun)
                            runPendingDelete = null
                        }
                    ) {
                        Text(
                            "Delete",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            runPendingDelete = null
                        }
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }

    }
}

@Composable
private fun RunningHistoryMetric(
    icon: ImageVector,
    label: String,
    value: String
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = BrandOceanTeal,
                modifier = Modifier.size(15.dp)
            )

            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

private fun parseRunningRoute(routeJson:String): List<LatLng>{
    return try {
        val jsonArray = JSONArray(routeJson)

        (0 until  jsonArray.length()).mapNotNull { index ->
            val point = jsonArray.optJSONArray(index) ?: return@mapNotNull null
            if(point.length() <2){
                return@mapNotNull null
            }
            val latitute = point.optDouble(0)
            val longitude = point.optDouble(1)

            if(!latitute.isFinite() || !longitude.isFinite() ||
                latitute !in -90.0..90.0 || longitude !in -180.0..180.0){
                return@mapNotNull null
            }
            LatLng(latitute,longitude)
        }
    }catch (e: Exception){
        emptyList()
    }
}
private fun getWeeklyRunningDistances(runs: List<RunningEntity>): List<Float> {
    val calendar = Calendar.getInstance()

    calendar.firstDayOfWeek = Calendar.MONDAY
    calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)

    val weekStart = calendar.timeInMillis

    return (0..6).map { day ->
        val dayStart = weekStart + day * 24L * 60L * 60L * 1000L
        val dayEnd = dayStart + 24L * 60L * 60L * 1000L

        runs.filter {
            it.startTime >= dayStart && it.startTime < dayEnd
        }.sumOf {
            it.distanceMeters
        }.toFloat() / 1000f
    }
}

