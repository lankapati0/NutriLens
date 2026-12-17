package com.akhilav.nutrilens.ui.screens.Auth

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EnergySavingsLeaf
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akhilav.nutrilens.R

private val AuthBackground = Color(0xFF071B17)
private val AuthGreen = Color(0xFFB7FF65)
private val AuthMuted = Color(0xFF9CB4A9)

@Composable
fun AuthScreen(
    onPhoneClick: () -> Unit = {},
    onEmailClick: () -> Unit = {},
    onGoogleClick: () -> Unit = {},
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    val screenHeight = LocalConfiguration.current.screenHeightDp.dp
    val authPrimary = Color(0xFF8BD5C1)
    val authText = Color(0xFFFFFFFF)
    val authSecondaryText = Color(0xFFD0DDD8)
    val authButtonBackground = Color(0xFF126B68)
    val authSecondaryButton = Color(0xFF243B37)

    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Image(
            painter = painterResource(R.drawable.auth_hero),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x99101F25),
                            Color(0xCC101F25),
                            Color(0xF2101F25)
                        )
                    )
                )
        )

        // Keep your existing main Column here
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .widthIn(max=560.dp)
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            // Brand header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(authButtonBackground),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.nutrilens_splash_icon),
                        contentDescription = "NutriLens logo",
                        tint = authPrimary,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column {
                    Text(
                        text = "NutriLens",
                        fontSize = 25.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = authText
                    )

                    Text(
                        text = "Nourish better. Live better.",
                        fontSize = 12.sp,
                        color = authSecondaryText
                    )
                }
            }

            // Welcome section
            Spacer(modifier = Modifier.weight(1f))
            Column(    modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.Start,
            ) {
                Text(
                    text = "YOUR HEALTH JOURNEY",
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    color = authPrimary
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Feel good.\nEat smart.\nLive better.",
                    fontSize = 32.sp,
                    lineHeight = 38.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = authText
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Understand what's inside your food. Make smarter choices and build a healthier lifestyle.",
                    fontSize = 15.sp,
                    lineHeight = 23.sp,
                    color = authSecondaryText
                )

            }
            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "GET STARTED",
                modifier = Modifier.fillMaxWidth(),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                color = authSecondaryText
            )

            Spacer(modifier = Modifier.height(8.dp))
            AuthButton(
                text = "Continue with phone",
                onClick = {
                    onPhoneClick()
                },
                primary = true
            )

            Spacer(Modifier.height(10.dp))

            AuthButton(
                text = "Continue with email",
                onClick = onEmailClick
            )

/*
            Spacer(Modifier.height(10.dp))

            AuthButton(
                text = "Continue with Google",
                onClick = onGoogleClick
            )
*/

            Spacer(Modifier.height(16.dp))

            Text(
                text = "By continuing, you agree to our Terms of Service\nand Privacy Policy.",
                color = authSecondaryText,
                fontSize = 12.sp,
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
    val colors = MaterialTheme.colorScheme

    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(18.dp),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = if (primary) 4.dp else 0.dp
        ),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (primary) {
                colors.primary
            } else {
                colors.surfaceVariant
            },
            contentColor = if (primary) {
                colors.onPrimary
            } else {
                colors.onSurface
            }
        )
    ) {
        Text(
            text = text,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

