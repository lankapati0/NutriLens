package com.akhilav.nutrilens.ui.screens.home

import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults.cardColors
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.remote.creation.dsl.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.health.connect.client.PermissionController
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.akhilav.nutrilens.ui.theme.BrandCoral
import com.akhilav.nutrilens.ui.theme.BrandDeepTeal
import com.akhilav.nutrilens.ui.theme.BrandGold
import com.akhilav.nutrilens.ui.theme.BrandMint
import com.akhilav.nutrilens.ui.theme.BrandOceanTeal
import com.akhilav.nutrilens.ui.component.GlassCard
import com.akhilav.nutrilens.viewmodels.HealthConnect.HealthConnectViewModel
import com.akhilav.nutrilens.viewmodels.HomeNutritionViewModel
import com.akhilav.nutrilens.viewmodels.history.ScanHistoryViewModel
import java.time.LocalTime

val currentHour = LocalTime.now().hour

val greeting = when (currentHour) {
    in 5..11 -> "Good morning!"
    in 12..16 -> "Good afternoon!"
    in 17..20 -> "Good evening!"
    else -> "Good night!"
}

@Composable
fun HomeScreen(
    onScanClick: () -> Unit,
    onDailyWellnessClick: () -> Unit,
    viewModel: HomeNutritionViewModel = hiltViewModel(),
    scanHistoryViewModel: ScanHistoryViewModel = hiltViewModel(),
    healthConnectViewModel: HealthConnectViewModel = hiltViewModel(),
) {
    val nutritionSummary by viewModel.nutritionSummary.collectAsStateWithLifecycle()
    val dailyCalorieTarget by viewModel.dailyCaloriesTarget.collectAsStateWithLifecycle()
    val dailyProteinTarget by viewModel.dailyProteinTarget.collectAsStateWithLifecycle()
    val dailyCarbsTarget by viewModel.dailyCarbsTarget.collectAsStateWithLifecycle()
    val dailyFatTarget by viewModel.dailyFatTarget.collectAsStateWithLifecycle()
    val scanHistory by scanHistoryViewModel.scanHistory.collectAsStateWithLifecycle()

    val isHealthConnectAvailable by healthConnectViewModel.isAvailable.collectAsStateWithLifecycle()
    val grantedHealthPermissions by healthConnectViewModel.grantedPermissions.collectAsStateWithLifecycle()
    val healthPermissionLauncher = rememberLauncherForActivityResult(
        contract = PermissionController.createRequestPermissionResultContract()
    ) { permissions ->
        healthConnectViewModel.onPermissionsResult(permissions)
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver {_, event ->
            if(event == Lifecycle.Event.ON_RESUME){
                healthConnectViewModel.refreshPermissions()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(Unit) {
        healthConnectViewModel.refreshPermissions()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Welcome section
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = cardColors(containerColor = Color.Transparent)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                BrandDeepTeal,
                                BrandOceanTeal,
                                BrandMint
                            )
                        )
                    )
                    .padding(22.dp)
            ) {
                Column {
                    Text(
                        text = greeting,
                        color = Color.White,
                        fontSize = 27.sp,
                        style = MaterialTheme.typography.headlineMedium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Make every bite count.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.9f)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Surface(
                        modifier = Modifier.clickable{
                            onDailyWellnessClick()
                        },
                        shape = RoundedCornerShape(50.dp),
                        color = Color.White.copy(0.2f)
                    ) {
                        Text(
                            text = "Your daily health companion",
                            color = Color.White,
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(
                                horizontal = 14.dp,
                                vertical = 8.dp
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(26.dp))

        if (!isHealthConnectAvailable) {

            Text(
                text = "Health Connect is not available on this device.",
                style = MaterialTheme.typography.bodyMedium
            )

        } else if (
            !grantedHealthPermissions.containsAll(
                healthConnectViewModel.permissionsToRequest.intersect(healthConnectViewModel.readPermissions)
            )
        ) {

            GlassCard (
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Connect Health Connect",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Connect your health data to sync weight, nutrition, water, activity and other health information.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Missing permissions:\n" +
                                (healthConnectViewModel.permissionsToRequest - grantedHealthPermissions).joinToString("\n") ,
                        style = MaterialTheme.typography.bodySmall
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            healthPermissionLauncher.launch(
                                healthConnectViewModel.permissionsToRequest
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Connect")
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        // Daily Nutrition
        SectionTitle(
            title = "Daily Nutrition",
            subtitle = "Your nutrition overview"
        )

        Spacer(modifier = Modifier.height(14.dp))

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Daily calorie intake",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = nutritionSummary?.calories?.toInt()?.toString() ?: "--",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.padding(start = 8.dp))

                    Column {
                        Text(
                            text = "kcal consumed",
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Text(
                            text = "Daily target: ${dailyCalorieTarget.toInt()} kcal",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                val calories = nutritionSummary?.calories
                val progress = if (calories != null && dailyCalorieTarget > 0) {
                    (calories / dailyCalorieTarget).toFloat().coerceIn(0f, 1f)
                } else {
                    0f
                }

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(9.dp),
                    color = BrandOceanTeal,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = if (calories != null && dailyCalorieTarget > 0) {
                        "${(calories / dailyCalorieTarget * 100).toInt()}% of daily target"
                    } else {
                        "Progress will appear after tracking meals"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Macronutrients
        SectionTitle(
            title = "Macronutrients",
            subtitle = "Your protein, carbs and fat"
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            NutritionCard(
                title = "Calories",
                value = nutritionSummary?.calories?.toInt()?.toString() ?: "--",
                unit = "kcal",
                modifier = Modifier.weight(1f),
                accentColor = BrandOceanTeal
            )

            NutritionCard(
                title = "Protein",
                value = nutritionSummary?.protein?.let { "%.1f".format(it) } ?: "--",
                unit = "g",
                modifier = Modifier.weight(1f),
                accentColor = BrandMint
            )

            NutritionCard(
                title = "Fat",
                value = nutritionSummary?.fat?.let { "%.1f".format(it) } ?: "--",
                unit = "g",
                modifier = Modifier.weight(1f),
                accentColor = BrandCoral
            )
        }

        Spacer(modifier = Modifier.height(26.dp))

        // Scanner action
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = "Know what you eat",
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Scan a food barcode to explore its nutrition information.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onScanClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandDeepTeal
                    )
                ) {
                    Text(
                        text = "Scan Food  →",
                        fontSize = 16.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(26.dp))

        // Nutrition Progress
        SectionTitle(
            title = "Nutrition Progress",
            subtitle = "Track your daily nutrition goals"
        )

        Spacer(Modifier.height(14.dp))

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                NutritionProgressIndicator(
                    "Calories",
                    consumed = nutritionSummary?.calories,
                    target = dailyCalorieTarget,
                    unit = "kcal",
                    progressColor = BrandOceanTeal
                )

                NutritionProgressIndicator(
                    "Protein",
                    consumed = nutritionSummary?.protein,
                    target = dailyProteinTarget,
                    unit = "g",
                    progressColor = BrandMint
                )

                NutritionProgressIndicator(
                    title = "Carbohydrates",
                    consumed = nutritionSummary?.carbohydrates,
                    target = dailyCarbsTarget,
                    unit = "g",
                    progressColor = BrandGold
                )

                NutritionProgressIndicator(
                    title = "Fat",
                    consumed = nutritionSummary?.fat,
                    target = dailyFatTarget,
                    unit = "g",
                    progressColor = BrandCoral
                )
            }
        }

        Spacer(modifier = Modifier.height(26.dp))

        // Recent Scans
        SectionTitle(
            title = "Recent Scans",
            subtitle = "Your recently scanned products"
        )

        Spacer(modifier = Modifier.height(14.dp))

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if(scanHistory.isEmpty()){
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally){
                        Text(
                            text = "🥗",
                            fontSize = 30.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "No scans yet",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Your scanned food products will appear here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    scanHistory.take(5).forEachIndexed { index, scan ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically){
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(
                                        MaterialTheme.colorScheme.surfaceVariant,
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ){
                                Text(text = "🥗", fontSize = 22.sp)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)){
                                Text(
                                    text = scan.productName ?: "Unknown product",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = scan.barcode,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if(index < scanHistory.take(5).lastIndex){
                            HorizontalDivider()
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun SectionTitle(title: String, subtitle: String) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun NutritionCard(
    title: String,
    value: String,
    unit: String,
    modifier: Modifier = Modifier,
    accentColor: Color
) {
    GlassCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Text(
                text = title,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.titleSmall
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = value,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = unit,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .background(
                        accentColor.copy(alpha = 0.2f),
                        CircleShape
                    )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .background(accentColor, CircleShape)
                )
            }
        }
    }
}

@Composable
private fun NutritionProgressIndicator(
    title: String,
    consumed: Double?,
    target: Double?,
    unit: String,
    progressColor: Color
) {
    val hasProgress = consumed != null && target != null && target > 0

    val progress = if (hasProgress) {
        (consumed!! / target!!).toFloat().coerceIn(0f, 1f)
    } else {
        0f
    }

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall
            )

            Text(
                text = if (consumed != null) {
                    "${"%.1f".format(consumed)} $unit"
                } else {
                    "-- $unit"
                },
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .background(
                    MaterialTheme.colorScheme.surfaceVariant,
                    CircleShape
                )
        ) {
            if (hasProgress) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .height(8.dp)
                        .background(progressColor, CircleShape)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = when {
                consumed == null -> "No tracking data yet"
                target == null || target <= 0 -> "Daily target not set"
                else -> "Target: ${"%.1f".format(target)} $unit"
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}