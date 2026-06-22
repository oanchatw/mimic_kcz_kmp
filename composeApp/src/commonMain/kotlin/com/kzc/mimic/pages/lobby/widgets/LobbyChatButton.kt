package com.kzc.mimic.pages.lobby.widgets

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kzc.mimic.resources.Res
import com.kzc.mimic.resources.lobby_icon_lobby_chat

/**
 * 對應 Flutter `LobbyChatButton`。
 * 聊天圓鈕 + 未讀紅泡 + WS 斷線指示。
 */
@Composable
fun LobbyChatButton(
    onClick: () -> Unit,
    unread: Int = 0,
    disconnected: Boolean = false,
    size: Dp = 54.dp,
    captionGap: Dp = 2.dp,
) {
    LobbyRoundIconButton(
        asset = Res.drawable.lobby_icon_lobby_chat,
        label = "Chat",
        caption = "Chatting",
        captionGap = captionGap,
        size = size,
        unread = unread,
        disconnected = disconnected,
        onClick = onClick,
    )
}
