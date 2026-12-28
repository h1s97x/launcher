# 更新日志

本项目遵循「按关注点拆分改动」的原则，版本号见 `gradle.properties`。

## [Unreleased]

### 变更

- 许可证统一为 Apache License 2.0（版权行 `Copyright 2026 H1S97X`，文本与同套件仓库逐字节一致）。
- 启动图标接入 ZenKit v2 图标包 `launcher` 正式资产（鸢尾紫 #6A4FD0，3×3 白色圆角应用格）：432×432 自适应前景 / 背景 PNG（`mipmap-xxxhdpi`）、五档密度 `ic_launcher.png` / `ic_launcher_round.png` 兜底与 `mipmap-anydpi-v26` 自适应配置，移除原有自绘占位矢量 drawable；图标包未提供 monochrome 单色层，未接入 API 33+ 主题图标。

### 修复

- 声明 `REQUEST_DELETE_PACKAGES` 权限，修复 Android 10+ 长按「卸载应用」时系统 UninstallerActivity 因缺权限直接结束、卸载确认框不弹出的问题；设置页「权限说明」同步补充该权限（模拟器 API 36 实测复测通过）。

### 文档

- TODO 记录模拟器实测结果（安装启动、首页渲染、搜索、排序、设置与深浅色、长按面板、应用信息、卸载确认框、点击启动、HOME 角色切换与恢复、崩溃检查、清理）与未验证清单。

## [0.1.0] - 2026-12-28

首个 MVP 版本。

### 新增

- **首页桌面**：时钟头部（时间 + 中文日期）、顶部实时搜索框、排序分段控件（最近 / 频率 / 名称）、自适应列数应用网格、半透明大圆角底部常用栏。
- **应用管理**：`QUERY_ALL_PACKAGES` 查询已安装可启动应用；点击图标启动；长按弹出操作面板，支持「打开应用 / 应用信息 / 固定或移出底栏 / 卸载」。
- **排序与使用记录**：本地记录每个应用的启动次数与最近启动时间，支持最近使用、使用频率、名称三种排序，名称排序使用中文 Collator。
- **底栏**：首次进入按电话 / 短信 / 浏览器 / 相机 / 设置优先级自动挑选（最多 4 个），支持手动固定/移除，上限 5 个；卸载应用后自动清理失效项。
- **设置页**：网格列数（4–6）、图标大小（小 / 中 / 大）、默认排序、深色模式（跟随系统 / 浅色 / 深色）、5 套渐变背景、底栏说明、关于（名称 / 版本 / 包名）、隐私说明、权限说明。
- **主题与动效**：浅色 / 深色主题与 5 套渐变背景（浅深各一套配色）；图标入场错峰淡入上移 + 弹性放大、按压回缩 + 水波纹、底栏按压回缩、网格重排动画、设置页水平滑入滑出、分段控件与状态栏图标颜色过渡。
- **HOME 角色**：`MainActivity` 声明 `MAIN` + `HOME` + `DEFAULT`（并保留 `LAUNCHER`），`singleTask` / `stateNotNeeded` / `clearTaskOnLaunch` / `excludeFromRecents`，`configChanges` 覆盖 `uiMode` 以便深浅色切换不重建。
- **存储**：版本化纯文本编解码（`launcher-settings|1` / `launcher-usage|1`），缺失/未知/越界字段回退默认，损坏负载整体回退；全部保存在本机 `SharedPreferences`。
- **占位图标**：自绘自适应图标（渐变背景 + 矢量前景）。
- **工程与测试**：Kotlin 2.4.21 / AGP 9.4.1 / Gradle 9.8.2 / Compose Foundation 1.7.8 / Material3 1.4.0；`zenkit-common` 通过 `includeBuild` 引用；37 个 JVM 单测覆盖排序过滤、底栏挑选、设置收敛、编解码、存储与 ViewModel 状态机。
- **文档**：README、CHANGELOG、TODO、Apache-2.0 LICENSE。

### 说明

- 未申请 `INTERNET` 等任何联网权限；仅申请 `QUERY_ALL_PACKAGES`。
- 参考开源实现（Fossify Launcher / AOSP Launcher3 / Lawnchair / KISS）仅作思路借鉴，未复制代码。
