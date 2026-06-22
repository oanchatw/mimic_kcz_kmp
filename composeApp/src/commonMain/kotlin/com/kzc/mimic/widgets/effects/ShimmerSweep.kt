package com.kzc.mimic.widgets.effects

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode

/**
 * 對應 Flutter `ShimmerSweep` — 沿 child 表面斜掃過一道亮帶（NEW 徽章閃光感）。
 * 用 `BlendMode.SrcAtop` 只打在不透明像素上、childAlpha 不變。
 *
 * 用法：`Modifier.shimmerSweep(...)`
 */
@Composable
fun Modifier.shimmerSweep(
    shineColor: Color = Color(0xFFFFF6D8),
    maxOpacity: Float = 0.7f,
    periodMs: Int = 2200,
): Modifier {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val t by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(periodMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "phase",
    )
    return this.drawWithContent {
        drawContent()
        val center = -0.16f + t * 1.32f
        val a = (center - 0.14f).coerceIn(0f, 1f)
        val b = center.coerceIn(0f, 1f)
        val c = (center + 0.14f).coerceIn(0f, 1f)
        if (a >= 1f || c <= 0f) return@drawWithContent
        val gradient = Brush.linearGradient(
            colorStops = arrayOf(
                a to Color.Transparent,
                b to shineColor.copy(alpha = maxOpacity),
                c to Color.Transparent,
            ),
            start = Offset(0f, size.height * 0.3f),
            end = Offset(size.width, size.height * 0.7f),
            tileMode = TileMode.Clamp,
        )
        drawRect(brush = gradient, blendMode = BlendMode.SrcAtop)
    }
}
