package com.zenkit.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.zenkit.launcher.ui.LauncherApp
import com.zenkit.launcher.ui.LauncherViewModel

class MainActivity : ComponentActivity() {
    private val container get() = (application as LauncherApplication).container

    private val viewModel: LauncherViewModel by viewModels {
        LauncherViewModel.factory(container.appRepository, container.launcherStore, container.usageStatsRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            LauncherApp(viewModel = viewModel)
        }
    }
}
