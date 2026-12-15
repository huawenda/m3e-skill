# Layout（布局）— 实现规格

> 基线 **2026-12-08** / `material3` 1.5.0 / `material3.adaptive` 1.3.0
> 数值来源：官方 `breakpoints`、`scaffold`、`grids-spacing`、`spacing`、`canonical-examples`、
> `layout-overview`（快照 `2026-12-08_15-50-10`）。API 名称来源：`compose-api-full.md` 的
> `adaptive/layout`、`adaptive/navigation` 条目；版本门槛见 `version-baseline.md`。
> 布局页的数字**没有** token 文件可查，全部来自规范正文，引用时不要二次估算。

## 0. 名词与替代关系

2026 年 5 月官方把布局层重写了一遍，**三个叫法已经变了**。旧名字还会出现在旧代码和旧文章里：

| 旧叫法 | 现在的叫法 | 注意 |
| --- | --- | --- |
| window size class | **breakpoint** | 只是设计侧改名；Compose API 仍叫 `WindowSizeClass`（未改名） |
| responsive layout | **adaptive design** | responsive 是"缩放同一套布局"，adaptive 是"按设备换布局" |
| layout / layout overview | **layout scaffold** | 页面还在 `/layout-overview`，`/layout` 是空抽屉页 |

布局层只有三个可组合的部件，其余全是这三者的变体：

| 部件 | 作用 | 典型内容 | 状态 |
| --- | --- | --- | --- |
| **Bars** | 框住页面，承载导航 | top app bar、bottom navigation bar | ✅ |
| **Rails** | pane 外围的一圈空间，可浮在 pane 上 | nav rail、toolbar、chat 输入、FAB | ✅ |
| **Panes** | 装内容的容器，**所有内容必须在 pane 里** | 列表、详情、主内容、辅助内容 | ✅ |
| Rulers | 全局对齐线（bar & safety / title / content / margin） | 边距与标题对齐 | ✅ 设计层；🚫 Compose 无对应 API |
| Side sheet 作第三栏 | extra-large 才允许 | 辅助面板 | 🚫 Compose 无 `SideSheet`，要自建 |

术语按这个理解，不要混：**spacer** 是两个 pane 之间的空隙（固定 24dp）；**margin** 是窗口边缘到内容的距离；
**padding** 是元素内部留白；**gap** 是网格/容器内元素之间的距离。

## 1. 断点矩阵

| 断点 | 宽度 | 推荐 pane | 允许 pane | 导航 | 边距 |
| --- | --- | --- | --- | --- | --- |
| Compact | **< 600dp** | 1 | 1 | navigation bar / modal expanded rail（贴边放） | **16dp** |
| Medium | **600–839dp** | 1 | 1 或 2 | 单栏用 rail；双栏用 navigation bar（贴边放） | **24dp** |
| Expanded | **840–1199dp** | 2 | 1 或 2 | collapsed / expanded rail | **24dp** |
| Large | **1200–1599dp** | 2 | 1 或 2 | collapsed / expanded rail | **24dp** |
| Extra-large | **≥1600dp** | 2 | 1、2 或 3 | 倾向 expanded rail | **24dp** |

硬规则：

- **medium 默认单栏**。双栏只用于低信息密度内容（设置页），高密度内容在 medium 上开双栏会降低可用性。
- **expanded 起默认双栏**，但视频、游戏、创作类等信息或视觉密集的内容仍可用单栏——"空间变大"不等于"必须切两栏"。
- **超过 3 个 pane 一律不允许**，extra-large 的第三栏只能是 side sheet。
- 高度断点（compact / medium / expanded）在 Android 上也有，但绝大多数界面纵向可滚动，**很少需要按高度改布局**。
- 不要用 `LocalConfiguration.screenWidthDp` 自己算断点，用 `currentWindowAdaptiveInfoV2()`——折叠屏铰链、
  多窗口、桌面自由窗口下屏幕宽度和窗口宽度不是一回事。

## 2. Pane 规则

### 2.1 数量与组合

| 布局 | pane 数 | 适用断点 | 结构 |
| --- | --- | --- | --- |
| 单栏 | 1 | 任意（推荐 compact / medium） | 一个 flexible pane 铺满 |
| split-pane | 2 | 折叠屏、动态布局 | 两个 flexible pane，spacer **视觉居中** |
| fixed-and-flexible | 2 | expanded / large / extra-large | 一个固定宽 + 一个弹性宽，左右顺序按内容定 |
| 三栏 | 3 | 仅 extra-large | 双栏 + side sheet |

### 2.2 fixed / flexible

- **fixed**：宽度不随可用空间变化，默认 **360dp（expanded）**、**412dp（large / extra-large）**。
- **flexible**：随空间伸缩。
- **每个布局至少要有一个 flexible pane**，全是 fixed 会装不满窗口。
- medium 上如果坚持双栏，**两栏各占 50%，不要自定义宽度**；这时的 navigation 用 bar 而不是 rail，
  否则 rail 会挤占本就不够的宽度。

### 2.3 split-pane 的两个细节

- 有 navigation rail / drawer 时，它**只压缩其中一栏**，另一栏仍保持窗口宽度的 50%。
- 有 navigation bar（或无导航）时，两栏各 50%。

### 2.4 拖柄（drag handle）

- 可调宽度；fixed-and-flexible 里可以**完全折叠/展开固定栏**，等于在单栏和双栏之间切换。
- 拖柄本身也是可点目标：单击 / 双击 / 长按都能切换布局尺寸，触控目标不得小于 48dp。
- 吸附位置：**360dp / 412dp / spacer 居中**。
- 两种持久化语义，别选错：

| 语义 | 行为 | 用在哪 |
| --- | --- | --- |
| persistent | 记住用户拖过的宽度，**跨断点也保持**（折叠后换断点仍折叠） | 大多数可调布局 |
| temporary | 不记忆，重新打开回到默认 | supporting pane 这类很少拖的布局 |

### 2.5 多 pane 的三种呈现

| 呈现 | 形态 | 什么时候用 |
| --- | --- | --- |
| co-planar | 并排，同一平面 | 常驻工具面板必须与主内容并排 |
| floating | 小 pane 浮在大 pane 之上 | 临时任务（dialog），**大屏默认 floating**，scrim 可选 |
| docked | 贴窗口边缘（通常是底部） | bottom sheet 这类附加操作；medium / expanded 可升级为 floating 或 co-planar |

### 2.6 pane 的三条适配策略

| 策略 | 做什么 | 例子 |
| --- | --- | --- |
| show and hide | pane 进出屏幕 | compact 只显示列表，进入详情时切到详情 pane |
| levitate | pane 浮起或停靠 | compact 的 bottom sheet，在大屏变成浮起面板 |
| reflow | pane 重排 | 纵向时 supporting pane 移到主内容下方；横向空间不足时上下堆叠 |

组件层另有三条策略（resizing / showing & hiding / presentation changes），两者不要混：
pane 决定"哪块内容在哪"，组件决定"这个按钮/栏长什么样"。比如 FAB 变大、rail 自动展开，都属于组件层。

### 2.7 跨断点动手前先问五个问题

1. **reveal**：大屏能多露出什么？（折叠的 rail 展开、同时显示列表和详情）
2. **divide**：怎么分栏？（compact/medium 单栏；expanded/large 双栏；xl 可三栏）
3. **resize**：什么该变大？（卡片、图片、字号、边距）
4. **reposition**：什么该换位置？（操作从底部移到 leading edge、加第二列）
5. **swap**：什么该换组件？（bottom bar ↔ rail，collapsed rail ↔ expanded rail）

swap 的约束：**功能必须等价、必须服务于人体工学或功能需求**。不要 button 换 chip，列表项和卡片互换要谨慎。

## 3. 间距

### 3.1 三个类别，优先级是 padding > gap > margin

| 类别 | 定义 | 规则 |
| --- | --- | --- |
| padding | 元素**内部**留白 | 组件内默认用它 |
| gap | 网格/容器内元素**之间** | 简单组件用统一 horizontal / vertical gap；复杂组件按两侧元素命名（如 icon-label gap） |
| margin | 元素**外部**、到父容器或屏幕边缘 | Material 组件内部很少用；只在布局层或超出父容器 padding 时用 |

### 3.2 8dp 刻度

系统间距是线性刻度，**`space100 = 8dp`**，数值 = 8dp × 倍率：

| token | 倍率 | 值 | 典型用途 |
| --- | --- | --- | --- |
| `space050` | 0.5× | 4dp | 图标与文字、紧凑控件内 |
| `space100` | 1× | **8dp** | 基准 |
| `space200` | 2× | 16dp | compact 页面边距、卡片内衬 |
| `space225` | 2.25× | 18dp | 非整数倍率的示例写法 |
| `space300` | 3× | 24dp | 页面边距、pane 间距 |
| `space400` | 4× | 32dp | 区块之间 |
| `space600` | 6× | 48dp | 触控目标下限 |
| `space800` | 8× | 64dp | 大块留白 |
| `space900` | 9× | 72dp | 上限区间 |

嵌套单位另算：2 / 4 / 6 / 10dp（0.25× / 0.5× / 0.75× / 1.25×）。**不要随手写 15dp、22dp**；
需要新值就按倍率命名扩展（如 8×2.25 → `space225 = 18dp`）。

### 3.3 Compose 侧怎么落地

- 官方 spacing 页把 spacing tokens 标为"仅 Jetpack Compose 可用"，但当前 `material3` 1.5.0 的 API 索引里
  **没有 `SpacingTokens` 这类公开对象**（`compose-api-full.md` 无此条目）。别 import 一个不存在的类。
- 实践：数值用 `Dp` 常量 / `Arrangement.spacedBy(8.dp)` / `PaddingValues(16.dp)` 表达；组件内部优先用组件 token
  （`ButtonDefaults.*ContentPadding`、`NavigationBarTokens` 等），不要自造一套间距体系。
- 官方把间距 token 的用途限定在"自定义组件与布局"：替换硬编码值，做自适应或密度时改映射，而不是改每个调用点。
- 字号放大到 200% 时，**间距保持不变**（间距不跟着文字缩放）。

### 3.4 密度

- 默认触控目标 **≥ 48×48dp**，组件密度刻度从 0 开始向负数走（-1、-2、-3），每档通常把上下 padding 或高度减 **4dp**。
- **不要默认给布局上密度**：缩小到 48dp 以下会损害可访问性。密度必须是用户主动开启，且设置入口本身用默认尺寸。
- 容器缩放时**文字大小不变**，组内元素保持居中。
- 密度不随断点或横竖屏自动改变。

- 正文行宽控制在 **40–60 字符**，跨所有断点都要调边距和字号维持它。

## 4. 栅格与标尺

栅格是**度量层**：结构层（§2）回答"内容在哪块"，栅格回答"对齐到哪条线、隔多远"。
顺序固定——先放列，再放 bars / rails，最后放 panes；反过来做，后面所有对齐都要返工。

### 4.1 栅格

1. **列数先于宽度**：断点变大时先增加列数，而不是把同一列拉宽。
2. **列数、列宽、列间距三者一起变**：只改其中一个，其他两个会失配。
3. **同一套刻度**：gutter 与 margin 都取 8dp 系——margin 16（compact）/ 24（其余），
   gutter 从 16 起，不要出现 15、22 这种值。
4. **bars / rails / panes 对齐同一组列**：用同一个 `PaddingValues` 常量，不要各模块各写一份。
5. **栅格是对齐依据，不是视觉框**：不要给每列画描边、背景或分隔线来"展示栅格"。
6. **沉浸式例外**：图片网格可以全宽，同一页的搜索栏仍用宽边距；两种边距并存时必须有明确意图。
7. **列数随内容类型定**：列表/表单用固定列数；纯浏览（feed）可以用 `Adaptive` 让列数随宽度自然增减。
8. **不要用 `Column` 手拼多列**：列宽、gutter、换行都要自己算，`LazyVerticalGrid` 已经处理了。

列数的具体取值：**官方正文没有给完整数值表**，只有示意（compact 4 列、展开的折叠屏 8 列）。
Figma M3 Kit 按 4 / 8 / 12 组织，但这要回 Kit 里核对后再当事实用，不要直接抄 MD2 的旧表。

### 4.2 标尺（rulers）

| ruler | 对齐什么 | Compose 实现 |
| --- | --- | --- |
| bar & safety | 状态栏、手势条等系统 UI | `WindowInsets` / `Scaffold` 的 insets |
| title | 标题文字、图标、app bar 内元素 | 统一的 title 起点 padding |
| content | 首屏大图、标题、主组件 | 主题级内容起点常量 |
| margin | 窗口边缘到内容 | 16dp（compact）/ 24dp（其余） |

- margin ruler 允许微调：窄一点更沉浸，宽一点更松弛；但**整个产品统一一个值**，不要逐页改。
- Compose **没有 ruler API**，四类标尺只能靠"统一常量 + insets"表达，没有别的抽象可套。

### 4.3 落地与验收

```kotlin
// 列 + gutter + 边距，三者同刻度
val margin = if (compact) 16.dp else 24.dp   // space200 / space300
val gutter = 16.dp                           // space200

LazyVerticalGrid(
    columns = GridCells.Fixed(columns),
    contentPadding = PaddingValues(horizontal = margin),
    horizontalArrangement = Arrangement.spacedBy(gutter),
    verticalArrangement = Arrangement.spacedBy(gutter),
)
```

- 多栏页面里，栅格要对齐 pane 的内边缘，而不是窗口边缘——先算 pane，再算 pane 内部的列。
- 验收：Layout Inspector 里左右边距相等、列宽相等、列间距相等，且与 §3 的刻度对得上。

## 5. 三种 canonical 的决策树

官方只给三个模板，先判断关系，再谈分栏：

```
内容是不是「从列表进入某条详情」的父子关系？
├─ 是 ──→ 列表-详情 list-detail
│          compact  : 单栏，列表与详情二选一，详情页有返回
│          medium   : 单栏（推荐）；低密度内容可双栏
│          ≥840dp   : 双栏
└─ 否
   ├─ 次要内容只对主内容有意义（评论、Up next、属性面板）──→ 支撑面板 supporting pane
   │     <840dp : 面板在主内容下方（可用 bottom sheet 承载）
   │     ≥840dp : 面板在侧边，固定 360dp
   ├─ 大量同类条目、以浏览发现为主（新闻、照片、商品）──→ 信息流 feed
   │     compact  : 单列纵向
   │     medium   : 多列，允许不同宽度
   │     expanded+: 列数继续增加，不要只是把卡片拉宽
   └─ 都不是 ──→ 自定义：在 canonical 上叠层（levitate），或自己组合 pane
```

三个模板的关键差异，别用错：

| | 关系 | 次要区位置 | 典型误用 |
| --- | --- | --- | --- |
| list-detail | 父子（选中一条看详情） | 第二栏是"详情"，不是补充 | 双栏时把选中态同时画在详情栏 |
| supporting pane | 主 + 辅（辅只对主有意义） | 窄屏在下，宽屏在侧，固定 360dp | 把父子关系做成 supporting（该用 list-detail） |
| feed | 平级、可无限浏览 | 无 | 在 expanded 上仍单列铺满，卡片拉成横条 |

行为细节（list-detail）：

- 单栏时**返回按钮出现在详情页**；双栏时**选中态只出现在列表栏**。
- 双栏下没有选中项时，详情栏显示占位内容，不要留空白或直接隐藏该栏。
- 双→单切换时通常显示详情；如果产品支持"只选中不进入"（多选），可以留在列表并保留选中态。
  原则是**一致性**：之前从哪个视图切过来，就回到哪个视图。
- 详情切换之间要保存状态（已读/未读、滚动位置）。

supporting pane 的取舍：次要内容只是"顺带看一眼"就用它；需要"选一个看一个"就用 list-detail。

feed 的适配要点：条目按空间 reflow，**顺序由位置决定**；重点条目（大图、头条）用尺寸和位置建立层级，
不是靠颜色。

## 6. 代码

### 6.1 依赖

```kotlin
// 在 Compose BOM 内（1.5.0 线）
implementation("androidx.compose.material3:material3-adaptive-navigation-suite:1.5.0")
// 不在 BOM 内，必须显式声明；细分 artifact 是 adaptive-layout / adaptive-navigation
implementation("androidx.compose.material3.adaptive:adaptive:1.3.0")
```

`NavigationSuiteScaffold` 在 `-navigation-suite`；`ListDetailPaneScaffold` / `SupportingPaneScaffold` 在
`adaptive-layout`；`remember*PaneScaffoldNavigator` 在 `adaptive-navigation`。版本以 `version-baseline.md` 为准。

### 6.2 读断点

```kotlin
val windowSizeClass = currentWindowAdaptiveInfoV2().windowSizeClass
when (windowSizeClass.windowWidthSizeClass) {
    WindowWidthSizeClass.COMPACT -> { /* 1 pane，bar 贴底 */ }
    WindowWidthSizeClass.MEDIUM -> { /* 1 pane（默认），rail 或 bar 贴边 */ }
    else -> { /* EXPANDED 及以上：2 pane，rail */ }
}
```

### 6.3 列表-详情（canonical 模板）

```kotlin
val navigator = rememberListDetailPaneScaffoldNavigator<Long>()
val scope = rememberCoroutineScope()

ListDetailPaneScaffold(
    directive = navigator.scaffoldDirective,   // 由断点/窗口信息算出分区数与间距
    value = navigator.scaffoldValue,
    listPane = {
        AnimatedPane {
            MessageList(onOpen = { id ->
                scope.launch { navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, id) }
            })
        }
    },
    detailPane = {
        AnimatedPane {
            val id = navigator.currentDestination?.contentKey
            if (id == null) EmptyDetail() else MessageDetail(id)
        }
    },
)
```

不要自己算"现在该显示几栏"：`scaffoldValue` 已经按断点和 fold 信息算好了。
若编译器要求 opt-in，补 `@OptIn(ExperimentalMaterial3AdaptiveApi::class)`。

### 6.4 支撑面板

```kotlin
val navigator = rememberSupportingPaneScaffoldNavigator<Long>()

SupportingPaneScaffold(
    directive = navigator.scaffoldDirective,
    value = navigator.scaffoldValue,
    mainPane = { AnimatedPane { CourseContent() } },
    supportingPane = { AnimatedPane { UpNextList() } },
)
```

窄屏时模板会把 supporting pane 放到主内容下方（或按 directive 隐藏，用 bottom sheet 承载）；
宽屏时放侧边。**不要自己写"宽度 < 840dp 就 Column，否则 Row"**，那会绕开折叠屏铰链和拖拽状态。

### 6.5 信息流（feed）

```kotlin
val columns = when (windowSizeClass.windowWidthSizeClass) {
    WindowWidthSizeClass.COMPACT -> 1      // 官方正文：纵向堆叠，条目占满 pane 宽度
    WindowWidthSizeClass.MEDIUM -> 4       // 官方插图口径：平板 4 列
    else -> 4                              // 更大窗口继续加列，不要只把卡片拉宽
}

LazyVerticalGrid(
    columns = GridCells.Fixed(columns),
    contentPadding = PaddingValues(horizontal = 16.dp), // compact；其余断点 24dp
    horizontalArrangement = Arrangement.spacedBy(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
) { items(feedItems) { FeedCard(it) } }
```

### 6.6 导航随断点换组件

```kotlin
NavigationSuiteScaffold(
    navigationSuiteItems = {
        item(selected = ..., onClick = ..., icon = { ... }, label = { Text("Home") })
    },
) { innerPadding -> /* content */ }
```

它按窗口宽度在 bar / rail 之间切换，省掉手写 `when`。手写时按 `navigation.md` §6.1 选组件。

### 6.7 边距与 pane 间距

```kotlin
// 断点相关边距：compact 16，其余 24
val horizontalMargin = if (compact) 16.dp else 24.dp
// pane 之间的 spacer 恒为 24，不要按断点改
val paneSpacer = 24.dp
```

## 7. 淘汰与替代（只列影响布局的）

| 淘汰项 | 替代 | 依据 |
| --- | --- | --- |
| `NavigationDrawer` 三兄弟 | `WideNavigationRail` / `ModalWideNavigationRail` | drawer 停推，改展开式 rail |
| 基线 `NavigationBar` | `ShortNavigationBar` | compact 的底部栏换成短栏 |
| 基线 `NavigationRail` | `WideNavigationRail` | medium 及以上的轨换成宽轨 |
| `BottomAppBar` | docked `HorizontalFloatingToolbar`（更矮） | 底部栏不再推荐 |
| 把 action 全堆在底部 | large 及以上移到 leading / trailing rail | 人体工学 |
| 宽屏单栏铺满 | 双栏或限宽居中 | 行宽超 60 字符 |

## 8. 无障碍

| 项 | 要求 |
| --- | --- |
| 焦点顺序 | co-planar 与 docked pane：按视觉排列顺序；不要按代码声明顺序 |
| modal floating pane | 打开时焦点移入第一个元素，背景不可交互，关闭后焦点归还触发元素 |
| non-modal floating pane | 允许焦点进出，且必须出现在逻辑阅读顺序里 |
| 自动弹出的 floating pane | 关闭后焦点去"下一个最合理的位置"，不是回到原点 |
| 触控目标 | ≥ 48×48dp；开密度也不能低于这个值（视觉元素可以更小） |
| 字号 200% | 布局不截断、间距不变形、关键操作不被挤出屏幕 |
| 可达性 | medium 横屏与展开折叠屏的**上部 25% 难触及**，不要放关键交互；底部边缘同理 |
| RTL | 整个布局镜像：导航在右侧、pane 顺序反转；图表与圆形进度不镜像 |

## 9. 陷阱

1. 把 `WindowSizeClass` 当成"断点"改名后的 API —— 设计侧改名了，**代码 API 没改**。
2. 用 `LocalConfiguration.screenWidthDp` 判断点 —— 多窗口/折叠屏下与窗口宽度不一致。
3. medium 上开双栏放高密度内容 —— 官方明确说会降低可用性；且双栏必须各 50%，不能自定义宽度。
4. 两个 pane 都设 fixed —— 布局装不满，必须留至少一个 flexible。
5. 把"空间变大"等同于"内容变大" —— expanded 应该多露内容或加栏，不是把卡片拉成横条。
6. 给 supporting pane 用 persistent 拖拽记忆 —— 它默认是 temporary，重开要回默认布局。
7. 自己写 `if (width < 840.dp) Column else Row` —— 绕开了铰链、拖柄、spacer 与返回处理。
8. 把 side sheet 当通用第三栏 —— 只有 extra-large 允许，且 Compose 没有 `SideSheet` API。
9. 在 floating pane 上省掉焦点管理 —— modal 与 non-modal 的焦点规则不同，读屏会直接读穿背景。
10. 密度默认开启 —— 目标缩到 48dp 以下，可访问性直接不达标。
11. 用 `margin` 做组件内间距 —— 组件内应该用 padding / gap，margin 只用于布局层。
12. 间距随手写 15dp / 22dp —— 破坏 8dp 刻度，跨组件对齐会飘。

## 10. 与其他文件的关系

- 断点判断的导航选型：`navigation.md` §6
- top app bar / bottom bar 的形态：`app-bars.md`
- rail 上放 FAB、toolbar：`fabs.md`、`app-bars.md`
- bottom sheet 作 docked pane：`containers.md`
- RTL、手势、无障碍基线：`foundations.md`
- 间距 token 的背景：`design-tokens.md` §6.1
- 写完一屏逐条自查：`references/layout-checklist.md`
