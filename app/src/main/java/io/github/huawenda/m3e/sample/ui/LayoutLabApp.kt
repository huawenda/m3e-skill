package io.github.huawenda.m3e.sample.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.huawenda.m3e.core.theme.M3ETheme
import io.github.huawenda.m3e.sample.ui.lab.LayoutLabCards

/**
 * 应用入口：整个 App 就是 Layout 实验台。
 *
 * 不再保留组件 gallery——实验台里的解剖卡本身就承担了组件展示的角色。
 * 页面结构保持最薄：一个标题 + 实验台内容，不引入导航或多页面，
 * 这样窗口尺寸变化时，观察到的就是内容本身的响应，不受壳干扰。
 */
@Composable
fun LayoutLabApp() {
    Scaffold { inner ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(inner),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            item { LabHeader() }
            item { LayoutLabCards() }
        }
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
