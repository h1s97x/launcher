package com.zenkit.launcher.apps

import com.zenkit.launcher.domain.AppEntry
import com.zenkit.launcher.domain.IconPack

/** 桌面与系统之间的边界：扫描可启动应用、启动、打开应用信息与卸载。 */
interface AppRepository {
    fun loadApps(): List<AppEntry>
    fun launch(app: AppEntry): Boolean
    fun openAppInfo(packageName: String): Boolean
    fun uninstall(packageName: String): Boolean

    /** 已安装且声明 ADW 图标包协议的图标包列表。 */
    fun iconPacks(): List<IconPack> = emptyList()

    /** 切换当前生效的图标包；之后 [loadApps] 返回的图标会按该包映射加载。 */
    fun setIconPack(packageName: String?) {}
}
