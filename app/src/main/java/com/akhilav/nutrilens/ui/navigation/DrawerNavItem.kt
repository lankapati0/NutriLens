package com.akhilav.nutrilens.ui.navigation

data class DrawerNavItem(val title: String, val route:String)

val drawerItems = listOf(
    DrawerNavItem("Favorites", Screen.Favorites.route),
    DrawerNavItem("Scan History", Screen.History.route),
    DrawerNavItem("Compare Foods", Screen.Compare.route),
    DrawerNavItem("Healthy Alternatives", Screen.Alternatives.route),
    DrawerNavItem("Ingredient Intelligence", Screen.Ingredients.route),
    DrawerNavItem("Meal Planner", Screen.MealPlanner.route),
    DrawerNavItem("My Achievements", Screen.MyAchievements.route),
    DrawerNavItem("Track Diet", Screen.TrackDiet.route),
    DrawerNavItem("Fitness Goals", Screen.FitnessGoals.route),
    DrawerNavItem("Daily Challenges", Screen.DailyChallenges.route),
    DrawerNavItem("Running Tracker", Screen.RunningDashboard.route),
    DrawerNavItem("Sleep Tracker", Screen.SleepTracker.route),
    DrawerNavItem("Weight Tracker", Screen.WeightTracker.route),
    DrawerNavItem("Water Tracker", Screen.WaterTracker.route),
    DrawerNavItem("Fasting Tracker", Screen.FastingTracker.route),
    DrawerNavItem("Micronutrients",Screen.MicroNutrients.route),
    DrawerNavItem("Activity History", Screen.ActivityHistory.route),
    DrawerNavItem("Health Reports", Screen.HealthReports.route),
    DrawerNavItem("Wellness Tips", Screen.WellnessTips.route),
    DrawerNavItem("Reports & Export", Screen.Reports.route),



    /*    DrawerNavItem("Dashboard Overview", "dummy1"),

    DrawerNavItem("Wellness Tips", "dummy8"),
    DrawerNavItem("My Achievements", "dummy9"),
    DrawerNavItem("App Preferences", "dummy10"),*/
)