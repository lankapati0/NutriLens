package com.akhilav.nutrilens.ui.screens.weightTrack

import androidx.compose.ui.graphics.Path
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingFlat
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.remote.creation.dsl.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.health.connect.client.PermissionController
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.WeightRecord
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.akhilav.nutrilens.ui.component.GlassCard
import com.akhilav.nutrilens.ui.theme.BrandCoral
import com.akhilav.nutrilens.ui.theme.BrandDeepTeal
import com.akhilav.nutrilens.ui.theme.BrandMint
import com.akhilav.nutrilens.ui.theme.BrandOceanTeal
import com.akhilav.nutrilens.viewmodels.fitnessGoal.FitnessGoalViewModel
import com.akhilav.nutrilens.viewmodels.weightEntry.WeightViewModel
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberAxisLabelComponent
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.compose.cartesian.data.columnModel
import com.patrykandpatrick.vico.compose.cartesian.data.lineModel
import com.patrykandpatrick.vico.compose.cartesian.layer.ColumnCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.layer.LineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberColumnCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.common.component.rememberLineComponent
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.patrykandpatrick.vico.compose.common.Fill
import kotlin.math.roundToInt

@Composable
fun WeightTrackingScreen(onNavigateToDetail: () -> Unit,
    viewModel: WeightViewModel = hiltViewModel(),
                onNavigateToBodyComposition: () -> Unit, ) {

    val fitnessGoalViewModel: FitnessGoalViewModel = hiltViewModel()
    val weightHistory by viewModel.weightHistory.collectAsStateWithLifecycle()
    val latestWeight by viewModel.latestWeight.collectAsStateWithLifecycle()
    var weightInput by remember { mutableStateOf("") }

    val weightChartValues = weightHistory
        .sortedBy { it.recordedAt }
        .map { it.weightKg }

    val weightChartMeasurements = remember(weightHistory) {
        weightHistory
            .sortedBy { it.recordedAt }
            .map { it.recordedAt to it.weightKg }
    }

    val weightWritePermission = HealthPermission.getWritePermission(WeightRecord::class)
    val weightPermissionLauncher = rememberLauncherForActivityResult(
        PermissionController.createRequestPermissionResultContract()
    ) { grantedPermissions ->
        if (weightWritePermission in grantedPermissions) {

        }
    }

    LaunchedEffect(Unit) {
        viewModel.syncWeightFromHealthConnect(
            fitnessGoalViewModel = fitnessGoalViewModel
        )
    }


    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        item{
            TextButton(
                onClick = {
                    weightPermissionLauncher.launch(
                        setOf(weightWritePermission)
                    )
                }
            ) {
                Text("Enable Health Connect Weight Sync")
            }
        }
        // Weight Hero Card
        item {
            WeightHeroCard(
                currentWeight = latestWeight?.weightKg,
                previousWeight = weightHistory
                    .sortedByDescending { it.recordedAt }
                    .getOrNull(1)?.weightKg,
            )
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = onNavigateToDetail,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Analytics,
                    contentDescription = null
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text("View Weight Insights")
            }
        }
        item {
            Spacer(modifier = Modifier.height(4.dp))

            OutlinedButton(onClick = onNavigateToBodyComposition,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)) {
                Icon(
                    imageVector = Icons.Default.MonitorHeart,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("View Body Composition")
            }

        }



        // Weight Progress Chart
        if (weightChartValues.isNotEmpty()) {
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Your Weight Journey",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Text(
                                    text = "Track your progress over time",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Icon(
                                imageVector = Icons.Default.ShowChart,
                                contentDescription = null,
                                tint = BrandOceanTeal,
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        WeightTrendChart(weightChartMeasurements,unit ="kg")
                        if (weightChartValues.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(18.dp))

                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "Lowest",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    Text(
                                        text = String.format(
                                            Locale.getDefault(),
                                            "%.1f kg",
                                            weightChartValues.minOrNull() ?: 0.0
                                        ),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = BrandOceanTeal
                                    )
                                }

                                Column(
                                    horizontalAlignment = Alignment.End
                                ) {
                                    Text(
                                        text = "Highest",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    Text(
                                        text = String.format(
                                            Locale.getDefault(),
                                            "%.1f kg",
                                            weightChartValues.maxOrNull() ?: 0.0
                                        ),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = BrandCoral
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShowChart,
                            contentDescription = null,
                            tint = BrandOceanTeal,
                            modifier = Modifier.size(40.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Your weight journey starts here",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Record your first measurement to see your progress chart.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }



        // Record Weight
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(BrandMint.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = BrandDeepTeal,
                                modifier = Modifier.size(23.dp)
                            )
                        }

                        Column {
                            Text(
                                text = "Record Weight",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "Add your latest measurement",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = weightInput,
                        onValueChange = { weightInput = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Weight (kg)") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal
                        ),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrandOceanTeal,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                            focusedLabelColor = BrandOceanTeal,
                            cursorColor = BrandOceanTeal
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            val weight = weightInput.toDoubleOrNull()

                            if (weight != null && weight > 0) {
                                viewModel.saveWeight(weight,fitnessGoalViewModel)
                                weightInput = ""
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandDeepTeal
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = "Save Measurement",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Weight History Heading
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Measurement History",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Your recorded weight measurements",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Icon(
                    imageVector = Icons.Default.History,
                    contentDescription = null,
                    tint = BrandOceanTeal,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "${weightHistory.size} measurements recorded",
                style = MaterialTheme.typography.labelMedium,
                color = BrandOceanTeal
            )
        }

        // Empty State
        if (weightHistory.isEmpty()) {
            item {
                Text(
                    text = "No weight history available.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            // Weight History Entries
            items(weightHistory) { entry ->
                val previousEntry = weightHistory
                    .filter { it.recordedAt < entry.recordedAt }
                    .maxByOrNull { it.recordedAt }

                val weightDifference = previousEntry?.let {
                    entry.weightKg - it.weightKg
                }
                GlassCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(BrandOceanTeal.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MonitorWeight,
                                    contentDescription = null,
                                    tint = BrandOceanTeal,
                                    modifier = Modifier.size(23.dp)
                                )
                            }

                            Column(
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = SimpleDateFormat(
                                        "dd MMM yyyy",
                                        Locale.getDefault()
                                    ).format(Date(entry.recordedAt)),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )

                                Text(
                                    text = SimpleDateFormat(
                                        "hh:mm a",
                                        Locale.getDefault()
                                    ).format(Date(entry.recordedAt)),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Column(
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = String.format(
                                    Locale.getDefault(),
                                    "%.1f kg",
                                    entry.weightKg
                                ),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = BrandDeepTeal
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (weightDifference == null) {
                                    Text(
                                        text = "First record",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    Icon(
                                        imageVector = when {
                                            weightDifference < 0 -> Icons.Default.TrendingDown
                                            weightDifference > 0 -> Icons.Default.TrendingUp
                                            else -> Icons.Default.TrendingFlat
                                        },
                                        contentDescription = null,
                                        tint = when {
                                            weightDifference < 0 -> BrandOceanTeal
                                            weightDifference > 0 -> BrandCoral
                                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        modifier = Modifier.size(14.dp)
                                    )

                                    Text(
                                        text = String.format(
                                            Locale.getDefault(),
                                            "%+.1f kg",
                                            weightDifference
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BrandOceanTeal
                                    )
                                }
                            }
                        }
                    }
                }

            }
        }
    }
}
@Composable
fun WeightHeroCard(
    currentWeight: Double?,
    previousWeight: Double?
) {
    val colorScheme = MaterialTheme.colorScheme

    val weightChange = if (
        currentWeight != null && previousWeight != null
    ) {
        currentWeight - previousWeight
    } else null

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = BrandDeepTeal
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "YOUR BODY WEIGHT",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.7f),
                            letterSpacing = 1.5.sp
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Current measurement",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.MonitorWeight,
                        contentDescription = null,
                        tint = BrandMint,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Spacer(modifier = Modifier.height(26.dp))

                Row(
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = currentWeight?.let {
                            String.format(Locale.getDefault(), "%.1f", it)
                        } ?: "--",
                        style = MaterialTheme.typography.displayLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "kg",
                        style = MaterialTheme.typography.titleLarge,
                        color = BrandMint,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = when {
                            weightChange == null -> Icons.Default.Info
                            weightChange < 0 -> Icons.Default.TrendingDown
                            weightChange > 0 -> Icons.Default.TrendingUp
                            else -> Icons.Default.TrendingFlat
                        },
                        contentDescription = null,
                        tint = BrandMint,
                        modifier = Modifier.size(18.dp)
                    )

                    Text(
                        text = when {
                            weightChange == null -> "No previous measurement"
                            weightChange < 0 ->
                                "${String.format(Locale.getDefault(), "%.1f", kotlin.math.abs(weightChange))} kg down since last record"
                            weightChange > 0 ->
                                "${String.format(Locale.getDefault(), "%.1f", weightChange)} kg up since last record"
                            else -> "No change since last record"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = BrandMint
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                HorizontalDivider(
                    color = Color.White.copy(alpha = 0.18f)
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Every measurement is a step towards better health.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.75f)
                )
            }
        }
    }
}

@Composable
fun WeightTrendChart(
    measurements: List<Pair<Long, Double>>,
    unit: String = "kg"
) {
    val chartMeasurements = remember(measurements) {
        measurements.sortedBy { it.first }
    }

    var selectedIndex by remember(chartMeasurements) {
        mutableIntStateOf(chartMeasurements.lastIndex.coerceAtLeast(0))
    }

    val selectedMeasurement = chartMeasurements.getOrNull(selectedIndex)

    val values = chartMeasurements.map { it.second }

    val minValue = values.minOrNull() ?: 0.0
    val maxValue = values.maxOrNull() ?: 0.0

    // Prevent division by zero when all measurements are equal.
    val valueRange = (maxValue - minValue).takeIf { it > 0.0 } ?: 1.0

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {

        // Selected measurement
        Text(
            text = selectedMeasurement?.second?.let {
                String.format(Locale.getDefault(), "%.1f %s", it, unit)
            } ?: "No weight data",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = selectedMeasurement?.first?.let {
                SimpleDateFormat(
                    "dd MMM yyyy",
                    Locale.getDefault()
                ).format(Date(it))
            } ?: "No recorded date",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .pointerInput(chartMeasurements) {
                    detectTapGestures { tap ->

                        if (chartMeasurements.size > 1) {
                            val horizontalPadding = 12.dp.toPx()
                            val usableWidth = size.width - (horizontalPadding * 2)

                            if (usableWidth > 0f) {
                                val tappedIndex = (
                                        (tap.x - horizontalPadding) /
                                                usableWidth *
                                                chartMeasurements.lastIndex
                                        ).roundToInt()

                                selectedIndex = tappedIndex.coerceIn(
                                    0,
                                    chartMeasurements.lastIndex
                                )
                            }
                        }
                    }
                }
        ) {

            if (chartMeasurements.isNotEmpty()) {

                val horizontalPadding = 12.dp.toPx()
                val verticalPadding = 16.dp.toPx()

                val chartWidth = size.width - (horizontalPadding * 2)
                val chartHeight = size.height - (verticalPadding * 2)

                val points = values.mapIndexed { index, value ->

                    val x = horizontalPadding +
                            (index.toFloat() / values.lastIndex.coerceAtLeast(1)) *
                            chartWidth

                    val y = verticalPadding +
                            chartHeight -
                            (((value - minValue) / valueRange).toFloat() * chartHeight)

                    Offset(x, y)
                }

                // Horizontal grid lines
                for (i in 0..3) {

                    val y = verticalPadding + (chartHeight / 3f) * i

                    drawLine(
                        color = Color.Gray.copy(alpha = 0.18f),
                        start = Offset(horizontalPadding, y),
                        end = Offset(size.width - horizontalPadding, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                // Smooth trend path
                val trendPath = Path().apply {

                    moveTo(points.first().x, points.first().y)

                    for (i in 0 until points.lastIndex) {

                        val start = points[i]
                        val end = points[i + 1]

                        val controlPoint1 = Offset(
                            x = (start.x + end.x) / 2f,
                            y = start.y
                        )

                        val controlPoint2 = Offset(
                            x = (start.x + end.x) / 2f,
                            y = end.y
                        )

                        cubicTo(
                            controlPoint1.x,
                            controlPoint1.y,
                            controlPoint2.x,
                            controlPoint2.y,
                            end.x,
                            end.y
                        )
                    }
                }

                // Gradient area below the trend line
                val fillPath = Path().apply {
                    addPath(trendPath)
                    lineTo(points.last().x, size.height - verticalPadding)
                    lineTo(points.first().x, size.height - verticalPadding)
                    close()
                }

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF00A99D).copy(alpha = 0.30f),
                            Color(0xFF00A99D).copy(alpha = 0.02f),
                            Color.Transparent
                        ),
                        startY = verticalPadding,
                        endY = size.height - verticalPadding
                    )
                )

                // Teal trend line
                drawPath(
                    path = trendPath,
                    color = Color(0xFF00A99D),
                    style = Stroke(
                        width = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                )

                // Selected point and vertical indicator
                val selectedPoint = points.getOrNull(selectedIndex)

                selectedPoint?.let { point ->

                    drawLine(
                        color = Color(0xFF00A99D).copy(alpha = 0.45f),
                        start = Offset(point.x, verticalPadding),
                        end = Offset(point.x, size.height - verticalPadding),
                        strokeWidth = 1.5.dp.toPx()
                    )

                    drawCircle(
                        color = Color(0xFF00A99D).copy(alpha = 0.18f),
                        radius = 13.dp.toPx(),
                        center = point
                    )

                    drawCircle(
                        color = Color(0xFF00A99D),
                        radius = 6.dp.toPx(),
                        center = point
                    )

                    drawCircle(
                        color = Color.White,
                        radius = 2.5.dp.toPx(),
                        center = point
                    )
                }

                // Measurement points
                points.forEachIndexed { index, point ->

                    val isLatest = index == points.lastIndex
                    val isSelected = index == selectedIndex

                    if (isLatest || isSelected) {
                        drawCircle(
                            color = Color(0xFF00A99D).copy(alpha = 0.16f),
                            radius = 10.dp.toPx(),
                            center = point
                        )
                    }

                    drawCircle(
                        color = if (isLatest || isSelected) {
                            Color(0xFF00A99D)
                        } else {
                            Color(0xFF00A99D).copy(alpha = 0.65f)
                        },
                        radius = if (isLatest || isSelected) {
                            4.dp.toPx()
                        } else {
                            3.dp.toPx()
                        },
                        center = point
                    )
                }
            }
        }

        // Date labels
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Text(
                text = chartMeasurements.firstOrNull()?.first?.let {
                    SimpleDateFormat(
                        "dd MMM",
                        Locale.getDefault()
                    ).format(Date(it))
                } ?: "",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = chartMeasurements.lastOrNull()?.first?.let {
                    SimpleDateFormat(
                        "dd MMM",
                        Locale.getDefault()
                    ).format(Date(it))
                } ?: "",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
