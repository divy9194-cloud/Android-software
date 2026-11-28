package com.example.mylauncher.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

private val Context.dataStore by preferencesDataStore(name = "my_launcher_prefs")

class LauncherRepository(
    private val context: Context
) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val layoutKey = stringPreferencesKey("launcher_layout")
    private val settingsKey = stringPreferencesKey("launcher_settings")

    val layout: Flow<LauncherLayout> = context.dataStore.data.map { preferences ->
        preferences[layoutKey]?.let { saved ->
            runCatching {
                json.decodeFromString<LauncherLayout>(saved)
            }.getOrNull()
        } ?: LauncherLayout()
    }

    val settings: Flow<LauncherSettings> = context.dataStore.data.map { preferences ->
        preferences[settingsKey]?.let { saved ->
            runCatching {
                json.decodeFromString<LauncherSettings>(saved)
            }.getOrNull()
        } ?: LauncherSettings()
    }

    suspend fun saveLayout(layout: LauncherLayout) {
        context.dataStore.edit { preferences ->
            preferences[layoutKey] = json.encodeToString(layout)
        }
    }

    suspend fun saveSettings(settings: LauncherSettings) {
        context.dataStore.edit { preferences ->
            preferences[settingsKey] = json.encodeToString(settings)
        }
    }

    fun installedApps(): List<AppInfo> {
        val packageManager = context.packageManager

        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        return packageManager.queryIntentActivities(intent, 0)
            .mapNotNull { resolveInfo ->
                val activityInfo = resolveInfo.activityInfo ?: return@mapNotNull null

                AppInfo(
                    label = resolveInfo.loadLabel(packageManager).toString(),
                    packageName = activityInfo.packageName,
                    activityName = activityInfo.name,
                    icon = runCatching {
                        packageManager.getActivityIcon(
                            android.content.ComponentName(
                                activityInfo.packageName,
                                activityInfo.name
                            )
                        )
                    }.getOrNull()
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
    }

    fun exportLayoutJson(layout: LauncherLayout, settings: LauncherSettings): String {
        return json.encodeToString(
            BackupData(
                layout = layout,
                settings = settings
            )
        )
    }

    fun importLayoutJson(text: String): BackupData? {
        return runCatching {
            json.decodeFromString<BackupData>(text)
        }.getOrNull()
    }
}

@kotlinx.serialization.Serializable
data class BackupData(
    val layout: LauncherLayout,
    val settings: LauncherSettings
)
