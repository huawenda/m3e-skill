package io.github.huawenda.m3e.sample

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import io.github.huawenda.m3e.core.theme.M3ETheme
import io.github.huawenda.m3e.sample.ui.LayoutLabApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // targetSdk 37 强制 edge-to-edge，这里显式声明状态栏/导航栏图标明暗，避免图标与内容同色看不清
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(0xFFFDF8FD.toInt(), 0xFF141314.toInt()),
        )
        super.onCreate(savedInstanceState)
        setContent {
            M3ETheme {
                LayoutLabApp()
            }
        }
    }
}
