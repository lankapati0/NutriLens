package com.akhilav.nutrilens.ui.component
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

@Composable
fun WeightBodySilhouette(
    weightKg: Float,
    modifier: Modifier = Modifier
) {
    val targetScale = (1f + (weightKg - 65f) * 0.002f)
        .coerceIn(0.94f, 1.06f)

    val animatedScale by animateFloatAsState(
        targetValue = targetScale,
        label = "bodyWidth"
    )

    Canvas(
        modifier = modifier
            .size(width = 150.dp, height = 210.dp)
            .graphicsLayer {
                scaleX = animatedScale
            }
    ) {
        val sx = size.width / 150f
        val sy = size.height / 210f

        drawContext.transform.scale(
            sx,
            sy,
            pivot = androidx.compose.ui.geometry.Offset.Zero
        )

        val bodyColor = Color(0xFF126B68)

        // Head
        drawCircle(
            color = bodyColor,
            radius = 15f,
            center = androidx.compose.ui.geometry.Offset(75f, 25f)
        )

        // Smooth body silhouette
        val body = Path().apply {
            // Shoulders and torso
            moveTo(65f, 43f)
            cubicTo(58f, 47f, 48f, 49f, 44f, 59f)
            lineTo(35f, 99f)
            cubicTo(33f, 106f, 40f, 109f, 44f, 101f)
            lineTo(52f, 76f)

            // Left side of waist
            cubicTo(50f, 100f, 48f, 119f, 48f, 140f)

            // Waist and right side
            lineTo(102f, 140f)
            cubicTo(102f, 119f, 100f, 100f, 98f, 76f)

            // Right arm
            lineTo(106f, 101f)
            cubicTo(110f, 109f, 117f, 106f, 115f, 99f)
            lineTo(106f, 59f)

            // Shoulder
            cubicTo(102f, 49f, 92f, 47f, 85f, 43f)
            close()
        }

// Left leg — independent shape
        val leftLeg = Path().apply {
            moveTo(49f, 135f)
            lineTo(74f, 135f)
            lineTo(70f, 195f)
            cubicTo(70f, 202f, 60f, 202f, 59f, 195f)
            close()
        }

// Right leg — independent shape
        val rightLeg = Path().apply {
            moveTo(76f, 135f)
            lineTo(101f, 135f)
            lineTo(91f, 195f)
            cubicTo(90f, 202f, 80f, 202f, 80f, 195f)
            close()
        }

        drawPath(body, bodyColor, style = Fill)
        drawPath(leftLeg, bodyColor, style = Fill)
        drawPath(rightLeg, bodyColor, style = Fill)
    }
}