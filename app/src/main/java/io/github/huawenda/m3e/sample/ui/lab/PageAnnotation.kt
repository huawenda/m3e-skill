package io.github.huawenda.m3e.sample.ui.lab

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/**
 * 真实组件的边界记录器。
 *
 * 页面骨架用的是真实组件，高度由内容和 token 决定，没法像实验卡那样写死坐标。
 * 这里在布局阶段抓 [boundsInRoot]，标注层再按这些真实边界画线，
 * 所以量到的值就是组件实际占的位置，不是估的。
 */
class ProbeState internal constructor() {
    internal val regions: SnapshotStateMap<String, Rect> = mutableStateMapOf()
}

@Composable
fun rememberProbeState(): ProbeState = remember { ProbeState() }

/** 给任意组件挂上这个 modifier，它就会出现在标注层里。 */
fun Modifier.probe(state: ProbeState, id: String): Modifier =
    this.onGloballyPositioned { coords -> state.regions[id] = coords.boundsInRoot() }

/**
 * 页面级标注层：结构边界 + 相邻元素的纵向间距 + 左右页边距 + 两栏之间的 spacer。
 *
 * 只能放在被标注内容的同一个 Box 里：它用自身 root 坐标做原点，
 * 把 [ProbeState] 里的绝对坐标换算成本地坐标。
 *
 * [structureOrder] 与 [spacingOrder] 要分开：
 * 结构边界可以把容器（pane）也算进去，但量间距必须用叶子块，
 * 否则 `容器 → 第一个子块` 会算出负数，真实的那段 gap 反而被跳过。
 */
@Composable
fun PageAnnotationOverlay(
    probe: ProbeState,
    structureOrder: List<String>,
    spacingOrder: List<String>,
    labels: Map<String, String>,
    showStructure: Boolean,
    showSpacing: Boolean,
    marginAnchor: String = spacingOrder.firstOrNull().orEmpty(),
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val lineColor = colors.tertiary
    val chipColor = colors.surfaceContainerHighest
    val measurer = rememberTextMeasurer()
    val style: TextStyle = MaterialTheme.typography.labelSmall.copy(color = colors.onSurface)

    var origin by remember { mutableStateOf(Offset.Zero) }
    val regions = probe.regions

    Canvas(
        modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                val topLeft = coords.boundsInRoot().topLeft
                if (topLeft != origin) origin = topLeft
            },
    ) {
        if (regions.isEmpty()) return@Canvas

        val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
        val hairline = 1.dp.toPx()
        val tick = 4.dp.toPx()
        val gapPx = 6.dp.toPx()
        val pad = 3.dp.toPx()

        fun local(rect: Rect) = Rect(
            rect.left - origin.x,
            rect.top - origin.y,
            rect.right - origin.x,
            rect.bottom - origin.y,
        )

        fun drawChip(text: String, anchor: Offset) {
            val layout = measurer.measure(text, style)
            drawRoundRect(
                color = chipColor,
                topLeft = Offset(anchor.x - pad, anchor.y - pad),
                size = Size(layout.size.width + pad * 2, layout.size.height + pad * 2),
                cornerRadius = CornerRadius(4.dp.toPx()),
            )
            drawText(layout, topLeft = anchor)
        }

        if (showStructure) {
            structureOrder.forEach { id ->
                val rect = regions[id]?.let(::local) ?: return@forEach
                drawRoundRect(
                    color = lineColor,
                    topLeft = rect.topLeft,
                    size = rect.size,
                    cornerRadius = CornerRadius(8.dp.toPx()),
                    style = Stroke(hairline, pathEffect = dash),
                )
                drawChip(labels[id] ?: id, Offset(rect.left + gapPx, rect.top + gapPx))
            }
        }

        if (showSpacing) {
            // 相邻叶子块之间的纵向间距：只标有缝的地方（gap > 0）
            spacingOrder.zipWithNext().forEach { (upper, lower) ->
                val a = regions[upper]?.let(::local) ?: return@forEach
                val b = regions[lower]?.let(::local) ?: return@forEach
                val between = b.top - a.bottom
                if (between <= 0.5f) return@forEach

                val x = size.width - 8.dp.toPx()
                val y1 = a.bottom
                val y2 = b.top
                drawLine(lineColor, Offset(x, y1), Offset(x, y2), hairline, pathEffect = dash)
                drawLine(lineColor, Offset(x - tick, y1), Offset(x + tick, y1), hairline)
                drawLine(lineColor, Offset(x - tick, y2), Offset(x + tick, y2), hairline)
                val label = "${(between / density).roundToInt()}"
                val layout = measurer.measure(label, style)
                drawChip(
                    label,
                    Offset(x - gapPx - layout.size.width, (y1 + y2) / 2f - layout.size.height / 2f),
                )
            }

            // 左右页边距：锚点要选整宽的叶子块，容器和 bar 的 left 都是 0
            val content = regions[marginAnchor]?.let(::local)
            if (content != null) {
                // 双栏时页边距是相对 pane 算的，不是相对整屏；
                // 先看锚点落在哪个 pane 里，没有就用整屏
                val paneBounds = listOf("listPane", "detailPane")
                    .mapNotNull { regions[it]?.let(::local) }
                    .firstOrNull { pane ->
                        content.left >= pane.left - 1f &&
                            content.right <= pane.right + 1f &&
                            content.top >= pane.top - 1f &&
                            content.bottom <= pane.bottom + 1f
                    }
                val leftEdge = paneBounds?.left ?: 0f
                val rightEdge = paneBounds?.right ?: size.width

                val y = content.top + content.height / 2f
                val left = content.left - leftEdge
                val right = rightEdge - content.right
                listOf(
                    Triple(leftEdge, content.left, "左 ${(left / density).roundToInt()}"),
                    Triple(content.right, rightEdge, "右 ${(right / density).roundToInt()}"),
                ).forEach { (start, end, label) ->
                    if (end - start <= 0.5f) return@forEach
                    drawLine(lineColor, Offset(start, y), Offset(end, y), hairline, pathEffect = dash)
                    drawLine(lineColor, Offset(start, y - tick), Offset(start, y + tick), hairline)
                    drawLine(lineColor, Offset(end, y - tick), Offset(end, y + tick), hairline)
                    val layout = measurer.measure(label, style)
                    drawChip(
                        label,
                        Offset(
                            (start + end) / 2f - layout.size.width / 2f,
                            y - layout.size.height - tick - 2.dp.toPx(),
                        ),
                    )
                }
            }

            // 两栏之间的 spacer：只有双栏时两 pane 才并排，这段是 pane scaffold 给的，不是 padding
            val listPane = regions["listPane"]?.let(::local)
            val detailPane = regions["detailPane"]?.let(::local)
            if (listPane != null && detailPane != null) {
                val between = detailPane.left - listPane.right
                if (between > 0.5f) {
                    val y = minOf(listPane.bottom, detailPane.bottom) - 24.dp.toPx()
                    drawLine(lineColor, Offset(listPane.right, y), Offset(detailPane.left, y), hairline, pathEffect = dash)
                    drawLine(lineColor, Offset(listPane.right, y - tick), Offset(listPane.right, y + tick), hairline)
                    drawLine(lineColor, Offset(detailPane.left, y - tick), Offset(detailPane.left, y + tick), hairline)
                    val label = "spacer ${(between / density).roundToInt()}"
                    val layout = measurer.measure(label, style)
                    drawChip(
                        label,
                        Offset(
                            (listPane.right + detailPane.left) / 2f - layout.size.width / 2f,
                            y - layout.size.height - tick - 2.dp.toPx(),
                        ),
                    )
                }
            }
        }
    }
}
