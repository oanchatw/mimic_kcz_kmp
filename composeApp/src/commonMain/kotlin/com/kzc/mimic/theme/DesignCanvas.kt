package com.kzc.mimic.theme

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kzc.mimic.env.Env
import kotlin.math.min

/**
 * 對應 Flutter `flutter_screenutil` + `Env.designSize = 932×430` + `_RouteScaffold`
 * 的 fixed-canvas scaler。
 *
 * 機制：
 * - 在 [DesignCanvas] 範圍內，子樹版面用 932×430 固定 logical px 佈局，
 *   外層用 [Layout] 量測整窗實際 px，算出 `scale = min(W/932, H/430)`，
 *   再把整顆子樹 `scale()` 等比縮放 + 置中 letter-box。
 * - 子樹內所有 `.wdp` / `.wsp` 都直接寫 932 設計值（與原 Flutter `.w` / `.sp`
 *   一致 — 1:1 對映 Figma 932 frame）。
 */
val LocalDesignScale = staticCompositionLocalOf { 1.0f }

/** 對應 Flutter `.w` — design px → Dp（透過 [LocalDesignScale] 統一縮放）。 */
val Int.wdp: Dp
    @Composable get() = (this.toFloat() * LocalDesignScale.current).dp

val Double.wdp: Dp
    @Composable get() = (this.toFloat() * LocalDesignScale.current).dp

val Float.wdp: Dp
    @Composable get() = (this * LocalDesignScale.current).dp

/** 對應 Flutter `.sp` — design px → Sp（同 scale）。 */
val Int.wsp: TextUnit
    @Composable get() = (this.toFloat() * LocalDesignScale.current).sp

val Double.wsp: TextUnit
    @Composable get() = (this.toFloat() * LocalDesignScale.current).sp

val Float.wsp: TextUnit
    @Composable get() = (this * LocalDesignScale.current).sp

/**
 * 把 [content] 套上 932×430 letter-box scaler。整顆 app 預設套在 [App] 內，
 * 但 gamePlay / customerService 之類 opt-out 子路由可以不套，直接吃 raw viewport。
 */
@Composable
fun DesignCanvas(
    modifier: Modifier = Modifier,
    designWidth: Float = Env.DESIGN_WIDTH,
    designHeight: Float = Env.DESIGN_HEIGHT,
    content: @Composable () -> Unit,
) {
    Layout(
        content = {
            CompositionLocalProvider(LocalDesignScale provides 1.0f) {
                Box(Modifier.size(designWidth.dp, designHeight.dp)) { content() }
            }
        },
        modifier = modifier.fillMaxSize(),
    ) { measurables, constraints ->
        val w = constraints.maxWidth.toFloat()
        val h = constraints.maxHeight.toFloat()
        val density = this@Layout.density
        val designPxW = designWidth * density
        val designPxH = designHeight * density
        val scale = min(w / designPxW, h / designPxH)

        // 量測子內容 — 它用 dp 佈局，所以給它無限約束讓它報原始 designWidth×designHeight dp。
        val childConstraints = Constraints(
            minWidth = 0,
            maxWidth = designPxW.toInt(),
            minHeight = 0,
            maxHeight = designPxH.toInt(),
        )
        val placeable = measurables.first().measure(childConstraints)
        val scaledW = (designPxW * scale).toInt()
        val scaledH = (designPxH * scale).toInt()
        val offX = ((w - scaledW) / 2).toInt()
        val offY = ((h - scaledH) / 2).toInt()
        layout(constraints.maxWidth, constraints.maxHeight) {
            placeable.placeRelativeWithLayer(
                offX, offY,
                layerBlock = {
                    scaleX = scale
                    scaleY = scale
                    transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0f)
                },
            )
        }
    }
}
