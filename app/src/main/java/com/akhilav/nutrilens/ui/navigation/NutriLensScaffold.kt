
package com.akhilav.nutriscan.ui.navigation

import android.util.Log
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.akhilav.nutrilens.ui.navigation.DrawerNavItem
import com.akhilav.nutrilens.ui.navigation.NutriLensNavGraph
import com.akhilav.nutrilens.ui.navigation.Screen
import com.akhilav.nutrilens.ui.navigation.bottomNavItems
import com.akhilav.nutrilens.ui.navigation.drawerItems
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NutriLensScaffold(
    onThemeChange:(String)-> Unit,selectedTheme:String,
    navController: NavHostController
) {
    val drawerState = rememberDrawerState(
        initialValue = DrawerValue.Closed
    )
    val scope = rememberCoroutineScope()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val detailRoutes = setOf(
        Screen.SleepDetail.route,
        Screen.WeightDetail.route,
        Screen.WaterDetail.route,
        Screen.FastingDetail.route,
        Screen.HistoryDetail.route,
        Screen.MealPlannerDetail.route,
        Screen.NutritionInsights.route,
        Screen.HealthReports.route,
    )

    val isDetailScreen = currentRoute in detailRoutes

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {

            ModalDrawerSheet {

                // Fixed drawer header
                Text(
                    text = "NutriLens",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(20.dp)
                )

                // Scrollable drawer items
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        bottom = 20.dp
                    )
                ) {
                    items(drawerItems) { item ->

                        NavigationDrawerItem(
                            label = {
                                Text(item.title)
                            },
                            selected = currentRoute == item.route,
                            onClick = {
                                scope.launch {
                                    drawerState.close()
                                }

                                navController.navigate(item.route) {
                                    popUpTo(
                                        navController.graph.findStartDestination().id
                                    ) {
                                        saveState = false
                                    }

                                    launchSingleTop = true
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
                        Text(text = when(currentRoute){
                            Screen.SleepDetail.route -> "Sleep Insights"
                            Screen.WeightDetail.route -> "Weight Insights"
                            Screen.WaterDetail.route -> "Water Insights"
                            Screen.FastingDetail.route -> "Fasting Insights"
                            Screen.NutritionInsights.route -> "Nutrition Insights"
                            Screen.FitnessGoals.route -> "Fitness Goals"
                            Screen.HealthReports.route -> "Health Reports"
                            Screen.DailyChallenges.route -> "Daily Challenges"
                            Screen.MyAchievements.route -> "My Achievements"
                            Screen.DietaryPreferences.route -> "Dietary Preferences"
                            Screen.NutritionGoals.route -> "Nutrition Goals"
                            Screen.Profile.route -> "My Profile"
                            Screen.ReminderSettings.route -> "Notifications & Reminders"
                            Screen.AppearanceSettings.route -> "Appearance & Units"
                            else -> "NutriLens"
                        })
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
                navController = navController, selectedTheme = selectedTheme,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}
