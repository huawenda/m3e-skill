package io.github.huawenda.m3e.sample.ui.lab

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffold
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass
import io.github.huawenda.m3e.core.theme.M3ETheme
import kotlinx.coroutines.launch

/**
 * 页面骨架屏：用真实组件搭一屏，专门看整体 layout。
 *
 * 和"实验卡"的分工：
 * - 实验卡是拆开看：margin / padding / gap 各是几
 * - 这一屏是合起来看：app bar、内容、FAB、底部导航在同一屏里怎么分空间
 *
 * 内容区用真实的 `ListDetailPaneScaffold`：宽度够就左右两栏，不够就只显示 List，
 * 点卡片再进 Detail。断点判定来自 `currentWindowAdaptiveInfoV2()`，不是自己写的 if。
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun ScaffoldScreen(showStructure: Boolean, showSpacing: Boolean) {
    var navIndex by rememberSaveable { mutableIntStateOf(0) }
    var filterIndex by rememberSaveable { mutableIntStateOf(0) }
    val probe = rememberProbeState()
    val navigator = rememberListDetailPaneScaffoldNavigator<Int>()
    val scope = rememberCoroutineScope()

    val windowSizeClass = currentWindowAdaptiveInfoV2().windowSizeClass
    val detailExpanded = navigator.scaffoldValue[ListDetailPaneScaffoldRole.Detail] ==
        PaneAdaptedValue.Expanded

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("收件箱") },
                // 这一屏在 TabRow 下面，状态栏已经由外层消费，
                // 再补一遍 inset 会在 app bar 上方多出一条空白
                windowInsets = WindowInsets(0),
                modifier = Modifier.probe(probe, "topBar"),
                actions = {
                    if (navigator.canNavigateBack()) {
                        TextButton(onClick = { scope.launch { navigator.navigateBack() } }) {
                            Text("返回")
                        }
                    }
                    IconButton(onClick = {}) {
                        Icon(Icons.Default.Search, contentDescription = "搜索")
                    }
                    IconButton(onClick = {}) {
                        Icon(Icons.Default.MoreVert, contentDescription = "更多")
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {},
                modifier = Modifier.probe(probe, "fab"),
            ) {
                Icon(Icons.Default.Add, contentDescription = "新建")
            }
        },
        bottomBar = {
            val items = listOf(
                "首页" to Icons.Default.Home,
                "收藏" to Icons.Default.Favorite,
                "我的" to Icons.Default.Person,
            )
            NavigationBar(Modifier.probe(probe, "bottomBar")) {
                items.forEachIndexed { index, (label, icon) ->
                    NavigationBarItem(
                        selected = navIndex == index,
                        onClick = { navIndex = index },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label) },
                    )
                }
            }
        },
    ) { inner ->
        Box(Modifier.fillMaxSize().padding(inner)) {
            ListDetailPaneScaffold(
                modifier = Modifier.fillMaxSize(),
                directive = navigator.scaffoldDirective,
                value = navigator.scaffoldValue,
                listPane = {
                    AnimatedPane(Modifier.probe(probe, "listPane")) {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 12.dp,
                                bottom = 88.dp,
                            ),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            item {
                                PaneInfoRow(
                                    widthDp = windowSizeClass.windowWidthDpApprox(),
                                    breakpoint = windowBreakpointLabel(windowSizeClass),
                                    paneMode = if (detailExpanded) "双栏 List + Detail" else "单栏 List",
                                    modifier = Modifier.probe(probe, "paneInfo"),
                                )
                            }
                            item { InboxHeader(Modifier.probe(probe, "header")) }
                            item { SearchField(Modifier.probe(probe, "search")) }
                            item {
                                FilterRow(
                                    selected = filterIndex,
                                    onSelect = { filterIndex = it },
                                    modifier = Modifier.probe(probe, "filter"),
                                )
                            }
                            item {
                                MessageCard(
                                    0,
                                    Modifier.probe(probe, "card1"),
                                    onClick = {
                                        scope.launch {
                                            navigator.navigateTo(
                                                ListDetailPaneScaffoldRole.Detail,
                                                0,
                                            )
                                        }
                                    },
                                )
                            }
                            item {
                                MessageCard(
                                    1,
                                    Modifier.probe(probe, "card2"),
                                    onClick = {
                                        scope.launch {
                                            navigator.navigateTo(
                                                ListDetailPaneScaffoldRole.Detail,
                                                1,
                                            )
                                        }
                                    },
                                )
                            }
                            item { SectionList(Modifier.probe(probe, "paneList")) }
                        }
                    }
                },
                detailPane = {
                    AnimatedPane(Modifier.probe(probe, "detailPane")) {
                        DetailPane(
                            index = navigator.currentDestination?.contentKey,
                            onClose = { scope.launch { navigator.navigateBack() } },
                        )
                    }
                },
            )

            PageAnnotationOverlay(
                probe = probe,
                structureOrder = listOf(
                    "topBar", "listPane", "detailPane", "paneInfo", "header", "search",
                    "filter", "card1", "card2", "paneList", "bottomBar",
                ),
                // 量间距只用叶子块：pane 容器会把 topBar → 标题 那段吃掉
                spacingOrder = listOf(
                    "topBar", "paneInfo", "header", "search", "filter",
                    "card1", "card2", "paneList", "bottomBar",
                ),
                // 左右 margin 用整宽块做锚点：标题块只有文字宽，右侧会算出假差距
                marginAnchor = "search",
                labels = mapOf(
                    "topBar" to "Top app bar",
                    "listPane" to "List pane",
                    "detailPane" to "Detail pane",
                    "paneInfo" to "断点信息条",
                    "header" to "标题块",
                    "search" to "搜索框",
                    "filter" to "筛选行",
                    "card1" to "卡片 1",
                    "card2" to "卡片 2",
                    "paneList" to "分组列表",
                    "bottomBar" to "Navigation bar",
                    "fab" to "FAB",
                ),
                showStructure = showStructure,
                showSpacing = showSpacing,
            )
        }
    }
}

/** 顶部一行小字：把当前断点、窗口宽度、pane 形态直接写出来。 */
@Composable
private fun PaneInfoRow(
    widthDp: Int,
    breakpoint: String,
    paneMode: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
    ) {
        Text(
            "$breakpoint · ${widthDp}dp · $paneMode",
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
        )
    }
}

private fun windowBreakpointLabel(size: WindowSizeClass): String = when {
    size.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXTRA_LARGE_LOWER_BOUND) -> "Extra-large"
    size.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_LARGE_LOWER_BOUND) -> "Large"
    size.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND) -> "Expanded"
    size.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND) -> "Medium"
    else -> "Compact"
}

private fun WindowSizeClass.windowWidthDpApprox(): Int = when {
    isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXTRA_LARGE_LOWER_BOUND) -> 1600
    isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_LARGE_LOWER_BOUND) -> 1200
    isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND) -> 840
    isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND) -> 600
    else -> 400
}

/** Detail pane：真实两栏时的右侧内容，单栏时点卡片进来。 */
@Composable
private fun DetailPane(index: Int?, onClose: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            if (index == 0) "设计评审" else "布局走查",
            style = MaterialTheme.typography.headlineSmall,
        )
        Text(
            "产品组 · 12:30",
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
        )
        HorizontalDivider(color = colors.outlineVariant)
        Text(
            "这是 Detail pane 的内容。窗口宽度跨过 840dp 后，它会和 List pane 并排显示，" +
                "中间那条间距由 pane scaffold 的 spacer 提供，不是自己加的 padding。",
            style = MaterialTheme.typography.bodyMedium,
        )
        FilledTonalButton(onClick = onClose) { Text("关闭详情") }
    }
}

@Composable
private fun InboxHeader(modifier: Modifier = Modifier) {
    Column(modifier) {
        Text("今天", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(6.dp))
        Text(
            "3 条未读 · 共 12 条",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SearchField(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth().height(56.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Row(
            Modifier.fillMaxSize().padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Default.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.width(12.dp))
            Text(
                "搜索消息",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun FilterRow(selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("全部", "未读", "星标").forEachIndexed { index, label ->
            FilterChip(
                selected = selected == index,
                onClick = { onSelect(index) },
                label = { Text(label) },
            )
        }
    }
}

@Composable
private fun MessageCard(index: Int, modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    val colors = MaterialTheme.colorScheme
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerHigh),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(40.dp).background(colors.primaryContainer, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Default.Email,
                        contentDescription = null,
                        tint = colors.onPrimaryContainer,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("设计评审", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "产品组 · 12:30",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
                Text(
                    if (index == 0) "未读" else "已读",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (index == 0) colors.primary else colors.onSurfaceVariant,
                )
            }
            Text(
                "布局稿更新了间距：页面 margin 16、卡片间距 16、列表项间距 8，附件在评论里。",
                style = MaterialTheme.typography.bodyMedium,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(onClick = {}) { Text("查看") }
                TextButton(onClick = {}) { Text("稍后") }
            }
        }
    }
}

@Composable
private fun SectionList(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerHigh),
    ) {
        Column {
            SectionRow(Icons.Default.Star, "星标消息", "2 条")
            HorizontalDivider(Modifier.padding(start = 72.dp), color = colors.outlineVariant)
            SectionRow(Icons.Default.Delete, "已删除", "清空")
            HorizontalDivider(Modifier.padding(start = 72.dp), color = colors.outlineVariant)
            SectionRow(Icons.Default.Person, "联系人", "8 位")
        }
    }
}

@Composable
private fun SectionRow(icon: ImageVector, title: String, trailing: String) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(40.dp).background(colors.secondaryContainer, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = colors.onSecondaryContainer,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(Modifier.width(16.dp))
        Text(title, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        Text(
            trailing,
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
        )
        Spacer(Modifier.width(4.dp))
        Icon(
            Icons.Default.KeyboardArrowRight,
            contentDescription = null,
            tint = colors.onSurfaceVariant,
        )
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 900)
@Composable
private fun ScaffoldScreenPreview() {
    M3ETheme { ScaffoldScreen(showStructure = false, showSpacing = true) }
}
