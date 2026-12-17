package com.akhilav.nutrilens.ui.screens.settings

import android.annotation.SuppressLint
import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.akhilav.nutrilens.ui.component.LocalAppToast

@SuppressLint("ContextCastToActivity")
@Composable
fun SettingsHomeScreen( onMyProfileClick: () -> Unit,
                        onNutritionGoalsClick: () -> Unit,
                        onDietaryPreferencesClick: () -> Unit,
                        onRemindersClick: () -> Unit,
                        onAppearanceClick: () -> Unit,
                        onAboutClick: () -> Unit,
                        onLogoutClick:()-> Unit = {},
                        onDeleteAccountClick:()-> Unit = {},
                        currentLoginProvider:String? = null,
                        onEmailReauthentication: (
                            String,
                            (Result<Unit>) -> Unit
                        ) -> Unit = { _, result ->
                            result(Result.failure(Exception("Not configured")))
                        },
                        onSendPhoneReauthenticationOtp: (
                            Activity,
                            (String) -> Unit,
                            (Result<Unit>) -> Unit
                        ) -> Unit = { _, _, result ->
                            result(Result.failure(Exception("Not configured")))
                        },
                        onPhoneReauthentication: (
                            String,
                            String,
                            (Result<Unit>) -> Unit
                        ) -> Unit = { _, _, result ->
                            result(Result.failure(Exception("Not configured")))
                        }
){
    val menuItems = listOf(
        Triple("My Profile", "Personal information and health details", onMyProfileClick),
        Triple("Nutrition Goals", "Daily calories and nutrient targets", onNutritionGoalsClick),
        Triple("Dietary Preferences", "Manage your food preferences", onDietaryPreferencesClick),
        Triple("Notifications & Reminders", "Manage your daily reminders", onRemindersClick),
        Triple("Appearance & Units", "Theme and measurement settings", onAppearanceClick),
        Triple("About & Legal", "App information and policies", onAboutClick)
    )
    val toastController = LocalAppToast.current
    val context = LocalContext.current
    val activity = context as? Activity
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }

    var showReauthenticationDialog by remember { mutableStateOf(false) }
    var reauthenticationPassword by remember { mutableStateOf("") }
    var reauthenticationOtp by remember { mutableStateOf("") }
    var phoneVerificationId by remember { mutableStateOf<String?>(null) }
    var isSendingVerificationOtp by remember { mutableStateOf(false) }
    var isVerifyingAccount by remember { mutableStateOf(false) }
    var verificationError by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Manage your profile and app preferences",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        item{
            SettingsMenuCard(
                title = "My Profile",
                subtitle = "Personal details, photo, BMI, height, weight and activity level",
                icon = Icons.Default.Person,
                iconColor = Color(0xFF16A085),
                onClick = onMyProfileClick
            )
        }
        item {
            SettingsMenuCard(
                title = "Nutrition Goals",
                subtitle = "Daily calories, protein, carbs, fat and water targets",
                icon = Icons.Default.TrackChanges,
                iconColor = Color(0xFF6574CD),
                onClick = onNutritionGoalsClick
            )
        }

        item {
            SettingsMenuCard(
                title = "Dietary Preferences",
                subtitle = "Vegan, vegetarian, gluten-free and dairy-free preferences",
                icon = Icons.Default.Restaurant,
                iconColor = Color(0xFFE69B35),
                onClick = onDietaryPreferencesClick
            )
        }

        item {
            SettingsMenuCard(
                title = "Notifications & Reminders",
                subtitle = "Meal reminders, water reminders and notifications",
                icon = Icons.Default.Notifications,
                iconColor = Color(0xFFDB6B8A),
                onClick = onRemindersClick
            )
        }

        item {
            SettingsMenuCard(
                title = "Appearance & Units",
                subtitle = "App theme and measurement preferences",
                icon = Icons.Default.Palette,
                iconColor = Color(0xFF8B65C8),
                onClick = onAppearanceClick
            )
        }

        item {
            SettingsMenuCard(
                title = "About & Legal",
                subtitle = "App information, privacy policy and terms of use",
                icon = Icons.Default.Info,
                iconColor = Color(0xFF3994C7),
                onClick = onAboutClick
            )
        }

        item {
            Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding( vertical = 20.dp)
                ) {

                    Text(
                        text = "ACCOUNT",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(
                            start = 4.dp,
                            bottom = 12.dp
                        )
                    )

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showLogoutDialog = true
                            },
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer.copy(
                                alpha = 0.35f
                            )
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .background(
                                        MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Logout,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "Sign Out",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.error
                                )

                                Text(
                                    text = "Sign out of your NutriLens account",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }

                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            showDeleteAccountDialog = true
                        },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer.copy(
                            alpha = 0.35f
                        )
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .background(
                                    MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteForever,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Delete Account",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.error
                            )

                            Text(
                                text = "Permanently delete your NutriLens account",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Thank you for taking care of your health with NutriLens 💚",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                    )
                }
        }


    }

    // Logout Dialog
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = {
                showLogoutDialog = false
            },
            title = {
                Text("Log Out?")
            },
            text = {
                Text("Are you sure you want to log out of your account?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogoutClick()
                    }
                ) {
                    Text(
                        "Logout",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
    // Delete Account Dialog
    if (showDeleteAccountDialog) {
        AlertDialog(
            onDismissRequest = {
                showDeleteAccountDialog = false
            },
            title = {
                Text("Delete Account?")
            },
            text = {
                Text(
                    "Are you sure you want to permanently delete your NutriLens account? This action cannot be undone."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteAccountDialog = false
                        reauthenticationPassword = ""
                        reauthenticationOtp = ""
                        phoneVerificationId = null
                        verificationError = null
                        showReauthenticationDialog = true
                    }
                ) {
                    Text(
                        "Delete Account",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteAccountDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // Account Reauthentication Dialog
    if (showReauthenticationDialog) {
        AlertDialog(
            onDismissRequest = {
                if (!isVerifyingAccount && !isSendingVerificationOtp) {
                    showReauthenticationDialog = false
                }
            },
            title = {
                Text("Verify Your Identity")
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (currentLoginProvider == "password") {

                        Text("Enter your account password to continue.")

                        OutlinedTextField(
                            value = reauthenticationPassword,
                            onValueChange = {
                                reauthenticationPassword = it
                                verificationError = null
                            },
                            label = { Text("Password") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation()
                        )

                    } else if (currentLoginProvider == "phone") {

                        Text("Verify your phone number using an OTP.")

                        if (phoneVerificationId == null) {
                            Text("Send an OTP to your registered phone number.")
                        } else {
                            OutlinedTextField(
                                value = reauthenticationOtp,
                                onValueChange = {
                                    reauthenticationOtp = it
                                    verificationError = null
                                },
                                label = { Text("Enter OTP") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number
                                )
                            )
                        }

                    } else {
                        Text(
                            "Your current login method is not supported for account verification."
                        )
                    }

                    verificationError?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                if (currentLoginProvider == "password") {
                    TextButton(
                        enabled = reauthenticationPassword.isNotBlank() &&
                                !isVerifyingAccount,
                        onClick = {
                            isVerifyingAccount = true
                            verificationError = null

                            onEmailReauthentication(
                                reauthenticationPassword
                            ) { result ->
                                isVerifyingAccount = false

                                result.onSuccess {
                                    showReauthenticationDialog = false
                                    onDeleteAccountClick()
                                }

                                result.onFailure {
                                    verificationError =
                                        it.localizedMessage
                                            ?: "Password verification failed."
                                }
                            }
                        }
                    ) {
                        Text(
                            if (isVerifyingAccount) "Verifying..." else "Verify & Delete",
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                } else if (currentLoginProvider == "phone") {

                    if (phoneVerificationId == null) {
                        TextButton(
                            enabled = !isSendingVerificationOtp,
                            onClick = {

                                if (activity == null) {
                                    verificationError = "Unable to access this screen."
                                } else {
                                    isSendingVerificationOtp = true
                                    verificationError = null

                                    onSendPhoneReauthenticationOtp(
                                        activity,
                                        { id ->
                                            phoneVerificationId = id
                                        },
                                        { result ->
                                            isSendingVerificationOtp = false

                                            result.onFailure {
                                                verificationError =
                                                    it.localizedMessage
                                                        ?: "Unable to send OTP."
                                            }

                                            result.onSuccess {
                                                showReauthenticationDialog = false
                                                onDeleteAccountClick()
                                            }
                                        }
                                    )
                                }
                            }
                        ) {
                            Text(
                                if (isSendingVerificationOtp) "Sending..." else "Send OTP"
                            )
                        }
                    } else {
                        TextButton(
                            enabled = reauthenticationOtp.length == 6 &&
                                    !isVerifyingAccount,
                            onClick = {
                                isVerifyingAccount = true
                                verificationError = null

                                onPhoneReauthentication(
                                    phoneVerificationId!!,
                                    reauthenticationOtp
                                ) { result ->
                                    isVerifyingAccount = false

                                    result.onSuccess {
                                        showReauthenticationDialog = false
                                        onDeleteAccountClick()
                                    }

                                    result.onFailure {
                                        verificationError =
                                            it.localizedMessage
                                                ?: "OTP verification failed."
                                    }
                                }
                            }
                        ) {
                            Text(
                                if (isVerifyingAccount) "Verifying..." else "Verify & Delete",
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isVerifyingAccount && !isSendingVerificationOtp,
                    onClick = {
                        showReauthenticationDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

}

@Composable
fun SettingsMenuCard(title:String, subtitle:String, icon: ImageVector, iconColor: Color, onClick:()-> Unit){
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(iconColor.copy(alpha = 0.13f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
