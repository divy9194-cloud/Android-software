package com.example.mylauncher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mylauncher.ui.AppDrawerScreen
import com.example.mylauncher.ui.HomeScreen
import com.example.mylauncher.ui.LauncherViewModel
import com.example.mylauncher.ui.SettingsScreen
import com.example.mylauncher.ui.theme.MyLauncherTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val viewModel: LauncherViewModel = viewModel()
            val settings by viewModel.settings.collectAsState()

            MyLauncherTheme(settings = settings) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        HomeScreen(
                            viewModel = viewModel,
                            onOpenDrawer = {
                                viewModel.showDrawer()
                            },
                            onOpenSettings = {
                                viewModel.showSettings()
                            }
                        )

                        if (viewModel.isDrawerOpen) {
                            AppDrawerScreen(
                                viewModel = viewModel,
                                onClose = {
                                    viewModel.closeDrawer()
                                }
                            )
                        }

                        if (viewModel.isSettingsOpen) {
                            SettingsScreen(
                                viewModel = viewModel,
                                onClose = {
                                    viewModel.closeSettings()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
