package com.kzc.mimic.widgets.effects

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.DrawStyle
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/**
 * 對應 Flutter `_StrokedGameTitle`：
 * - **下層**：`foreground: Paint().strokeWidth = ...` 描邊 (深咖 `#1F0F08`) +
 *   drop shadow。
 * - **上層**：`ShaderMask(BlendMode.srcIn)` 把字面替換成線性漸層
 *   (米黃 → 底部橘金)。
 *
 * Compose 端做法：
 * - 描邊層：`Text` 的 `style.drawStyle = Stroke(width = ...)`（Compose 1.4+
 *   支援），仍保留 shadow。
 * - 漸層 fill 層：上層 `Text` 走 `Modifier.drawWithContent { drawContent();
 *   drawRect(brush, blendMode = BlendMode.SrcIn) }` —— 跟 Flutter `ShaderMask`
 *   一樣以 child alpha 為遮罩、整片填漸層。
 */
@Composable
fun StrokedGradientText(
    text: String,
    fontSize: TextUnit,
    strokeWidth: Float,
    fontFamily: FontFamily,
    shadowOffsetY: Float = 0f,
    shadowBlur: Float = 0f,
    strokeColor: Color = Color(0xFF1F0F08),
    gradientTop: Color = Color(0xFFEDD7A8),
    gradientBottom: Color = Color(0xFFF4A748),
    textAlign: TextAlign = TextAlign.Center,
    maxLines: Int = 2,
    modifier: Modifier = Modifier,
) {
    val base = LocalTextStyle.current.copy(
        fontSize = fontSize,
        fontWeight = FontWeight.W800,
        letterSpacing = 0.3.sp,
        lineHeight = fontSize,
        fontFamily = fontFamily,
        textAlign = textAlign,
    )
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        // 下層：stroke + shadow
        Text(
            text = text,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            style = base.copy(
                drawStyle = Stroke(width = strokeWidth, join = androidx.compose.ui.graphics.StrokeJoin.Round),
                color = strokeColor,
                shadow = if (shadowBlur > 0f) Shadow(
                    color = Color.Black,
                    offset = Offset(0f, shadowOffsetY),
                    blurRadius = shadowBlur,
                ) else null,
            ),
        )
        // 上層：fill 走漸層遮罩
        Text(
            text = text,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            style = base.copy(color = Color.White),
            modifier = Modifier.drawWithContent {
                drawContent()
                drawRect(
                    brush = Brush.linearGradient(
                        colorStops = arrayOf(
                            0f to gradientBottom,
                            0.59f to gradientTop,
                            1f to gradientTop,
                        ),
                        start = Offset(0f, size.height),
                        end = Offset(0f, 0f),
                        tileMode = TileMode.Clamp,
                    ),
                    blendMode = BlendMode.SrcIn,
                )
            },
        )
    }
}
