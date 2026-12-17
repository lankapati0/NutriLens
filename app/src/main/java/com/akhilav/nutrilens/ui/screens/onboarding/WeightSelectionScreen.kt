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
import com.akhilav.nutrilens.ui.component.WeightBodySilhouette
import com.akhilav.nutrilens.ui.component.WeightWheelPicker
import kotlin.math.roundToInt

@Composable
fun WeightSelectionScreen(onContinue:(Double)-> Unit) {
    var weightKg by remember { mutableFloatStateOf(65f) }
    var isMetric by remember { mutableStateOf(true) }

    val weightLb = (weightKg * 2.20462f).roundToInt()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F7F3))
            .padding(24.dp)
    ) {
        Text(
            text = "STEP 4 OF 5",
            color = Color(0xFF249E95),
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "What's your current weight?",
            style = MaterialTheme.typography.headlineMedium,
            color = Color(0xFF126B68),
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "This helps us understand your starting point.",
            color = Color(0xFF66756F)
        )

        Spacer(modifier = Modifier.height(32.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            TextButton(onClick = { isMetric = true }) {
                Text(
                    "kg",
                    color = if (isMetric) Color(0xFF126B68) else Color.Gray,
                    fontWeight = FontWeight.Bold
                )
            }

            TextButton(onClick = { isMetric = false }) {
                Text(
                    "lb",
                    color = if (!isMetric) Color(0xFF126B68) else Color.Gray,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                WeightBodySilhouette(weightKg)

                Column(
                    modifier = Modifier.width(140.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isMetric) {
                            "${weightKg.roundToInt()} kg"
                        } else {
                            "$weightLb lb"
                        },
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF126B68)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    WeightWheelPicker(
                        weight = if (isMetric) weightKg.roundToInt() else weightLb,
                        unit = if (isMetric) "kg" else "lb",
                        onWeightChange = { newWeight ->
                            weightKg = if (isMetric) {
                                newWeight.toFloat()
                            } else {
                                newWeight / 2.20462f
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = { onContinue(weightKg.toDouble()) },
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
}