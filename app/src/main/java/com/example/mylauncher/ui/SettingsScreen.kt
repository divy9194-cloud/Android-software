package com.example.mylauncher.ui

import android.app.WallpaperManager
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun SettingsScreen(
    viewModel: LauncherViewModel,
    onClose: () -> Unit
) {
    val settings by viewModel.settings.collectAsState()
    val layout by viewModel.layout.collectAsState()
    val apps by viewModel.apps.collectAsState()

    val context = LocalContext.current

    val wallpaperPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            runCatching {
                val bitmap = context.contentResolver
                    .openInputStream(it)
                    ?.use { stream -> BitmapFactory.decodeStream(stream) }

                bitmap?.let { image ->
                    WallpaperManager.getInstance(context).setBitmap(image)
                }
            }
        }
    }

    val exportBackup = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        uri?.let { viewModel.exportBackup(it) }
    }

    val importBackup = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let { viewModel.importBackup(it) }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.weight(1f)
                )

                TextButton(onClick = onClose) {
                    Text("Done")
                }
            }
        }

        item {
            Text(
                text = "Home grid",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 16.dp)
            )

            Row {
                listOf(4, 5, 6).forEach { size ->
                    FilterChip(
                        selected = settings.gridSize == size,
                        onClick = {
                            viewModel.saveSettings(
                                settings.copy(gridSize = size)
                            )
                        },
                        label = { Text("${size}x${size}") },
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
            }
        }

        item {
            Text(
                text = "Icon size: ${settings.iconSizeDp}dp",
                modifier = Modifier.padding(top = 16.dp)
            )

            Slider(
                value = settings.iconSizeDp.toFloat(),
                onValueChange = {
                    viewModel.saveSettings(
                        settings.copy(iconSizeDp = it.toInt())
                    )
                },
                valueRange = 36f..88f
            )
        }

        item {
            Text(
                text = "Icon shape",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 16.dp)
            )

            Row {
                listOf("CIRCLE", "ROUNDED", "SQUARE").forEach { shape ->
                    FilterChip(
                        selected = settings.iconShape == shape,
                        onClick = {
                            viewModel.saveSettings(
                                settings.copy(iconShape = shape)
                            )
                        },
                        label = { Text(shape.lowercase()) },
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
            }
        }

        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            ) {
                Text(
                    text = "Show app labels",
                    modifier = Modifier.weight(1f)
                )

                Switch(
                    checked = settings.showLabels,
                    onCheckedChange = {
                        viewModel.saveSettings(
                            settings.copy(showLabels = it)
                        )
                    }
                )
            }
        }

        item {
            Text(
                text = "Theme",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 16.dp)
            )

            Row {
                listOf("SYSTEM", "LIGHT", "DARK").forEach { mode ->
                    FilterChip(
                        selected = settings.darkMode == mode,
                        onClick = {
                            viewModel.saveSettings(
                                settings.copy(darkMode = mode)
                            )
                        },
                        label = { Text(mode.lowercase()) },
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
            }
        }

        item {
            Text(
                text = "Accent color",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 16.dp)
            )

            Row {
                listOf(
                    0xFF6750A4,
                    0xFF006A60,
                    0xFFB3261E,
                    0xFF1565C0,
                    0xFF2E7D32
                ).forEach { color ->
                    FilterChip(
                        selected = settings.accentColor == color,
                        onClick = {
                            viewModel.saveSettings(
                                settings.copy(accentColor = color)
                            )
                        },
                        label = { Text(" ") },
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
            }
        }

        item {
            Button(
                onClick = {
                    wallpaperPicker.launch("image/*")
                },
                modifier = Modifier.padding(top = 16.dp)
            ) {
                Text("Choose wallpaper")
            }
        }

        item {
            Text(
                text = "Hidden apps",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 16.dp)
            )
        }

        items(
            items = apps,
            key = { app -> app.packageName }
        ) { app ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Text(
                    text = app.label,
                    modifier = Modifier.weight(1f)
                )

                Switch(
                    checked = app.packageName in layout.hidden,
                    onCheckedChange = {
                        viewModel.toggleHidden(app.packageName)
                    }
                )
            }
        }

        item {
            Column(modifier = Modifier.padding(top = 16.dp)) {
                Button(
                    onClick = {
                        exportBackup.launch("mylauncher-backup.json")
                    }
                ) {
                    Text("Back up layout")
                }

                Button(
                    onClick = {
                        importBackup.launch(arrayOf("application/json"))
                    },
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Text("Restore layout")
                }

                TextButton(
                    onClick = {
                        viewModel.resetLayout()
                    },
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Text("Reset home layout")
                }
            }
        }
    }
}
