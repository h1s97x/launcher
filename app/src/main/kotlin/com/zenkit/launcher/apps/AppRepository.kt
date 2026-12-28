package com.zenkit.launcher.apps

import com.zenkit.launcher.domain.AppEntry

/** 桌面与系统之间的边界：扫描可启动应用、启动、打开应用信息与卸载。 */
interface AppRepository {
    fun loadApps(): List<AppEntry>
    fun launch(app: AppEntry): Boolean
    fun openAppInfo(packageName: String): Boolean
    fun uninstall(packageName: String): Boolean
}
