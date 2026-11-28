package com.example.mylauncher.data

import kotlinx.serialization.Serializable

@Serializable
data class HomeItem(
    val id: String,
    val type: String,
    val packageName: String? = null,
    val activityName: String? = null,
    val label: String? = null,
    val page: Int = 0,
    val row: Int = 0,
    val col: Int = 0,
    val children: List<String> = emptyList()
)

@Serializable
data class LauncherLayout(
    val items: List<HomeItem> = emptyList(),
    val dock: List<String> = emptyList(),
    val hidden: List<String> = emptyList()
)

@Serializable
data class LauncherSettings(
    val gridSize: Int = 4,
    val iconSizeDp: Int = 56,
    val iconShape: String = "CIRCLE",
    val showLabels: Boolean = true,
    val darkMode: String = "SYSTEM",
    val accentColor: Long = 0xFF6750A4
)
