package com.kzc.mimic.pages.lobby

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import com.kzc.mimic.model.GameCategory
import com.kzc.mimic.pages.dialogs.auth.AuthTab
import com.kzc.mimic.pages.dialogs.auth.showAuthDialog
import com.kzc.mimic.pages.dialogs.agent.showAgentDialog
import com.kzc.mimic.pages.dialogs.announcement.showAnnouncementDialog
import com.kzc.mimic.pages.dialogs.chat.showChatDialog
import com.kzc.mimic.pages.dialogs.customer_service.showCustomerServiceDialog
import com.kzc.mimic.pages.dialogs.download.showDownloadDialog
import com.kzc.mimic.pages.dialogs.help_center.showHelpCenterDialog
import com.kzc.mimic.pages.dialogs.setting.showSettingDialog
import com.kzc.mimic.pages.dialogs.member_center.MemberCenterTab
import com.kzc.mimic.pages.dialogs.member_center.showMemberCenterDialog
import com.kzc.mimic.pages.game_play.GamePlayScreen
import com.kzc.mimic.pages.lobby.widgets.GameGrid
import com.kzc.mimic.pages.lobby.widgets.LobbyBackground
import com.kzc.mimic.pages.lobby.widgets.LobbyBottomBar
import com.kzc.mimic.pages.lobby.widgets.LobbyBottomReserve
import com.kzc.mimic.pages.lobby.widgets.LobbySidebar
import com.kzc.mimic.pages.lobby.widgets.LobbyTopBar
import com.kzc.mimic.repository.Repo
import com.kzc.mimic.service.KzcClient
import com.kzc.mimic.service.ws.WsConnectionState
import com.kzc.mimic.service.ws.WsHub
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

/**
 * 對應 Flutter `LobbyPage`。
 *
 * 棧（由底到頂）：
 *   1. [LobbyBackground] — 全屏寺廟藝術背景
 *   2. [LobbyTopBar] — 上方 70.dp，LOGO + 搜尋 + 下載 + 公告 + 設定
 *   3. 中段 Row(Sidebar + GameGrid) — 給 BottomBar 留 [LobbyBottomReserve] = 83 木板高
 *   4. [LobbyBottomBar] — 木板 + SHOP 捲軸 + 會員資訊 chip + 客服/聊天 + FAVORITE
 */
class LobbyScreen : Screen {
    @Composable
    override fun Content() {
        val nav = LocalNavigator.currentOrThrow
        val ctrl = remember { LobbyCtrl() }
        val repo: Repo = koinInject()
        val client: KzcClient = koinInject()
        val hub: WsHub = koinInject()
        val launchScope = remember { CoroutineScope(Dispatchers.Main) }
        // 第一次掛 → 注入 client、觸發 loadGames / loadCategories
        remember(client) { ctrl.bindClient(client); 0 }

        val category by ctrl.category.collectAsState()
        val games by ctrl.games.collectAsState()
        val sidebarExpanded by ctrl.sidebarExpanded.collectAsState()
        val isLogin by repo.isLogin.collectAsState()
        val chatUnread by repo.chatUnread.collectAsState()
        val wsState by hub.connectionState.collectAsState()

        DisposableEffect(Unit) {
            hub.attach()
            // WS 開啟時補拉一次未讀（對應 Flutter `Repo.refreshChatUnread` on WS open）。
            // 簡化：login 時就拉一次；之後 WS reconnect 由 WsHub 內 state 變化補。
            onDispose { ctrl.dispose() }
        }
        // login + WS open 時補一次 chat unread
        androidx.compose.runtime.LaunchedEffect(isLogin, wsState) {
            if (isLogin && wsState == WsConnectionState.open) {
                repo.refreshChatUnread(silent = true)
            }
        }

        val filteredGames = games.filter { g ->
            when (category) {
                GameCategory.recommend -> true
                GameCategory.favorite -> g.isFavorite
                GameCategory.hot -> g.isHot
                else -> g.category == category
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            // 1) Background
            LobbyBackground()

            // 2~3) Top bar + middle (Sidebar + Grid)
            Column(modifier = Modifier.fillMaxSize()) {
                LobbyTopBar(
                    isLogin = isLogin,
                    chatUnread = chatUnread,
                    onLogin = { showAuthDialog(AuthTab.Login) },
                    onSearch = { /* TODO search dialog */ },
                    onAnnouncement = { showAnnouncementDialog() },
                    onDownload = { showDownloadDialog() },
                    onHelpCenter = { showHelpCenterDialog() },
                    onAgent = {
                        if (!isLogin) showAuthDialog(AuthTab.Login)
                        else showAgentDialog()
                    },
                    onSettings = { showSettingDialog() },
                )
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(bottom = LobbyBottomReserve),
                ) {
                    LobbySidebar(
                        selected = category,
                        onSelect = ctrl::selectCategory,
                        expanded = sidebarExpanded,
                        onToggle = ctrl::toggleSidebar,
                    )
                    GameGrid(
                        games = filteredGames,
                        onLaunch = { g ->
                            if (!isLogin) {
                                showAuthDialog(AuthTab.Login)
                            } else {
                                launchScope.launch {
                                    val url = ctrl.fetchGameUrl(g.id)
                                    if (url != null) nav.push(GamePlayScreen(url))
                                }
                            }
                        },
                        onFavorite = { g ->
                            if (isLogin) ctrl.toggleFavorite(g.id)
                            else showAuthDialog(AuthTab.Login)
                        },
                        isFavoriteCategory = category == GameCategory.favorite,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // 4) Bottom bar — overlay so SHOP 上凸 / FAVORITE / chip 都疊在 grid 之上
            Box(modifier = Modifier.align(Alignment.BottomCenter)) {
                LobbyBottomBar(
                    chatUnread = chatUnread,
                    wsDisconnected = wsState != WsConnectionState.open,
                    onLogin = {
                        if (isLogin) showMemberCenterDialog()
                        else showAuthDialog(AuthTab.Login)
                    },
                    onShop = {
                        if (!isLogin) showAuthDialog(AuthTab.Login)
                        else showMemberCenterDialog(MemberCenterTab.deposit)
                    },
                    onFavorite = { ctrl.selectCategory(GameCategory.favorite) },
                    onCustomerService = { showCustomerServiceDialog() },
                    onChat = {
                        if (!isLogin) showAuthDialog(AuthTab.Login)
                        else showChatDialog()
                    },
                    onWithdraw = {
                        if (!isLogin) showAuthDialog(AuthTab.Login)
                        else showMemberCenterDialog(MemberCenterTab.withdrawal)
                    },
                )
            }
        }
    }
}
