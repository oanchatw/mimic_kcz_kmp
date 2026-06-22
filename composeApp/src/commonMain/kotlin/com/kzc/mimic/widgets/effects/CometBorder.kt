package com.kzc.mimic.widgets.effects

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import com.kzc.mimic.theme.StaticColors
import kotlin.math.max

/**
 * 對應 Flutter `_RunningBorder` + `_CometBorderPainter` — 16 顆粒子沿圓角矩形
 * 邊框繞圈跑，後拖逐漸變小變淡的尾巴。
 *
 * 用 `PathMeasure.getPosTan(distance)` 取點，等線速（一圈時間 ∝ 周長）。
 */
@Composable
fun CometBorder(
    modifier: Modifier = Modifier,
    particleCount: Int = 16,
    secPerPx: Float = 0.009f,
    headColor: Color = Color.White,
    tailColor: Color = StaticColors.goldLight,
) {
    val transition = rememberInfiniteTransition(label = "comet")
    // 用一個極大週期，外面靠 phase % 1 自己拿線速
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "comet-phase",
    )
    val pathMeasure = remember { PathMeasure() }
    val path = remember { Path() }
    Canvas(modifier = modifier.fillMaxSize()) {
        if (size.minDimension <= 4f) return@Canvas
        val rect = Rect(2f, 2f, size.width - 2f, size.height - 2f)
        val rr = RoundRect(rect, CornerRadius(size.height * 0.2f))
        path.reset()
        path.addRoundRect(rr)
        pathMeasure.setPath(path, false)
        val len = pathMeasure.length
        if (len <= 0f) return@Canvas
        // 等線速：把 phase 拆成 secPerPx 距離。直接 phase 0..1 對應 0..len 即可。
        val head = phase * len
        val spacing = 2.6f * density
        // 由尾到頭畫，頭最後畫
        for (i in particleCount - 1 downTo 0) {
            var dist = (head - i * spacing) % len
            if (dist < 0) dist += len
            val posTan = pathMeasure.getPosition(dist)
            val near = 1f - i.toFloat() / max(1, particleCount - 1)
            val radius = (0.8f + 2.4f * near) * density
            val alpha = near * near
            val color = lerpColor(tailColor, headColor, near).copy(alpha = alpha)
            drawCircle(color = color, radius = radius, center = posTan)
        }
        // 頭部柔光三圈
        val headPos = pathMeasure.getPosition(head % len)
        drawCircle(tailColor.copy(alpha = 0.14f), 7.5f * density, headPos)
        drawCircle(tailColor.copy(alpha = 0.28f), 4.8f * density, headPos)
        drawCircle(headColor.copy(alpha = 0.95f), 3.0f * density, headPos)
    }
}

private fun lerpColor(a: Color, b: Color, t: Float): Color = Color(
    red = a.red + (b.red - a.red) * t,
    green = a.green + (b.green - a.green) * t,
    blue = a.blue + (b.blue - a.blue) * t,
    alpha = a.alpha + (b.alpha - a.alpha) * t,
)
