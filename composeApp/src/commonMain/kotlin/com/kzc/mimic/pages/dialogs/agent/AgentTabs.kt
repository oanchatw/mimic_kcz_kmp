package com.kzc.mimic.pages.dialogs.agent

import com.kzc.mimic.resources.Res
import com.kzc.mimic.resources.agent_center_icon_ag_account
import com.kzc.mimic.resources.agent_center_icon_ag_team_games
import com.kzc.mimic.resources.agent_center_icon_ag_team_report
import com.kzc.mimic.resources.agent_center_icon_ag_team_stats
import com.kzc.mimic.resources.agent_center_icon_ag_team_users
import org.jetbrains.compose.resources.DrawableResource

/** 對應 Flutter `AgentTab` enum（v1.2 移除了 `teamLedger`）。 */
enum class AgentTab(val label: String, val assetIcon: DrawableResource) {
    account("Agent Account", Res.drawable.agent_center_icon_ag_account),
    teamUsers("Users", Res.drawable.agent_center_icon_ag_team_users),
    teamStats("Statistics", Res.drawable.agent_center_icon_ag_team_stats),
    teamGames("Game Records", Res.drawable.agent_center_icon_ag_team_games),
    teamReport("P&L Report", Res.drawable.agent_center_icon_ag_team_report),
}
