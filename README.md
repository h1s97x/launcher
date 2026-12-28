# ZenKit 桌面（桌面 Launcher）

ZenKit 原生 Android 桌面的 MVP 版本：全简体中文界面、完全离线本地运行、**不申请 INTERNET 权限**，可被设为系统主屏幕（HOME 角色）。

- 包名：`com.zenkit.launcher`
- 版本：`0.1.0`（versionCode 1）
- 技术栈：Kotlin 2.4.21 · AGP 9.4.1 · Gradle 9.8.2 · Jetpack Compose（Foundation 1.7.8 / Material3 1.4.0）· minSdk 26 / targetSdk 36 · JVM 17

## 功能

| 能力 | 说明 |
| --- | --- |
| 应用网格 | 通过 `QUERY_ALL_PACKAGES` + `ACTION_MAIN`/`CATEGORY_LAUNCHER` 查询已安装可启动应用，读取系统应用图标；取不到图标时用主色渐变 + 首字母兜底 |
| 顶部搜索 | 按应用名称或包名实时过滤（忽略大小写），一键清空 |
| 排序 | 最近使用 / 使用频率 / 名称三种模式；使用记录为本机点击统计（启动次数 + 最近启动时间），不依赖系统使用统计权限 |
| 底部常用栏 | 半透明大圆角托盘，首次进入自动挑选电话/短信/浏览器/相机/设置等常用应用（最多 4 个默认 + 手动可加到 5 个）；长按任意图标可固定/移出底栏 |
| 壁纸 / 渐变背景 | 5 套内置渐变预设（极光蓝、晚霞橙、薄荷青、幽兰紫、石墨灰），浅色/深色各有一套配色 |
| 点击启动 | 点击图标或底栏项启动对应应用，并记录本次启动 |
| 长按操作 | 底部操作面板：打开应用、应用信息（系统应用详情页）、固定/移出底栏、卸载（系统卸载确认框） |
| 设置页 | 网格列数（4–6 列）、图标大小（小/中/大）、默认排序、深色模式（跟随系统/浅色/深色）、渐变背景、底栏说明、关于信息、隐私与权限说明 |
| 主题与动效 | 浅色/深色主题；应用图标入场逐个淡入上移 + 弹性放大、按压回缩 + 水波纹、底栏按压回缩、设置页左右滑动切换、分段控件颜色过渡、网格重排动画 |
| HOME 角色 | `MainActivity` 声明 `MAIN` + `HOME` + `DEFAULT` 意图过滤器，可被选为默认主屏幕；同时保留 `LAUNCHER` 入口便于直接启动 |

## 工程结构

```
app/src/main/kotlin/com/zenkit/launcher/
├── AppContainer.kt / LauncherApplication.kt / MainActivity.kt   # 入口与手动依赖注入
├── apps/        AndroidAppRepository（系统查询/启动/应用信息/卸载）、AppRepository 接口
├── data/        LauncherStateCodec（版本化文本编解码）、PreferencesLauncherStore、KeyValueStore
├── domain/      AppEntry、AppSorter、AppUsage、DockDefaults、LauncherSettings、IconSize、SortMode、ThemeMode、BackgroundPreset
└── ui/          LauncherViewModel + UiState（同步状态机）、LauncherApp、theme/、screen/、components/
```

单测位于 `app/src/test/kotlin/`（纯 JVM，不依赖 Android 框架）：排序与过滤、底栏默认挑选、设置边界收敛、存储编解码与损坏回退、ViewModel 状态流转共 37 个用例。

```
app/src/main/res/
├── mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/  # 五档密度传统 ic_launcher.png / ic_launcher_round.png 兜底
├── mipmap-xxxhdpi/              # 432×432 自适应前景 / 背景 PNG（ic_launcher_foreground.png / ic_launcher_background.png）
├── mipmap-anydpi-v26/           # Adaptive Icon 配置（ic_launcher.xml / ic_launcher_round.xml）
└── values/ · values-night/      # 中文文案、浅色 / 深色主题与颜色
```

## 构建与测试

```bash
GRADLE_USER_HOME=F:/gradle ./gradlew :app:testDebugUnitTest :app:assembleDebug \
  -PzenkitCommonPath=F:/code/h1s97x/zenkit-common
```

- `zenkit-common` 通过 `settings.gradle.kts` 中的 `includeBuild(-PzenkitCommonPath)` 引用（与同机 notes / clock / flashlight 一致），本仓库不修改它。
- 产物：`app/build/outputs/apk/debug/app-debug.apk`（debug 签名）。
- 版本号、包名在 `gradle.properties` 中维护（`APP_ID` / `VERSION_NAME` / `VERSION_CODE`）。

## 权限与隐私

- 仅声明 `android.permission.QUERY_ALL_PACKAGES`（枚举已安装应用所需）与 `android.permission.REQUEST_DELETE_PACKAGES`（Android 10+ 发起 `ACTION_DELETE` 系统卸载确认框所需），均为安装时自动授予的普通权限，运行时无弹窗。
- **不声明** `INTERNET`、`ACCESS_NETWORK_STATE`、`READ_CONTACTS`、`PACKAGE_USAGE_STATS` 等任何联网或敏感权限；预编译 APK 的权限清单可用 `aapt2 dump badging` 复核（另有 AndroidX 自动生成的 `com.zenkit.launcher.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` 签名级自用权限）。
- 所有数据（设置、使用统计、底栏配置）只保存在本机 `SharedPreferences`（`settings_v1` / `usage_v1` 两个版本化纯文本键），不采集、不上传。
- 卸载走系统 `ACTION_DELETE` 确认框，应用信息走系统 `ACTION_APPLICATION_DETAILS_SETTINGS`，均无静默操作。

## 参考实现（思路借鉴，未复制代码）

动手前调研了以下开源桌面，仅借鉴结构与实现思路，**没有复制任何源代码或资源**：

- **FossifyOrg/Launcher**（GPL-3.0）：借鉴「兼容性差的权限越少越好」清单（`QUERY_ALL_PACKAGES`）与 HOME Activity 的 `singleTask` / `clearTaskOnLaunch` / `excludeFromRecents` 属性组合；其 GPL-3.0 代码未复用，仅作结构参考。
- **AOSP Launcher3**（Apache-2.0）：标准 HOME Activity 属性、图标缓存与网格配置的产品化思路。
- **Lawnchair**（Apache-2.0，基于 AOSP Launcher3）：确认大型桌面采用模块化拆分与独立 Compose 模块的演进方向；对 MVP 过重，仅吸收「设置内置、不单独拆 Activity」等取舍。
- **Neamar/KISS**（GPLv3+）：验证了「本地点击次数决定排序、不依赖 `UsageStatsManager`」的轻量方案；本实现用自研的 `AppUsage` + `LauncherStateCodec` 落地，未复用其代码。

本仓库采用 Apache-2.0，与 GPL 项目代码保持隔离。

## 应用图标

已接入 ZenKit v2 图标包 `launcher` 正式资产（鸢尾紫 #6A4FD0，3×3 白色圆角应用格，9 个 78×78 rx24 圆角方块间距 24）：

- 自适应前景 / 背景：`res/mipmap-xxxhdpi/ic_launcher_foreground.png`、`ic_launcher_background.png`（432×432，逐字节复制自 `zenkit-app-icons-v2/png/launcher{,-foreground,-background}.png`）
- 五档密度兜底：`mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/ic_launcher.png` 与 `ic_launcher_round.png`（48 / 72 / 96 / 144 / 192，由 1024 主图标 LANCZOS 缩放，接入方式与同套件 compass / scanner / documents 一致）
- 自适应配置：`res/mipmap-anydpi-v26/ic_launcher.xml`、`ic_launcher_round.xml` 引用 `@mipmap/ic_launcher_background` / `@mipmap/ic_launcher_foreground`；Manifest 使用 `@mipmap/ic_launcher` / `@mipmap/ic_launcher_round`
- 图标包未提供 monochrome 单色层，未接入 API 33+ 主题图标

## 使用方式

1. 安装 `app-debug.apk` 后直接启动「桌面」即可作为普通应用预览；
2. 想设为默认主屏幕：系统设置 → 应用 → 默认应用 → 主屏幕应用 → 选择「桌面」，或在按 Home 键时的弹窗中选择「桌面」并设为始终；
3. 模拟器无交互环境可临时切换：`adb shell cmd package set-home-activity com.zenkit.launcher/.MainActivity`；恢复原主屏幕：`adb shell cmd package set-home-activity <原桌面组件名>`（如 `com.google.android.apps.nexuslauncher/.NexusLauncherActivity`），再用 `adb shell cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME --user 0` 复核。

## 已知边界（MVP 取舍）

- 「壁纸」以 5 套内置渐变背景实现，暂不支持从相册选择图片壁纸。
- 「最近 / 频率」基于桌面内记录的点击统计，不是系统级使用统计；卸载重装或清除数据会归零。
- 未支持小组件（AppWidget）、应用文件夹、隐藏应用、图标包、应用重命名。
- 仅实现单个主屏页，未做多页滑动与页面指示器。

详见 [CHANGELOG.md](CHANGELOG.md) 与 [TODO.md](TODO.md)。

## 许可证

[Apache License 2.0](LICENSE)
