# 架构评审（2026-12-10）

> **2026-12-11 更新**：`app` 已改造成纯 Layout 实验台，组件 gallery 与 `SectionRegistry` 已移除；
> 下文关于 sections / 注册表的描述属于改造前的状态，保留作为演进记录。

> 范围：`app/` 全部源码（1,150 行 Kotlin）、构建脚本、依赖配置。
> 结论先行：**作为「M3E 组件演示场」是合格的，作为「长期维护的项目」还不够**——
> 主要缺三样：可扩展的目录结构、可回归的测试/CI、可升级的依赖与版本管理。

## 1. 现状（2026-12-10 组件库化后）

| 项 | 值 |
|---|---|
| 模块 | `:m3e-core`（主题/token）、`:m3e-components`（组件）、`:app`（示例） |
| 依赖方向 | `app → m3e-components → m3e-core`，单向无环 |
| 包名 | `io.github.huawenda.m3e.core` / `.components` / `.sample` |
| Maven 坐标 | `com.github.huawenda.m3e-playground:m3e-core` / `:m3e-components`（JitPack） |
| 源码 | 库 2 个文件 + 示例 12 个文件，约 1,150 行 |
| 结构 | 示例 `ui` 分四层：壳 / registry / sections（common 已下沉到库） |
| 分层 | `MainActivity` → `PlaygroundApp`（自适应壳）→ 5 个 `*Section()` + `GalleryScreen` 的内联卡片 |
| 状态 | 全部 `remember { mutableStateOf }`，无 `ViewModel`（演示项目刻意不引入状态容器） |
| 文案 | 72 处中文硬编码在 Kotlin 里，无 `strings.xml` 抽取 |
| 依赖 | 4 个直接依赖，无 version catalog，无 BOM |
| 测试 | `app/src/test` 有 JVM 单元测试（注册表约束 4 条） |
| CI | `.github/workflows/android.yml`：assembleDebug + testDebugUnitTest + lintDebug |
| 构建 | AGP 9.1 / Gradle 9.3.1 / Kotlin 2.2.0（AGP 内置）/ compileSdk 37 |
| 体积 | debug APK 约 12.7 MB |

## 2. 问题清单（按修复优先级）

### P0 —— 会影响长期维护或上架

| # | 问题 | 具体表现 | 建议 |
|---|---|---|---|
| 1 | ~~versionCode 用时间戳~~ **已修** | 改为 `1000 + git 提交数`，支持 `-PversionCode` 覆盖 | 迁移时版本号变小，需 `adb install -r -d` 或先卸载 |
| 2 | ~~零测试~~ **部分已修** | 已加 JVM 单元测试（注册表唯一性 / 命名 / 首项）；渲染层仍无回归 | 下一步上 Roborazzi 截图测试 |
| 3 | ~~无 CI~~ **已加** | `.github/workflows/android.yml` | 首次 push 后确认 runner 是否自带 platform 37；工作流里已显式 `sdkmanager --install` |

### P1 —— 会让代码越写越乱

| # | 问题 | 具体表现 | 建议 |
|---|---|---|---|
| 4 | 版本号散落在 build 脚本 | AGP / Kotlin / Compose 版本写死在两个 `build.gradle.kts` | 引入 `gradle/libs.versions.toml`（version catalog），升级只改一处 |
| 5 | ~~目录按叙事顺序划分~~ **已修** | 拆为壳 / common / registry / sections 四层 | — |
| 6 | ~~手写 item 串联~~ **已修** | `SectionRegistry.sections` 驱动 LazyColumn，新增区块不改壳 | — |
| 7 | 文案硬编码 | 仍有约 70 处中文字面量（含注册表里的标题与说明） | 抽到 `res/values/strings.xml`，Kotlin 里用 `stringResource` |
| 8 | 无状态提升 | 计数、开关状态散在各 Section 内 | 演示项目可接受；若要加「重置演示状态」「深浅色切换」等全局操作，就需要 `ViewModel` + `UiState` |

### P2 —— 打磨项

| # | 问题 | 建议 |
|---|---|---|
| 9 | 主题只用默认 shape（5 档），未展示 M3E 的 8 档 | 自定义 `Shapes`，把 `largeIncreased` / `extraLargeIncreased` / `extraExtraLarge` 赋上值 |
| 10 | 无动态取色（`dynamicLightColorScheme`） | 加一个开关对比 `expressiveLightColorScheme()` 与 dynamic |
| 11 | 无 lint / ktlint / detekt | 至少开 `lint { warningsAsErrors = false; abortOnError = true }` |
| 12 | 依赖靠传递解析 | 显式声明 Compose 版本或引入 BOM，避免升级时版本错配 |
| 13 | ~~未忽略 `.workbuddy/cache` 类临时物~~ **已解决** | skill 已迁到 `skills/m3e/`，仓库里不再有 agent 私有目录 | — |

## 3. 演进进度

| 步骤 | 状态 |
|---|---|
| 1. 结构拆分 + SectionRegistry | 已完成（2026-12-10） |
| 2. 组件 API 化（toggle 组 / chip 行 / 设置行） | 已完成（2026-12-10，3 个组件 + 5 条纯函数测试） |
| 3. version catalog + 显式 Compose 版本 | 待做 |
| 4. 消费方验证（consumer-check）+ CI | 已完成（2026-12-10）：独立工程只依赖 JitPack 产物，tag 触发 |
| 5. 截图测试（Roborazzi） | 待做 |
| 6. 文案抽取、深浅色开关、动态取色 | 待做 |
| 7. Navigation 3：一个组件一个详情页 | 待做 |

## 3.1 组件库化的取舍（Stage 1 已完成）

| 决定 | 理由 |
|---|---|
| 库用 `api(...)` 依赖 Compose | 宿主的 `@Composable` 会直接接触 `Modifier`、`Color` 等类型，用 `implementation` 会让宿主编译失败 |
| 不复用 `:app` 里的 sections | `sections/*` 是演示（固定文案、固定状态），不属于库的 API 面 |
| 库导出 `M3EContentCard` / `M3ESectionHeader` / `M3ESectionGroup` | 它们本身就是「目录式布局」的通用件，宿主可复用 |
| 主题放 `m3e-core` 并注入 `MotionScheme.expressive()` | 用普通 `MaterialTheme` 会丢掉 M3E 的 morph 动效 |
| 坐标用 `com.github.huawenda.m3e-playground` | JitPack 的坐标由 GitHub 用户与仓库名决定，与 `namespace` 无关 |

仍待做：`binary-compatibility-validator`、Roborazzi 截图测试、组件覆盖更多（sheet / toolbar / 列表项）。

## 4. 与 skill 的关系

`skills/m3e/` 是本项目自带的技能（1.4 MB / 61 个文件），随仓库提交，**不依赖任何 agent 的私有目录**；
根目录 `AGENTS.md` 是各 agent 的统一入口。约定：

- 本项目内的改动直接改 `skills/m3e/`，没有第二份副本需要同步；
- 拿到上游新版本时整体覆盖后提交，diff 里能看到具体变化；
- skill 的事实基准是官方快照 `2026-12-08_15-50-10`，核对记录见
  `skills/m3e/references/AUDIT-2026-12-08.md`。
