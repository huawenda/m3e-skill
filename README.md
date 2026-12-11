# M3E 参照工程

写 Material 3 Expressive 代码时的**参照系**：一套可被 AI 检索的规则（skill）、一份可 diff 的官方文档快照、
一个可运行可抄的示例 App。

> 这不是一个对外发布的组件库。这里的 `m3e-core` / `m3e-components` 是示例 App 的实现分层，
> 不承诺 API 稳定性，也不发版。

## 三件资产

| 资产 | 职责 | 位置 |
|---|---|---|
| **规则** | 组件选型、尺寸、常见错误，带官方出处与快照日期 | `skills/m3e/references/` |
| **事实** | 官网正文离线快照，可全文检索、可 diff | `docs/official/latest/md/` |
| **参照实现** | 每个组件一段可运行代码，正确写法与反例并列 | `app/src/main/java/.../ui/sections/` |

三者关系：**规则引用事实，示例证明规则**。AI 写代码时先查规则，拿不准再查事实，最后对照示例。

## 怎么用（给 AI 的入口）

见 [`docs/AI-GUIDE.md`](docs/AI-GUIDE.md)：检索顺序、必读文件、常见错误黑名单。

人看的话，最短路径是：

1. `app/` 里找同名 section，看它怎么写的
2. 不确定尺寸/是否停推 → `skills/m3e/references/components-catalog.md`
3. 不确定 API 签名 → `references/m3e-api-signatures.md`
4. 官方原文 → `docs/official/latest/md/<slug>.md`

## 模块结构

```
├── m3e-core/          主题：M3ETheme（expressive 配色 + MotionScheme.expressive）
├── m3e-components/    示例内部组件：ContentCard / SectionGroup / ToggleButtonGroup / FilterChipRow / SettingRow
├── app/               示例 App，按区块演示组件，新增区块只改 SectionRegistry
├── docs/
│   ├── AI-GUIDE.md    给 AI 的操作说明（先读这个）
│   ├── ARCHITECTURE.md 架构与演进记录
│   ├── LAYOUT-CHECKLIST.md 布局自查清单（写完一屏逐条过）
│   └── official/      官网正文快照（md 可检索，json 不入库）
├── tools/sync-docs/   官方文档同步脚本：拉最新快照 + 输出 diff
├── skills/m3e/       规则本体（独立技能目录，不依赖任何 agent 私有目录）
└── AGENTS.md          给任意 agent 的入口（真源路径 + 必读顺序）
```

依赖方向：`app → m3e-components → m3e-core`。

## 版本栈

| 项 | 版本 | 说明 |
|---|---|---|
| `androidx.compose.material3` | **1.5.0** | M3E 稳定线（2026-11-18 转正） |
| AGP | 9.1.0 | 内置 Kotlin 支持：**不要再加** `org.jetbrains.kotlin.android`，否则报 "extension already registered with that name" |
| Gradle | 9.3.1 | AGP 9.1 强制要求 ≥ 9.3.1 |
| Kotlin | 2.2.0（AGP 内置） | 只额外应用 `org.jetbrains.kotlin.plugin.compose` |
| compileSdk / targetSdk | 37（`compileSdkMinor = 0`） | runtime 1.12 要求编译到 API 37；JitPack/CI 上只有 `android-37.0`，故显式声明 minor |
| minSdk | 24 | |

> 版本是绑死的：material3 1.5.0 → compose runtime 1.12 → compileSdk 37 + AGP 9.1。
> 降到 compileSdk 36 / AGP 8.x 就得把 material3 降到 1.4.0，`WideNavigationRail`、`ButtonGroup`、
> `SplitButtonLayout`、`ShortNavigationBar` 全部没有。

## 运行

```bash
export ANDROID_HOME="$LOCALAPPDATA/Android/Sdk"
./gradlew assembleDebug          # app/build/outputs/apk/debug/app-debug.apk
./gradlew testDebugUnitTest      # 注册表约束 + 选中逻辑纯函数
./gradlew lintDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

> **版本号**：`versionCode = 1000 + git 提交数`，可用 `-PversionCode=2001` 覆盖。
> 从旧时间戳版本号迁回时需 `adb install -r -d`（允许降级）或先卸载。

## 目录结构（app）

```
app/src/main/java/io/github/huawenda/m3e/sample/
├── MainActivity.kt              enableEdgeToEdge + setContent
└── ui/
    ├── PlaygroundApp.kt         壳：宽度断点、导航栏、LazyColumn 入口
    ├── registry/SectionRegistry.kt  区块注册表（新增区块只改这里）
    └── sections/                一个区块一个文件
        ├── CoreShowcaseCards.kt   按钮组、分离按钮、形状刻度、加载
        ├── ButtonsCards.kt        toggle 组、icon button、FAB
        ├── InputCards.kt          chips、开关、滑块、文本框
        ├── SearchCards.kt         SearchBar
        ├── ProgressCards.kt       loading / wavy
        ├── ListsCards.kt          divider、badge、列表项
        ├── OverlaysCards.kt       FAB 菜单、对话框、下拉、Snackbar
        └── NavigationCards.kt     Tabs、app bar、tooltip、toolbar
```

新增区块：`sections/` 写 `XxxCards()` + `SectionRegistry` 加一条 `SectionSpec(key, title, note) { XxxCards() }`。

## 维护节奏

| 触发 | 动作 |
|---|---|
| 官方文档更新 | `python tools/sync-docs/sync.py` → 看 `diff.md` → 只更新变化的页面并同步 skill 口径 |
| material3 升版 | 核对 Experimental 是否转正、API 签名是否变，更新 `references/version-baseline.md` |
| 发现 AI 写错 | 加进 `docs/AI-GUIDE.md` 黑名单 + 在示例里补一条反例 |

## 可选：跨项目复用

真要复用这几个组件，可以本地安装（不对外发布）：

```bash
./gradlew :m3e-core:publishToMavenLocal :m3e-components:publishToMavenLocal
# 消费方：repositories { mavenLocal() }
# implementation("com.github.huawenda:m3e-core:0.1.0")
```
