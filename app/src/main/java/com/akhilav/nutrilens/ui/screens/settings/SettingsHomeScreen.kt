package com.akhilav.nutrilens.ui.screens.settings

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun SettingsHomeScreen( onMyProfileClick: () -> Unit,
                        onNutritionGoalsClick: () -> Unit,
                        onDietaryPreferencesClick: () -> Unit,
                        onRemindersClick: () -> Unit,
                        onAppearanceClick: () -> Unit,
                        onAboutClick: () -> Unit){
    val menuItems = listOf(
        Triple("My Profile", "Personal information and health details", onMyProfileClick),
        Triple("Nutrition Goals", "Daily calories and nutrient targets", onNutritionGoalsClick),
        Triple("Dietary Preferences", "Manage your food preferences", onDietaryPreferencesClick),
        Triple("Notifications & Reminders", "Manage your daily reminders", onRemindersClick),
        Triple("Appearance & Units", "Theme and measurement settings", onAppearanceClick),
        Triple("About & Legal", "App information and policies", onAboutClick)
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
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
