package com.akhilav.nutrilens.utils

import android.annotation.SuppressLint
import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ThemePreferences @Inject constructor(@ApplicationContext context: Context){
    private val preferences = context.getSharedPreferences(
        "theme_preferences",
        Context.MODE_PRIVATE
    )

    fun getTheme(): String {
        return preferences.getString("app_theme", "System") ?: "System"
    }

    fun saveTheme(theme: String) {
        preferences.edit {
            putString("app_theme", theme)
        }
    }

    @SuppressLint("CommitPrefEdits")
    suspend fun clearThemePreference(){
        preferences.edit().clear().apply {  }
    }
}