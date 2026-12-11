package io.github.huawenda.m3e.sample.ui.lab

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.huawenda.m3e.components.M3EContentCard
import io.github.huawenda.m3e.core.theme.M3ETheme

/**
 * M3-⑤：密度卡。
 *
 * 同一组按钮并排两档：density 0 与 density −1。
 * 每档只差 4dp，差在容器高度上，**字号完全不变**——
 * 这也是密度不能靠"把字缩小"来实现的原因。
 */
@Composable
fun DensityCard() {
    M3EContentCard(
        title = "密度卡：0 与 −1 差在哪",
        description = "同一组按钮，右列每档矮 4dp；文字大小一点没变，变的只有容器",
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DensityColumn(
                title = "density 0",
                rowHeight = 48.dp,
                modifier = Modifier.weight(1f),
            )
            DensityColumn(
                title = "density −1",
                rowHeight = 44.dp,
                modifier = Modifier.weight(1f),
            )
        }

        Text(
            "三行累计差 12dp。密度每压一档，触控高度就少 4dp，" +
                "压到 48dp 以下时要点得准就更难——这就是为什么密度有下限。",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun DensityColumn(title: String, rowHeight: Dp, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(modifier) {
        Text(
            title,
            style = MaterialTheme.typography.labelLarge.copy(fontFamily = FontFamily.Monospace),
            color = colors.onSurfaceVariant,
        )
        Spacer(Modifier.height(6.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(3) { index ->
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(rowHeight)
                        .background(colors.primaryContainer, RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(
                        "Action ${index + 1}",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "${rowHeight.value.toInt()}dp / 行",
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Medium,
            ),
            color = colors.onSurfaceVariant,
        )
    }
}

@Preview(showBackground = true, widthDp = 412)
@Composable
private fun DensityCardPreview() {
    M3ETheme {
        Column(Modifier.fillMaxWidth().padding(20.dp)) {
            DensityCard()
        }
    }
}
