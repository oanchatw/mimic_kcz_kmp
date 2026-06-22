package com.kzc.mimic.widgets.effects

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode

/**
 * 對應 Flutter `_SidebarItem._selectedLayer` — 「墨暈綻放」radial reveal。
 *
 * `BlendMode.DstIn` + radialGradient 從中心慢慢展開、柔邊揭開（像墨滴在宣紙
 * 上散開）。動畫完成後直接整片揭開，避免寬 item 邊角因半徑不夠變黑。
 *
 * 用法：套在「選中時想 fade-in 的層」（例如 selected 背圖）上：
 * ```
 * Image(selectedBg, modifier = Modifier.fillMaxSize().inkBloomReveal(triggerKey = isActive))
 * ```
 */
@Composable
fun Modifier.inkBloomReveal(
    triggerKey: Any,
    durationMs: Int = 360,
): Modifier {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(triggerKey) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(durationMs))
    }
    return this.drawWithContent {
        val v = progress.value
        if (v >= 1f) {
            drawContent()
            return@drawWithContent
        }
        // 半徑放大到足以覆蓋寬 item 的邊角
        val maxR = size.maxDimension
        val r = maxR * (0.1f + 1.3f * v)
        val brush = Brush.radialGradient(
            colorStops = arrayOf(
                0f to Color.White,
                0.6f to Color.White,
                1f to Color.Transparent,
            ),
            center = Offset(size.width / 2, size.height / 2),
            radius = r,
            tileMode = TileMode.Clamp,
        )
        drawContent()
        // DstIn — child 已畫好的 alpha 跟 radialGradient 取交集
        drawRect(brush = brush, blendMode = BlendMode.DstIn)
    }
}
