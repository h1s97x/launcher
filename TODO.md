# TODO

## 纯代码功能补充（已完成并验证）

- [x] 应用重命名与隐藏：长按重命名/隐藏、设置「应用管理」取消隐藏、编解码 v4（兼容 v1–v3）
- [x] 自定义图标形状：圆角 / 圆形 / 超椭圆 / 方形，编解码 v5（兼容 v1–v4）
- [x] 本地备份与恢复：`launcher-backup|1` 文本格式（内嵌设置与使用统计），系统文件选择器导出 / 导入
- [x] 可选系统使用统计：`UsageStatsRepository` 读取最近 30 天事件，`PACKAGE_USAGE_STATS` 未授权自动回退本地统计，编解码 v6（兼容 v1–v5）
- [x] 图标包支持：ADW 协议（`org.adw.launcher.THEMES`）`appfilter` 组件 / 包级映射，清单 `<queries>` 声明，编解码 v7（兼容 v1–v6）
- [x] 应用文件夹：创建 / 移入 / 移出 / 解散、桌面 2×2 预览方块、文件夹面板与选择对话框、搜索展平、隐藏与卸载收敛、编解码 v8（兼容 v1–v7）
- [x] 验证结果：`:app:testDebugUnitTest` 全绿（81 个用例，0 失败 / 0 错误 / 0 跳过）；`:app:assembleDebug` 成功产出 `app/build/outputs/apk/debug/app-debug.apk`（11,246,427 字节，sha256 `e1647596c9e20a5cdec3eb440e91461a85f898eab0cd3fca32540b07e6a3215b`）
- 以上新功能仅通过 JVM 单测与构建验证，尚未在真机 / 模拟器上实测交互与渲染（本机按约定不开模拟器）

## 剩余候选与未做原因

- [ ] 多主屏页 + 页面指示器 + 拖拽排序：分页布局与拖拽换位属于手势交互，需真机 / 模拟器目测验证，且拖拽排序与现有「最近 / 频率 / 名称」自动排序的取舍待上机确认，本轮未做
- [ ] 小组件（AppWidgetHost）：依赖真实系统 AppWidgetHost 与宿主生命周期，需真机 / 模拟器验证，本轮未做
- [ ] release 构建与签名配置：需要发布密钥库（keystore）与密码，属于敏感凭据，仓库内不应提供，本轮未做
- [ ] 基线配置（baseline profile）：需要真机 / 模拟器采集启动与交互轨迹，本轮未做
- [ ] 模拟器 UI 自动化测试（Compose UI Test / UIAutomator）：按约定本轮不开模拟器 / 不建 AVD，本轮未做

## ColorOS 风格升级与图片壁纸（未发版）

### 已完成并验证（JVM 单测 + 构建）

- [x] `:app:testDebugUnitTest` 全绿（42 个用例，0 失败 / 0 错误 / 0 跳过；较 0.1.0 新增 5 个：设置编解码 v2 与 v1 兼容、缺字段回退、壁纸 URI 收敛、ViewModel 壁纸持久化与渐变切换清除/读取失败提示）
- [x] `:app:assembleDebug` 产出 `app/build/outputs/apk/debug/app-debug.apk`，10,774,004 字节（约 10.28 MiB），sha256 `75984d2e77f2365b8d55478808dc51167118b017e77457d724755ff77804205b`
- [x] `aapt2 dump badging` 复核：package=`com.zenkit.launcher`、versionCode=`1`、versionName=`0.1.0`、仅 `QUERY_ALL_PACKAGES` / `REQUEST_DELETE_PACKAGES` 与 AndroidX 自动生成的 `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`，无 `INTERNET` 与存储权限
- [x] 设置存储升级为 `launcher-settings|2`（新增 `wallpaperUri`，兼容解码 `launcher-settings|1`），`LauncherSettings.sanitized()` 负责清空空白 URI
- [x] 图片壁纸读取失败回退渐变并提示（`WallpaperLoader` 失败回调 `LauncherMessage.WALLPAPER_FAILED`）

### 本轮改动要点

- ColorOS 风格 v2 视觉与动效：Material 3 配色层次、圆角与等宽数字排版、按压回弹 / 水波纹 / 触感反馈、列表错峰入场、视图切换淡入缩放、页面滑动过渡、空态与加载态、底部提示条与长按面板升级
- 图片壁纸：`ACTION_OPEN_DOCUMENT` 选图并持久化只读 URI 权限，IO 线程解码并限制最长边 2400 像素，与 5 套渐变二选一，深浅色各一套遮罩
- 沿用既有回桌面自动刷新应用列表与底栏清理逻辑

### 未验证 / 受环境限制（按约定本轮不开模拟器）

- 图片壁纸选择链路（系统文件选择器、持久化 URI 权限、解码裁剪、失败回退提示）、ColorOS 风格动效观感与帧率、深浅色 / 图片壁纸遮罩的实际渲染效果仅通过代码、JVM 单测与构建验证，待统一安排上机实测
- 真机、Android 8–15 低版本、平板 / 横屏 / 折叠屏与大字体、读屏无障碍仍未验证

## 0.1.0 交付核对

### 已完成并验证（JVM 单测 + 构建）

- [x] `:app:testDebugUnitTest` 全绿（37 个用例，0 失败 / 0 跳过）
- [x] `:app:assembleDebug` 产出 `app/build/outputs/apk/debug/app-debug.apk`
- [x] `aapt2 dump badging` 复核：package=`com.zenkit.launcher`、versionName=`0.1.0`、仅 `QUERY_ALL_PACKAGES` 权限、无 `INTERNET`、launchable-activity=`com.zenkit.launcher.MainActivity`
- [x] `aapt2 dump xmltree` 复核：`HOME` + `DEFAULT` 意图过滤器、`singleTask` / `stateNotNeeded` / `clearTaskOnLaunch` / `excludeFromRecents` 均已写入清单

### 模拟器实测

- 环境：主模拟器 Android 16（API 36），1080×2400，420dpi，系统语言 en-US；按规则原子占用 `F:/code/h1s97x/.locks/emulator`（01:03:48 取得，01:18 释放）与构建槽 `build-slot-1`（构建后即释放）。实测 APK：`app/build/outputs/apk/debug/app-debug.apk`，11,065,883 字节，sha256 `5f5d287c4fc0732c51a3675421d7bc667216b37be4866f9ef4d6da6f1f1fac73`（含 4e03522 权限修复）。
- [x] 安装与启动：`adb install -r` 成功；`am start -W -n com.zenkit.launcher/.MainActivity` 后焦点为 `com.zenkit.launcher/.MainActivity`；aapt2 badging 权限仅 `QUERY_ALL_PACKAGES`、`REQUEST_DELETE_PACKAGES` 与 AndroidX 自动生成的 `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`，无 `INTERNET`。
- [x] 首页渲染：时钟 + 中文日期「12月29日 星期二」、搜索框占位「搜索应用」、分段「最近 / 频率 / 名称」、「共 38 个应用」、4 列网格（默认）、真实系统应用图标正常加载、底栏托盘 4 个默认应用（Phone / Messages / Chrome / Camera）。
- [x] 搜索：输入 `set` → 收敛为「共 1 个应用」且仅 Settings；点「清空搜索」→ 恢复占位与「共 38 个应用」。
- [x] 排序：频率模式「设置」居首（本机点击次数最多），其余按名称；名称模式按中文拼音序（设置 / 时钟 / 视频 / 手机管家 / 天气 / 文档 / 文件管理 / 相册 / 相机 …）；最近模式下点击启动「时钟」后回到桌面，「时钟」排到第一行首位。
- [x] 设置页与深浅色：设置页完整渲染「布局与排序（网格列数 4/5/6 列、图标大小 小/中/大、默认排序 最近/频率/名称）」「外观（深色模式 跟随系统/浅色/深色、渐变背景 极光蓝/晚霞橙/薄荷青/幽兰紫/石墨灰）」「底栏」；系统为深色时「跟随系统」首页为深色；切「深色」首页保持深色；切「浅色」+ 选「晚霞橙」+「5 列」+「大」后设置页选中态与首页立即生效（浅色、晚霞橙渐变、5 列、大图标，大图标同时作用于底栏）。
- [x] 长按面板：长按「时钟」（`com.zenkit.clock`）弹出底部面板：应用名、包名、「打开应用 / 应用信息 / 固定到底栏 / 卸载应用」；点「固定到底栏」后面板收起、底栏由 4 个增至 5 个（Phone / Messages / Chrome / Camera / 时钟）；再长按同一图标面板显示「从底栏移除」。
- [x] 应用信息：长按 →「应用信息」→ 焦点 `com.android.settings/.applications.InstalledAppDetails`；返回键回到桌面。
- [x] 卸载确认框：长按 →「卸载应用」→ 焦点 `com.google.android.packageinstaller/.UninstallerActivity`，系统确认框显示「时钟 / Do you want to uninstall this app? / Cancel / OK」（系统 UI 随系统语言 en-US 为英文）；返回取消后焦点回到桌面，`pm path com.zenkit.clock` 仍存在。
  - 首轮实测发现缺少 `REQUEST_DELETE_PACKAGES` 时系统直接结束 UninstallerActivity（logcat：`Uid 10235 does not have android.permission.REQUEST_DELETE_PACKAGES or android.permission.DELETE_PACKAGES`），确认框不出现；已在提交 `4e03522` 修复并重新构建安装复测通过。
- [x] 点击启动：点击「时钟」→ 焦点 `com.zenkit.clock/.MainActivity`。
- [x] HOME 角色：`cmd package set-home-activity com.zenkit.launcher/.MainActivity` 成功，按 HOME 键焦点为 `com.zenkit.launcher/.MainActivity` 且正常渲染桌面；随后已恢复原主屏幕 `com.google.android.apps.nexuslauncher/.NexusLauncherActivity`（`resolve-activity` 与 HOME 键焦点复核）。
- [x] 崩溃检查：`logcat -d -s AndroidRuntime:E` 无本包 FATAL EXCEPTION，全量 logcat 中 FATAL 块提及本包 0 条。
- [x] 清理：`pm clear com.zenkit.launcher` 清除实测配置与使用统计，应用保留安装（`pm path` 存在，versionName 0.1.0）。
- 干扰说明：共享模拟器上有其他会话的自动化反复拉起 ZenKit 输入法 / 手机管家 / 时钟等应用抢占前台（日志 `START ... com.zenkit.keyboard` 等），脚本对每次 UI dump 校验顶层节点主包名并重试；频率排序中「设置」计数偏高及部分应用已有使用记录来自这些并发点击，而非脚本主动造数。

### 未验证 / 受环境限制

- 动效观感：入场淡入上移 / 弹性放大、按压回缩、水波纹、设置页滑动切换、网格重排动画仅由代码与静态截图确认，未能目测流畅度与帧率。
- 设置项的其余取值：6 列、图标「小」、渐变背景「薄荷青 / 幽兰紫 / 石墨灰」未逐一在模拟器点选；底栏「从底栏移除」仅确认面板文案出现，未点击移除。
- 图标兜底：所有已装应用均返回了系统图标，「取不到图标 → 主色渐变 + 首字母」分支未在模拟器触发真实样本。
- 真实卸载后的列表刷新与底栏清理：未执行「OK」真正卸载共享模拟器上的应用，仅验证了确认框弹出与取消路径。
- HOME 选择器路径：仅验证 `set-home-activity` 直接切换；未验证未设默认主屏幕时按 Home 弹出系统选择器并「设为始终」的交互。
- 系统语言为 en-US，系统卸载确认框等系统 UI 为英文；未在中文系统语言下截图确认。
- 真机、Android 8–15（minSdk 26 起的低版本）、平板 / 横屏 / 折叠屏、大字体与读屏无障碍未验证。
- 已知小项：Material3 `ModalBottomSheet` 内置的关闭层与拖动手柄无障碍描述为英文（`Close sheet` / `Drag handle`），非本应用文案资源。

## 图标

- [x] 已接入 ZenKit v2 图标包 `launcher` 正式图标（鸢尾紫 #6A4FD0，3×3 白色圆角应用格）：432×432 自适应前景 / 背景 PNG（`mipmap-xxxhdpi`）+ 五档密度传统 `ic_launcher.png` / `ic_launcher_round.png` 兜底 + `mipmap-anydpi-v26` 自适应配置，移除原有自绘占位矢量 drawable。图标包未提供 monochrome 单色层，未接入 API 33+ 主题图标。

## 后续迭代候选

- [x] 图片壁纸：`ACTION_OPEN_DOCUMENT` 选图并持久化 URI 权限，渐变与图片二选一（本轮已完成，待上机实测）
- [ ] 多主屏页 + 页面指示器 + 拖拽排序（需真机 / 模拟器验证手势交互）
- [x] 应用文件夹（本轮已完成，JVM 单测与构建通过，待上机实测）
- [x] 应用重命名、隐藏应用（已完成并验证）
- [ ] 小组件（AppWidgetHost，需真机 / 模拟器验证）
- [x] 图标包（`IconPack` 协议）与自定义图标形状（已完成并验证）
- [x] 使用统计切换到可选系统数据源（`PACKAGE_USAGE_STATS` 用户授权），默认仍保持本地统计（已完成并验证）
- [x] 备份/恢复设置（本地文件导出，不联网）（已完成并验证）
- [ ] release 构建与签名配置、基线配置（baseline profile）（需密钥库与真机 / 模拟器采集）
- [ ] 模拟器 UI 自动化测试（Compose UI Test / UIAutomator）（本轮不开模拟器）
