# FocusClock Android（自律钟）— 完整 1:1 双风格分支复刻

基于 [`sleepy177/FocusClock`](https://github.com/sleepy177/FocusClock) 的源码（`ContentView.swift`、`FocusTask.swift`、`FocusActivityAttributes.swift`、`FocusLiveActivityWidget.swift`）进行的完整 Android Jetpack Compose 复刻，通过 Gradle Product Flavors 隔离两套 UI 分支：

| Flavor / 分支 | 风格体系 | 主题与宿主容器 | 组件来源 | 依赖坐标 |
| :--- | :--- | :--- | :--- | :--- |
| `ios` (`feat/ios-glasmio`) | iOS 风格 | `GlasmioTheme` + `GlasmioBackdropHost` | `glasmio-ui` | `io.github.neoruaa.glasmio:glasmio-ui:0.1.8` |
| `coloros` (`feat/coloros-coui`) | ColorOS 风格 | `CouiTheme` + `com.itos.coui.layout.Scaffold` | `coui` | `io.github.itoseo:coui:17.0.3` |

## 全部已实现能力清单

1. **双材质模式切换（原版液态玻璃/磨砂 → 安卓版液态玻璃/流体）**：
   - `SurfaceAppearance.LIQUID_GLASS`（液态玻璃）：实时背景采样、通透折射高光卡片与悬浮栏。
   - `SurfaceAppearance.FLUID`（流体）：多层动态呼吸流体渐变画布（`FocusAdaptiveBackdrop`）与柔和着色表面。
2. **计时器、双滚轮选时与待机时钟**：
   - `ClockMode.COUNTDOWN` / `ClockMode.STOPWATCH` 双模式。
   - `DualDurationWheel`（基于 `LazyColumn` + `SnapFlingBehavior` 实现的 `0..12h` / `0..59m` 惯性滚轮，防 `0:00` 与超过 `12:00`，滚动带触觉反馈）。
   - `StandByClockDigits` 等宽加粗数字滚动动画、二段式「结束」防误触确认、`PostSessionKind`（`Rest(minutes)` / `Recover`）总结卡片。
3. **完整任务看板（`FocusTask` + `TaskBoard`）**：
   - 全字段：`id`、`title`、`category`、`priority`（`low`/`normal`/`high`）、`estimatedMinutes`（`1..720`）、`dueDateMillis`、`isCompleted`、`createdAtMillis`、`mode`、`cognitiveLoad`（`high`/`medium`/`low`/`recovery`）、`colorHex`（6 色板）。
   - 两个分支均包含：Active/Completed 分组与计数、单行互斥左滑删除（`SwipeDeleteRow`）、长按菜单（完成/重开、编辑）、完整编辑弹窗（含双滚轮时长、模式、优先级、认知负荷、6 色板、截止日期开关与选择）。
4. **触觉反馈（`FocusHaptics`）**：
   - 复刻原版 `hapticSelection`、`hapticMedium`、`hapticSuccess`、`hapticWarning`，基于 Android `Vibrator`（API 31+ `VibrationEffect.createPredefined`）。
5. **音效系统（`FocusSoundPlayer`）**：
   - 复刻 `soundEnabled` 与 `soundID`（4 套预设音效：`1007` 柔和铃声、`1005` 清脆提示、`1013` 双音提醒、`1022` 沉稳低音），支持设置页试听与专注结束自动播放。
6. **上岛 / 实时活动（`FocusLiveService`）**：
   - 与 `FocusViewModel` 的开始 / 暂停 / 恢复 / 每秒走时 / 结束 / 中断 **自动联动**。
   - 映射 `FocusActivityAttributes.ContentState` 全部字段，提供通知栏进度条、暂停/继续/结束状态文案与色彩着色。
7. **桌面小组件（`FocusAppWidgetProvider`）**：
   - 完整 AppWidget 实现（`res/xml/focus_widget_info.xml` + `res/layout/widget_focus_clock.xml` + `FocusAppWidgetProvider.kt`），计时状态变更时自动刷新桌面上的任务名、模式、剩余时间与进度条，点击直达应用。
8. **自定义背景图片（最多 8 张）+ 高斯模糊**：
   - 接入 `ActivityResultContracts.PickVisualMedia` 选图，持久化存储至应用私有目录并写入 `savedBgImagesJSON` / `activeBgImageID`，支持 `bgImageBlur`（API 31+ `Modifier.blur`）滑块调节、删除与亮度检测（`bgImageIsDark`）。
9. **洞察统计与单日下钻（`TimelineRoute.Day`）**：
   - 支持日/周/月切换、前后翻页（`statsAnchorEpochDay`）、自定义 Canvas 饼图、单日记录明细页与 `Readiness` 二级路由。
10. **准备度引擎与健康同步适配（`ReadinessEngine` + `HealthConnectAdapter`）**：
    - 基准分 `60.0`，权重：睡眠 `0.45` / 静息心率 `0.25` / HRV `0.15` / 昨日负荷 `0.15`。
    - 提供 `HealthConnectAdapter` 接口封装，支持平滑降级到手动 4 项滑块实时计算。
11. **5 语言完整文案（`zh-Hans` / `en` / `ko` / `ja` / `ru`）** 与 **全部 `zilvzhong.v7.*` / `focusclock.tasks.v1` 持久化键**。

## 本地构建

```bash
# iOS 风格（Glasmio）
./gradlew :app:assembleIosDebug

# ColorOS 风格（COUI-Kit）
./gradlew :app:assembleColorosDebug
```

> 说明：由于当前沙盒环境断网，本包未在本地执行 Gradle 编译与下载；`FocusBuddyLow/Balanced/High.webp` 原图请从原仓库拷贝至 `app/src/main/res/drawable/`。若所用 `Glasmio` / `COUI-Kit` 版本的个别参数名有微调，请在 Android Studio 中按对应版本文档对齐。
