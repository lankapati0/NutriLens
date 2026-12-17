package com.akhilav.nutrilens.ui.screens.onboarding

import androidx.compose.runtime.Composable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ActivityLevelScreen(
    onContinue: (String) -> Unit
){
    var selectedLevel by remember { mutableStateOf("") }

    val options = listOf(
        "Sedentary" to "Little or no exercise",
        "Lightly Active" to "Exercise 1–3 days per week",
        "Moderately Active" to "Exercise 3–5 days per week",
        "Very Active" to "Exercise 6–7 days per week",
        "Extremely Active" to "Intense daily exercise or physical work"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F7F3))
            .padding(24.dp)
    ) {
        Text(
            text = "STEP 5 OF 5",
            color = Color(0xFF249E95),
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "What's your activity level?",
            style = MaterialTheme.typography.headlineMedium,
            color = Color(0xFF126B68),
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Choose the option that best describes your usual routine.",
            color = Color(0xFF66756F)
        )

        Spacer(modifier = Modifier.height(28.dp))

        options.forEach { (level, description) ->
            val isSelected = selectedLevel == level

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .background(
                        color = if (isSelected) Color(0xFFE0F2E9)
                        else Color.White,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .clickable { selectedLevel = level }
                    .padding(18.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = level,
                        modifier = Modifier.weight(1f),
                        color = Color(0xFF126B68),
                        fontWeight = FontWeight.Bold
                    )

                    if (isSelected) {
                        Text(
                            text = "✓",
                            color = Color(0xFF249E95),
                            fontSize = 22.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = description,
                    color = Color(0xFF66756F),
                    fontSize = 13.sp
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = { onContinue(selectedLevel) },
            enabled = selectedLevel.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF126B68)
            )
        ) {
            Text("Continue", fontWeight = FontWeight.Bold)
        }
    }

}