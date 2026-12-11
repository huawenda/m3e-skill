# AI 写 M3E 代码的参照说明

> 这份文件是给 AI 的操作手册，不是项目介绍。目标是让「AI 写的 Compose 界面」有统一标准，
> 而不是每次自由发挥。

## 0. 一句话原则

**不确定就查，不要凭记忆补 API。** 这个仓库存在的意义就是「有地方可查」。

## 1. 检索顺序（按成本从低到高）

| 顺序 | 查什么 | 位置 | 什么时候用 |
|---|---|---|---|
| 1 | 组件是否还推荐、尺寸多少 | `skills/m3e/references/components-catalog.md` | 每次选组件前 |
| 2 | 该组件的完整实现规格 | `references/recipes/<组件>.md` | 写具体组件时 |
| 3 | API 签名与坑 | `references/m3e-api-signatures.md` | 编译报错、参数不确定时 |
| 4 | 主题 / 颜色 / 高程规则 | `references/design-tokens.md` | 涉及颜色、surfaceTint、高程时 |
| 5 | 官方原文 | `docs/official/latest/md/<slug>.md` | 前四步都没答案，或要引用原话 |
| 6 | 可运行示例 | `app/.../ui/sections/*.kt` | 想知道「正确写法长什么样」 |
| 7 | 布局自查 | `docs/LAYOUT-CHECKLIST.md` | 写完一屏、提交前逐条过 | |

## 2. 必读的三条硬规则

1. **状态外提**：组件不持有选中态。`selectedIds` 进、`onSelectionChange` 出。
   写 `var x by remember { mutableStateOf(...) }` 放在库组件**外部**。
2. **`Modifier` 必传**：自定义 Composable 的第一个可选参数必须是 `modifier: Modifier = Modifier`，
   并把它交给最外层容器。
3. **文案外部化**：不要在自己的组件里写死中文/英文文案，用参数传入。

## 3. 错误黑名单（都是真实踩过的）

| ❌ 不要写 | ✅ 应该写 | 依据 |
|---|---|---|
| `AssistChip` / `SuggestionChip` | `Button` + `ButtonDefaults.ExtraSmallContainerHeight`（32dp） | 官方：两种 chip 已停推，改用 extra-small button |
| `SmallFloatingActionButton`（40dp） | `FloatingActionButton`（56dp）或 `MediumFloatingActionButton`（80dp） | 官方：small FAB 停推 |
| 用 `containerColor` 伪造 FAB 的 tonal / surface 变体 | 按尺寸选 FAB（56 / 80 / 96） | 官方：FAB variants are based on size, not color |
| `SegmentedButton` | `ButtonGroup` / connected button group | 官方：segmented button 停推 |
| `NavigationDrawer` | `WideNavigationRail`（expanded） | 官方：drawer 停推，用 expanded rail |
| `Modifier.surfaceTint` / 手写 tint 叠色 | `tonalElevation` 或 `surfaceContainer*` 色角色 | 官方：surface tint color 已废弃 |
| `AppBarWithSearch(state, inputField) { 结果列表 }` | 结果放 `Expanded*SearchBar` 或页面正文 | 第 3 个位置参数是 `SearchBarScrollBehavior?`，无 content slot |
| `Icons.Filled.GridView`（在 app 里） | 只用 `material-icons-core` 里的图标，或显式加 extended 依赖 | extended 图标集约 10 MB，会进宿主 APK |
| 小按钮 `contentPadding` 24dp | 16dp | 官方：24dp 已停推 |
| `Text("...")` 里塞业务文案 | `stringResource(R.string.x)` | 库资源 id 是动态分配的 |

## 4. 写一个区块的标准步骤

以「新增一个 Chip 演示区块」为例：

1. **查状态**：`components-catalog.md` → Chips 一节，确认只剩 `Filter` / `Input`。
2. **查规格**：`recipes/selection.md` §6.4，确认高度 32dp、不要手动拉高。
3. **看示例**：`app/.../sections/InputCards.kt` 里 `M3EFilterChipRow` 的用法。
4. **写代码**：状态放 Section 内（`remember`），组件只接收 `selectedIds` + `onToggle`。
5. **注册**：`SectionRegistry` 加一条 `SectionSpec(key, title, note) { XxxCards() }`。
6. **验证**：`./gradlew assembleDebug`，然后 `adb install -r -d` 装到真机看效果。

## 5. 自检清单（提交前逐条过）

- [ ] 用到的每个组件都在 `components-catalog.md` 里标了 ✅ 或注明例外
- [ ] 没有出现在第 3 节黑名单里的写法
- [ ] 自定义 Composable 都接受 `Modifier`
- [ ] 没有在组件内部 `remember` 业务状态
- [ ] 尺寸用的是 token（`ButtonDefaults.*`、`MaterialTheme.shapes.*`），不是魔法数字
- [ ] 文案没有硬编码在库组件里
- [ ] `./gradlew assembleDebug testDebugUnitTest lintDebug` 三条全绿

## 6. 事实基准

| 项 | 值 |
|---|---|
| 官方文档 | `docs/official/latest/`（108 页，滚动更新；基线见 `docs/official/2026-12-08_15-50-10/index.json`） |
| material3 | 1.5.0 stable |
| skill 核对记录 | `skills/m3e/references/AUDIT-2026-12-08.md` |

规则与官方冲突时，**以 `docs/official/` 的原文为准**，并回头修正 skill。
