package com.kzc.mimic.widgets.iframe

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.kzc.mimic.theme.StaticColors

/**
 * Wasm Web — TODO：寫 JS interop 把 `<iframe>` 插到 Canvas 旁邊（Compose for Web
 * 用 Skia Canvas 渲染，DOM 元素得 overlay 在 Canvas 上層）。先放 placeholder。
 */
@Composable
actual fun IframeView(url: String, modifier: Modifier) {
    Box(
        modifier = modifier.fillMaxSize().background(StaticColors.panel),
        contentAlignment = Alignment.Center,
    ) {
        Text("Wasm iframe TODO — $url", color = StaticColors.goldText)
    }
}
