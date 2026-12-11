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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.huawenda.m3e.components.M3EContentCard
import io.github.huawenda.m3e.core.theme.M3ETheme
import kotlin.math.roundToInt

private val GridMargin = 16.dp
private val GridGutter = 8.dp
private val GridCellHeight = 48.dp
private const val GridCellCount = 4
private val RulerHeight = 30.dp

/**
 * M3-④：栅格卡。
 *
 * 同一组内容分别用 1 / 2 / 4 列排，标出 margin、gutter、列宽三者。
 * 关键观察：改列数时 margin 与 gutter 不动，只有列宽被重新分配；
 * 如果只改列宽不补 gutter，整列左缘就会失配。
 */
@Composable
fun GridCard() {
    var columns by rememberSaveable { mutableIntStateOf(2) }
    val colors = MaterialTheme.colorScheme

    M3EContentCard(
        title = "栅格卡：列 / gutter / margin",
        description = "栅格就是「列 + 列间 gutter + 页边 margin」三件套；切列数时后两者不动，只重算列宽",
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(1, 2, 4).forEach { count ->
                FilterChip(
                    selected = columns == count,
                    onClick = { columns = count },
                    label = { Text("$count 列") },
                )
            }
        }

        GridPreview(columns)

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            MeasureLegendRow(
                colors.tertiary,
                "margin",
                "${GridMargin.value.toInt()}dp · 卡片边 → 第 1 列左边（左右各一份）",
            )
            if (columns > 1) {
                MeasureLegendRow(
                    colors.inversePrimary,
                    "gutter",
                    "${GridGutter.value.toInt()}dp · 列 1 右边 → 列 2 左边（只存在于列之间）",
                )
            }
            MeasureLegendRow(
                colors.outlineVariant,
                "列宽",
                "gutter 之间那一块，就是这些卡片本身；列数变，它按剩余空间重算",
            )
        }

        Text(
            "尺子上的数字从左到右依次是 margin → 列宽 → gutter → 列宽 → margin。" +
                "列宽 = (可用宽 − 2×margin − (列数−1)×gutter) ÷ 列数。",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun GridPreview(columns: Int) {
    val colors = MaterialTheme.colorScheme
    val margin = GridMargin
    val gutter = GridGutter

    PhoneFrame {
        // PhoneFrame 已扣掉机身，这里的 maxWidth 就是屏幕宽
        val screenWidth = maxWidth
        val colWidth = (screenWidth - margin * 2f - gutter * (columns - 1).toFloat()) / columns.toFloat()
        val rowCount = (GridCellCount + columns - 1) / columns

        Column(Modifier.fillMaxWidth()) {
            StatusBarRow()

            Box(Modifier.fillMaxWidth()) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = RulerHeight, start = margin, end = margin),
                    verticalArrangement = Arrangement.spacedBy(gutter),
                ) {
                    repeat(rowCount) { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(gutter)) {
                            repeat(columns) { column ->
                                val index = row * columns + column
                                if (index < GridCellCount) {
                                    Box(
                                        Modifier
                                            .width(colWidth)
                                            .height(GridCellHeight)
                                            .background(
                                                colors.surfaceContainerLow,
                                                RoundedCornerShape(8.dp),
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            "${index + 1}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = colors.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                GridRuler(
                    columns = columns,
                    margin = margin,
                    gutter = gutter,
                    colWidth = colWidth,
                    modifier = Modifier.matchParentSize(),
                )
            }

            Spacer(Modifier.height(16.dp))
            GestureArea()
        }
    }
}

/** 顶部尺子 + 贯穿的列对齐线，用来标 margin / gutter / 列宽。 */
@Composable
private fun GridRuler(columns: Int, margin: Dp, gutter: Dp, colWidth: Dp, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val measurer = rememberTextMeasurer()
    val style: TextStyle = MaterialTheme.typography.labelSmall.copy(color = colors.onSurfaceVariant)

    Canvas(modifier) {
        val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
        val hairline = 1.dp.toPx()
        val tick = 3.dp.toPx()
        val step = colWidth.toPx() + gutter.toPx()
        val left = margin.toPx()
        val contentTop = RulerHeight.toPx()
        val contentHeight = size.height - contentTop
        val rulerY = contentTop - 8.dp.toPx()

        // 先把 margin 与 gutter 的区域涂出来：色块范围就是它们实际占的那条带
        // 列不涂色——列的范围就是那些卡片块本身
        val marginColor = colors.tertiary.copy(alpha = 0.18f)
        val gutterColor = colors.inversePrimary.copy(alpha = 0.35f)
        drawRect(marginColor, Offset(0f, contentTop), Size(left, contentHeight))
        drawRect(marginColor, Offset(size.width - left, contentTop), Size(left, contentHeight))
        repeat(columns - 1) { index ->
            val gutterStart = left + colWidth.toPx() + index * step
            drawRect(gutterColor, Offset(gutterStart, contentTop), Size(gutter.toPx(), contentHeight))
        }

        fun drawSpan(start: Float, end: Float, label: String, color: Color) {
            drawLine(color, Offset(start, rulerY), Offset(end, rulerY), hairline)
            drawLine(color, Offset(start, rulerY - tick), Offset(start, rulerY + tick), hairline)
            drawLine(color, Offset(end, rulerY - tick), Offset(end, rulerY + tick), hairline)
            val layout = measurer.measure(label, style)
            drawText(
                layout,
                topLeft = Offset(
                    (start + end) / 2f - layout.size.width / 2f,
                    rulerY - layout.size.height - tick,
                ),
            )
        }

        // margin（只标左侧一次）；数字颜色与涂色对应，方便对上图例
        drawSpan(0f, left, "${margin.value.roundToInt()}", colors.tertiary)

        // 列宽与 gutter 交替标；gutter 只在多于 1 列时存在
        repeat(columns) { index ->
            val columnStart = left + index * step
            val columnEnd = columnStart + colWidth.toPx()
            drawSpan(columnStart, columnEnd, "${colWidth.value.roundToInt()}", colors.onSurfaceVariant)
            if (columns > 1 && index < columns - 1) {
                drawSpan(columnEnd, columnEnd + gutter.toPx(), "${gutter.value.roundToInt()}", colors.inversePrimary)
            }
            // 贯穿到内容底部的列对齐线
            drawLine(
                colors.tertiary.copy(alpha = 0.5f),
                Offset(columnStart, contentTop),
                Offset(columnStart, size.height),
                hairline,
                pathEffect = dash,
            )
            drawLine(
                colors.tertiary.copy(alpha = 0.5f),
                Offset(columnEnd, contentTop),
                Offset(columnEnd, size.height),
                hairline,
                pathEffect = dash,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 412)
@Composable
private fun GridCardPreview() {
    M3ETheme {
        Column(Modifier.fillMaxWidth().padding(20.dp)) {
            GridCard()
        }
    }
}
