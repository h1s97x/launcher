package com.zenkit.launcher

import android.content.Context
import com.zenkit.launcher.apps.AndroidAppRepository
import com.zenkit.launcher.apps.AndroidUsageStatsRepository
import com.zenkit.launcher.apps.AppRepository
import com.zenkit.launcher.apps.UsageStatsRepository
import com.zenkit.launcher.data.LauncherStore
import com.zenkit.launcher.data.PreferencesLauncherStore

/** 手动依赖注入容器，沿用 ZenKit 现有应用的轻量做法。 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val launcherStore: LauncherStore by lazy {
        PreferencesLauncherStore.create(appContext)
    }

    val appRepository: AppRepository by lazy {
        AndroidAppRepository(appContext)
    }

    val usageStatsRepository: UsageStatsRepository by lazy {
        AndroidUsageStatsRepository(appContext)
    }
}
