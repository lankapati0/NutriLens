package com.akhilav.nutrilens.ui.screens.Auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.platform.LocalContext
import android.app.Activity
import android.util.Log
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.akhilav.nutrilens.ui.component.AppToastType
import com.akhilav.nutrilens.ui.component.LocalAppToast
import com.akhilav.nutrilens.ui.component.OtpInputField
import com.hbb20.CountryCodePicker
import com.akhilav.nutrilens.viewmodels.Auth.AuthViewModel

@Composable
fun PhoneAuthScreen(
    authViewModel: AuthViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onAuthenticated: (Boolean) -> Unit = {}
) {
    var phoneNumber by remember { mutableStateOf("") }
    var countryCode by remember { mutableStateOf("+91") }
    var otp by remember { mutableStateOf("") }
    var showOtpScreen by remember { mutableStateOf(false) }
    val colorScheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    val activity = context as? Activity
    val toastController = LocalAppToast.current

    val uiState by authViewModel.uiState.collectAsState()

    LaunchedEffect(uiState.verificationId) {
        if (uiState.verificationId != null) {
            showOtpScreen = true
        }
    }

    LaunchedEffect(uiState.isAuthenticated, uiState.isNewUser) {
        if(uiState.isAuthenticated){
            onAuthenticated(uiState.isNewUser)
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            toastController.show(message, AppToastType.ERROR )
            authViewModel.clearError()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            if (!showOtpScreen) {

                Text(
                    text = "YOUR HEALTH. YOUR CONTROL.",
                    color = colorScheme.primary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 2.sp
                )

                Spacer(Modifier.height(35.dp))

                Text(
                    text = "Verify your\nphone number",
                    color = colorScheme.onBackground,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    lineHeight = 40.sp
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    text = "We'll send you a one-time verification code.",
                    color = colorScheme.onSurfaceVariant,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(35.dp))
                val isDarkTheme = isSystemInDarkTheme()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier
                        .width(112.dp)
                        .height(56.dp)
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outline,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clip(RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center){
                        AndroidView(
                            factory = { context ->
                                CountryCodePicker(context).apply {
                                    setDefaultCountryUsingNameCode("IN")
                                    showNameCode(false)
                                    showFullName(false)
                                    countryCode = selectedCountryCodeWithPlus
                                    setOnCountryChangeListener {
                                        countryCode = selectedCountryCodeWithPlus
                                    }
                                }
                            },
                            update = { picker ->
                                val textcolor =  if (isDarkTheme) {
                                    android.graphics.Color.WHITE
                                } else {
                                    android.graphics.Color.BLACK
                                }
                                picker.setContentColor(textcolor)
                            }
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    OutlinedTextField(
                        value = phoneNumber,
                        onValueChange = {
                            if (it.length <= 11 && it.all(Char::isDigit)) {
                                phoneNumber = it
                            }
                        },
                        modifier = Modifier.weight(1f),
                        placeholder = {
                            Text("Phone number")
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colorScheme.primary,
                            unfocusedBorderColor = colorScheme.outlineVariant,
                            focusedTextColor = colorScheme.onSurface,
                            unfocusedTextColor = colorScheme.onSurface,
                            focusedPlaceholderColor = colorScheme.onSurfaceVariant,
                            unfocusedPlaceholderColor = colorScheme.onSurfaceVariant
                        )
                    )
                }

                Spacer(Modifier.height(25.dp))

                Button(
                    onClick = {
                        if (activity != null && phoneNumber.isNotBlank()) {
                            authViewModel.sendPhoneOtp(
                                activity,
                                "$countryCode$phoneNumber",
                                onOtpReceived = {receivedOtp ->
                                    otp = receivedOtp
                                },
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorScheme.primary,
                        contentColor = colorScheme.onPrimary
                    ),
                    enabled = !uiState.isLoading && phoneNumber.isNotBlank()
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = "Send verification code",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                TextButton(onClick = onBackClick) {
                    Text("Back", color = colorScheme.primary, fontWeight = FontWeight.SemiBold)
                }
            } else {
                Text(
                    text = "VERIFICATION",
                    color = colorScheme.primary,
                    fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                    letterSpacing = 3.sp
                )

                Spacer(Modifier.height(30.dp))

                Text(
                    text = "Verify your\nnumber",
                    color = colorScheme.onBackground,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    lineHeight = 40.sp
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    text = "Enter the verification code sent to\n$countryCode $phoneNumber",
                    color = colorScheme.onSurfaceVariant,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(35.dp))
                // OTP Field
                OtpInputField(otp, {otp = it})
                Spacer(Modifier.height(24.dp))

                Button(
                    onClick = {
                        authViewModel.verifyPhoneOtp(otp)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorScheme.primary,
                        contentColor = colorScheme.onPrimary
                    ),
                    enabled = otp.length == 6 && !uiState.isLoading
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = "Verify & Continue",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                TextButton(
                    onClick = {
                        showOtpScreen = false
                        otp = ""
                    }
                ) {
                    Text("Change phone number", color = colorScheme.primary,fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}