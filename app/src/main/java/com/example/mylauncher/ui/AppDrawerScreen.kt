package com.example.mylauncher.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.mylauncher.data.AppInfo
import com.example.mylauncher.ui.components.AppIcon

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppDrawerScreen(
    viewModel: LauncherViewModel,
    onClose: () -> Unit
) {
    val layout by viewModel.layout.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val apps by viewModel.apps.collectAsState()

    val context = LocalContext.current
    var search by remember { mutableStateOf("") }

    val visibleApps = apps.filter {
        it.packageName !in layout.hidden
    }.filter {
        it.label.contains(search, ignoreCase = true) ||
            it.packageName.contains(search, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Search apps") },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = null)
            },
            trailingIcon = {
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            },
            singleLine = true
        )

        if (visibleApps.isEmpty()) {
            Text(
                text = "No apps found",
                modifier = Modifier.padding(24.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 12.dp)
        ) {
            items(visibleApps) { app ->
                var menuOpen by remember { mutableStateOf(false) }

                Box(
                    contentAlignment = Alignment.Center
                ) {
                    AppIcon(
                        app = app,
                        size = settings.iconSizeDp.dp,
                        shape = settings.iconShape,
                        showLabel = settings.showLabels,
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
                            text = { Text("Add to home") },
                            onClick = {
                                menuOpen = false
                                viewModel.addAppToHome(app)
                            }
                        )

                        DropdownMenuItem(
                            text = { Text("Hide app") },
                            onClick = {
                                menuOpen = false
                                viewModel.toggleHidden(app.packageName)
                            }
                        )

                        DropdownMenuItem(
                            text = { Text("App info") },
                            onClick = {
                                menuOpen = false
                                openAppInfo(context, app.packageName)
                            }
                        )

                        DropdownMenuItem(
                            text = { Text("Uninstall") },
                            onClick = {
                                menuOpen = false
                                uninstallApp(context, app.packageName)
                            }
                        )
                    }
                }
            }
        }
    }
}
