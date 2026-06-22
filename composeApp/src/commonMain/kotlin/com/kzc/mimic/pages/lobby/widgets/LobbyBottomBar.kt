package com.kzc.mimic.pages.lobby.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.HeadsetMic
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kzc.mimic.theme.StaticColors

/**
 * 對應 Flutter `lib/pages/lobby/widgets/lobby_bottom_bar.dart`。
 * 左：客服 + 聊天兩顆圓鈕；中：FAVORITE 金獎章；右：其他 entry。
 */
@Composable
fun LobbyBottomBar(
    chatUnread: Int,
    wsDisconnected: Boolean,
    onCustomerService: () -> Unit,
    onChat: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(Brush.verticalGradient(listOf(StaticColors.woodDark, StaticColors.woodLight)))
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LobbyRoundIconButton(icon = Icons.Rounded.HeadsetMic, onClick = onCustomerService)
        Spacer(Modifier.width(8.dp))
        LobbyRoundIconButton(
            icon = Icons.Rounded.Chat,
            onClick = onChat,
            unread = chatUnread,
            disconnected = wsDisconnected,
        )
        Spacer(Modifier.weight(1f))
        FavoriteMedallion()
        Spacer(Modifier.weight(1f))
    }
}

@Composable
private fun FavoriteMedallion() {
    Box(
        modifier = Modifier
            .size(48.dp)
            .background(
                Brush.radialGradient(listOf(StaticColors.gold, StaticColors.goldDark)),
                CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text("★", color = StaticColors.redDeep, fontWeight = FontWeight.Black, fontSize = 22.sp)
    }
}
