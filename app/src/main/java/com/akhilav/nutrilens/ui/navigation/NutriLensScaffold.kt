
package com.akhilav.nutriscan.ui.navigation

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.health.connect.client.PermissionController
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import coil3.request.Disposable
import com.akhilav.nutrilens.ui.navigation.DrawerNavItem
import com.akhilav.nutrilens.ui.navigation.NutriLensNavGraph
import com.akhilav.nutrilens.ui.navigation.Screen
import com.akhilav.nutrilens.ui.navigation.bottomNavItems
import com.akhilav.nutrilens.ui.navigation.drawerItems
import com.akhilav.nutrilens.viewmodels.Auth.AuthViewModel
import com.akhilav.nutrilens.viewmodels.HealthConnect.HealthConnectViewModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NutriLensScaffold(onThemeChange: (String) -> Unit, selectedTheme: String, navController: NavHostController,
    onStartupReady:()-> Unit, authViewModel: AuthViewModel = hiltViewModel()
) {
    val scope = rememberCoroutineScope()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val authState by authViewModel.uiState.collectAsStateWithLifecycle()
    val healthConnectViewModel: HealthConnectViewModel = hiltViewModel()
    val lifecyclerOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecyclerOwner,healthConnectViewModel) {
        val observer = LifecycleEventObserver {_,event ->
            if(event == Lifecycle.Event.ON_START){
                healthConnectViewModel.refreshPermissions()
                healthConnectViewModel.syncFitnessGoals()
            }
        }
        lifecyclerOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecyclerOwner.lifecycle.removeObserver(observer)
        }
    }

    val fitnessGoalPermissionLauncher = rememberLauncherForActivityResult(contract =
        PermissionController.createRequestPermissionResultContract()) {permissions ->
        healthConnectViewModel.onPermissionsResult(permissions)
    }
    val screensWithoutChrome = setOf(
        Screen.Startup.route,
        Screen.Auth.route,
        Screen.PhoneAuth.route,
        Screen.EmailAuth.route,
        Screen.Onboarding.route,
        Screen.PersonalInfo.route,
        Screen.GenderSelection.route,
        Screen.HeightSelection.route,
        Screen.WeightSelection.route,
        Screen.ActivityLevel.route,
        Screen.Review.route,
    )

    val showAppChrome = currentRoute != null &&
            currentRoute !in screensWithoutChrome
    // Never restore an old open drawer state.
    val drawerState = remember {
        DrawerState(DrawerValue.Closed)
    }

    val detailRoutes = setOf(
        Screen.SleepDetail.route,
        Screen.WeightDetail.route,
        Screen.WaterDetail.route,
        Screen.FastingDetail.route,
        Screen.HistoryDetail.route,
        Screen.MealPlannerDetail.route,
        Screen.NutritionInsights.route,
        Screen.Profile.route,
        Screen.NutritionGoals.route,
        Screen.DietaryPreferences.route,
        Screen.ReminderSettings.route,
        Screen.About.route,
        Screen.AppearanceSettings.route,
        Screen.DailyWellness.route,
        Screen.BodyComposition.route,
        Screen.BodyCompositionHistory.route,
        Screen.WeightLoss.route,
        Screen.WeightGain.route,
        Screen.DailySteps.route,
        Screen.WorkoutSessions.route,
        Screen.RunningDistance.route,
        Screen.ActiveMinutes.route,
        Screen.RunningDashboard.route,
        Screen.ActiveRunning.route,
    )

    val isDetailScreen = currentRoute in detailRoutes

    if (!showAppChrome) {

        // Auth screens: no TopAppBar, bottom navigation or drawer.
        Scaffold { innerPadding ->
            NutriLensNavGraph(
                onThemeChange = onThemeChange,
                navController = navController,
                selectedTheme = selectedTheme,
                modifier = Modifier.padding(innerPadding),
                onStartupReady = onStartupReady,
                healthConnectViewModel = healthConnectViewModel,
                authState = authState,
                onRequestFitnessGoalPermissions = {
                    val permissions = healthConnectViewModel.fitnessGoalPermissions
                    fitnessGoalPermissionLauncher.launch(permissions)
                }
            )
        }

    } else {

        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = currentRoute != Screen.RunningDashboard.route &&
            currentRoute != Screen.ActiveRunning.route,
            drawerContent = {
                ModalDrawerSheet {

                    Text(
                        text = "NutriLens",
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.padding(20.dp)
                    )

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 20.dp)
                    ) {
                        items(drawerItems) { item ->

                            NavigationDrawerItem(
                                label = { Text(item.title) },
                                selected = currentRoute == item.route,
                                onClick = {
                                    scope.launch {
                                        drawerState.close()

                                        navController.navigate(item.route) {
                                            popUpTo(
                                                navController.graph.findStartDestination().id
                                            ) {
                                                saveState = false
                                            }
                                            launchSingleTop = true
                                        }
                                    }
                                },
                                modifier = Modifier.padding(
                                    horizontal = 12.dp
                                )
                            )
                        }
                    }
                }
            }
        ) {

            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {
                            Text(
                                text = when (currentRoute) {
                                    Screen.SleepDetail.route -> "Sleep Insights"
                                    Screen.MealPlanner.route -> "Meal Planner"
                                    Screen.Compare.route -> "Compare Foods"
                                    Screen.History.route -> "Scan History"
                                    Screen.Favorites.route -> "Favorites"
                                    Screen.Alternatives.route -> "Healthy Alternatives"
                                    Screen.Ingredients.route -> "Ingredient Intelligence"
                                    Screen.WeightDetail.route -> "Weight Insights"
                                    Screen.WaterDetail.route -> "Water Insights"
                                    Screen.FastingDetail.route -> "Fasting Insights"
                                    Screen.NutritionInsights.route -> "Nutrition Insights"
                                    Screen.FitnessGoals.route -> "Fitness Goals"
                                    Screen.HealthReports.route -> "Health Reports"
                                    Screen.SleepTracker.route -> "Sleep Track"
                                    Screen.MicroNutrients.route -> "Micronutrients"
                                    Screen.DailyChallenges.route -> "Daily Challenges"
                                    Screen.MyAchievements.route -> "My Achievements"
                                    Screen.DietaryPreferences.route -> "Dietary Preferences"
                                    Screen.NutritionGoals.route -> "Nutrition Goals"
                                    Screen.Profile.route -> "My Profile"
                                    Screen.WeightTracker.route -> "Weight Progress"
                                    Screen.WaterTracker.route -> "Water Track"
                                    Screen.FastingTracker.route -> "Fasting Track"
                                    Screen.Settings.route -> "Settings"
                                    Screen.ReminderSettings.route -> "Notifications & Reminders"
                                    Screen.AppearanceSettings.route -> "Appearance & Units"
                                    Screen.About.route -> "About & Legal"
                                    Screen.DailyWellness.route -> "Daily Wellness Briefing"
                                    Screen.WeightGain.route -> "Weight Gain"
                                    Screen.BodyComposition.route -> "Body Composition"
                                    Screen.BodyCompositionHistory.route -> "Body Composition History"
                                    Screen.TrackDiet.route -> "Diet Track"
                                    Screen.ActivityHistory.route -> "Activity History"
                                    Screen.WellnessTips.route -> "Wellness Tips"
                                    Screen.Reports.route -> "Reports & Exports"
                                    Screen.WeightLoss.route -> "Weight Loss"
                                    Screen.WeightLoss.route -> "Weight Gain"
                                    Screen.DailySteps.route -> "Daily Steps"
                                    Screen.WorkoutSessions.route -> "Workout Sessions"
                                    Screen.RunningDistance.route -> "Running Distance"
                                    Screen.ActiveMinutes.route -> "Active Minutes"
                                    else -> "NutriLens"
                                }
                            )
                        },
                        navigationIcon = {
                            IconButton(
                                onClick = {
                                    if (isDetailScreen) {
                                        navController.popBackStack()
                                    } else {
                                        scope.launch {
                                            drawerState.open()
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (isDetailScreen) {
                                        Icons.Default.ArrowBack
                                    } else {
                                        Icons.Default.Menu
                                    },
                                    contentDescription = if (isDetailScreen) {
                                        "Go back"
                                    } else {
                                        "Open menu"
                                    }
                                )
                            }
                        }
                    )
                },

                bottomBar = {
                    NavigationBar {
                        bottomNavItems.forEach { item ->

                            NavigationBarItem(
                                selected = currentRoute == item.route,
                                onClick = {
                                    navController.navigate(item.route) {
                                        popUpTo(Screen.Home.route) {
                                            inclusive = false
                                        }
                                        launchSingleTop = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.title
                                    )
                                },
                                label = {
                                    Text(item.title)
                                }
                            )
                        }
                    }
                }
            ) { innerPadding ->

                NutriLensNavGraph(
                    onThemeChange = onThemeChange,
                    navController = navController,
                    selectedTheme = selectedTheme,
                    modifier = Modifier.padding(innerPadding),
                    onStartupReady = onStartupReady,
                    authState = authState,
                    healthConnectViewModel = healthConnectViewModel,
                    onRequestFitnessGoalPermissions = {
                        val permissions = healthConnectViewModel.fitnessGoalPermissions

                        fitnessGoalPermissionLauncher.launch(permissions)
                    }
                )
            }
        }
    }
}