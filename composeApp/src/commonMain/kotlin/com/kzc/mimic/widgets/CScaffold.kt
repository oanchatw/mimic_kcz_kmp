package com.kzc.mimic.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.kzc.mimic.theme.LocalAppColors

/**
 * 對應 Flutter `CScaffold` — 整頁 root（dark casino bg + no keyboard
 * resize）。Compose 端不需要 Scaffold 那套 AppBar，純黑底層 + 內容置中即可。
 *
 * Letter-box / fixed-canvas 縮放邏輯統一放在 `App.kt` 的 root，這層只負責背景。
 */
@Composable
fun CScaffold(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val colors = LocalAppColors.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bgPage),
    ) {
        content()
    }
}
