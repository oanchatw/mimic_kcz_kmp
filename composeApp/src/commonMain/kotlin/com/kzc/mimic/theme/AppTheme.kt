package com.kzc.mimic.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

/**
 * Single dark casino theme — `MaterialTheme` 控制 M3 component 預設，
 * [LocalAppColors] 暴露語義性自家 token 給 widget 用。
 */
@Composable
fun AppTheme(content: @Composable () -> Unit) {
    val appColors = AppColors.dark
    CompositionLocalProvider(LocalAppColors provides appColors) {
        MaterialTheme(
            colorScheme = darkColorScheme(
                background = appColors.bgPage,
                surface = appColors.panel,
                primary = StaticColors.gold,
                onPrimary = StaticColors.bgDarkest,
                onSurface = appColors.textPrimary,
                onBackground = appColors.textPrimary,
                error = StaticColors.error,
            ),
            content = content,
        )
    }
}
