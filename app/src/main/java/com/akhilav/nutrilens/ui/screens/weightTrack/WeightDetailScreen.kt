package com.akhilav.nutrilens.ui.screens.weightTrack

import android.util.Log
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingFlat
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButtonDefaults.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.akhilav.nutrilens.data.local.entity.WeightEntryEntity
import com.akhilav.nutrilens.ui.theme.BrandDeepTeal
import com.akhilav.nutrilens.ui.theme.BrandMint
import com.akhilav.nutrilens.viewmodels.weightEntry.WeightViewModel
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.compose.cartesian.data.lineSeries
import com.patrykandpatrick.vico.compose.cartesian.layer.LineCartesianLayer.LineProvider.Companion.series
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeightDetailScreen(
    viewModel: WeightViewModel = hiltViewModel()
){
    val weightHistory by viewModel.weightHistory.collectAsStateWithLifecycle()
    val latestWeight by viewModel.latestWeight.collectAsStateWithLifecycle()
    val weightGoal by viewModel.weightGoal.collectAsStateWithLifecycle()
    val currentWeight = latestWeight?.weightKg
    val startingWeight = weightGoal?.startingWeightKg
    val targetWeight = weightGoal?.targetWeightKg

    val goalProgress = if (
        currentWeight != null &&
        startingWeight != null &&
        targetWeight != null &&
        startingWeight != targetWeight
    ) {
        (
                (startingWeight - currentWeight) /
                        (startingWeight - targetWeight)
                ).coerceIn(0.0, 1.0)
    } else {
        0.0
    }

    var showGoalSheet by remember { mutableStateOf(false) }
    var targetWeightInput by remember { mutableStateOf("") }

    LazyColumn(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(
            horizontal = 20.dp,
            vertical = 20.dp
        ),
        verticalArrangement = Arrangement.spacedBy(18.dp)) {
        item {
            WeightDetailOverviewCard(latestWeight?.weightKg,
                weightHistory.sortedByDescending { it.recordedAt }
                    .getOrNull(1)?.weightKg,
                latestWeight?.recordedAt)
        }

        item{
            WeightGoalCard(
                targetWeightKg = weightGoal?.targetWeightKg,
                onClick = {
                    targetWeightInput = weightGoal?.targetWeightKg?.toString() ?: ""
                    showGoalSheet = true
                },
                currentWeight,startingWeight,
                goalProgress
            )
        }

        item{
            WeightDetailChartCard(weightHistory=weightHistory)
        }
    }

    if(showGoalSheet){
        ModalBottomSheet(
            onDismissRequest = {
                showGoalSheet = false
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Text(
                    text = "Set Target Weight",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = targetWeightInput,
                    onValueChange = {
                        targetWeightInput = it
                    },
                    label = { Text("Target Weight (kg)") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    ),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        val target = targetWeightInput.toDoubleOrNull()
                        if (target != null && target > 0) {
                            viewModel.saveWeightGoal(target)
                            showGoalSheet = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save Target")
                }
                Spacer(modifier = Modifier.height(8.dp))

                if (weightGoal != null) {
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = {
                            viewModel.resetWeightGoal()
                            showGoalSheet = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Reset Goal")
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

            }
        }
    }


}

@Composable
private fun WeightDetailOverviewCard(currentWeight: Double?, previousWeight:Double?,
                                     recordedAt:Long?){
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
    ){
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp)
        ){
            Text(
                text = "CURRENT BODY WEIGHT",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.75f),
                letterSpacing = 1.5.sp
            )

            Spacer(modifier = Modifier.height(18.dp))
            Row(
                verticalAlignment = Alignment.Bottom
            ){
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
                    color = BrandMint
                )
            }
            Spacer(modifier = Modifier.height(14.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ){
                Icon(
                    imageVector = when {
                        weightChange == null -> Icons.Default.Info
                        weightChange < 0 -> Icons.Default.TrendingDown
                        weightChange > 0 -> Icons.Default.TrendingUp
                        else -> Icons.Default.TrendingFlat
                    },
                    contentDescription = null,
                    tint = BrandMint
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
                    style = MaterialTheme.typography.bodyMedium,
                    color = BrandMint
                )
            }

            Spacer(modifier = Modifier.height(18.dp))
            HorizontalDivider(
                color = Color.White.copy(alpha = 0.2f)
            )
            Text(
                text = "Latest measurement",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.7f)
            )
            Text(
                text = recordedAt?.let {
                    SimpleDateFormat(
                        "dd MMM yyyy",
                        Locale.getDefault()
                    ).format(Date(it))
                } ?: "No measurement yet",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(12.dp))
            }
         }
    }

@Composable
private fun WeightDetailChartCard(weightHistory: List<WeightEntryEntity>){

    var selectedPeriod by remember {
        mutableStateOf("1M")
    }
    val periods = listOf("1W", "1M", "3M", "6M", "1Y")
    val days = when (selectedPeriod) {
        "1W" -> 7
        "1M" -> 30
        "3M" -> 90
        "6M" -> 180
        "1Y" -> 365
        else -> 30
    }
    val startTime = System.currentTimeMillis() -
            (days * 24L * 60 * 60 * 1000)

    val filteredWeightHistory = weightHistory
        .filter { it.recordedAt >= startTime }
        .sortedBy { it.recordedAt }

    val highestWeight = filteredWeightHistory.maxOfOrNull { it.weightKg }
    val lowestWeight = filteredWeightHistory.minOfOrNull { it.weightKg }
    val totalWeightChange = if(filteredWeightHistory.size>=2){
        filteredWeightHistory.last().weightKg - filteredWeightHistory.first().weightKg
    } else {null}
    val chartModelProducer = remember {
        CartesianChartModelProducer()
    }

    LaunchedEffect(filteredWeightHistory) {
        if (filteredWeightHistory.isNotEmpty()) {
            chartModelProducer.runTransaction {
                lineSeries {
                    series(
                        x = filteredWeightHistory.map {
                            it.recordedAt / (24L * 60 * 60 * 1000)
                        },
                        y = filteredWeightHistory.map {
                            it.weightKg
                        }
                    )
                }
            }
        }
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        RoundedCornerShape(24.dp),
        CardDefaults.cardColors(MaterialTheme.colorScheme.surface)
    ){
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ){
            Text(
                text = "Weight Progress",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ){
                periods.forEach { period ->
                    FilterChip(selectedPeriod == period, onClick = {selectedPeriod=period},
                        label = {Text(period) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(20.dp))

            if(filteredWeightHistory.isNotEmpty()){
                CartesianChartHost(
                    chart = rememberCartesianChart(
                        rememberLineCartesianLayer()
                    ),
                    modelProducer = chartModelProducer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                )
            }else {
                Text(
                    text = "No weight records for this period",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Highest weight
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Highest",
                            style = MaterialTheme.typography.labelSmall
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = highestWeight?.let {
                                String.format(Locale.getDefault(), "%.1f", it)
                            } ?: "--",
                            fontWeight = FontWeight.Bold
                        )
                        Text(text = "kg", style = MaterialTheme.typography.labelSmall)
                    }
                }

                // Lowest weight
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Lowest",
                            style = MaterialTheme.typography.labelSmall
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = lowestWeight?.let {
                                String.format(Locale.getDefault(), "%.1f", it)
                            } ?: "--",
                            fontWeight = FontWeight.Bold
                        )
                        Text(text = "kg", style = MaterialTheme.typography.labelSmall)
                    }
                }

                // Total change
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Change",
                            style = MaterialTheme.typography.labelSmall
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = totalWeightChange?.let {
                                String.format(Locale.getDefault(), "%+.1f", it)
                            } ?: "--",
                            fontWeight = FontWeight.Bold
                        )
                        Text(text = "kg", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Measurement History",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))
            filteredWeightHistory
                .sortedByDescending { it.recordedAt }
                .forEach { entry ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = SimpleDateFormat(
                                "dd MMM yyyy",
                                Locale.getDefault()
                            ).format(Date(entry.recordedAt)),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Text(
                            text = "${String.format(Locale.getDefault(), "%.1f", entry.weightKg)} kg",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }


        }
    }
}

@Composable
private fun WeightGoalCard(targetWeightKg: Double?,onClick:()-> Unit,currentWeightKg: Double?,startingWeightKg:Double?,progress: Double){
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        onClick = onClick
    ){
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Target Weight",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(6.dp))
                if (startingWeightKg != null && targetWeightKg != null) {
                    Text(
                        text = if (targetWeightKg < startingWeightKg) {
                            "Weight loss goal"
                        } else if (targetWeightKg > startingWeightKg) {
                            "Weight gain goal"
                        } else {
                            "Maintenance goal"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                if (
                    startingWeightKg != null &&
                    currentWeightKg != null &&
                    targetWeightKg != null
                ) {
                    val completed = kotlin.math.abs(startingWeightKg - currentWeightKg)
                    val total = kotlin.math.abs(startingWeightKg - targetWeightKg)

                    Text(
                        text = "%.1f kg of %.1f kg completed".format(
                            completed.coerceAtMost(total),
                            total
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = if (targetWeightKg != null && currentWeightKg != null) {
                        val remaining = kotlin.math.abs(targetWeightKg - currentWeightKg)

                        if (remaining < 0.05) {
                            "Goal reached!"
                        } else {
                            "%.1f kg remaining".format(remaining)
                        }
                    } else {
                        "Set your weight goal"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(76.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        progress = { progress.toFloat() },
                        modifier = Modifier.fillMaxSize(),
                        strokeWidth = 7.dp,
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    Text(
                        text = "${(progress * 100).toInt()}%",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = targetWeightKg?.let {
                        "%.1f kg".format(it)
                    } ?: "Set Goal",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}