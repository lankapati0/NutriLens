package com.akhilav.nutrilens.ui.navigation

import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.annotation.RequiresExtension
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.akhilav.nutrilens.data.local.entity.UserProfileEntity
import com.akhilav.nutrilens.ui.component.AppToastHost
import com.akhilav.nutrilens.ui.component.AppToastType
import com.akhilav.nutrilens.ui.component.LocalAppToast
import com.akhilav.nutrilens.ui.screens.ActivityHistory.ActivityHistoryScreen
import com.akhilav.nutrilens.ui.screens.Auth.AuthScreen
import com.akhilav.nutrilens.ui.screens.Auth.EmailAuthScreen
import com.akhilav.nutrilens.ui.screens.Auth.PhoneAuthScreen
import com.akhilav.nutrilens.ui.screens.DailyChallenges.DailyChallengesScreen
import com.akhilav.nutrilens.ui.screens.FitnessGoals.ActiveMinutesScreen
import com.akhilav.nutrilens.ui.screens.FitnessGoals.DailyStepsScreen
import com.akhilav.nutrilens.ui.screens.FitnessGoals.FitnessGoalsScreen
import com.akhilav.nutrilens.ui.screens.FitnessGoals.RunningDistanceScreen
import com.akhilav.nutrilens.ui.screens.FitnessGoals.WeightGainScreen
import com.akhilav.nutrilens.ui.screens.FitnessGoals.WeightLossScreen
import com.akhilav.nutrilens.ui.screens.FitnessGoals.WorkoutSessionsScreen
import com.akhilav.nutrilens.ui.screens.FoodComparison.FoodComparisonScreen
import com.akhilav.nutrilens.ui.screens.HealthyAlternatives.HealthyAlternativesScreen
import com.akhilav.nutrilens.ui.screens.Intelligence.IngredientIntelligenceScreen
import com.akhilav.nutrilens.ui.screens.MyAchievements.MyAchievementsScreen
import com.akhilav.nutrilens.ui.screens.RunningDashboard.ActiveRunningScreen
import com.akhilav.nutrilens.ui.screens.RunningDashboard.RunningDashboardScreen
import com.akhilav.nutrilens.ui.screens.SuperAdmin.SuperAdminProductScreen
import com.akhilav.nutrilens.ui.screens.WellnessTips.WellnessTipsScreen
import com.akhilav.nutrilens.ui.screens.fasting.FastingTrackerDetailScreen
import com.akhilav.nutrilens.ui.screens.fasting.FastingTrackerScreen
import com.akhilav.nutrilens.ui.screens.favorite.FavoritesScreen
import com.akhilav.nutrilens.ui.screens.healthReport.HealthReportScreen
import com.akhilav.nutrilens.ui.screens.history.ScanHistoryScreen
import com.akhilav.nutrilens.ui.screens.home.DailyWellnessBriefingScreen
import com.akhilav.nutrilens.ui.screens.home.HomeScreen
import com.akhilav.nutrilens.ui.screens.mealPlanner.MealPlannerScreen
import com.akhilav.nutrilens.ui.screens.micronutrient.MicronutrientScreen
import com.akhilav.nutrilens.ui.screens.micronutrient.NutritionInsightsScreen
import com.akhilav.nutrilens.ui.screens.onboarding.ActivityLevelScreen
import com.akhilav.nutrilens.ui.screens.onboarding.GenderSelectionScreen
import com.akhilav.nutrilens.ui.screens.onboarding.HeightSelectionScreen
import com.akhilav.nutrilens.ui.screens.onboarding.OnboardingScreen
import com.akhilav.nutrilens.ui.screens.onboarding.PersonalInfoScreen
import com.akhilav.nutrilens.ui.screens.onboarding.ReviewScreen
import com.akhilav.nutrilens.ui.screens.onboarding.WeightSelectionScreen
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
import com.akhilav.nutrilens.ui.screens.weightTrack.BodyCompositionHistory
import com.akhilav.nutrilens.ui.screens.weightTrack.BodyCompositionScreen
import com.akhilav.nutrilens.ui.screens.weightTrack.WeightDetailScreen
import com.akhilav.nutrilens.ui.screens.weightTrack.WeightTrackingScreen
import com.akhilav.nutrilens.viewmodels.Auth.AuthUiState
import com.akhilav.nutrilens.viewmodels.Auth.AuthViewModel
import com.akhilav.nutrilens.viewmodels.HealthConnect.HealthConnectViewModel
import com.akhilav.nutrilens.viewmodels.profile.UserProfileViewModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@RequiresExtension(extension = Build.VERSION_CODES.UPSIDE_DOWN_CAKE, version = 7)
@Composable
fun NutriLensNavGraph(
    navController: NavHostController,
    onThemeChange:(String)-> Unit,
    selectedTheme: String,
    onStartupReady: ()-> Unit,
    healthConnectViewModel: HealthConnectViewModel,
    modifier: Modifier = Modifier,
    authState: AuthUiState,
    onRequestFitnessGoalPermissions:()-> Unit
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    LaunchedEffect(currentRoute) {
        if(currentRoute != null && currentRoute != Screen.Startup.route){
            onStartupReady()
        }

    }
    val toastController = LocalAppToast.current
    val coroutineScope = rememberCoroutineScope()
    val userProfileViewModel: UserProfileViewModel = hiltViewModel()
    val userProfile by userProfileViewModel.profile.collectAsStateWithLifecycle()
    val isProfileLoaded by userProfileViewModel.isProfileLoaded.collectAsStateWithLifecycle()
    AppToastHost(navigationKey = currentRoute.orEmpty()) {
        NavHost(
            navController = navController,
            startDestination = Screen.Startup.route,
            modifier = modifier
        ) {


            composable(Screen.Onboarding.route){
                OnboardingScreen(onGetStarted = {
                    navController.navigate(Screen.PersonalInfo.route)
                })
            }


            composable(Screen.PersonalInfo.route) {
                PersonalInfoScreen(
                    onContinue = { fullName, dateOfBirth ->
                        coroutineScope.launch {
                            userProfileViewModel.updateProfileAndWait { profile ->
                                profile.copy(
                                    displayName = fullName,
                                    dateOfBirth = dateOfBirth
                                )
                            }
                            navController.navigate(Screen.GenderSelection.route)
                        }
                    }
                )
            }

            // Todo: add black color here on this screen in GenderSelectionScreen
            composable(Screen.GenderSelection.route){
                GenderSelectionScreen(
                    onContinue = { gender ->
                        coroutineScope.launch {
                            userProfileViewModel.updateProfileAndWait {
                                it.copy(gender=gender)
                            }
                            navController.navigate(Screen.HeightSelection.route)
                        }
                    }
                )
            }

            composable(Screen.HeightSelection.route){
                HeightSelectionScreen(
                    onContinue = { height ->
                        coroutineScope.launch {
                            userProfileViewModel.updateProfileAndWait {
                                it.copy(heightCm = height)
                            }
                            navController.navigate(Screen.WeightSelection.route)
                        }
                    }
                )
            }

            composable(Screen.WeightSelection.route){
                WeightSelectionScreen(
                    onContinue = { weight ->
                        coroutineScope.launch {
                            userProfileViewModel.updateProfileAndWait {
                                it.copy(weightKg = weight)
                            }
                            navController.navigate(Screen.ActivityLevel.route)
                        }
                    }
                )
            }

            composable(Screen.ActivityLevel.route){
                ActivityLevelScreen(
                    onContinue = { activityLevel ->
                        coroutineScope.launch {
                            userProfileViewModel.updateProfileAndWait {
                                it.copy(activityLevel = activityLevel)
                            }
                            navController.navigate(Screen.Review.route)
                        }
                    }
                )
            }
            composable(Screen.Review.route) {
                ReviewScreen(
                    onFinish = {
                        coroutineScope.launch {
                            userProfileViewModel.updateProfileAndWait {
                                it.copy(
                                    bmrSex = it.gender,onboardingCompleted = true)
                            }

                            val result = userProfileViewModel.syncProfileToFirestore()
                            result.onSuccess {
                                navController.navigate(Screen.Home.route) {
                                    popUpTo(Screen.Onboarding.route) {
                                        inclusive = true
                                    }
                                    launchSingleTop = true
                                }
                            }

                            result.onFailure { error ->
                                // Continue to Home because Room already saved the profile
                                navController.navigate(Screen.Home.route) {
                                    popUpTo(Screen.Onboarding.route) {
                                        inclusive = true
                                    }
                                    launchSingleTop = true
                                }
                            }

                        }
                    }
                )
            }

            composable(Screen.Home.route) {
                HomeScreen(
                    onScanClick = {
                        navController.navigate(Screen.Scanner.route) {
                            launchSingleTop = true
                        }
                    }
                    ,onDailyWellnessClick = {
                        navController.navigate(Screen.DailyWellness.route)
                    }
                )
            }

            composable(Screen.DailyWellness.route){
                DailyWellnessBriefingScreen(
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }
            composable(Screen.Auth.route) {
                AuthScreen(
                    onPhoneClick = {
                        navController.navigate(Screen.PhoneAuth.route)
                    },
                    onEmailClick = {
                        navController.navigate(Screen.EmailAuth.route)
                    }
                )
            }

            composable(Screen.PhoneAuth.route){
                PhoneAuthScreen(
                    onBackClick = {
                      navController.popBackStack()
                    },
                    onAuthenticated = { isNewUser ->
                        val destination = if(!isNewUser && userProfile?.onboardingCompleted == true){
                            Screen.Home.route
                        } else {
                            Screen.Onboarding.route
                        }
                        if (isNewUser) {
                            userProfileViewModel.resetProfile {
                                navController.navigate(Screen.Onboarding.route) {
                                    popUpTo(Screen.Auth.route) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        } else {
                            navController.navigate(destination) {
                                popUpTo(Screen.Auth.route) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    }
                )
            }

            composable(Screen.EmailAuth.route){
                EmailAuthScreen(
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onAuthenticated = { isNewRegistration ->
                        coroutineScope.launch {

                            // Wait until the local profile has loaded
                            userProfileViewModel.isProfileLoaded.first { it }

                            // Get the latest saved profile
                            val latestProfile = if(isNewRegistration){
                                userProfileViewModel.getProfileOnce()
                            } else {
                                val restoreResult = userProfileViewModel.restoreProfileFromFirestore()
                                if(restoreResult.isFailure){
                                    navController.navigate(Screen.Onboarding.route){
                                        popUpTo(Screen.Auth.route) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                    return@launch
                                }
                                restoreResult.getOrNull()
                            }

                            val destination = if (
                                !isNewRegistration && latestProfile?.onboardingCompleted == true
                            ) {
                                Screen.Home.route
                            } else {
                                Screen.Onboarding.route
                            }

                            if (isNewRegistration) {

                                userProfileViewModel.resetProfile {
                                    navController.navigate(Screen.Onboarding.route) {
                                        popUpTo(Screen.Auth.route) {
                                            inclusive = true
                                        }
                                        launchSingleTop = true
                                    }
                                }

                            } else {

                                navController.navigate(destination) {
                                    popUpTo(Screen.Auth.route) {
                                        inclusive = true
                                    }
                                    launchSingleTop = true
                                }
                            }
                        }
                    }
                )
            }


            composable(Screen.Scanner.route) {
                LaunchedEffect(authState.userRole, authState.isRoleLoading) {
                    Log.d(
                        "NUTRILENS_ROLE",
                        "Role = ${authState.userRole}, Loading = ${authState.isRoleLoading}"
                    )
                }
                when {
                    authState.isRoleLoading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                    authState.userRole == "SUPER_ADMIN" -> {
                        SuperAdminProductScreen()
                    }
                    authState.userRole == "USER" -> {
                        ScannerScreen()
                    }
                    else -> {
                        Text("Unable to verify account role. Please try again.")
                    }
                }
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
                FitnessGoalsScreen(
                    onRequestHealthPermissions= onRequestFitnessGoalPermissions,
                    onWeightLossClick = {
                        navController.navigate(Screen.WeightLoss.route)
                    },
                    onWeightGainClick = {
                        navController.navigate(Screen.WeightGain.route)
                    },
                    onDailyStepsClick = {
                        navController.navigate(Screen.DailySteps.route)
                    },
                    onActiveMinutesClick = {
                        navController.navigate(Screen.ActiveMinutes.route)
                    },
                    onWorkoutSessionsClick = {
                        navController.navigate(Screen.WorkoutSessions.route)
                    },
                    onRunningDistanceClick = {
                        navController.navigate(Screen.RunningDistance.route)
                    }
                )
            }
            composable(Screen.WeightLoss.route){
                WeightLossScreen()
            }
            composable(Screen.WeightGain.route){
                WeightGainScreen()
            }
            composable(Screen.DailySteps.route){
                DailyStepsScreen(healthConnectViewModel = healthConnectViewModel)
            }
            composable(Screen.RunningDistance.route){
                RunningDistanceScreen(healthConnectViewModel= healthConnectViewModel)
            }
            composable(Screen.RunningDashboard.route){
                RunningDashboardScreen(onStartRun = {
                    navController.navigate(Screen.ActiveRunning.route)
                })
            }
            composable(Screen.ActiveRunning.route){
                ActiveRunningScreen(onFinish = {
                    navController.navigate(Screen.RunningDashboard.route) {
                        popUpTo(Screen.ActiveRunning.route) {
                            inclusive = true
                        }
                    }
                })
            }
            composable(Screen.ActiveMinutes.route){
                ActiveMinutesScreen()
            }
            composable(Screen.WorkoutSessions.route){
                WorkoutSessionsScreen()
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
                    },
                    onNavigateToBodyComposition = {
                        navController.navigate(Screen.BodyComposition.route)
                    }
                )
            }
            composable(Screen.WeightDetail.route){
                WeightDetailScreen()
            }
            composable(Screen.BodyComposition.route){
                BodyCompositionScreen(
                    onNavigateToHistory = { measurementType ->
                        navController.navigate(Screen.BodyCompositionHistory.createRoute(measurementType))
                    }
                )
            }
            composable(Screen.BodyCompositionHistory.route,
                arguments = listOf(
                    navArgument("measurementType"){
                        type = NavType.StringType
                    }
                )){backStackEntry ->
                val measurementType = backStackEntry.arguments?.getString("measurementType") ?: return@composable
                BodyCompositionHistory(
                    measurementType = measurementType,
                    onNavigationBack = {
                        navController.popBackStack()
                    }
                )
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


            composable(Screen.Settings.route) {
                val authViewModel: AuthViewModel = hiltViewModel()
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
                    },
                    onLogoutClick = {
                        authViewModel.signOut()
                        navController.navigate(Screen.Auth.route){
                            popUpTo(Screen.Home.route){
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    },
                    onDeleteAccountClick = {
                        authViewModel.deleteAccount { result ->
                            result.onSuccess {
                                navController.navigate(Screen.Auth.route){
                                    popUpTo(Screen.Home.route) {
                                        inclusive = true
                                    }
                                    launchSingleTop = true
                                }
                            }
                            result.onFailure { error ->
                                toastController.show(authViewModel.uiState.value.errorMessage  ?: error.localizedMessage
                                        ?: "Unable to delete account. Please try again.",
                                    AppToastType.ERROR)
                                if(!authViewModel.uiState.value.isAuthenticated){
                                    navController.navigate(Screen.Auth.route) {
                                        popUpTo(Screen.Home.route) {
                                            inclusive = true
                                        }
                                        launchSingleTop = true
                                    }
                                }
                            }
                        }
                    },
                    authViewModel.currentLoginProvider,
                    onEmailReauthentication = {password, result ->
                        authViewModel.reauthenticateWithEmail(password,result)
                    },
                    onSendPhoneReauthenticationOtp = {activity, onCodeSent, result ->
                        authViewModel.sendPhoneReauthenticationOtp(activity,onCodeSent,result)
                    },
                    onPhoneReauthentication = {verificationId, otp, result ->
                        authViewModel.reauthenticateWithPhone(verificationId,otp,result)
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

            composable(Screen.Startup.route) {
                LaunchedEffect(isProfileLoaded) {

                    if (!isProfileLoaded) {
                        return@LaunchedEffect
                    }

                    val auth = FirebaseAuth.getInstance()
                    val firebaseUser = auth.currentUser
                    if (firebaseUser == null) {
                        navController.navigate(Screen.Auth.route) {
                            popUpTo(Screen.Startup.route) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }

                        onStartupReady()
                    } else {
                        coroutineScope.launch {
                            val latestProfile = userProfileViewModel.getProfileOnce()
                            val destination =
                                if (latestProfile?.onboardingCompleted == true) {
                                    Screen.Home.route
                                } else {
                                    Screen.Onboarding.route
                                }

                            navController.navigate(destination) {
                                popUpTo(Screen.Startup.route) {
                                    inclusive = true
                                }
                                launchSingleTop = true
                            }
                            onStartupReady()
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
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