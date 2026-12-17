package com.akhilav.nutrilens.ui.screens.weightTrack

import android.annotation.SuppressLint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingFlat
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingFlat
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.akhilav.nutrilens.data.local.entity.BodyCompositionEntity
import com.akhilav.nutrilens.data.repository.local.BodyMeasurementType
import com.akhilav.nutrilens.ui.component.GlassCard
import com.akhilav.nutrilens.viewmodels.BodyComposition.BodyCompositionViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@SuppressLint("RememberReturnType")
@Composable
fun BodyCompositionHistory(
    measurementType:String, onNavigationBack:()-> Unit,
    viewModel: BodyCompositionViewModel = hiltViewModel()
){
    val measurements by viewModel.getMeasurementsByType(measurementType).collectAsState(initial = emptyList())
    val latestMeasurement = measurements.firstOrNull()
    val previousMeasurement = measurements.getOrNull(1)
    val measurementDifference = if(latestMeasurement != null && previousMeasurement!= null){
        latestMeasurement.value - previousMeasurement.value
    } else {null}
    val percentageDifference = if(measurementDifference != null && previousMeasurement !=null &&
        previousMeasurement.value != 0.0){
        (measurementDifference/previousMeasurement.value) * 100
    } else { null }

    val metricTitle = when(measurementType){
        BodyMeasurementType.HEIGHT -> "Height"
        BodyMeasurementType.BODY_FAT -> "Body Fat"
        BodyMeasurementType.LEAN_BODY_MASS -> "Lean Body Mass"
        BodyMeasurementType.BODY_WATER_MASS -> "Body Water"
        BodyMeasurementType.BONE_MASS -> "Bone Mass"
        BodyMeasurementType.BASAL_METABOLIC_RATE -> "Basal Metabolic Rate"
        else -> "Body Measurement"
    }

    val unit = when (measurementType) {
        BodyMeasurementType.HEIGHT -> "cm"
        BodyMeasurementType.BODY_FAT -> "%"
        BodyMeasurementType.BASAL_METABOLIC_RATE -> "kcal/day"
        else -> "kg"
    }

    val formattedValue = latestMeasurement?.let {
        when (measurementType) {
            BodyMeasurementType.BASAL_METABOLIC_RATE ->
                String.format("%.0f", it.value)
            else ->
                String.format("%.1f", it.value)
        }
    } ?: "—"

    var selectedRange by remember { mutableStateOf("30D") }
    var selectedSource by remember { mutableStateOf("ALL") }

    val trendMeasurements = remember(measurements,selectedRange){
        val now = System.currentTimeMillis()
        val startTime = when(selectedRange){
            "7D" -> now -7L * 24 * 60 *60 *1000
            "30D" -> now - 30L * 24 * 60 * 60 * 1000
            "90D" -> now - 90L * 24 * 60 * 60 * 1000
            "1Y" -> now - 365L * 24 * 60 * 60 * 1000
            else -> 0L
        }
        measurements.filter { it.recordedAt >= startTime }
    }
    val filteredMeasurements = remember(measurements, selectedSource) {
        when (selectedSource) {
            "MANUAL" -> measurements.filter {
                it.source != "HEALTH_CONNECT"
            }
            "HEALTH_CONNECT" -> measurements.filter {
                it.source == "HEALTH_CONNECT"
            }
            else -> measurements
        }
    }
    val highestValue = trendMeasurements.maxOfOrNull { it.value }
    val lowestValue = trendMeasurements.minOfOrNull { it.value }
    val firstValue = trendMeasurements.minByOrNull { it.recordedAt }?.value
    val latestValue = trendMeasurements.maxByOrNull { it.recordedAt }?.value

    val valueChange = if (firstValue != null && latestValue != null) {
        latestValue - firstValue
    } else {
        null
    }

    var selectedMeasurement by remember {mutableStateOf<BodyCompositionEntity?>(null)}
    var showEditDialog by remember {mutableStateOf(false)}
    var showDeleteDialog by remember {mutableStateOf(false)}
    var editedValue by remember {mutableStateOf("")}

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(
            horizontal = 16.dp,
            vertical = 12.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Latest measurement card
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "CURRENT $metricTitle",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )

                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = formattedValue,
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = unit,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Total records",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Text(
                            text = measurements.size.toString(),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
        // Reading Comparison Card
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Reading Comparison",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = "Compared with your previous reading",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (latestMeasurement != null && previousMeasurement != null) {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Previous",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Text(
                                    text = SimpleDateFormat(
                                        "dd MMM yyyy",
                                        java.util.Locale.getDefault()
                                    ).format(Date(previousMeasurement.recordedAt)),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Current",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Text(
                                    text = SimpleDateFormat(
                                        "dd MMM yyyy",
                                        java.util.Locale.getDefault()
                                    ).format(Date(latestMeasurement.recordedAt)),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val difference = measurementDifference ?: 0.0

                            val indicatorColor = when {
                                difference > 0 -> MaterialTheme.colorScheme.tertiary
                                difference < 0 -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = when {
                                        difference > 0 -> Icons.Default.TrendingUp
                                        difference < 0 -> Icons.Default.TrendingDown
                                        else -> Icons.Default.TrendingFlat
                                    },
                                    contentDescription = null,
                                    tint = indicatorColor,
                                    modifier = Modifier.size(28.dp)
                                )

                                Column {
                                    Text(
                                        text = "Absolute change",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    Text(
                                        text = String.format("%+.2f %s", difference, unit),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = indicatorColor
                                    )
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Percentage change",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Text(
                                    text = percentageDifference?.let {
                                        String.format("%+.1f%%", it)
                                    } ?: "—",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = indicatorColor
                                )
                            }
                        }

                    } else {
                        Text(
                            text = "Add at least two measurements to compare your progress.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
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
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )

                        Text(
                            text = "Measurement Insight",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    if (latestMeasurement != null && previousMeasurement != null) {
                        val difference = measurementDifference ?: 0.0

                        val insight = when {
                            difference > 0 ->
                                "Your $metricTitle increased by ${
                                    String.format(
                                        java.util.Locale.getDefault(),
                                        "%.1f",
                                        difference
                                    )
                                } $unit compared with your previous reading."

                            difference < 0 ->
                                "Your $metricTitle decreased by ${
                                    String.format(
                                        java.util.Locale.getDefault(),
                                        "%.1f",
                                        kotlin.math.abs(difference)
                                    )
                                } $unit compared with your previous reading."

                            else ->
                                "Your $metricTitle has remained unchanged since your previous reading."
                        }

                        Text(
                            text = insight,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Text(
                            text = "Add another measurement to receive insights about your changes.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        // Progress Overview
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Progress Overview",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Total readings",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Text(
                                text = measurements.size.toString(),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "First recorded",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Text(
                                text = measurements.lastOrNull()?.let {
                                    SimpleDateFormat(
                                        "dd MMM yyyy",
                                        java.util.Locale.getDefault()
                                    ).format(Date(it.recordedAt))
                                } ?: "—",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant
                    )

                    Text(
                        text = "All-time range",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    val allTimeMinimum = measurements.minOfOrNull { it.value }
                    val allTimeMaximum = measurements.maxOfOrNull { it.value }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Lowest: ${
                                allTimeMinimum?.let {
                                    String.format("%.1f %s", it, unit)
                                } ?: "—"
                            }",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Text(
                            text = "Highest: ${
                                allTimeMaximum?.let {
                                    String.format("%.1f %s", it, unit)
                                } ?: "—"
                            }",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
        // Filter UI
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("7D", "30D", "90D", "1Y", "ALL").forEach { range ->

                    FilterChip(
                        selected = selectedRange == range,
                        onClick = {
                            selectedRange = range
                        },
                        label = {
                            Text(range)
                        }
                    )
                }
            }
        }
        // Trend chart will go here
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Measurement Trend",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = "Track how your $metricTitle changes over time",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (measurements.size >= 2) {
                        BodyCompositionTrendChart(
                            measurements = trendMeasurements,
                            unit = unit
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Not enough records for this period",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
        // Highest / Lowest Statistics cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlassCard(modifier = Modifier.weight(1f)) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Highest",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Text(
                            text = highestValue?.let {
                                String.format("%.1f %s", it, unit)
                            } ?: "—",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                GlassCard(modifier = Modifier.weight(1f)) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Lowest",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Text(
                            text = lowestValue?.let {
                                String.format("%.1f %s", it, unit)
                            } ?: "—",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
        // Change Indicator
        if (trendMeasurements.size >= 2) {
            item {
                    valueChange?.let { change ->
                        GlassCard(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (change >= 0) {
                                        Icons.Default.TrendingUp
                                    } else {
                                        Icons.Default.TrendingDown
                                    },
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(28.dp)
                                )

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(start = 12.dp)
                                ) {
                                    Text(
                                        text = "Change during selected period",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    Text(
                                        text = String.format("%+.1f %s", change, unit),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
        }

        // Measurement history will go here
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Measurement History",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "Your previous $metricTitle records",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Filter for History
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedSource == "ALL",
                    onClick = { selectedSource = "ALL" },
                    label = { Text("All") }
                )

                FilterChip(
                    selected = selectedSource == "MANUAL",
                    onClick = { selectedSource = "MANUAL" },
                    label = { Text("Manual") }
                )

                FilterChip(
                    selected = selectedSource == "HEALTH_CONNECT",
                    onClick = { selectedSource = "HEALTH_CONNECT" },
                    label = { Text("Health Connect") }
                )
            }
        }

        if (filteredMeasurements.isEmpty()) {
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(36.dp)
                        )

                        Text(
                            text = when (selectedSource) {
                                "MANUAL" -> "No manual measurements"
                                "HEALTH_CONNECT" -> "No Health Connect measurements"
                                else -> "No measurements yet"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Text(
                            text = when (selectedSource) {
                                "MANUAL" ->
                                    "Your manually entered records will appear here."

                                "HEALTH_CONNECT" ->
                                    "Your synced Health Connect records will appear here."

                                else ->
                                    "Your $metricTitle records will appear here."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        else {
            items(
                items = filteredMeasurements,
                key = { it.id }
            ) { measurement ->

                GlassCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(
                                    MaterialTheme.colorScheme.primaryContainer
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.MonitorWeight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 12.dp)
                        ) {
                            Text(
                                text = if (unit == "kcal/day") {
                                    String.format(
                                        Locale.getDefault(),
                                        "%.0f %s",
                                        measurement.value,
                                        unit
                                    )
                                } else {
                                    String.format(
                                        Locale.getDefault(),
                                        "%.1f %s",
                                        measurement.value,
                                        unit
                                    )
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Text(
                                text = SimpleDateFormat(
                                    "dd MMM yyyy, hh:mm a",
                                    java.util.Locale.getDefault()
                                ).format(Date(measurement.recordedAt)),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        val isHealthConnect =
                            measurement.source == "HEALTH_CONNECT"

                        val sourceLabel = if (isHealthConnect) {
                            "Health Connect"
                        } else {
                            "Manual"
                        }

                        val sourceBackground = if (isHealthConnect) {
                            MaterialTheme.colorScheme.tertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer
                        }

                        val sourceTextColor = if (isHealthConnect) {
                            MaterialTheme.colorScheme.onTertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        }

                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = sourceBackground
                            ) {
                                Text(
                                    text = sourceLabel,
                                    modifier = Modifier.padding(
                                        horizontal = 10.dp,
                                        vertical = 6.dp
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = sourceTextColor
                                )
                            }

                            // Manual records can be edited or deleted.
                            if (!isHealthConnect) {
                                Row {
                                    IconButton(
                                        onClick = {
                                            selectedMeasurement = measurement
                                            editedValue = measurement.value.toString()
                                            showEditDialog = true
                                        },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Edit measurement",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            selectedMeasurement = measurement
                                            showDeleteDialog = true
                                        },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete measurement",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(18.dp)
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


    if(showEditDialog && selectedMeasurement != null){
        AlertDialog(
            onDismissRequest = {
                showEditDialog = false
                selectedMeasurement = null
            },
            title = {
                Text("Edit $metricTitle")
            },
            text = {
                OutlinedTextField(
                    value = editedValue,
                    onValueChange = {
                        editedValue = it
                    },
                    label = {
                        Text("Value ($unit)")
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    ),
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val newValue = editedValue.toDoubleOrNull()

                        if (newValue != null && newValue > 0) {
                            selectedMeasurement?.let { measurement ->
                                viewModel.updateMeasurement(
                                    measurement.copy(value = newValue)
                                )
                            }

                            showEditDialog = false
                            selectedMeasurement = null
                        }
                    },
                    enabled = editedValue.toDoubleOrNull()?.let {
                        it > 0
                    } == true
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showEditDialog = false
                        selectedMeasurement = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
    if (showDeleteDialog && selectedMeasurement != null) {
        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
                selectedMeasurement = null
            },
            title = {
                Text("Delete measurement?")
            },
            text = {
                Text(
                    "Are you sure you want to delete this " +
                            "$metricTitle measurement? This action cannot be undone."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedMeasurement?.let { measurement ->
                            viewModel.deleteMeasurement(measurement.id)
                        }

                        showDeleteDialog = false
                        selectedMeasurement = null
                    }
                ) {
                    Text(
                        text = "Delete",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        selectedMeasurement = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }


}


@Composable
fun BodyCompositionTrendChart(
    measurements: List<BodyCompositionEntity>,
    unit: String
) {
    val chartMeasurements = measurements.sortedBy { it.recordedAt }

    var selectedIndex by remember { mutableIntStateOf(chartMeasurements.lastIndex) }

    val values = chartMeasurements.map { it.value }

    val selectedMeasurement =
        chartMeasurements.getOrNull(selectedIndex)

    val minValue = values.minOrNull() ?: 0.0
    val maxValue = values.maxOrNull() ?: 0.0
    val range = (maxValue - minValue).takeIf { it > 0.0 } ?: 1.0

    val primaryColor = MaterialTheme.colorScheme.primary
    val surfaceColor = MaterialTheme.colorScheme.surface
    val gridColor = MaterialTheme.colorScheme.surfaceVariant
    val textColor = MaterialTheme.colorScheme.onSurfaceVariant

    val gradientBrush = Brush.verticalGradient(
        colors = listOf(
            primaryColor.copy(alpha = 0.30f),
            primaryColor.copy(alpha = 0.02f),
            Color.Transparent
        )
    )

    LaunchedEffect(chartMeasurements) {
        selectedIndex = chartMeasurements.lastIndex
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        // Selected measurement details
        selectedMeasurement?.let { measurement ->

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Selected measurement",
                        style = MaterialTheme.typography.labelSmall,
                        color = textColor
                    )

                    Text(
                        text = String.format(
                            Locale.getDefault(),
                            "%.1f %s",
                            measurement.value,
                            unit
                        ),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = primaryColor
                    )
                }

                Text(
                    text = SimpleDateFormat(
                        "dd MMM yyyy",
                        Locale.getDefault()
                    ).format(Date(measurement.recordedAt)),
                    style = MaterialTheme.typography.labelMedium,
                    color = textColor
                )
            }
        }

        // Chart
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .pointerInput(chartMeasurements) {
                    detectTapGestures { offset ->

                        if (chartMeasurements.size >= 2) {

                            val leftPadding = 12.dp.toPx()
                            val rightPadding = 12.dp.toPx()

                            val chartWidth = size.width -
                                    leftPadding - rightPadding

                            if (chartWidth > 0f) {
                                val tappedX = (offset.x - leftPadding)
                                    .coerceIn(0f, chartWidth)

                                selectedIndex = (
                                        (tappedX / chartWidth) *
                                                (chartMeasurements.size - 1)
                                        ).roundToInt()
                            }
                        }
                    }
                }
        ) {

            if (values.size < 2) return@Canvas

            val leftPadding = 12.dp.toPx()
            val rightPadding = 12.dp.toPx()
            val topPadding = 16.dp.toPx()
            val bottomPadding = 16.dp.toPx()

            val chartWidth = size.width -
                    leftPadding - rightPadding

            val chartHeight = size.height -
                    topPadding - bottomPadding

            // Calculate chart points
            val points = values.mapIndexed { index, value ->

                val x = leftPadding +
                        (index.toFloat() / (values.size - 1)) *
                        chartWidth

                val y = topPadding +
                        ((maxValue - value) / range).toFloat() *
                        chartHeight

                Offset(x, y)
            }

            // Horizontal guide lines
            repeat(4) { index ->

                val y = topPadding +
                        (index / 3f) * chartHeight

                drawLine(
                    color = gridColor,
                    start = Offset(leftPadding, y),
                    end = Offset(
                        size.width - rightPadding,
                        y
                    ),
                    strokeWidth = 1.dp.toPx()
                )
            }

            // Create smooth trend path
            val trendPath = Path().apply {

                moveTo(
                    points.first().x,
                    points.first().y
                )

                for (index in 0 until points.lastIndex) {

                    val current = points[index]
                    val next = points[index + 1]

                    val controlX = (current.x + next.x) / 2f

                    cubicTo(
                        controlX, current.y,
                        controlX, next.y,
                        next.x, next.y
                    )
                }
            }

            // Gradient area follows the same curved path
            val fillPath = Path().apply {

                addPath(trendPath)

                lineTo(
                    points.last().x,
                    size.height - bottomPadding
                )

                lineTo(
                    points.first().x,
                    size.height - bottomPadding
                )

                close()
            }

            // Draw gradient first
            drawPath(
                path = fillPath,
                brush = gradientBrush
            )

            // Draw smooth trend line above gradient
            drawPath(
                path = trendPath,
                color = primaryColor,
                style = Stroke(
                    width = 3.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )

            // Selected point indicator
            if (selectedIndex in points.indices) {

                val selectedPoint = points[selectedIndex]

                drawLine(
                    color = primaryColor.copy(alpha = 0.35f),
                    start = Offset(
                        selectedPoint.x,
                        topPadding
                    ),
                    end = Offset(
                        selectedPoint.x,
                        size.height - bottomPadding
                    ),
                    strokeWidth = 1.dp.toPx()
                )
            }

            // Measurement points
            points.forEachIndexed { index, point ->

                val isLatest = index == points.lastIndex
                val isSelected = index == selectedIndex
                val isHighlighted = isLatest || isSelected

                if (isHighlighted) {

                    // Outer glow
                    drawCircle(
                        color = primaryColor.copy(alpha = 0.15f),
                        radius = 14.dp.toPx(),
                        center = point
                    )

                    // Inner glow
                    drawCircle(
                        color = primaryColor.copy(alpha = 0.30f),
                        radius = 9.dp.toPx(),
                        center = point
                    )
                }

                // Main point
                drawCircle(
                    color = primaryColor,
                    radius = if (isHighlighted) {
                        6.dp.toPx()
                    } else {
                        4.dp.toPx()
                    },
                    center = point
                )

                // Center
                drawCircle(
                    color = surfaceColor,
                    radius = 2.dp.toPx(),
                    center = point
                )
            }
        }

        // Oldest and latest dates
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Text(
                text = chartMeasurements.firstOrNull()?.let {
                    SimpleDateFormat(
                        "dd MMM",
                        Locale.getDefault()
                    ).format(Date(it.recordedAt))
                } ?: "Oldest",
                style = MaterialTheme.typography.labelSmall,
                color = textColor
            )

            Text(
                text = chartMeasurements.lastOrNull()?.let {
                    SimpleDateFormat(
                        "dd MMM",
                        Locale.getDefault()
                    ).format(Date(it.recordedAt))
                } ?: "Latest",
                style = MaterialTheme.typography.labelSmall,
                color = textColor
            )
        }
    }
}
