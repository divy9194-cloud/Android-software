package com.example.mylauncher.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mylauncher.data.AppInfo
import com.example.mylauncher.data.HomeItem
import com.example.mylauncher.data.LauncherLayout
import com.example.mylauncher.data.LauncherLayoutOps
import com.example.mylauncher.data.LauncherRepository
import com.example.mylauncher.data.LauncherSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class LauncherViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = LauncherRepository(application)

    val layout: StateFlow<LauncherLayout> = repository.layout
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = LauncherLayout()
        )

    val settings: StateFlow<LauncherSettings> = repository.settings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = LauncherSettings()
        )

    private val installedApps = MutableStateFlow<List<AppInfo>>(emptyList())
    val apps: StateFlow<List<AppInfo>> = installedApps.asStateFlow()

    private val _isDrawerOpen = MutableStateFlow(false)
    val isDrawerOpen: Boolean
        get() = _isDrawerOpen.value

    private val _isSettingsOpen = MutableStateFlow(false)
    val isSettingsOpen: Boolean
        get() = _isSettingsOpen.value

    init {
        refreshApps()
    }

    fun refreshApps() {
        viewModelScope.launch {
            installedApps.value = repository.installedApps()
        }
    }

    fun showDrawer() {
        _isDrawerOpen.value = true
    }

    fun closeDrawer() {
        _isDrawerOpen.value = false
    }

    fun showSettings() {
        _isSettingsOpen.value = true
    }

    fun closeSettings() {
        _isSettingsOpen.value = false
    }

    fun onDrop(
        sourceItemId: String,
        page: Int,
        row: Int,
        col: Int
    ) {
        viewModelScope.launch {
            val current = layout.value
            val source = current.items.find { it.id == sourceItemId } ?: return@launch

            val target = LauncherLayoutOps.itemAt(
                current.items,
                page,
                row,
                col
            )

            val updatedItems = when {
                target == null || target.id == sourceItemId ->
                    LauncherLayoutOps.moveItem(
                        current.items,
                        sourceItemId,
                        page,
                        row,
                        col
                    )

                target.type == "FOLDER" && source.packageName != null ->
                    LauncherLayoutOps.addToFolder(
                        current.items,
                        target.id,
                        source.packageName
                    )

                source.packageName != null && target.packageName != null ->
                    LauncherLayoutOps.mergeIntoFolder(
                        current.items,
                        sourceItemId,
                        target.id
                    )

                else -> current.items
            }

            repository.saveLayout(current.copy(items = updatedItems))
        }
    }

    fun addAppToHome(app: AppInfo) {
        viewModelScope.launch {
            val current = layout.value
            val gridSize = settings.value.gridSize
            val (page, cell) = LauncherLayoutOps.firstFreeCell(
                current.items,
                gridSize
            )

            val item = HomeItem(
                id = "app-${app.packageName}-${UUID.randomUUID()}",
                type = "APP",
                packageName = app.packageName,
                activityName = app.activityName,
                label = app.label,
                page = page,
                row = cell.first,
                col = cell.second
            )

            repository.saveLayout(
                current.copy(items = current.items + item)
            )
        }
    }

    fun addAppToFolder(folderId: String, packageName: String) {
        viewModelScope.launch {
            val current = layout.value
            repository.saveLayout(
                current.copy(
                    items = LauncherLayoutOps.addToFolder(
                        current.items,
                        folderId,
                        packageName
                    )
                )
            )
        }
    }

    fun removeFromHome(itemId: String) {
        viewModelScope.launch {
            val current = layout.value
            repository.saveLayout(
                current.copy(
                    items = current.items.filter { it.id != itemId }
                )
            )
        }
    }

    fun moveToPage(itemId: String, page: Int) {
        viewModelScope.launch {
            val current = layout.value
            val item = current.items.find { it.id == itemId } ?: return@launch
            val gridSize = settings.value.gridSize

            val cell = LauncherLayoutOps.firstFreeCell(
                current.items.filter { it.id != itemId },
                gridSize,
                page
            )

            val updated = current.items.map {
                if (it.id == itemId) {
                    it.copy(
                        page = cell.first,
                        row = cell.second.first,
                        col = cell.second.second
                    )
                } else {
                    it
                }
            }

            repository.saveLayout(current.copy(items = updated))
        }
    }

    fun addToDock(packageName: String) {
        viewModelScope.launch {
            val current = layout.value

            if (packageName in current.dock) return@launch

            repository.saveLayout(
                current.copy(dock = current.dock + packageName)
            )
        }
    }

    fun removeFromDock(packageName: String) {
        viewModelScope.launch {
            val current = layout.value
            repository.saveLayout(
                current.copy(
                    dock = current.dock - packageName
                )
            )
        }
    }

    fun toggleHidden(packageName: String) {
        viewModelScope.launch {
            val current = layout.value
            val hidden = if (packageName in current.hidden) {
                current.hidden - packageName
            } else {
                current.hidden + packageName
            }

            repository.saveLayout(current.copy(hidden = hidden))
        }
    }

    fun renameFolder(folderId: String, newName: String) {
        viewModelScope.launch {
            val current = layout.value
            repository.saveLayout(
                current.copy(
                    items = LauncherLayoutOps.renameFolder(
                        current.items,
                        folderId,
                        newName
                    )
                )
            )
        }
    }

    fun removeAppFromFolder(folderId: String, packageName: String) {
        viewModelScope.launch {
            val current = layout.value
            repository.saveLayout(
                current.copy(
                    items = LauncherLayoutOps.removeFromFolder(
                        current.items,
                        folderId,
                        packageName
                    )
                )
            )
        }
    }

    fun moveAppInFolder(folderId: String, packageName: String, direction: Int) {
        viewModelScope.launch {
            val current = layout.value
            repository.saveLayout(
                current.copy(
                    items = LauncherLayoutOps.moveInFolder(
                        current.items,
                        folderId,
                        packageName,
                        direction
                    )
                )
            )
        }
    }

    fun saveSettings(newSettings: LauncherSettings) {
        viewModelScope.launch {
            repository.saveSettings(newSettings)
        }
    }

    fun resetLayout() {
        viewModelScope.launch {
            repository.saveLayout(LauncherLayout())
        }
    }

    fun exportBackup(uri: Uri) {
        viewModelScope.launch {
            runCatching {
                val json = repository.exportLayoutJson(
                    layout.value,
                    settings.value
                )

                getApplication<Application>().contentResolver
                    .openOutputStream(uri)
                    ?.use { stream ->
                        stream.write(json.toByteArray())
                    }
            }
        }
    }

    fun importBackup(uri: Uri) {
        viewModelScope.launch {
            runCatching {
                val text = getApplication<Application>().contentResolver
                    .openInputStream(uri)
                    ?.bufferedReader()
                    ?.use { it.readText() }
                    ?: return@launch

                val backup = repository.importLayoutJson(text) ?: return@launch

                repository.saveLayout(backup.layout)
                repository.saveSettings(backup.settings)
            }
        }
    }
}
