package com.akhilav.nutrilens.ui.screens.WellnessTips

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp


@Composable
fun WellnessTipsScreen() {
    val colorScheme = MaterialTheme.colorScheme

    var selectedCategory by remember { mutableStateOf("All") }

    val categories = listOf(
        "All",
        "Nutrition",
        "Fitness",
        "Sleep",
        "Mental Health"
    )

    data class WellnessTip(
        val title: String,
        val description: String,
        val category: String,
        val icon: ImageVector,
        val readTime: String
    )

    val tips = buildList {
        addAll(
            listOf(
                WellnessTip(
                    "Start Your Day with Water",
                    "Drink a glass of water after waking up to rehydrate your body and support daily hydration.",
                    "Nutrition",
                    Icons.Default.WaterDrop,
                    "2 min read"
                ),
                WellnessTip(
                    "Take a 20-Minute Walk",
                    "A short daily walk can improve your fitness, support heart health and boost your mood.",
                    "Fitness",
                    Icons.Default.DirectionsWalk,
                    "3 min read"
                ),
                WellnessTip(
                    "Build a Consistent Sleep Routine",
                    "Try sleeping and waking up at the same time every day to support better sleep quality.",
                    "Sleep",
                    Icons.Default.Bedtime,
                    "2 min read"
                ),
                WellnessTip(
                    "Take a Mindful Break",
                    "Pause for a few minutes, breathe slowly and give your mind time to relax.",
                    "Mental Health",
                    Icons.Default.SelfImprovement,
                    "2 min read"
                ),
                WellnessTip(
                    "Add More Vegetables",
                    "Include different coloured vegetables in your meals for a wider variety of nutrients.",
                    "Nutrition",
                    Icons.Default.Eco,
                    "3 min read"
                ),
                WellnessTip(
                    "Stay Active Throughout the Day",
                    "Stand up, stretch or move around regularly instead of sitting for long periods.",
                    "Fitness",
                    Icons.Default.FitnessCenter,
                    "2 min read"
                ),
                WellnessTip(
                    "Reduce Screen Time Before Bed",
                    "Give yourself some screen-free time before sleeping to help prepare your body for rest.",
                    "Sleep",
                    Icons.Default.PhoneAndroid,
                    "3 min read"
                )
            )
        )
    }

    val filteredTips = if (selectedCategory == "All") {
        tips
    } else {
        tips.filter { it.category == selectedCategory }
    }

    LazyColumn (
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        item {
            Text(
                text = "Small Steps, Better Health 🌱",
                style = MaterialTheme.typography.bodyMedium,
                color = colorScheme.onSurfaceVariant
            )
        }

        // Featured Daily Tip
        item {
            Card (
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = colorScheme.primaryContainer
                )
            ) {
                Column (
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row (
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lightbulb,
                            contentDescription = null,
                            tint = colorScheme.onPrimaryContainer
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = "TIP OF THE DAY",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onPrimaryContainer
                        )
                    }

                    Text(
                        text = "Make Hydration a Daily Habit",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onPrimaryContainer
                    )

                    Text(
                        text = "Keep a water bottle nearby and drink water regularly throughout the day. Your body needs proper hydration to function well.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorScheme.onPrimaryContainer
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.WaterDrop,
                            contentDescription = null,
                            tint = colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(18.dp)
                        )

                        Spacer(modifier = Modifier.width(6.dp))

                        Text(
                            text = "Daily Wellness",
                            style = MaterialTheme.typography.labelMedium,
                            color = colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }

        // Section Heading
        item {
            Text(
                text = "Explore Wellness Tips",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onBackground
            )
        }

        // Category Filters
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = {
                            selectedCategory = category
                        },
                        label = {
                            Text(category)
                        },
                        shape = RoundedCornerShape(20.dp)
                    )
                }
            }
        }

        // Tips Heading
        item {
            Text(
                text = if (selectedCategory == "All") {
                    "Recommended for You"
                } else {
                    "$selectedCategory Tips"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onBackground
            )
        }

        // Wellness Tip Cards
        items(filteredTips) { tip ->

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 2.dp
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                colorScheme.secondaryContainer
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = tip.icon,
                            contentDescription = null,
                            tint = colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = tip.category.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.primary
                        )

                        Text(
                            text = tip.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSurface
                        )

                        Text(
                            text = tip.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant
                        )

                        Text(
                            text = tip.readTime,
                            style = MaterialTheme.typography.labelSmall,
                            color = colorScheme.primary
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
        }

    }
}
