package com.kzc.mimic.pages.lobby.widgets

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.kzc.mimic.resources.Res
import com.kzc.mimic.resources.lobby_icon_lobby_download
import com.kzc.mimic.resources.lobby_icon_lobby_notice
import com.kzc.mimic.resources.lobby_img_lobby_logo
import com.kzc.mimic.resources.settings_icon_settings
import org.jetbrains.compose.resources.painterResource

/**
 * 對應 Flutter `LobbyTopBar` — Figma KZC_Chinesestyle 63:4。佈局左→右：
 *   [LOGO 150×60] [search] ... [auth strip?] [Download 46×46] [Announcement 46×46] [Menu]
 *
 * v1 簡化：搜尋框 / 竹簡選單下拉先用 placeholder，後續 e3 補上。
 */
@Composable
fun LobbyTopBar(
    isLogin: Boolean,
    chatUnread: Int = 0,
    announcementUnread: Int = 0,
    onLogin: () -> Unit,
    onSearch: () -> Unit,
    onAnnouncement: () -> Unit,
    onDownload: () -> Unit,
    onSettings: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(70.dp)
            .padding(start = 20.dp, end = 17.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            // LOGO — 150×60，距上 10.dp（top 區段對齊）。
            Box(
                modifier = Modifier
                    .padding(top = 10.dp)
                    .size(150.dp, 60.dp),
            ) {
                Image(
                    painter = painterResource(Res.drawable.lobby_img_lobby_logo),
                    contentDescription = "KZC",
                    modifier = Modifier.fillMaxWidth(),
                    contentScale = ContentScale.Fit,
                )
            }
            // TODO: 搜尋捲軸（lobby_search_scroll.dart 對應）。
            Spacer(Modifier.weight(1f))
            // 未登入 → Auth strip（先用 placeholder Login 圓鈕）。
            if (!isLogin) {
                LobbyAuthStripPlaceholder(onLogin = onLogin)
                Spacer(Modifier.width(11.dp))
            }
            // 下載（web 限定，KMP 端先一律顯示）。
            LobbyRoundIconButton(
                asset = Res.drawable.lobby_icon_lobby_download,
                label = "Download",
                onClick = onDownload,
                size = 46.dp,
            )
            Spacer(Modifier.width(16.dp))
            LobbyRoundIconButton(
                asset = Res.drawable.lobby_icon_lobby_notice,
                label = "Announcements",
                unread = announcementUnread,
                onClick = onAnnouncement,
                size = 46.dp,
            )
            Spacer(Modifier.width(16.dp))
            // TODO: 竹簡選單下拉（lobby_menu_dropdown.dart 對應）— 目前直接用 icon_settings。
            Box(
                modifier = Modifier
                    .padding(top = 6.dp)
                    .size(46.dp, 60.dp),
            ) {
                Image(
                    painter = painterResource(Res.drawable.settings_icon_settings),
                    contentDescription = "Menu",
                    modifier = Modifier.fillMaxWidth(),
                    contentScale = ContentScale.Fit,
                )
            }
        }
    }
}
