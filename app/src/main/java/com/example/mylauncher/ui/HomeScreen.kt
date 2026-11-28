package com.example.mylauncher.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mylauncher.data.AppInfo
import com.example.mylauncher.data.HomeItem
import com.example.mylauncher.data.LauncherLayout
import com.example.mylauncher.data.LauncherSettings
import com.example.mylauncher.ui.components.AppIcon
import kotlin.math.roundToInt

fun launchApp(context: Context, app: AppInfo) {
    runCatching {
        val intent = Intent()
            .setClassName(app.packageName, app.activityName)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        context.startActivity(intent)
    }
}

fun openAppInfo(context: Context, packageName: String) {
    runCatching {
        context.startActivity(
            Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:$packageName")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }
}

fun uninstallApp(context: Context, packageName: String) {
    runCatching {
        context.startActivity(
            Intent(
                Intent.ACTION_DELETE,
                Uri.parse("package:$packageName")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }
}

@Composable
fun HomeScreen(
    viewModel: LauncherViewModel,
    onOpenDrawer: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val layout by viewModel.layout.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val apps by viewModel.apps.collectAsState()

    val context = LocalContext.current
    val appMap = remember(apps) {
        apps.associateBy { it.packageName }
    }

    val pages = remember(layout) {
        layout.items.groupBy { it.page }
    }

    val pageCount = maxOf(1, (pages.keys.maxOrNull() ?: 0) + 1)
    val pagerState = rememberPagerState(pageCount = { pageCount })

    var openFolderId by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onOpenDrawer) {
                Icon(Icons.Default.Search, contentDescription = "Search apps")
            }

            Spacer(modifier = Modifier.weight(1f))

            IconButton(onClick = onOpenSettings) {
                Icon(Icons.Default.Settings, contentDescription = "Settings")
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { page ->
            HomePage(
                viewModel = viewModel,
                layout = layout,
                settings = settings,
                appMap = appMap,
                page = page,
                onOpenFolder = { folderId ->
                    openFolderId = folderId
                }
            )
        }

        DockBar(
            viewModel = viewModel,
            layout = layout,
            settings = settings,
            appMap = appMap
        )
    }

    openFolderId?.let { folderId ->
        FolderDialog(
            viewModel = viewModel,
            folderId = folderId,
            apps = apps,
            onDismiss = {
                openFolderId = null
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HomePage(
    viewModel: LauncherViewModel,
    layout: LauncherLayout,
    settings: LauncherSettings,
    appMap: Map<String, AppInfo>,
    page: Int,
    onOpenFolder: (String) -> Unit
) {
    val context = LocalContext.current

    val gridSize = settings.gridSize

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
    ) {
        val cellWidth = constraints.maxWidth.toFloat() / gridSize
        val cellHeight = constraints.maxHeight.toFloat() / gridSize

        var draggingItemId by remember { mutableStateOf<String?>(null) }
        var dragOffset by remember { mutableStateOf(Offset.Zero) }

        val pageItems = layout.items.filter { it.page == page }

        Box(modifier = Modifier.fillMaxSize()) {
            pageItems.forEach { item ->
                val isDragging = draggingItemId == item.id

                val extraX = if (isDragging) dragOffset.x else 0f
                val extraY = if (isDragging) dragOffset.y else 0f

                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                ((item.col * cellWidth) + extraX).roundToInt(),
                                ((item.row * cellHeight) + extraY).roundToInt()
                            )
                        }
                        .size(
                            width = with(LocalDensity.current) { cellWidth.toDp() },
                            height = with(LocalDensity.current) { cellHeight.toDp() }
                        )
                        .pointerInput(item.id) {
                            detectDragGesturesAfterLongPress(
                                onDragStart = {
                                    draggingItemId = item.id
                                    dragOffset = Offset.Zero
                                },
                                onDrag = { change, amount ->
                                    change.consume()
                                    dragOffset += amount
                                },
                                onDragEnd = {
                                    val targetCol = (
                                        ((item.col * cellWidth) + dragOffset.x) / cellWidth
                                        ).toInt().coerceIn(0, gridSize - 1)

                                    val targetRow = (
                                        ((item.row * cellHeight) + dragOffset.y) / cellHeight
                                        ).toInt().coerceIn(0, gridSize - 1)

                                    viewModel.onDrop(
                                        sourceItemId = item.id,
                                        page = page,
                                        row = targetRow,
                                        col = targetCol
                                    )

                                    draggingItemId = null
                                    dragOffset = Offset.Zero
                                },
                                onDragCancel = {
                                    draggingItemId = null
                                    dragOffset = Offset.Zero
                                }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    var menuOpen by remember { mutableStateOf(false) }

                    if (item.type == "FOLDER") {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .combinedClickable(
                                    onClick = { onOpenFolder(item.id) },
                                    onLongClick = { menuOpen = true }
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Folder,
                                contentDescription = item.label,
                                modifier = Modifier.size(settings.iconSizeDp.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )

                            if (settings.showLabels) {
                                Text(
                                    text = item.label ?: "Folder",
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = menuOpen,
                            onDismissRequest = { menuOpen = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Rename folder") },
                                onClick = {
                                    menuOpen = false
                                    onOpenFolder(item.id)
                                }
                            )

                            DropdownMenuItem(
                                text = { Text("Remove folder") },
                                onClick = {
                                    menuOpen = false
                                    viewModel.removeFromHome(item.id)
                                }
                            )
                        }
                    } else {
                        val app = item.packageName?.let { appMap[it] }

                        AppIcon(
                            app = app,
                            size = settings.iconSizeDp.dp,
                            shape = settings.iconShape,
                            showLabel = settings.showLabels,
                            onClick = {
                                app?.let { launchApp(context, it) }
                            },
                            onLongClick = {
                                menuOpen = true
                            }
                        )

                        DropdownMenu(
                            expanded = menuOpen,
                            onDismissRequest = { menuOpen = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("App info") },
                                onClick = {
                                    menuOpen = false
                                    item.packageName?.let {
                                        openAppInfo(context, it)
                                    }
                                }
                            )

                            DropdownMenuItem(
                                text = { Text("Uninstall") },
                                onClick = {
                                    menuOpen = false
                                    item.packageName?.let {
                                        uninstallApp(context, it)
                                    }
                                }
                            )

                            DropdownMenuItem(
                                text = { Text("Remove from home") },
                                onClick = {
                                    menuOpen = false
                                    viewModel.removeFromHome(item.id)
                                }
                            )

                            DropdownMenuItem(
                                text = { Text("Add to dock") },
                                onClick = {
                                    menuOpen = false
                                    item.packageName?.let {
                                        viewModel.addToDock(it)
                                    }
                                }
                            )

                            DropdownMenuItem(
                                text = { Text("Move to next page") },
                                onClick = {
                                    menuOpen = false
                                    viewModel.moveToPage(item.id, page + 1)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DockBar(
    viewModel: LauncherViewModel,
    layout: LauncherLayout,
    settings: LauncherSettings,
    appMap: Map<String, AppInfo>
) {
    val context = LocalContext.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        layout.dock.forEach { packageName ->
            val app = appMap[packageName] ?: return@forEach
            var menuOpen by remember { mutableStateOf(false) }

            Box {
                AppIcon(
                    app = app,
                    size = settings.iconSizeDp.dp,
                    shape = settings.iconShape,
                    showLabel = false,
                    onClick = {
                        launchApp(context, app)
                    },
                    onLongClick = {
                        menuOpen = true
                    }
                )

                DropdownMenu(
                    expanded = menuOpen,
                    onDismissRequest = { menuOpen = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Remove from dock") },
                        onClick = {
                            menuOpen = false
                            viewModel.removeFromDock(packageName)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun FolderDialog(
    viewModel: LauncherViewModel,
    folderId: String,
    apps: List<AppInfo>,
    onDismiss: () -> Unit
) {
    val layout by viewModel.layout.collectAsState()
    val folder = layout.items.find { it.id == folderId } ?: return

    var newName by remember(folder.id) {
        mutableStateOf(folder.label ?: "Folder")
    }

    var showAddApp by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            OutlinedTextField(
                value = newName,
                onValueChange = {
                    newName = it
                    viewModel.renameFolder(folderId, it)
                },
                label = { Text("Folder name") },
                singleLine = true
            )
        },
        text = {
            Column {
                folder.children.forEach { packageName ->
                    val app = apps.find { it.packageName == packageName }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Text(
                            text = app?.label ?: packageName,
                            modifier = Modifier.weight(1f)
                        )

                        TextButton(onClick = {
                            viewModel.moveAppInFolder(folderId, packageName, -1)
                        }) {
                            Text("Up")
                        }

                        TextButton(onClick = {
                            viewModel.moveAppInFolder(folderId, packageName, 1)
                        }) {
                            Text("Down")
                        }

                        IconButton(onClick = {
                            viewModel.removeAppFromFolder(folderId, packageName)
                        }) {
                            Icon(Icons.Default.Close, contentDescription = "Remove")
                        }
                    }
                }

                TextButton(onClick = {
                    showAddApp = true
                }) {
                    Text("Add app")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        }
    )

    if (showAddApp) {
        AlertDialog(
            onDismissRequest = { showAddApp = false },
            title = { Text("Add app to folder") },
            text = {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.height(300.dp)
                ) {
                    items(
                        apps.filter {
                            it.packageName !in folder.children
                        }
                    ) { app ->
                        AppIcon(
                            app = app,
                            size = 48.dp,
                            shape = "CIRCLE",
                            showLabel = true,
                            onClick = {
                                viewModel.addAppToFolder(folderId, app.packageName)
                                showAddApp = false
                            }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAddApp = false }) {
                    Text("Close")
                }
            }
        )
    }
}
