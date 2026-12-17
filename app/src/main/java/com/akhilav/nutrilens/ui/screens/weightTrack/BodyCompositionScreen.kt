package com.akhilav.nutrilens.ui.screens.weightTrack

import android.os.Build
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.annotation.RequiresExtension
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Accessibility
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.remote.creation.dsl.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.akhilav.nutrilens.data.repository.local.BodyMeasurementType
import com.akhilav.nutrilens.ui.component.GlassCard
import com.akhilav.nutrilens.ui.navigation.Screen
import com.akhilav.nutrilens.viewmodels.BodyComposition.BodyCompositionViewModel
import kotlinx.coroutines.launch

@RequiresExtension(extension = Build.VERSION_CODES.UPSIDE_DOWN_CAKE, version = 7)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BodyCompositionScreen(viewModel: BodyCompositionViewModel = hiltViewModel(),
                          onNavigateToHistory: (String) -> Unit
) {
    val measurements by viewModel.measurements.collectAsState()
    var showMeasurementDialog by remember { mutableStateOf(false) }
    var selectedMeasurementType by remember {mutableStateOf(BodyMeasurementType.HEIGHT)}

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var grantedBodyPermissions  by remember { mutableStateOf<Set<String>>(emptySet()) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = viewModel.healthConnectPermissionContract()
    ) { grantedPermissions ->
        Log.d( "BodyComposition", "Granted permissions: $grantedPermissions")

        scope.launch {
            grantedBodyPermissions = viewModel.getGrantedBodyCompositionPermissions()
        }
        val grantedReadPermissions = grantedPermissions.intersect(viewModel.bodyCompositionReadPermission)
        if(grantedReadPermissions.isNotEmpty()){
            viewModel.syncBodyCompositionFromHealthConnect()
        }
    }

    LaunchedEffect(Unit) {
        if(viewModel.isHealthConnectAvailable() && viewModel.isBodyCompositionHealthConnectSupported()){
            grantedBodyPermissions  = viewModel.getGrantedBodyCompositionPermissions()
        }
    }

    val allBodyPermissions = viewModel.bodyCompositionReadPermission + viewModel.bodyCompositionWritePermission
    val connectionStatus = when {
        !viewModel.isHealthConnectAvailable() || !viewModel.isBodyCompositionHealthConnectSupported() -> "Health Connect unavailable"
        grantedBodyPermissions.isEmpty() -> "Not connected"
        grantedBodyPermissions.containsAll(allBodyPermissions) -> "Connected"
        else -> "Partially connected"
    }

    val statusColor = when(connectionStatus){
        "Connected" -> Color(0xFF2E9D68)
        "Partially connected" -> Color(0xFFE5A12B)
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }



    LazyVerticalGrid(
        modifier = Modifier.fillMaxSize(),
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Your body measurements",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Track and understand your body composition over time.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item(span = { GridItemSpan(maxLineSpan)}){
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ){
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(statusColor, CircleShape)
                )

                Text(
                    text = connectionStatus,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = statusColor
                )
            }
        }

        item(span = { GridItemSpan(maxLineSpan)}){
            OutlinedButton(
                onClick = {
                    if (
                        viewModel.isHealthConnectAvailable() &&
                        viewModel.isBodyCompositionHealthConnectSupported()
                    ) {
                        permissionLauncher.launch(
                            viewModel.bodyCompositionPermissions
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    imageVector = when (connectionStatus) {
                        "Connected" -> Icons.Default.Sync
                        "Partially connected" -> Icons.Default.Sync
                        else -> Icons.Default.HealthAndSafety
                    },
                    contentDescription = null
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    text = when (connectionStatus) {
                        "Connected" -> "Sync Health Connect"
                        "Partially connected" -> "Manage Permissions"
                        "Not connected" -> "Connect Health Connect"
                        else -> "Health Connect Unavailable"
                    }
                )
            }
        }

        item(span = { GridItemSpan(maxLineSpan)}) {
            Button(
                onClick = { showMeasurementDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Add Measurement")
            }
        }

        items(
            listOf(
                BodyMeasurementType.HEIGHT to "Height",
                BodyMeasurementType.BODY_FAT to "Body Fat",
                BodyMeasurementType.LEAN_BODY_MASS to "Lean Body Mass",
                BodyMeasurementType.BODY_WATER_MASS to "Body Water Mass",
                BodyMeasurementType.BONE_MASS to "Bone Mass",
                BodyMeasurementType.BASAL_METABOLIC_RATE to "Basal Metabolic Rate"
            )
        ) {(type,label) ->
            val latestMeasurement = measurements.firstOrNull {it.measurementType == type}
            val value = latestMeasurement?.value
            val metricIcon = when(type){
                BodyMeasurementType.HEIGHT -> Icons.Default.Straighten
                BodyMeasurementType.BODY_FAT -> Icons.Default.MonitorWeight
                BodyMeasurementType.LEAN_BODY_MASS -> Icons.Default.FitnessCenter
                BodyMeasurementType.BODY_WATER_MASS -> Icons.Default.WaterDrop
                BodyMeasurementType.BONE_MASS -> Icons.Default.Accessibility
                BodyMeasurementType.BASAL_METABOLIC_RATE -> Icons.Default.LocalFireDepartment
                else -> Icons.Default.MonitorWeight
            }

            val (formattedValue, unit) = when {
                value == null -> "—" to ""
                type == BodyMeasurementType.HEIGHT ->
                    String.format("%.1f", value) to "cm"
                type == BodyMeasurementType.BODY_FAT ->
                    String.format("%.1f", value) to "%"
                type == BodyMeasurementType.BASAL_METABOLIC_RATE ->
                    String.format("%.0f", value) to "kcal/day"
                else ->
                    String.format("%.2f", value) to "kg"
            }
            BodyMetricCard(title=label,value = formattedValue,unit=unit, icon = metricIcon,
                onClick = {
                    onNavigateToHistory(type)
                })
        }
    }

    if(showMeasurementDialog){
        val measurementOptions = listOf(
            BodyMeasurementType.HEIGHT to "Height",
            BodyMeasurementType.BODY_FAT to "Body Fat",
            BodyMeasurementType.LEAN_BODY_MASS to "Lean Body Mass",
            BodyMeasurementType.BODY_WATER_MASS to "Body Water Mass",
            BodyMeasurementType.BONE_MASS to "Bone Mass",
            BodyMeasurementType.BASAL_METABOLIC_RATE to "Basal Metabolic Rate"
        )

        val selectedLabel = measurementOptions
            .first { it.first == selectedMeasurementType }.second
        val unit = when(selectedMeasurementType){
            BodyMeasurementType.HEIGHT -> "cm"
            BodyMeasurementType.BODY_FAT -> "%"
            BodyMeasurementType.BASAL_METABOLIC_RATE -> "kcal/day"
            else -> "kg"
        }
        var inputValue by remember {mutableStateOf("")}
        var validationError by remember {mutableStateOf<String?>(null)}

        AlertDialog(
            onDismissRequest = {
                showMeasurementDialog = false
            },
            title = {
                Text("Add $selectedLabel")
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showMeasurementDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val value = inputValue.toDoubleOrNull()
                        val isValid = when (selectedMeasurementType) {
                            BodyMeasurementType.HEIGHT ->
                                value != null && value in 30.0..300.0

                            BodyMeasurementType.BODY_FAT ->
                                value != null && value in 1.0..100.0

                            BodyMeasurementType.LEAN_BODY_MASS ->
                                value != null && value in 1.0..300.0

                            BodyMeasurementType.BODY_WATER_MASS ->
                                value != null && value in 0.1..200.0

                            BodyMeasurementType.BONE_MASS ->
                                value != null && value in 0.1..30.0

                            BodyMeasurementType.BASAL_METABOLIC_RATE ->
                                value != null && value in 100.0..10000.0

                            else -> false
                        }

                        if (isValid && value != null) {
                            viewModel.saveMeasurement(
                                selectedMeasurementType,
                                value
                            )
                            showMeasurementDialog = false
                        } else {
                            validationError = when {
                                value == null ->
                                    "Please enter a valid number."

                                else ->
                                    when (selectedMeasurementType) {
                                        BodyMeasurementType.HEIGHT ->
                                            "Height must be between 30 and 300 cm."

                                        BodyMeasurementType.BODY_FAT ->
                                            "Body fat must be between 1 and 100%."

                                        BodyMeasurementType.LEAN_BODY_MASS ->
                                            "Lean body mass must be between 1 and 300 kg."

                                        BodyMeasurementType.BODY_WATER_MASS ->
                                            "Body water must be between 0.1 and 200 kg."

                                        BodyMeasurementType.BONE_MASS ->
                                            "Bone mass must be between 0.1 and 30 kg."

                                        BodyMeasurementType.BASAL_METABOLIC_RATE ->
                                            "BMR must be between 100 and 10000 kcal/day."

                                        else -> "Invalid measurement."
                                    }
                            }
                        }
                    }
                ) {
                    Text("Save")
                }
            },
            text = {
                Column {
                    Text("Measurement type")
                    Spacer(modifier = Modifier.height(8.dp))
                    var expanded by remember {
                        mutableStateOf(false)
                    }

                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = {
                            expanded = !expanded
                        }
                    ) {
                        OutlinedTextField(
                            value = selectedLabel,
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(
                                    expanded = expanded
                                )
                            },
                            modifier = Modifier
                                .menuAnchor(enabled = true, type = ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )

                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = {
                                expanded = false
                            }
                        ) {
                            measurementOptions.forEach { (type, label) ->
                                DropdownMenuItem(
                                    text = { Text(label) },
                                    onClick = {
                                        selectedMeasurementType = type
                                        inputValue = ""
                                        validationError = null
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = inputValue,
                        onValueChange = {
                            inputValue = it
                            validationError = null
                        },
                        label = { Text("Value ($unit)") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal
                        ),
                        singleLine = true,
                        isError = validationError != null,
                        supportingText = {
                            validationError?.let {
                                Text(
                                    text = it,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        )
    }

}




@Composable
fun BodyMetricCard(
    title: String,
    value: String,
    unit: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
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
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )

                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "View history",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2
                )

                Spacer(Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = value,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    if (unit.isNotBlank()) {
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = unit,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Text(
                text = "View history",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}