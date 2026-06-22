package com.kzc.mimic.pages.dialogs.member_center

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kzc.mimic.pages.dialogs.member_center.panels.AccountRecordsPanel
import com.kzc.mimic.pages.dialogs.member_center.panels.BetRecordsPanel
import com.kzc.mimic.pages.dialogs.member_center.panels.DepositPanel
import com.kzc.mimic.pages.dialogs.member_center.panels.MyAccountPanel
import com.kzc.mimic.pages.dialogs.member_center.panels.ProfitLossPanel
import com.kzc.mimic.pages.dialogs.member_center.panels.WithdrawalPanel
import com.kzc.mimic.repository.Repo
import com.kzc.mimic.service.KzcClient
import com.kzc.mimic.theme.StaticColors
import com.kzc.mimic.widgets.CDialogFrame
import com.kzc.mimic.widgets.CDialogSize
import com.kzc.mimic.widgets.CTabList
import com.kzc.mimic.widgets.DialogManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.koin.core.context.GlobalContext
import org.koin.mp.KoinPlatform.getKoin

/**
 * 對應 Flutter `MemberCenterDialog` — 左 rail（168.dp）+ 右 pane。
 * 入口：[showMemberCenterDialog]。
 *
 * Ctrl 走 Koin scope — 由 dialog 開啟時建立、關閉時 dispose。BetRecordsPanel
 * 等 panel 直接從 Koin 取同一個 ctrl 實例。
 */
private var dialogCtrl: MemberCenterCtrl? = null

fun memberCenterCtrl(): MemberCenterCtrl =
    dialogCtrl ?: error("MemberCenterCtrl not initialized")

fun showMemberCenterDialog(initialTab: MemberCenterTab? = null) {
    DialogManager.show {
        MemberCenterDialogContent(initialTab = initialTab)
    }
}

@Composable
private fun MemberCenterDialogContent(initialTab: MemberCenterTab?) {
    val repo = remember { getKoin().get<Repo>() }
    val client = remember { getKoin().get<KzcClient>() }
    val ctrl = remember {
        MemberCenterCtrl(repo = repo, client = client).also {
            dialogCtrl = it
            if (initialTab != null) it.selectTab(initialTab)
        }
    }
    val warmScope = remember { CoroutineScope(SupervisorJob() + Dispatchers.Default) }
    DisposableEffect(Unit) {
        warmScope.launch { ctrl.loadRecentDeposits() }
        warmScope.launch { ctrl.loadRecentWithdrawals() }
        onDispose {
            warmScope.cancel()
            ctrl.dispose()
            dialogCtrl = null
        }
    }
    val tab by ctrl.tab.collectAsState()
    CDialogFrame(title = "MEMBER CENTER", size = CDialogSize.lg) {
        Row(modifier = Modifier.fillMaxWidth().height(440.dp)) {
            // 左 rail
            Box(
                modifier = Modifier
                    .width(168.dp)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
            ) {
                CTabList(
                    items = MemberCenterTab.values().toList(),
                    selected = tab,
                    onSelect = ctrl::selectTab,
                    labelOf = { it.label },
                    assetIconOf = { it.assetIcon },
                    iconSize = 31,
                )
            }
            Spacer(Modifier.width(13.dp))
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(StaticColors.goldDark),
            )
            Spacer(Modifier.width(13.dp))
            Box(
                modifier = Modifier.weight(1f).fillMaxHeight().padding(end = 4.dp),
            ) {
                when (tab) {
                    MemberCenterTab.myAccount -> MyAccountPanel()
                    MemberCenterTab.deposit -> DepositPanel()
                    MemberCenterTab.withdrawal -> WithdrawalPanel()
                    MemberCenterTab.betRecords -> BetRecordsPanel()
                    MemberCenterTab.accountRecords -> AccountRecordsPanel()
                    MemberCenterTab.profitLoss -> ProfitLossPanel()
                }
            }
        }
    }
}
