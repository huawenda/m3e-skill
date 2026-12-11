package io.github.huawenda.m3e.sample.ui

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.huawenda.m3e.core.theme.M3ETheme
import io.github.huawenda.m3e.sample.ui.lab.LayoutLabCards
import io.github.huawenda.m3e.sample.ui.lab.ScaffoldScreen

/**
 * 应用入口：两屏，用顶部 TabRow 切换。
 *
 * - 实验卡：拆开看 margin / padding / gap 各是几
 * - 页面骨架：合起来看一屏真实组件怎么分空间
 *
 * 两屏都不带自己的导航壳，切换只占一条 TabRow，避免壳本身干扰观察。
 */
@Composable
fun LayoutLabApp() {
    var screen by rememberSaveable { mutableIntStateOf(0) }
    var showStructure by rememberSaveable { mutableStateOf(false) }
    var showSpacing by rememberSaveable { mutableStateOf(true) }

    Scaffold(
        topBar = {
            Column {
                // TabRow 自己要吃状态栏 inset：它不像 TopAppBar 那样自带 windowInsets，
                // 不补这一层就会被状态栏压住
                TabRow(
                    selectedTabIndex = screen,
                    modifier = Modifier.statusBarsPadding(),
                ) {
                    Tab(
                        selected = screen == 0,
                        onClick = { screen = 0 },
                        text = { Text("实验卡") },
                    )
                    Tab(
                        selected = screen == 1,
                        onClick = { screen = 1 },
                        text = { Text("页面骨架") },
                    )
                }
                if (screen == 1) {
                    // 开关放在骨架屏外面：放进被标注的内容里，会把自己的高度也量进去
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterChip(
                            selected = showSpacing,
                            onClick = { showSpacing = !showSpacing },
                            label = { Text("间距标注") },
                        )
                        FilterChip(
                            selected = showStructure,
                            onClick = { showStructure = !showStructure },
                            label = { Text("结构边界") },
                        )
                    }
                }
            }
        },
        // 系统栏 inset 交给各屏自己消费（TabRow / TopAppBar / NavigationBar），
        // 外层不再补一遍，否则底部会多出一条空白
        contentWindowInsets = WindowInsets(0),
    ) { inner ->
        Box(Modifier.fillMaxSize().padding(inner)) {
            when (screen) {
                0 -> LabCardsScreen()
                else -> ScaffoldScreen(
                    showStructure = showStructure,
                    showSpacing = showSpacing,
                )
            }
        }
    }
}

@Composable
private fun LabCardsScreen() {
    LazyColumn(
        modifier = Modifier.fillMaxSize().navigationBarsPadding(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item { LabHeader() }
        item { LayoutLabCards() }
    }
}

@Composable
private fun LabHeader() {
    Column {
        Text("Layout Lab", style = MaterialTheme.typography.displaySmall)
        Spacer(Modifier.height(8.dp))
        Text(
            "把 margin / padding / gap / spacer 画出来：打开标注读数值，关掉标注看观感。",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 900)
@Composable
private fun LabCompactPreview() {
    M3ETheme { LayoutLabApp() }
}

@Preview(showBackground = true, widthDp = 1280, heightDp = 900)
@Composable
private fun LabExpandedPreview() {
    M3ETheme { LayoutLabApp() }
}
