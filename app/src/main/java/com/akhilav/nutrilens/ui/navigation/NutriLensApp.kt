package com.akhilav.nutrilens.ui.navigation

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController
import com.akhilav.nutriscan.ui.navigation.NutriLensScaffold

@Composable
fun NutriLensApp(
    onThemeChange:(String)-> Unit,
    selectedTheme:String,
    onStartupReady: () -> Unit
){
    val navController = rememberNavController()
//    Log.d("STARTUP_DEBUG", "NutriLensApp composed")

    NutriLensScaffold(
        navController = navController,
        onThemeChange = onThemeChange,
        selectedTheme = selectedTheme,
        onStartupReady = onStartupReady
    )
}