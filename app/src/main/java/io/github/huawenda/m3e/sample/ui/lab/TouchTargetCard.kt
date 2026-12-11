package io.github.huawenda.m3e.sample.ui.lab

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.huawenda.m3e.components.M3EContentCard
import io.github.huawenda.m3e.core.theme.M3ETheme

/**
 * M3-⑥：触控目标卡。
 *
 * 左边是规范做法：视觉元素 24dp，可点区域撑到 48dp；
 * 右边是错例：视觉多大，可点区域就多大。
 *
 * 这一条最容易被"看起来很紧凑"的设计稿破坏，
 * 但它是无障碍底线，密度、间距再压也不能压这个圆。
 */
@Composable
fun TouchTargetCard() {
    M3EContentCard(
        title = "触控目标卡：24dp 视觉 ≠ 48dp 可点",
        description = "两个图标长得一样大，只有可点区域不同——手指感受到的是外圈那个圆",
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            TargetSample(
                title = "正确 · target 48",
                iconSize = 24.dp,
                targetSize = 48.dp,
                isError = false,
                modifier = Modifier.weight(1f),
            )
            TargetSample(
                title = "错例 · target 24",
                iconSize = 24.dp,
                targetSize = 24.dp,
                isError = true,
                modifier = Modifier.weight(1f),
            )
        }

        Text(
            "正确例里视觉 24dp 外面还有 12dp 留白，那圈留白也是可点区域。" +
                "错例的视觉和可点区一样大，看起来没差别，手指却经常点空。",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun TargetSample(
    title: String,
    iconSize: Dp,
    targetSize: Dp,
    isError: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val accent = if (isError) colors.error else colors.tertiary

    Column(modifier) {
        Text(
            title,
            style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Monospace),
            color = accent,
        )
        Spacer(Modifier.height(8.dp))

        // 外层 48dp 高，保证两种做法的"格子"一样大，
        // 差异只体现在可点圆圈上，而不是被行高掩盖
        Box(Modifier.fillMaxWidth().height(56.dp), contentAlignment = Alignment.CenterStart) {
            Box(
                Modifier
                    .size(targetSize)
                    .background(accent.copy(alpha = 0.14f), CircleShape)
                    .border(1.dp, accent, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier
                        .size(iconSize)
                        .background(colors.primary, CircleShape),
                )
            }
        }

        Spacer(Modifier.height(4.dp))
        Text(
            if (isError) "icon 24 = target 24" else "icon 24 · target 48",
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
            color = colors.onSurfaceVariant,
        )
    }
}

@Preview(showBackground = true, widthDp = 412)
@Composable
private fun TouchTargetCardPreview() {
    M3ETheme {
        Column(Modifier.fillMaxWidth().padding(20.dp)) {
            TouchTargetCard()
        }
    }
}
