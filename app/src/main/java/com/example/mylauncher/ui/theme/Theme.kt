package com.example.mylauncher.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.mylauncher.data.LauncherSettings

@Composable
fun MyLauncherTheme(
    settings: LauncherSettings,
    content: @Composable () -> Unit
) {
    val useDarkTheme = when (settings.darkMode) {
        "DARK" -> true
        "LIGHT" -> false
        else -> isSystemInDarkTheme()
    }

    val accent = Color(settings.accentColor)

    val colorScheme = if (useDarkTheme) {
        darkColorScheme(primary = accent)
    } else {
        lightColorScheme(primary = accent)
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
