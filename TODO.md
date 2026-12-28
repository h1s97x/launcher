# TODO

## 0.1.0 交付核对

### 已完成并验证（JVM 单测 + 构建）

- [x] `:app:testDebugUnitTest` 全绿（37 个用例，0 失败 / 0 跳过）
- [x] `:app:assembleDebug` 产出 `app/build/outputs/apk/debug/app-debug.apk`
- [x] `aapt2 dump badging` 复核：package=`com.zenkit.launcher`、versionName=`0.1.0`、仅 `QUERY_ALL_PACKAGES` 权限、无 `INTERNET`、launchable-activity=`com.zenkit.launcher.MainActivity`
- [x] `aapt2 dump xmltree` 复核：`HOME` + `DEFAULT` 意图过滤器、`singleTask` / `stateNotNeeded` / `clearTaskOnLaunch` / `excludeFromRecents` 均已写入清单

### 模拟器实测

（完成后在本节记录：安装启动、首页渲染、搜索、排序、设置项、深浅色切换、长按面板、HOME 角色切换与恢复、崩溃检查）

### 未验证 / 受环境限制

（记录未能覆盖的场景与原因）

## 后续迭代候选

- [ ] 图片壁纸：`ACTION_OPEN_DOCUMENT` 选图并持久化 URI 权限，渐变与图片二选一
- [ ] 多主屏页 + 页面指示器 + 拖拽排序
- [ ] 应用文件夹、应用重命名、隐藏应用
- [ ] 小组件（AppWidgetHost）
- [ ] 图标包（`IconPack` 协议）与自定义图标形状
- [ ] 使用统计切换到可选系统数据源（`PACKAGE_USAGE_STATS` 用户授权），默认仍保持本地统计
- [ ] 备份/恢复设置（本地文件导出，不联网）
- [ ] release 构建与签名配置、基线配置（baseline profile）
- [ ] 模拟器 UI 自动化测试（Compose UI Test / UIAutomator）
