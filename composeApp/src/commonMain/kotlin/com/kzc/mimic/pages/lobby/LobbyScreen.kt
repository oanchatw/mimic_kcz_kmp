package com.kzc.mimic.pages.lobby

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import cafe.adriel.voyager.core.screen.Screen
import com.kzc.mimic.env.Env
import com.kzc.mimic.pages.lobby.widgets.GameGrid
import com.kzc.mimic.pages.lobby.widgets.LobbyBottomBar
import com.kzc.mimic.pages.lobby.widgets.LobbySidebar
import com.kzc.mimic.pages.lobby.widgets.LobbyTopBar
import com.kzc.mimic.pages.dialogs.auth.AuthTab
import com.kzc.mimic.pages.dialogs.auth.showAuthDialog
import com.kzc.mimic.repository.Repo
import com.kzc.mimic.service.ws.WsConnectionState
import com.kzc.mimic.service.ws.WsHub
import com.kzc.mimic.theme.StaticColors
import org.koin.compose.koinInject

/**
 * 對應 Flutter `LobbyPage`。
 *
 * 版面：
 *   ┌─────────────────────────────────────────────────────────┐
 *   │ TopBar  brand · balance · 公告 / 下載 / 設定              │
 *   ├──────┬──────────────────────────────────────────────────┤
 *   │ Side │  GameGrid (4×N)                                  │
 *   │ bar  │                                                  │
 *   ├──────┴──────────────────────────────────────────────────┤
 *   │ BottomBar  客服 / 聊天 · ★ · ...                          │
 *   └─────────────────────────────────────────────────────────┘
 */
class LobbyScreen : Screen {
    @Composable
    override fun Content() {
        val ctrl = remember { LobbyCtrl() }
        val repo: Repo = koinInject()
        val hub: WsHub = koinInject()

        val category by ctrl.category.collectAsState()
        val games by ctrl.games.collectAsState()
        val sidebarExpanded by ctrl.sidebarExpanded.collectAsState()
        val isLogin by repo.isLogin.collectAsState()
        val wallet by repo.wallet.collectAsState()
        val chatUnread by repo.chatUnread.collectAsState()
        val wsState by hub.connectionState.collectAsState()

        DisposableEffect(Unit) {
            hub.attach()
            onDispose { ctrl.dispose() }
        }

        val balanceText = wallet?.balance?.let { Env.CURRENCY_SYMBOL + it.toString() }
            ?: "${Env.CURRENCY_SYMBOL}0.00"

        Box(
            modifier = Modifier.fillMaxSize().background(
                Brush.radialGradient(listOf(StaticColors.panelMaroon, StaticColors.panelMaroonDark)),
            ),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                LobbyTopBar(
                    isLogin = isLogin,
                    balance = balanceText,
                    onLogin = { showAuthDialog(AuthTab.Login) },
                    onDeposit = { /* TODO open Member Center / Deposit */ },
                    onAnnouncement = { /* TODO announcement dialog */ },
                    onDownload = { /* TODO download dialog */ },
                    onSettings = { /* TODO settings menu */ },
                )
                Row(modifier = Modifier.fillMaxSize().weight(1f)) {
                    LobbySidebar(
                        selected = category,
                        onSelect = ctrl::selectCategory,
                        expanded = sidebarExpanded,
                    )
                    GameGrid(
                        games = games.filter {
                            category == com.kzc.mimic.model.GameCategory.recommend || it.category == category ||
                                (category == com.kzc.mimic.model.GameCategory.favorite && it.isFavorite) ||
                                (category == com.kzc.mimic.model.GameCategory.hot && it.isHot)
                        },
                        onLaunch = { /* TODO openGameUrl(g) */ },
                        modifier = Modifier.weight(1f).fillMaxSize(),
                    )
                }
                LobbyBottomBar(
                    chatUnread = chatUnread,
                    wsDisconnected = wsState != WsConnectionState.open,
                    onCustomerService = { /* TODO customer service iframe */ },
                    onChat = { /* TODO chat dialog */ },
                )
            }
        }
    }
}
