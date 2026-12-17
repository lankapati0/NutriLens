package com.akhilav.nutrilens.ui.screens.Auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.akhilav.nutrilens.viewmodels.Auth.AuthViewModel

@Composable
fun EmailVerificationScreen(
    email:String,
    onBackClick:()-> Unit,
    authViewModel: AuthViewModel
){
    val uiState by authViewModel.uiState.collectAsStateWithLifecycle()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "Verify your email",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "We sent a verification link to:",
            fontSize = 15.sp
        )

        Text(
            text = email,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Please check your inbox and tap the verification link. Then return here."
        )

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = {
                authViewModel.checkEmailVerification()
            },
            enabled = !uiState.isLoading
        ) {
            Text("I've Verified — Continue")
        }

        TextButton(
            onClick = {
                authViewModel.resendVerificationEmail()
            },
            enabled = !uiState.isLoading
        ) {
            Text("Resend Email")
        }

        TextButton(
            onClick = onBackClick
        ) {
            Text("Back")
        }

        if (uiState.isLoading) {
            CircularProgressIndicator()
        }
    }
}