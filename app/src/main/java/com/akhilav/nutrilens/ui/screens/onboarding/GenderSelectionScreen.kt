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
fun GenderSelectionScreen(
    onContinue: (String) -> Unit
){
    var selectedGender by remember { mutableStateOf("") }

    val options = listOf(
        "Male" to "♂",
        "Female" to "♀",
        "Prefer not to say" to "✦"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F7F3))
            .padding(24.dp)
    ) {
        Text(
            text = "STEP 2 OF 5",
            color = Color(0xFF249E95),
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "How do you identify?",
            style = MaterialTheme.typography.headlineMedium,
            color = Color(0xFF126B68),
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "This helps us personalize your wellness experience.",
            color = Color(0xFF66756F),
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(modifier = Modifier.height(36.dp))

        options.forEach { (gender, symbol) ->
            val isSelected = selectedGender == gender

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .background(
                        color = if (isSelected) Color(0xFFE0F2E9)
                        else Color.White,
                        shape = RoundedCornerShape(18.dp)
                    )
                    .clickable { selectedGender = gender }
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = symbol,
                    fontSize = 28.sp,
                    color = Color(0xFF126B68)
                )

                Spacer(modifier = Modifier.width(18.dp))

                Text(
                    text = gender,
                    modifier = Modifier.weight(1f),
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF126B68)
                )

                if (isSelected) {
                    Text(
                        text = "✓",
                        color = Color(0xFF249E95),
                        fontSize = 22.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = { onContinue(selectedGender) },
            enabled = selectedGender.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF126B68)
            )
        ) {
            Text(
                text = "Continue",
                fontWeight = FontWeight.Bold
            )
        }
    }
}