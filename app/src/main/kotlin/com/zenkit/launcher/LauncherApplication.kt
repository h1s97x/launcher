package com.zenkit.launcher

import android.app.Application

class LauncherApplication : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}
