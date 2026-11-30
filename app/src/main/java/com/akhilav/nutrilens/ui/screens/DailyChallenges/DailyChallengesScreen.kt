package com.akhilav.nutrilens.ui.screens.DailyChallenges

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.akhilav.nutrilens.viewmodels.micro_nutrient.MicronutrientViewModel
import com.akhilav.nutrilens.viewmodels.sleep_tracker.SleepViewModel
import com.akhilav.nutrilens.viewmodels.watertracker.WaterTrackerViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun DailyChallengesScreen(){
    var completedChallenges by remember { mutableStateOf(setOf<Int>()) }
    var challengeDate by remember { mutableStateOf(LocalDate.now().toString()) }

    val waterViewModel: WaterTrackerViewModel = hiltViewModel()
    val micronutrientViewModel: MicronutrientViewModel = hiltViewModel()
    val sleepViewModel: SleepViewModel = hiltViewModel()

    val todayTotalWater by waterViewModel.todayTotalWater.collectAsStateWithLifecycle()
    val dailyWaterTarget by waterViewModel.dailyWaterTarget.collectAsStateWithLifecycle()
    val isWaterChallengeCompleted = dailyWaterTarget > 0 && todayTotalWater >= dailyWaterTarget
    val todayConsumptions by micronutrientViewModel.todayConsumptions
        .collectAsStateWithLifecycle()
    val vegetableIntakeGrams = todayConsumptions
        .filter { it.categories?.contains("vegetable", ignoreCase = true) == true }.sumOf { it.quantityGrams }
    val isHealthyEatingChallengeCompleted = vegetableIntakeGrams >= 160.0

    val sleepRecords by sleepViewModel.sleepRecords.collectAsStateWithLifecycle()
    val todayDate = LocalDate.now().toString()

    val todaySleep = sleepRecords.firstOrNull {
        it.date == todayDate
    }
    val isSleepChallengeCompleted = (todaySleep?.totalSleepMinutes ?: 0) >= 420

    val totalChallenges = 5

    val allCompletedChallenges = buildSet {
        if (isWaterChallengeCompleted) add(0)
        if (1 in completedChallenges) add(1)
        if (isHealthyEatingChallengeCompleted) add(2)
        if (isSleepChallengeCompleted) add(3)
        if (4 in completedChallenges) add(4)
    }

    val completedCount = allCompletedChallenges.size
    val allChallengesCompleted = completedCount == totalChallenges

    val progress = completedCount.toFloat() / totalChallenges

    val challengeRewards = listOf(20, 25, 30, 25, 30)

    val earnedXp = allCompletedChallenges.sumOf { index ->
        challengeRewards[index]
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(sleepRecords) {
        Log.d("SleepChallenge", "Today date: $todayDate")
        Log.d("SleepChallenge", "Sleep records: $sleepRecords")
        Log.d("SleepChallenge", "Matched sleep: $todaySleep")
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val currentDate = LocalDate.now().toString()

                if (challengeDate != currentDate) {
                    completedChallenges = emptySet()
                    challengeDate = currentDate
                }
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        // Screen Heading
        item {

            Text(
                text = "Small steps today, healthier you tomorrow!",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))
        }

        // Daily Progress Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Today's Progress",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "$completedCount/$totalChallenges Completed",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        strokeCap = StrokeCap.Round
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Complete challenges to build healthy habits!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        // Challenges Heading
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Today's Challenges",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "$earnedXp XP Earned",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Challenge 1
        item {
            ChallengeCard(
                title = "Stay Hydrated",
                description = "Reach your daily water intake goal",
                icon = Icons.Default.WaterDrop,
                reward = 20,
                isCompleted = isWaterChallengeCompleted,
                onComplete = {}
            )

            Spacer(modifier = Modifier.height(14.dp))
        }

        // Challenge 2
        item {
            ChallengeCard(
                title = "Morning Walk",
                description = "Complete a 20-minute walk",
                icon = Icons.Default.DirectionsWalk,
                reward = 25,
                isCompleted = 1 in completedChallenges,
                onComplete = {
                    completedChallenges = completedChallenges + 1
                }
            )

            Spacer(modifier = Modifier.height(14.dp))
        }

        // Challenge 3
        item {
            ChallengeCard(
                title = "Healthy Eating",
                description = "Eat at least 2 servings of vegetables",
                icon = Icons.Default.Restaurant,
                reward = 30,
                isCompleted = isHealthyEatingChallengeCompleted,
                onComplete = {}
            )

            Spacer(modifier = Modifier.height(14.dp))
        }

        // Challenge 4
        item {
            ChallengeCard(
                title = "Get Enough Sleep",
                description = "Get at least 7 hours of sleep",
                icon = Icons.Default.Bedtime,
                reward = 25,
                isCompleted = isSleepChallengeCompleted,
                onComplete = {}
            )

            Spacer(modifier = Modifier.height(14.dp))
        }

        // Challenge 5
        item {
            ChallengeCard(
                title = "Daily Activity",
                description = "Reach 6,000 steps today",
                icon = Icons.Default.FitnessCenter,
                reward = 30,
                isCompleted = 4 in completedChallenges,
                onComplete = {
                    completedChallenges = completedChallenges + 4
                }
            )

            Spacer(modifier = Modifier.height(24.dp))
        }

        // Daily XP Summary
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Daily XP",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "$earnedXp / 130 XP earned",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = "Daily XP",
                        modifier = Modifier.size(42.dp),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            if (allChallengesCompleted) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSystemInDarkTheme()) {
                            Color(0xFF3D3420)
                        } else {
                            Color(0xFFFFF3CD)
                        }
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = Color(0xFFFFA000),
                            modifier = Modifier.size(48.dp)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Amazing Work!",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "You've completed all 5 daily challenges and earned 130 XP!",
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }



    }
}



@Composable
private fun ChallengeCard(
    title: String,
    description: String,
    icon: ImageVector,
    reward: Int,
    isCompleted: Boolean,
    onComplete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = "+$reward XP",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onComplete,
                modifier = Modifier.fillMaxWidth(),
                enabled = !isCompleted,
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = if (isCompleted) Icons.Default.Check else Icons.Default.CheckCircle,
                    contentDescription = null
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = if (isCompleted) "Completed" else "Complete Challenge"
                )
            }
        }
    }
}
