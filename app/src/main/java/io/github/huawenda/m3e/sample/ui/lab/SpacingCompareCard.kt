package io.github.huawenda.m3e.sample.ui.lab

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.huawenda.m3e.components.M3EContentCard
import io.github.huawenda.m3e.core.theme.M3ETheme

private val CompareItemHeight = 56.dp

/**
 * M2-②：间距对比卡。
 *
 * 两列内容完全相同，只有 margin / padding / gap 的取值不同：
 * 左列是 8dp 系的 16 / 16 / 8，右列是随手值的 15 / 15 / 7。
 *
 * 这张卡是实验台里唯一"故意做错"的一张，目的是让人看到
 * **舒服不是来自数值大小，而是来自同一套刻度**。
 * 每处只差 1dp，单看一处几乎无感，三处叠加节奏就散了。
 */
@Composable
fun SpacingCompareCard() {
    var showValues by rememberSaveable { mutableStateOf(true) }
    var showStructure by rememberSaveable { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme

    M3EContentCard(
        title = "间距对比卡：规范 vs 随手",
        description = "左边 8dp 系，右边每处只差 1dp；关掉数值先看观感，再打开对照",
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = showValues,
                onClick = { showValues = !showValues },
                label = { Text("显示数值") },
            )
            FilterChip(
                selected = showStructure,
                onClick = { showStructure = !showStructure },
                label = { Text("结构边界") },
            )
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CompareColumn(
                label = "规范 · 8dp 系",
                margin = 16,
                pad = 16,
                gap = 8,
                isCounterExample = false,
                showValues = showValues,
                showStructure = showStructure,
                modifier = Modifier.weight(1f),
            )
            CompareColumn(
                label = "反例 · 随手值",
                margin = 15,
                pad = 15,
                gap = 7,
                isCounterExample = true,
                showValues = showValues,
                showStructure = showStructure,
                modifier = Modifier.weight(1f),
            )
        }

        if (showStructure) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                MeasureLegendRow(colors.tertiary, "margin", "列背景边 → 内容区边（四周那一圈）")
                MeasureLegendRow(colors.primary, "padding", "item 边 → item 内的内容边（左右）")
                MeasureLegendRow(colors.inversePrimary, "gap", "item 1 底边 → item 2 顶边")
            }
        }

        Text(
            "差值都 ≤ 1dp，单看一处几乎无感；但 margin、padding、gap 三处一起偏，" +
                "整列元素的左缘和节奏就再也对不齐了。",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun CompareColumn(
    label: String,
    margin: Int,
    pad: Int,
    gap: Int,
    isCounterExample: Boolean,
    showValues: Boolean,
    showStructure: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val accent = if (isCounterExample) colors.error else colors.primary

    Column(modifier) {
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            color = accent,
        )
        Spacer(Modifier.height(6.dp))

        Box(Modifier.fillMaxWidth()) {
            // 用 background 而不是 Surface：Surface 会裁剪子内容，
            // 落在 7/8dp 缝隙里的数值胶囊会被裁掉。
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(colors.surfaceContainerHighest, RoundedCornerShape(12.dp))
                    .padding(margin.dp),
            ) {
                repeat(3) { index ->
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(CompareItemHeight)
                            .background(colors.surfaceContainerLow, RoundedCornerShape(8.dp))
                            .padding(horizontal = pad.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Column {
                            Text("Item ${index + 1}", style = MaterialTheme.typography.bodyMedium)
                            if (showValues) {
                                Text(
                                    "padding $pad",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent,
                                )
                            }
                        }
                    }

                    if (index < 2) {
                        // 缝隙本体就是 gap.dp；数值文字画在缝隙正中，
                        // 允许上下轻微溢出（不占布局高度），这样标注不会改变被测尺寸。
                        Box(
                            Modifier.fillMaxWidth().height(gap.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (showValues) {
                                Text(
                                    "$gap",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent,
                                )
                            }
                        }
                    }
                }
            }

            if (showStructure) {
                val gapDp = gap.dp
                val contentHeight = CompareItemHeight * 3f + gapDp * 2f

                // 先把三块区域本身涂出来：色块的范围 = 术语的范围，
                // 这样不用读数字也知道 margin / padding / gap 各自覆盖哪一段。
                Canvas(Modifier.matchParentSize().clip(RoundedCornerShape(12.dp))) {
                    val m = margin.dp.toPx()
                    val p = pad.dp.toPx()
                    val g = gapDp.toPx()
                    val itemH = CompareItemHeight.toPx()
                    val w = size.width
                    val h = size.height

                    val marginColor = colors.tertiary.copy(alpha = 0.20f)
                    val paddingColor = colors.primary.copy(alpha = 0.26f)
                    // gap 用 inversePrimary：与 primary / tertiary 拉开明度差，
                    // 8dp 的窄条也能一眼分出来
                    val gapColor = colors.inversePrimary.copy(alpha = 0.40f)

                    // margin：列背景边 → 内容区边，四周的一圈
                    drawRect(marginColor, Offset(0f, 0f), Size(w, m))
                    drawRect(marginColor, Offset(0f, h - m), Size(w, m))
                    drawRect(marginColor, Offset(0f, m), Size(m, h - m * 2f))
                    drawRect(marginColor, Offset(w - m, m), Size(m, h - m * 2f))

                    // padding：item 1 的左右边 → item 内内容边（垂直 padding 为 0，不涂）
                    drawRect(paddingColor, Offset(m, m), Size(p, itemH))
                    drawRect(paddingColor, Offset(w - m - p, m), Size(p, itemH))

                    // gap：item 1 底边 → item 2 顶边
                    drawRect(gapColor, Offset(m, m + itemH), Size(w - m * 2f, g))
                }

                MeasurementOverlay(
                    modifier = Modifier.matchParentSize(),
                    boxes = buildList {
                        // 外框 = margin 内侧的内容区
                        add(MeasureBox("", margin.dp, contentHeight, margin.dp, margin.dp))
                        repeat(3) { index ->
                            val itemTop = margin.dp + (CompareItemHeight + gapDp) * index.toFloat()
                            // 内框 = 每个 item 的 padding 内侧
                            add(
                                MeasureBox(
                                    "",
                                    itemTop,
                                    CompareItemHeight,
                                    margin.dp + pad.dp,
                                    margin.dp + pad.dp,
                                ),
                            )
                        }
                    },
                )
            }
        }

        Spacer(Modifier.height(6.dp))
        Text(
            "margin $margin · padding $pad · gap $gap",
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
            color = colors.onSurfaceVariant,
        )
    }
}

@Preview(showBackground = true, widthDp = 412)
@Composable
private fun SpacingComparePreview() {
    M3ETheme {
        Column(Modifier.fillMaxWidth().padding(20.dp)) {
            SpacingCompareCard()
        }
    }
}
