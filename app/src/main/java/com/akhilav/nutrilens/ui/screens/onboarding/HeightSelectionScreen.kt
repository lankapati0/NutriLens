package com.akhilav.nutrilens.ui.screens.onboarding

import androidx.compose.runtime.Composable
import androidx.compose.foundation.background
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
import com.akhilav.nutrilens.ui.component.HeightWheelPicker
import kotlin.math.roundToInt

@Composable
fun HeightSelectionScreen(
    onContinue: (Double) -> Unit
) {
    var heightCm by remember { mutableFloatStateOf(170f) }
    var isMetric by remember { mutableStateOf(true) }

    val totalInches = (heightCm / 2.54f).roundToInt()
    val feet = totalInches / 12
    val inches = totalInches % 12

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F7F3))
            .padding(24.dp)
    ) {
        Text(
            text = "STEP 3 OF 5",
            color = Color(0xFF249E95),
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "How tall are you?",
            style = MaterialTheme.typography.headlineMedium,
            color = Color(0xFF126B68),
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Your height helps us calculate your health metrics.",
            color = Color(0xFF66756F)
        )

        Spacer(modifier = Modifier.height(32.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            TextButton(onClick = { isMetric = true }) {
                Text(
                    "cm",
                    color = if (isMetric) Color(0xFF126B68)
                    else Color.Gray,
                    fontWeight = FontWeight.Bold
                )
            }

            TextButton(onClick = { isMetric = false }) {
                Text(
                    "ft / in",
                    color = if (!isMetric) Color(0xFF126B68)
                    else Color.Gray,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (isMetric) {
                    "${heightCm.roundToInt()} cm"
                } else {
                    "$feet ft $inches in"
                },
                fontSize = 42.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF126B68)
            )

            Spacer(modifier = Modifier.height(24.dp))

            HeightWheelPicker(
                heightCm.roundToInt(),
                !isMetric,
                onHeightChange = { newHeight ->
                    heightCm = newHeight.toFloat()
                }
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = { onContinue(heightCm.toDouble()) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF126B68)
                )
            ) {
                Text(
                    "Continue",
                    fontWeight = FontWeight.Bold
                )
            }
        }

    }
}