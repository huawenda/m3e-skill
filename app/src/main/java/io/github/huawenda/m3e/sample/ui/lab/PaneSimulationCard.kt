package io.github.huawenda.m3e.sample.ui.lab

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.huawenda.m3e.components.M3EContentCard
import io.github.huawenda.m3e.core.theme.M3ETheme
import kotlin.math.roundToInt

/** 断点边界值：停在两侧各看一眼，就能看到"一步之隔"的差别。 */
private val BoundaryStops = listOf(599, 600, 839, 840, 1199, 1200, 1600)

private fun breakpointName(widthDp: Int): String = when {
    widthDp < 600 -> "Compact"
    widthDp < 840 -> "Medium"
    widthDp < 1200 -> "Expanded"
    widthDp < 1600 -> "Large"
    else -> "Extra-large"
}

/**
 * M2-③：pane 卡。
 *
 * 一个假窗口，逻辑宽度由滑块控制（260–1600dp）。
 * 窗口按比例缩放后绘制，标签始终是逻辑 dp——不是为了还原像素，而是为了看清：
 * 跨断点时 rail、pane 数、spacer 是"一起"变的。
 */
@Composable
fun PaneSimulationCard() {
    var windowDp by rememberSaveable { mutableIntStateOf(840) }
    var showLabels by rememberSaveable { mutableStateOf(true) }

    M3EContentCard(
        title = "pane 卡：跨断点看结构变化",
        description = "滑到 839 和 840 各停一下：栏数、rail、spacer 是一起变的，这才是断点",
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "$windowDp dp · ${breakpointName(windowDp)}",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleSmall.copy(fontFamily = FontFamily.Monospace),
            )
            FilterChip(
                selected = showLabels,
                onClick = { showLabels = !showLabels },
                label = { Text("标注") },
            )
        }

        Slider(
            value = windowDp.toFloat(),
            onValueChange = { windowDp = it.roundToInt() },
            valueRange = 260f..1600f,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            BoundaryStops.take(3).forEach { stop ->
                BoundaryChip(stop, windowDp) { windowDp = it }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            BoundaryStops.drop(3).forEach { stop ->
                BoundaryChip(stop, windowDp) { windowDp = it }
            }
        }

        PaneSimulation(
            windowDp = windowDp,
            showLabels = showLabels,
            modifier = Modifier.fillMaxWidth().height(180.dp),
        )

        Text(
            "假窗口做了宽度压缩，只为看清结构；真实数值以文字标签为准。",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun BoundaryChip(stop: Int, current: Int, onSelect: (Int) -> Unit) {
    FilterChip(
        selected = current == stop,
        onClick = { onSelect(stop) },
        label = { Text("$stop") },
    )
}

@Composable
private fun PaneSimulation(windowDp: Int, showLabels: Boolean, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val measurer = rememberTextMeasurer()
    val paneStyle: TextStyle = MaterialTheme.typography.labelSmall.copy(color = colors.onSurface)
    val dimStyle: TextStyle = MaterialTheme.typography.labelSmall.copy(color = colors.onSurfaceVariant)

    Canvas(modifier) {
        // 画布宽度固定代表 1600dp，窗口只占其中一部分：滑块变宽 = 窗口变宽
        val logicalMax = 1600f
        val scale = size.width / logicalMax
        fun px(logicalDp: Float) = logicalDp * scale

        val lineHeight = 15.dp.toPx()
        val textTop = size.height - lineHeight * 2 - 4.dp.toPx()
        val winHeight = textTop - 6.dp.toPx()

        val logicalWidth = windowDp.toFloat()
        val margin = if (windowDp < 600) 16f else 24f
        val railWidth = if (windowDp >= 600) 96f else 0f
        val dualPane = windowDp >= 840
        // 1200dp 起 detail 变成 fixed 360dp，list 吃掉剩余空间
        val fixedPaneWidth = if (windowDp >= 1200) 360f else 0f
        val spacer = if (dualPane) 24f else 0f

        val contentLeft = railWidth + margin
        val available = logicalWidth - margin - contentLeft
        val pane1Width = when {
            fixedPaneWidth > 0f -> available - spacer - fixedPaneWidth
            dualPane -> (available - spacer) / 2f
            else -> available
        }
        val pane2Width = when {
            fixedPaneWidth > 0f -> fixedPaneWidth
            dualPane -> pane1Width
            else -> 0f
        }

        val winWidth = px(logicalWidth).coerceAtMost(size.width)
        val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
        val hairline = 1.dp.toPx()

        // 窗口底色
        drawRect(colors.surfaceContainerLow, Offset(0f, 0f), Size(winWidth, winHeight))
        // rail
        if (railWidth > 0f) {
            drawRect(colors.surfaceContainerHighest, Offset(0f, 0f), Size(px(railWidth), winHeight))
            // 三个小圆点：rail 在压缩映射里只有十几 dp 宽，
            // 只靠底色几乎看不出来，用导航图标示意让它可辨认
            val dotRadius = 2.dp.toPx()
            val dotX = px(railWidth) / 2f
            listOf(0.3f, 0.5f, 0.7f).forEach { ratio ->
                drawCircle(
                    colors.onSurfaceVariant,
                    radius = dotRadius,
                    center = Offset(dotX, winHeight * ratio),
                )
            }
        }

        // pane 区域：上下各留 6dp，示意纵向 margin
        val paneTop = 6.dp.toPx()
        val paneHeight = winHeight - 12.dp.toPx()
        val pane1Left = px(contentLeft)
        drawRect(colors.primaryContainer, Offset(pane1Left, paneTop), Size(px(pane1Width), paneHeight))
        if (dualPane) {
            // 24dp spacer 在压缩映射后只有几个 dp，用半透明强调色填充，
            // 让它成为一条看得见的"缝"，而不是被两侧色块吃掉
            drawRect(
                colors.tertiary.copy(alpha = 0.35f),
                Offset(px(contentLeft + pane1Width), paneTop),
                Size(px(spacer), paneHeight),
            )
            drawRect(
                colors.secondaryContainer,
                Offset(px(contentLeft + pane1Width + spacer), paneTop),
                Size(px(pane2Width), paneHeight),
            )
        }

        // 结构边界：整窗虚线 + rail 右缘虚线
        drawRect(
            colors.tertiary,
            Offset(0f, 0f),
            Size(winWidth, winHeight),
            style = Stroke(hairline, pathEffect = dash),
        )
        if (railWidth > 0f) {
            drawLine(
                colors.tertiary,
                Offset(px(railWidth), 0f),
                Offset(px(railWidth), winHeight),
                hairline,
                pathEffect = dash,
            )
        }

        if (showLabels) {
            fun drawPaneLabel(text: String, left: Float, width: Float) {
                val layout = measurer.measure(text, paneStyle)
                // 栏太窄时放弃写标签，避免压出边界
                if (width < layout.size.width + 6.dp.toPx()) return
                drawText(
                    layout,
                    topLeft = Offset(
                        left + (width - layout.size.width) / 2f,
                        paneTop + (paneHeight - layout.size.height) / 2f,
                    ),
                )
            }

            drawPaneLabel("List", pane1Left, px(pane1Width))
            if (dualPane) {
                drawPaneLabel(
                    "Detail",
                    px(contentLeft + pane1Width + spacer),
                    px(pane2Width),
                )
            }

            // 底部两行文字：先结构，再尺寸，不压在窗口上
            val firstLine = if (railWidth > 0f) {
                "rail ${railWidth.toInt()} · margin ${margin.toInt()}"
            } else {
                "无 rail · margin ${margin.toInt()}"
            }
            val secondLine = buildString {
                append("List ${pane1Width.roundToInt()}")
                if (dualPane) {
                    append(" · spacer ${spacer.toInt()} · Detail ${pane2Width.roundToInt()}")
                }
            }
            drawText(measurer.measure(firstLine, dimStyle), topLeft = Offset(0f, textTop))
            drawText(
                measurer.measure(secondLine, dimStyle),
                topLeft = Offset(0f, textTop + lineHeight),
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 412)
@Composable
private fun PaneSimulationPreview() {
    M3ETheme {
        Column(Modifier.fillMaxWidth().padding(20.dp)) {
            PaneSimulationCard()
        }
    }
}
