package com.akhilav.nutrilens.ui.screens.Auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val AuthBackground = Color(0xFF071B17)
private val AuthGreen = Color(0xFFB7FF65)
private val AuthMuted = Color(0xFF9CB4A9)

@Composable
fun AuthScreen(
    onPhoneClick: () -> Unit = {},
    onEmailClick: () -> Unit = {},
    onGoogleClick: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AuthBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "✳",
                color = AuthGreen,
                fontSize = 64.sp
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = "NutriLens",
                color = Color.White,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "YOUR HEALTH. YOUR CONTROL.",
                color = AuthMuted,
                fontSize = 11.sp,
                letterSpacing = 3.sp
            )

            Spacer(Modifier.height(42.dp))

            Text(
                text = "A healthier you\nstarts here.",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                lineHeight = 39.sp
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = "Discover what's inside your food.\nMake every choice count.",
                color = AuthMuted,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )

            Spacer(Modifier.height(42.dp))

            AuthButton(
                text = "Continue with phone",
                onClick = onPhoneClick,
                primary = true
            )

            Spacer(Modifier.height(14.dp))

            AuthButton(
                text = "Continue with email",
                onClick = onEmailClick
            )

            Spacer(Modifier.height(14.dp))

            AuthButton(
                text = "Continue with Google",
                onClick = onGoogleClick
            )

            Spacer(Modifier.height(28.dp))

            Text(
                text = "By continuing, you agree to our Terms of Service\nand Privacy Policy.",
                color = AuthMuted,
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
private fun AuthButton(
    text: String,
    onClick: () -> Unit,
    primary: Boolean = false
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (primary) AuthGreen else Color(0xFF142D26),
            contentColor = if (primary) AuthBackground else Color.White
        )
    ) {
        Text(
            text = text,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun AuthScreenPreview() {
    AuthScreen()
}