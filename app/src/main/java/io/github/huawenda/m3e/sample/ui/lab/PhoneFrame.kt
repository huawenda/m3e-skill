package io.github.huawenda.m3e.sample.ui.lab

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** 手机壳固定宽度：宽屏下居中，窄屏下取满宽。 */
internal val PhoneMaxWidth = 360.dp
/** 机身边框厚度。 */
internal val BezelWidth = 6.dp
/** 状态栏 inset（模拟）。 */
internal val StatusHeight = 24.dp
/** 手势条 inset（模拟）。 */
internal val GestureHeight = 24.dp

/**
 * 手机壳：机身 → 屏幕。
 *
 * 屏幕内提供 [BoxWithConstraintsScope]，`maxWidth` 就是屏幕可用宽度，
 * 调用方按这个宽度算 margin / 列宽，标注才有"窗口"这个参照。
 */
@Composable
fun PhoneFrame(
    modifier: Modifier = Modifier,
    maxWidth: Dp = PhoneMaxWidth,
    content: @Composable BoxWithConstraintsScope.() -> Unit,
) {
    val colors = MaterialTheme.colorScheme

    BoxWithConstraints(modifier.fillMaxWidth()) {
        val phoneWidth = minOf(maxWidth, this.maxWidth)
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            Surface(
                modifier = Modifier.width(phoneWidth),
                shape = RoundedCornerShape(32.dp),
                color = colors.surfaceContainerHighest,
            ) {
                Surface(
                    modifier = Modifier.padding(BezelWidth),
                    shape = RoundedCornerShape(26.dp),
                    color = colors.surfaceContainerLowest,
                    border = BorderStroke(1.dp, colors.outlineVariant),
                ) {
                    BoxWithConstraints { content() }
                }
            }
        }
    }
}

/** 模拟状态栏：属于系统 inset，不属于应用内容，所以画在页面 margin 之外。
 *  图标全部靠左排，右侧留给纵向标注。 */
@Composable
internal fun StatusBarRow() {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier
            .fillMaxWidth()
            .height(StatusHeight)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text("9:41", style = MaterialTheme.typography.labelSmall, color = colors.onSurface)
        Text("5G", style = MaterialTheme.typography.labelSmall, color = colors.onSurface)
        Box(
            Modifier
                .size(width = 14.dp, height = 8.dp)
                .border(1.dp, colors.onSurface, RoundedCornerShape(2.dp))
                .padding(1.dp),
        ) {
            Box(Modifier.fillMaxSize().background(colors.onSurface, RoundedCornerShape(1.dp)))
        }
    }
}

/** 模拟手势条：同样是系统 inset，压在应用内容之下。 */
@Composable
internal fun GestureArea() {
    Box(
        Modifier.fillMaxWidth().height(GestureHeight),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(width = 32.dp, height = 4.dp)
                .background(
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
                    CircleShape,
                ),
        )
    }
}
