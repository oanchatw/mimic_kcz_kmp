package com.kzc.mimic.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Semantic color tokens — 跟原 Flutter `AppColors` ThemeExtension 對齊。
 * 場景：page 背景、文字主 / 次階、panel chrome。裝飾性顏色（紅金漸層、
 * 木紋）走 [StaticColors]。
 *
 * 透過 [LocalAppColors] CompositionLocal expose；想換 light theme 就在
 * `AppTheme` 裡換成另一份 [AppColors] instance。
 */
@Immutable
data class AppColors(
    val bgPage: Color,
    val panel: Color,
    val panelBorder: Color,
    val inputFill: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textGold: Color,
) {
    companion object {
        val dark = AppColors(
            bgPage = StaticColors.bgDarkest,
            panel = StaticColors.panel,
            panelBorder = StaticColors.goldDark,
            inputFill = StaticColors.panelMaroonDark,
            textPrimary = Color(0xFFF3E7CE),
            textSecondary = Color(0xFFB29460),
            textGold = StaticColors.goldText,
        )
    }
}

val LocalAppColors = staticCompositionLocalOf<AppColors> {
    error("AppColors not provided; wrap your tree with AppTheme {}")
}
