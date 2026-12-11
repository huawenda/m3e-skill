package io.github.huawenda.m3e.sample.ui.lab

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** 测量轴：水平 = 量一段横向距离，垂直 = 量一段纵向距离。 */
enum class MeasureAxis { Horizontal, Vertical }

/** 数值胶囊相对测量线的位置。垂直标注默认放左侧，避免右侧溢出；水平标注默认放上方。 */
enum class LabelSide { Right, Left, Above, Below }

/**
 * 一条可测量的距离。
 *
 * @param start 线段起点（水平量 x，垂直量 y）
 * @param end 线段终点
 * @param at 线段所在的另一轴坐标（水平标注的 y / 垂直标注的 x）
 */
data class MeasureMark(
    val label: String,
    val axis: MeasureAxis,
    val start: Dp,
    val end: Dp,
    val at: Dp,
    val side: LabelSide = if (axis == MeasureAxis.Vertical) LabelSide.Left else LabelSide.Above,
)

/**
 * 结构边界框，用来标出 bar / 区块的范围。
 *
 * @param start 左缩进
 * @param end 右缩进
 */
data class MeasureBox(
    val label: String,
    val top: Dp,
    val height: Dp,
    val start: Dp = 0.dp,
    val end: Dp = 0.dp,
)

/**
 * 标注层：只画线、画框、画数值，不参与布局，也不消费触摸事件。
 *
 * 虚线用 tertiary 色，数值胶囊用 surface 色打底，保证深色主题下也可读。
 * 调用方负责把 [marks] 的坐标算好——这里不做测量，避免每帧重新布局。
 */
@Composable
fun MeasurementOverlay(
    modifier: Modifier = Modifier,
    marks: List<MeasureMark> = emptyList(),
    boxes: List<MeasureBox> = emptyList(),
) {
    val lineColor = MaterialTheme.colorScheme.tertiary
    val labelColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val style: TextStyle = MaterialTheme.typography.labelSmall.copy(
        color = MaterialTheme.colorScheme.onSurface,
    )
    val measurer = rememberTextMeasurer()

    Canvas(modifier) {
        val stroke = 1.dp.toPx()
        val tick = 4.dp.toPx()
        val gap = 6.dp.toPx()
        val pad = 3.dp.toPx()
        val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
        val labelRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())

        fun drawLabel(layout: TextLayoutResult, topLeft: Offset) {
            drawRoundRect(
                color = labelColor,
                topLeft = Offset(topLeft.x - pad, topLeft.y - pad),
                size = Size(layout.size.width + pad * 2, layout.size.height + pad * 2),
                cornerRadius = labelRadius,
            )
            drawText(layout, topLeft = topLeft)
        }

        boxes.forEach { box ->
            val left = box.start.toPx()
            val right = size.width - box.end.toPx()
            val top = box.top.toPx()
            drawRoundRect(
                color = lineColor,
                topLeft = Offset(left, top),
                size = Size(right - left, box.height.toPx()),
                cornerRadius = CornerRadius(8.dp.toPx()),
                style = Stroke(width = stroke, pathEffect = dash),
            )
            val layout = measurer.measure(box.label, style)
            // label 为空时只画框：结构边界层里不需要每个框都带名字
            if (box.label.isNotEmpty()) {
                drawLabel(layout, Offset(left + gap, top + gap))
            }
        }

        marks.forEach { mark ->
            val layout = measurer.measure(mark.label, style)
            when (mark.axis) {
                MeasureAxis.Vertical -> {
                    val x = mark.at.toPx()
                    val y1 = mark.start.toPx()
                    val y2 = mark.end.toPx()
                    drawLine(lineColor, Offset(x, y1), Offset(x, y2), stroke, pathEffect = dash)
                    drawLine(lineColor, Offset(x - tick, y1), Offset(x + tick, y1), stroke)
                    drawLine(lineColor, Offset(x - tick, y2), Offset(x + tick, y2), stroke)
                    val labelX = if (mark.side == LabelSide.Right) x + gap else x - gap - layout.size.width
                    val labelY = (y1 + y2) / 2f - layout.size.height / 2f
                    drawLabel(layout, Offset(labelX, labelY))
                }

                MeasureAxis.Horizontal -> {
                    val y = mark.at.toPx()
                    val x1 = mark.start.toPx()
                    val x2 = mark.end.toPx()
                    drawLine(lineColor, Offset(x1, y), Offset(x2, y), stroke, pathEffect = dash)
                    drawLine(lineColor, Offset(x1, y - tick), Offset(x1, y + tick), stroke)
                    drawLine(lineColor, Offset(x2, y - tick), Offset(x2, y + tick), stroke)
                    val labelX = when (mark.side) {
                        LabelSide.Right -> x2 + gap
                        LabelSide.Left -> x1 - gap - layout.size.width
                        else -> (x1 + x2) / 2f - layout.size.width / 2f
                    }
                    val labelY = when (mark.side) {
                        LabelSide.Below -> y + gap
                        LabelSide.Above -> y - gap - layout.size.height
                        else -> y - layout.size.height / 2f
                    }
                    drawLabel(layout, Offset(labelX, labelY))
                }
            }
        }
    }
}

/**
 * 8dp 网格：细线每 8dp，加粗线每 64dp（8×8）。
 *
 * 用途是回答"这一屏是不是 8dp 系搭出来的"：
 * 内容边缘如果都落在线上，间距就是同一套刻度；落在两线之间，说明混入了非 8 的倍数。
 */
@Composable
fun MeasureGridOverlay(
    modifier: Modifier = Modifier,
    cell: Dp = 8.dp,
    majorEvery: Int = 8,
) {
    val color = MaterialTheme.colorScheme.tertiary
    Canvas(modifier) {
        val step = cell.toPx()
        val thinWidth = 0.6.dp.toPx()
        val thickWidth = 1.2.dp.toPx()
        val thinColor = color.copy(alpha = 0.10f)
        val thickColor = color.copy(alpha = 0.26f)

        var index = 0
        var x = 0f
        while (x <= size.width) {
            val major = index % majorEvery == 0
            drawLine(
                color = if (major) thickColor else thinColor,
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = if (major) thickWidth else thinWidth,
            )
            x += step
            index++
        }

        index = 0
        var y = 0f
        while (y <= size.height) {
            val major = index % majorEvery == 0
            drawLine(
                color = if (major) thickColor else thinColor,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = if (major) thickWidth else thinWidth,
            )
            y += step
            index++
        }
    }
}

/**
 * 图例行：一个色块 + 术语 + "从哪到哪"。
 *
 * 实验台里凡是涂了色的区域，都用这一行解释它的起止边，
 * 避免出现"只有数字、看不出量的是哪一段"的情况。
 */
@Composable
fun MeasureLegendRow(color: Color, term: String, desc: String) {
    val colors = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(12.dp)
                .background(color.copy(alpha = 0.45f), RoundedCornerShape(3.dp)),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            term,
            modifier = Modifier.width(66.dp),
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Medium,
            ),
            color = colors.onSurface,
        )
        Text(
            desc,
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
        )
    }
}
