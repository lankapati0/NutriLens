package com.akhilav.nutrilens.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.akhilav.nutrilens.ui.component.AppToastHost
import com.akhilav.nutrilens.ui.screens.ActivityHistory.ActivityHistoryScreen
import com.akhilav.nutrilens.ui.screens.Auth.AuthScreen
import com.akhilav.nutrilens.ui.screens.DailyChallenges.DailyChallengesScreen
import com.akhilav.nutrilens.ui.screens.FitnessGoals.FitnessGoalsScreen
import com.akhilav.nutrilens.ui.screens.FoodComparison.FoodComparisonScreen
import com.akhilav.nutrilens.ui.screens.HealthyAlternatives.HealthyAlternativesScreen
import com.akhilav.nutrilens.ui.screens.Intelligence.IngredientIntelligenceScreen
import com.akhilav.nutrilens.ui.screens.MyAchievements.MyAchievementsScreen
import com.akhilav.nutrilens.ui.screens.WellnessTips.WellnessTipsScreen
import com.akhilav.nutrilens.ui.screens.fasting.FastingTrackerDetailScreen
import com.akhilav.nutrilens.ui.screens.fasting.FastingTrackerScreen
import com.akhilav.nutrilens.ui.screens.favorite.FavoritesScreen
import com.akhilav.nutrilens.ui.screens.healthReport.HealthReportScreen
import com.akhilav.nutrilens.ui.screens.history.ScanHistoryScreen
import com.akhilav.nutrilens.ui.screens.home.HomeScreen
import com.akhilav.nutrilens.ui.screens.mealPlanner.MealPlannerScreen
import com.akhilav.nutrilens.ui.screens.micronutrient.MicronutrientScreen
import com.akhilav.nutrilens.ui.screens.micronutrient.NutritionInsightsScreen
import com.akhilav.nutrilens.ui.screens.profile.ProfileScreen
import com.akhilav.nutrilens.ui.screens.reports.ReportsScreen
import com.akhilav.nutrilens.ui.screens.scanner.ScannerScreen
import com.akhilav.nutrilens.ui.screens.settings.AppearanceSettingsScreen
import com.akhilav.nutrilens.ui.screens.settings.DietaryPreferencesScreen
import com.akhilav.nutrilens.ui.screens.settings.NutritionGoalsScreen
import com.akhilav.nutrilens.ui.screens.settings.ReminderSettingsScreen
import com.akhilav.nutrilens.ui.screens.settings.SettingsHomeScreen
import com.akhilav.nutrilens.ui.screens.settings.SettingsScreen
import com.akhilav.nutrilens.ui.screens.sleep_track.SleepDetailScreen
import com.akhilav.nutrilens.ui.screens.sleep_track.SleepTrackScreen
import com.akhilav.nutrilens.ui.screens.stats.StatsScreen
import com.akhilav.nutrilens.ui.screens.track_diet.TrackDietScreen
import com.akhilav.nutrilens.ui.screens.tracker.TrackerScreen
import com.akhilav.nutrilens.ui.screens.waterTracker.WaterTrackerDetailScreen
import com.akhilav.nutrilens.ui.screens.waterTracker.WaterTrackerScreen
import com.akhilav.nutrilens.ui.screens.weightTrack.WeightDetailScreen
import com.akhilav.nutrilens.ui.screens.weightTrack.WeightTrackingScreen
import com.google.firebase.auth.FirebaseAuth

@Composable
fun NutriLensNavGraph(
    navController: NavHostController,
    onThemeChange:(String)-> Unit,selectedTheme: String,
    modifier: Modifier = Modifier
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    AppToastHost(navigationKey = currentRoute.orEmpty()) {
        NavHost(
            navController = navController,
            startDestination = if(FirebaseAuth.getInstance().currentUser != null
                ) Screen.Home.route else Screen.Auth.route,
            modifier = modifier
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    onScanClick = {
                        navController.navigate(Screen.Scanner.route) {
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable(Screen.Auth.route) {
                AuthScreen()
            }
            composable(Screen.Scanner.route) {
                ScannerScreen()
            }

            composable(Screen.Tracker.route) {
                TrackerScreen()
            }

            composable(Screen.Analytics.route) {
                StatsScreen()
            }

            composable(Screen.Profile.route) {
                ProfileScreen()
            }

            composable(Screen.Favorites.route) {
                FavoritesScreen()
            }

            composable(Screen.History.route) {
                ScanHistoryScreen()
            }

            composable(Screen.Compare.route) {
                FoodComparisonScreen()
            }

            composable(Screen.Alternatives.route) {
                HealthyAlternativesScreen()
            }

            composable(Screen.Ingredients.route) {
                IngredientIntelligenceScreen()
            }

            composable(Screen.MealPlanner.route) {
                MealPlannerScreen()
            }
            composable(Screen.FitnessGoals.route) {
                FitnessGoalsScreen()
            }
            composable(Screen.DailyChallenges.route) {
                DailyChallengesScreen()
            }
            composable(Screen.ActivityHistory.route) {
                ActivityHistoryScreen()
            }
            composable(Screen.WellnessTips.route) {
                WellnessTipsScreen()
            }
            composable(Screen.MyAchievements.route){
                MyAchievementsScreen()
            }
            composable(Screen.HealthReports.route) {
                HealthReportScreen()
            }
            composable(Screen.MicroNutrients.route) {
                MicronutrientScreen(
                    onViewDetail = {navController.navigate(Screen.NutritionInsights.route)}
                )
            }
            composable(Screen.NutritionInsights.route) {
                NutritionInsightsScreen()
            }
            composable(Screen.WeightTracker.route) {
                WeightTrackingScreen(
                    onNavigateToDetail = {
                        navController.navigate(Screen.WeightDetail.route)
                    }
                )
            }
            composable(Screen.WeightDetail.route){
                WeightDetailScreen()
            }
            composable(Screen.SleepTracker.route) {
                SleepTrackScreen(
                    onSleepDetailClick = {
                        navController.navigate(Screen.SleepDetail.route)
                    }
                )
            }
            composable(Screen.SleepDetail.route) {
                SleepDetailScreen(
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }
            composable(Screen.WaterTracker.route) {
                WaterTrackerScreen(
                    onViewDetail = {
                        navController.navigate(Screen.WaterDetail.route)
                    }
                )
            }
            composable(Screen.WaterDetail.route) {
                WaterTrackerDetailScreen()
            }
            composable(Screen.TrackDiet.route) {
                TrackDietScreen()
            }
            composable(Screen.FastingTracker.route) {
                FastingTrackerScreen(onViewDetail = {navController.navigate(Screen.FastingDetail.route)})
            }
            composable(Screen.FastingDetail.route) {
                FastingTrackerDetailScreen()
            }

            composable(Screen.Reports.route) {
                ReportsScreen()
            }

            /*composable(Screen.Settings.route) {
                SettingsScreen(onThemeChange = onThemeChange, selectedTheme = selectedTheme)
            }*/

            composable(Screen.Settings.route) {
                SettingsHomeScreen(
                    onMyProfileClick = {
                        navController.navigate(Screen.Profile.route)
                    },
                    onNutritionGoalsClick = {
                        navController.navigate(Screen.NutritionGoals.route)
                    },
                    onDietaryPreferencesClick = {
                        navController.navigate(Screen.DietaryPreferences.route)
                    },
                    onRemindersClick = {
                        navController.navigate(Screen.ReminderSettings.route)
                    },
                    onAppearanceClick = {
                        navController.navigate(Screen.AppearanceSettings.route)
                    },
                    onAboutClick = {
                        navController.navigate(Screen.About.route)
                    }
                )
            }

            composable(Screen.NutritionGoals.route) {
                NutritionGoalsScreen()
            }

            composable(Screen.DietaryPreferences.route) {
                DietaryPreferencesScreen()
            }

            composable(Screen.ReminderSettings.route) {
                ReminderSettingsScreen()
            }

            composable(Screen.AppearanceSettings.route) {
                AppearanceSettingsScreen (
                    onThemeChange = onThemeChange,
                    selectedTheme = selectedTheme
                )
            }

            composable(Screen.About.route) {
                // About screen
            }


        }
    }
}

@Composable
private fun DestinationPlaceholder(title: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium
        )
    }
}