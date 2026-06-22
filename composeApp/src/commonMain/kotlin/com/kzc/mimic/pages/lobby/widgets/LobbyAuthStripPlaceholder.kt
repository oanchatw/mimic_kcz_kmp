package com.kzc.mimic.pages.lobby.widgets

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable

/**
 * 對應 Flutter `LobbyAuthStrip` — 訪客時 top bar 對應槽位，原檔已 `SizedBox.shrink()`。
 * 登入入口走底部 [LobbyMemberInfo]（chip 對訪客時點擊 → AuthDialog）。
 */
@Composable
fun LobbyAuthStripPlaceholder(onLogin: () -> Unit) {
    Box(androidx.compose.ui.Modifier)
}
