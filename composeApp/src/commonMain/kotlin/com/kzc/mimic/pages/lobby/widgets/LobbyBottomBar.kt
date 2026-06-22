package com.kzc.mimic.pages.lobby.widgets

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kzc.mimic.resources.Res
import com.kzc.mimic.resources.lobby_icon_lobby_cs
import com.kzc.mimic.resources.lobby_img_footer_bg
import org.jetbrains.compose.resources.painterResource

/** 對應 Flutter `kLobbyBottomReserve` — 木板高 83 設計 px。 */
val LobbyBottomReserve: Dp = 83.dp

/**
 * 對應 Flutter `LobbyBottomBar` — Figma 63:4 footer。117 高 = 83 木板 + 上凸
 * SHOP 捲軸的高度。
 *
 * 佈局（Stack）：
 *   - 底部木板（左右兩段 `img_footer_bg`，中間被 SHOP 蓋住）
 *   - SHOP 捲軸置中、上凸（[LobbyShopPlaque]）
 *   - 會員資訊 chip 在左下（[LobbyMemberInfo]）
 *   - 客服 / 聊天 兩顆圓鈕（FAVORITE 左側、上方）
 *   - FAVORITE medallion 右下（[LobbyFavoriteButton]）
 */
@Composable
fun LobbyBottomBar(
    chatUnread: Int,
    wsDisconnected: Boolean,
    onLogin: () -> Unit,
    onShop: () -> Unit,
    onFavorite: () -> Unit,
    onCustomerService: () -> Unit,
    onChat: () -> Unit,
    onWithdraw: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(117.dp),
    ) {
        // 木板 — 兩個獨立背板各佔半寬
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(83.dp)
                .align(Alignment.BottomCenter)
                .offset(y = (-5).dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                FooterSegment(modifier = Modifier.weight(1f))
                FooterSegment(modifier = Modifier.weight(1f))
            }
        }
        // SHOP 捲軸 — 置中
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter),
            contentAlignment = Alignment.BottomCenter,
        ) {
            LobbyShopPlaque(onClick = onShop)
        }
        // 會員資訊 chip — 左下，距左 49，距底 3
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 49.dp, bottom = 3.dp),
        ) {
            LobbyMemberInfo(onClick = onLogin, onWithdraw = onWithdraw)
        }
        // FAVORITE medallion — 右下，距右 46，距上 31
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 46.dp, top = 31.dp),
        ) {
            LobbyFavoriteButton(onClick = onFavorite)
        }
        // 客服 / 聊天 — FAVORITE 左側、上方對齊（距上 42 = 31+11）
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(
                    end = (46 + LobbyFavoriteButtonWidth.value + 33).dp,
                    top = 42.dp,
                ),
        ) {
            Row(verticalAlignment = Alignment.Top) {
                LobbyRoundIconButton(
                    asset = Res.drawable.lobby_icon_lobby_cs,
                    label = "Customer Service",
                    caption = "Support",
                    captionGap = (-6).dp,
                    size = 54.dp,
                    onClick = onCustomerService,
                )
                Spacer(Modifier.width(14.dp))
                LobbyChatButton(
                    onClick = onChat,
                    unread = chatUnread,
                    disconnected = wsDisconnected,
                    captionGap = (-6).dp,
                )
            }
        }
    }
}

@Composable
private fun FooterSegment(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(Res.drawable.lobby_img_footer_bg),
        contentDescription = null,
        modifier = modifier.fillMaxHeight(),
        contentScale = ContentScale.FillBounds,
    )
}
