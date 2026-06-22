package com.kzc.mimic.widgets.effects

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

/**
 * 對應 Flutter `_HeartButtonState._burst` —— 收藏成立時（false→true）周圍迸出
 * 7 顆小愛心向外飛 + 淡出 + 縮小。
 *
 * 用法：把這個元件覆蓋在愛心圖上（同尺寸 Box），靠 [triggerKey] 變化觸發
 * （例如 collectAsState 的 favorite 從 false 變 true）。
 */
@Composable
fun HeartBurst(
    triggerKey: Any?,
    size: Dp,
    heartColor: Color = Color(0xFFFF5A7A),
    burstCount: Int = 7,
    durationMs: Int = 560,
) {
    val progress = remember { Animatable(1f) } // 1f = 結束（不畫），<1 = 動畫中
    LaunchedEffect(triggerKey) {
        // null / 第一次掛載 → 不爆。等 triggerKey 變化才播。
        if (triggerKey == null) return@LaunchedEffect
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(durationMs))
    }
    Box(
        modifier = Modifier.size(size * 2f),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(size * 2f)) {
            val t = progress.value
            if (t >= 1f) return@Canvas
            val r = size.toPx() * 0.95f * easeOut(t)
            val fade = 1f - t
            val scale = 0.4f + 0.6f * fade
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            for (i in 0 until burstCount) {
                val angle = i * 2 * kotlin.math.PI / burstCount
                val dx = (cos(angle) * r).toFloat()
                val dy = (sin(angle) * r).toFloat()
                drawHeart(
                    center = Offset(cx + dx, cy + dy),
                    radius = size.toPx() * 0.11f * scale,
                    color = heartColor.copy(alpha = fade.coerceIn(0f, 1f)),
                )
            }
        }
    }
}

private fun easeOut(t: Float): Float = 1f - (1f - t) * (1f - t)

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawHeart(
    center: Offset,
    radius: Float,
    color: Color,
) {
    val path = Path()
    val cx = center.x; val cy = center.y
    // 簡化的愛心 path（兩個圓 + 一個三角）
    path.moveTo(cx, cy + radius * 0.6f)
    path.cubicTo(
        cx + radius * 1.6f, cy - radius * 0.3f,
        cx + radius * 0.6f, cy - radius * 1.4f,
        cx, cy - radius * 0.4f,
    )
    path.cubicTo(
        cx - radius * 0.6f, cy - radius * 1.4f,
        cx - radius * 1.6f, cy - radius * 0.3f,
        cx, cy + radius * 0.6f,
    )
    path.close()
    drawPath(path, color)
}
