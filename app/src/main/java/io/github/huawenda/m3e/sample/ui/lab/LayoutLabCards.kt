package io.github.huawenda.m3e.sample.ui.lab

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.huawenda.m3e.components.M3EContentCard
import io.github.huawenda.m3e.core.theme.M3ETheme
import kotlin.math.roundToInt

/** 解剖卡用到的固定尺寸，全部取自 layout 规范。 */
private val BarHeight = 64.dp
private val RowHeight = 72.dp
private val RowGap = 8.dp
private val SectionGap = 16.dp
private val PageMargin = 16.dp

private val rowsTop = StatusHeight + BarHeight + SectionGap
private val rowsHeight = RowHeight * 3 + RowGap * 2
private val bottomTop = rowsTop + rowsHeight + SectionGap
private val gestureTop = bottomTop + BarHeight
private val screenHeight = gestureTop + GestureHeight

/**
 * M1：标注层 + 解剖卡。
 *
 * 目的不是演示组件，而是把 margin / padding / gap 这些"负空间"画出来，
 * 让规范里的数值和界面上的位置对上号。
 */
@Composable
fun LayoutLabCards() {
    var showSpacing by rememberSaveable { mutableStateOf(true) }
    var showStructure by rememberSaveable { mutableStateOf(false) }
    var showGrid by rememberSaveable { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        M3EContentCard(
            title = "解剖卡：从窗口边缘开始量",
            description = "套上手机壳：状态栏、应用内容、手势条在同一张图里，打开标注逐段读",
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                FilterChip(
                    selected = showGrid,
                    onClick = { showGrid = !showGrid },
                    label = { Text("8dp 网格") },
                )
            }
            AnatomyView(
                showSpacing = showSpacing,
                showStructure = showStructure,
                showGrid = showGrid,
            )
            if (showGrid) {
                Text(
                    "细线每 8dp，加粗线每 64dp（8×8）。内容边缘都落在线上，" +
                        "说明这一屏是同一套 8dp 刻度搭出来的；落在两线之间，就是混入了非 8 的倍数。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                "从窗口边缘往里数：状态栏 24 → app bar 64 → 内容 → 底部 bar 64 → 手势条 24。" +
                    "两头的系统栏属于 inset，不属于应用内容，页面 margin 从系统栏内侧开始算。",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        MeasurementTable()

        SpacingCompareCard()

        PaneSimulationCard()

        GridCard()

        DensityCard()

        TouchTargetCard()
    }
}

@Composable
private fun AnatomyView(showSpacing: Boolean, showStructure: Boolean, showGrid: Boolean) {
    val colors = MaterialTheme.colorScheme

    // 外层算一次屏幕宽，只用于手机壳下方的尺寸说明
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val screenWidth = minOf(maxWidth, PhoneMaxWidth) - BezelWidth * 2f

        Column(
            Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            PhoneFrame {
                Box(Modifier.fillMaxWidth().height(screenHeight)) {
                        Column(Modifier.fillMaxSize()) {
                            StatusBarRow()

                            // 应用内容：左右 16dp 的 PageMargin 从屏幕边缘算起
                            Column(Modifier.fillMaxWidth().padding(horizontal = PageMargin)) {
                                AnatomyBar("Top app bar")
                                Spacer(Modifier.height(SectionGap))
                                repeat(3) { index ->
                                    AnatomyRow(index + 1)
                                    if (index < 2) Spacer(Modifier.height(RowGap))
                                }
                                Spacer(Modifier.height(SectionGap))
                                AnatomyBar("Navigation bar")
                            }

                            GestureArea()
                        }

                        // 网格压在内容之上：alpha 低，能看清又不糊字
                        if (showGrid) {
                            MeasureGridOverlay(Modifier.matchParentSize())
                        }

                        if (showStructure) {
                            MeasurementOverlay(
                                modifier = Modifier.matchParentSize(),
                                boxes = listOf(
                                    MeasureBox("status bar", top = 0.dp, height = StatusHeight),
                                    MeasureBox("app bar", top = StatusHeight, height = BarHeight, start = PageMargin, end = PageMargin),
                                    MeasureBox("list item 1", top = rowsTop, height = RowHeight, start = PageMargin, end = PageMargin),
                                    MeasureBox("list item 2", top = rowsTop + RowHeight + RowGap, height = RowHeight, start = PageMargin, end = PageMargin),
                                    MeasureBox("list item 3", top = rowsTop + (RowHeight + RowGap) * 2, height = RowHeight, start = PageMargin, end = PageMargin),
                                    MeasureBox("bottom bar", top = bottomTop, height = BarHeight, start = PageMargin, end = PageMargin),
                                    MeasureBox("gesture area", top = gestureTop, height = GestureHeight),
                                ),
                            )
                        }

                        if (showSpacing) {
                            MeasurementOverlay(
                                modifier = Modifier.matchParentSize(),
                                marks = listOf(
                                    // 纵向：右侧一列，从窗口边缘量起
                                    MeasureMark("24", MeasureAxis.Vertical, start = 0.dp, end = StatusHeight, at = screenWidth - 18.dp),
                                    MeasureMark("64", MeasureAxis.Vertical, start = StatusHeight, end = StatusHeight + BarHeight, at = screenWidth - 18.dp),
                                    MeasureMark("16", MeasureAxis.Vertical, start = StatusHeight + BarHeight, end = rowsTop, at = screenWidth - 18.dp),
                                    MeasureMark("72", MeasureAxis.Vertical, start = rowsTop, end = rowsTop + RowHeight, at = screenWidth - 18.dp),
                                    MeasureMark("8", MeasureAxis.Vertical, start = rowsTop + RowHeight, end = rowsTop + RowHeight + RowGap, at = screenWidth - 18.dp),
                                    MeasureMark("64", MeasureAxis.Vertical, start = bottomTop, end = bottomTop + BarHeight, at = screenWidth - 18.dp),
                                    MeasureMark("24", MeasureAxis.Vertical, start = gestureTop, end = screenHeight, at = screenWidth - 18.dp),
                                    // 横向：内容区左右 margin，从屏幕边缘量起
                                    MeasureMark("16", MeasureAxis.Horizontal, start = 0.dp, end = PageMargin, at = rowsTop + RowHeight / 2, side = LabelSide.Right),
                                    MeasureMark("16", MeasureAxis.Horizontal, start = screenWidth - PageMargin, end = screenWidth, at = rowsTop + RowHeight / 2, side = LabelSide.Left),
                                ),
                            )
                        }
                    }
                }

            Spacer(Modifier.height(8.dp))
            Text(
                "窗口 ${screenWidth.value.roundToInt()} × ${screenHeight.value.toInt()} dp · " +
                    "系统栏 2 × ${StatusHeight.value.toInt()} dp",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                color = colors.onSurfaceVariant,
            )
        }
    }
}

/** bar 的示意块：高度固定，用来量 bar 与内容之间的距离。 */
@Composable
private fun AnatomyBar(title: String) {
    Surface(
        modifier = Modifier.fillMaxWidth().height(BarHeight),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall)
        }
    }
}

@Composable
private fun AnatomyRow(index: Int) {
    Surface(
        modifier = Modifier.fillMaxWidth().height(RowHeight),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(24.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape))
            Spacer(Modifier.width(16.dp))
            Column {
                Text("列表项 $index", style = MaterialTheme.typography.bodyLarge)
                Text(
                    "icon 24 · gap 16 · 行高 72",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private data class MeasurementItem(val no: Int, val name: String, val value: String)

private val measurementItems = listOf(
    MeasurementItem(1, "状态栏 inset（模拟）", "24dp"),
    MeasurementItem(2, "Top app bar 高度", "64dp"),
    MeasurementItem(3, "app bar → 首行间距", "16dp"),
    MeasurementItem(4, "列表项左右内边距", "16dp"),
    MeasurementItem(5, "列表项之间", "8dp"),
    MeasurementItem(6, "列表项高度", "72dp"),
    MeasurementItem(7, "icon → 文字", "16dp"),
    MeasurementItem(8, "内容区左右 margin", "16dp"),
    MeasurementItem(9, "Navigation bar 高度", "64dp"),
    MeasurementItem(10, "手势条 inset（模拟）", "24dp"),
    MeasurementItem(11, "触控目标下限", "48×48dp"),
    MeasurementItem(12, "卡片 / 列表项圆角", "12dp"),
    MeasurementItem(13, "窗口高 = 系统栏 + 内容", "48 + 392"),
)

@Composable
private fun MeasurementTable() {
    M3EContentCard(
        title = "这张卡里能量到的 13 个值",
        description = "对照解剖卡看：哪一条是 margin，哪一条是 padding，哪一条是 inset",
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            measurementItems.forEach { item ->
                Row(Modifier.fillMaxWidth()) {
                    Text(
                        "${item.no}. ${item.name}",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text(
                        item.value,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 1400)
@Composable
private fun LayoutLabPreview() {
    M3ETheme {
        Column(Modifier.fillMaxSize().padding(20.dp)) {
            LayoutLabCards()
        }
    }
}
