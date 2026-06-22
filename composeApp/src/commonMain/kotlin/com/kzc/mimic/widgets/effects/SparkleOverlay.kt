package com.kzc.mimic.widgets.effects

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/**
 * 對應 Flutter `SparkleOverlay` — 在 child 上方畫隨機閃爍小星。
 * 純裝飾、不擋點擊（用 `IgnorePointer` 等價：Canvas + 不收手勢）。
 */
@Composable
fun SparkleOverlay(
    count: Int = 7,
    minSizeDp: Float = 7f,
    maxSizeDp: Float = 16f,
    color: Color = Color(0xFFFFE8A8),
    content: @Composable () -> Unit,
) {
    val seed = remember { Random(0xC45) }
    // 每顆星的 (x[0..1], y[0..1], radius, phaseOffset[0..1])
    val sparkles = remember(count) {
        List(count) {
            Quadruple(
                seed.nextFloat(),
                seed.nextFloat(),
                minSizeDp + seed.nextFloat() * (maxSizeDp - minSizeDp),
                seed.nextFloat(),
            )
        }
    }
    val transition = rememberInfiniteTransition(label = "sparkle")
    val t by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "phase",
    )
    Box(modifier = Modifier) {
        content()
        Canvas(modifier = Modifier.matchParentSize()) {
            for ((x, y, r, phase) in sparkles) {
                val p = ((t + phase) % 1f)
                // 兩段呼吸：0..0.5 → fade in，0.5..1 → fade out
                val alpha = if (p < 0.5f) p * 2f else (1f - p) * 2f
                val cx = x * size.width
                val cy = y * size.height
                val rad = r * density
                // 四芒星 — 兩道交叉線
                val paint = color.copy(alpha = alpha.coerceIn(0f, 1f))
                drawLine(
                    color = paint,
                    start = Offset(cx - rad, cy),
                    end = Offset(cx + rad, cy),
                    strokeWidth = max(1f, rad * 0.15f),
                )
                drawLine(
                    color = paint,
                    start = Offset(cx, cy - rad),
                    end = Offset(cx, cy + rad),
                    strokeWidth = max(1f, rad * 0.15f),
                )
                // 中心小圓
                drawCircle(
                    color = paint,
                    radius = rad * 0.25f,
                    center = Offset(cx, cy),
                )
            }
        }
    }
}

private data class Quadruple(val a: Float, val b: Float, val c: Float, val d: Float)
