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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.akhilav.nutrilens.ui.component.GlassCard
import com.akhilav.nutrilens.viewmodels.settings.SettingsViewModel

@Composable
fun AppearanceSettingsScreen(
    selectedTheme:String, onThemeChange:(String)-> Unit,
    settingsViewModel: SettingsViewModel = hiltViewModel()
){
    val heightUnit by settingsViewModel.heightUnit.collectAsStateWithLifecycle()
    val weightUnit by settingsViewModel.weightUnit.collectAsStateWithLifecycle()

    LazyColumn (
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Personalize how NutriLens looks and how measurements are displayed.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        // Theme selection
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Appearance",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = "Choose your preferred theme",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        SegmentedButton(
                            selected = selectedTheme == "System",
                            onClick = { onThemeChange("System") },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = 0,
                                count = 3
                            )
                        ) {
                            Text("Auto")
                        }

                        SegmentedButton(
                            selected = selectedTheme == "Light",
                            onClick = { onThemeChange("Light") },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = 1,
                                count = 3
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LightMode,
                                contentDescription = "Light theme"
                            )
                        }

                        SegmentedButton(
                            selected = selectedTheme == "Dark",
                            onClick = { onThemeChange("Dark") },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = 2,
                                count = 3
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DarkMode,
                                contentDescription = "Dark theme"
                            )
                        }
                    }
                }
            }
        }
        // Height Unit
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Height Unit",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = "Choose how your height is displayed.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        SegmentedButton(
                            selected = heightUnit == "cm",
                            onClick = {
                                settingsViewModel.saveHeightUnit("cm")
                            },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = 0,
                                count = 2
                            )
                        ) {
                            Text("Centimeters (cm)")
                        }

                        SegmentedButton(
                            selected = heightUnit == "ft",
                            onClick = {
                                settingsViewModel.saveHeightUnit("ft")
                            },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = 1,
                                count = 2
                            )
                        ) {
                            Text("Feet (ft)")
                        }
                    }
                }
            }
        }
        // Weight Unit
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Weight Unit",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = "Choose how your weight is displayed.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        SegmentedButton(
                            selected = weightUnit == "kg",
                            onClick = {
                                settingsViewModel.saveWeightUnit("kg")
                            },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = 0,
                                count = 2
                            )
                        ) {
                            Text("Kilograms (kg)")
                        }

                        SegmentedButton(
                            selected = weightUnit == "lb",
                            onClick = {
                                settingsViewModel.saveWeightUnit("lb")
                            },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = 1,
                                count = 2
                            )
                        ) {
                            Text("Pounds (lb)")
                        }
                    }
                }
            }
        }





    }
}