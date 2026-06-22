package com.kzc.mimic.pages.dialogs.agent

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
import com.kzc.mimic.pages.dialogs.agent.panels.AgentAccountPanel
import com.kzc.mimic.pages.dialogs.agent.panels.TeamGamesPanel
import com.kzc.mimic.pages.dialogs.agent.panels.TeamReportPanel
import com.kzc.mimic.pages.dialogs.agent.panels.TeamStatsPanel
import com.kzc.mimic.pages.dialogs.agent.panels.TeamUsersPanel
import com.kzc.mimic.repository.Repo
import com.kzc.mimic.service.KzcClient
import com.kzc.mimic.theme.StaticColors
import com.kzc.mimic.widgets.CDialogFrame
import com.kzc.mimic.widgets.CDialogSize
import com.kzc.mimic.widgets.CTabList
import com.kzc.mimic.widgets.DialogManager
import org.koin.mp.KoinPlatform.getKoin

/** 對應 Flutter `AgentDialog`。入口：[showAgentDialog]。 */
fun showAgentDialog(initialTab: AgentTab? = null) {
    DialogManager.show { AgentDialogContent(initialTab = initialTab) }
}

@Composable
private fun AgentDialogContent(initialTab: AgentTab?) {
    val repo = remember { getKoin().get<Repo>() }
    val client = remember { getKoin().get<KzcClient>() }
    val ctrl = remember {
        AgentCtrl(repo = repo, client = client).also {
            agentDialogCtrl = it
            it.selectTab(initialTab ?: AgentTab.account)
        }
    }
    DisposableEffect(Unit) {
        onDispose { ctrl.dispose(); agentDialogCtrl = null }
    }
    val tab by ctrl.tab.collectAsState()

    CDialogFrame(title = "AGENT CENTER", size = CDialogSize.lg) {
        Row(modifier = Modifier.fillMaxWidth().height(440.dp)) {
            Box(
                modifier = Modifier
                    .width(168.dp)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
            ) {
                CTabList(
                    items = AgentTab.values().toList(),
                    selected = tab,
                    onSelect = ctrl::selectTab,
                    labelOf = { it.label },
                    assetIconOf = { it.assetIcon },
                    iconSize = 26,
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
                    AgentTab.account -> AgentAccountPanel()
                    AgentTab.teamUsers -> TeamUsersPanel()
                    AgentTab.teamStats -> TeamStatsPanel()
                    AgentTab.teamGames -> TeamGamesPanel()
                    AgentTab.teamReport -> TeamReportPanel()
                }
            }
        }
    }
}
