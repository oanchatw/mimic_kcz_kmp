package com.kzc.mimic.pages.dialogs.agent

import com.kzc.mimic.model.response.PageResult
import com.kzc.mimic.model.response.agent.AgentInfoVO
import com.kzc.mimic.model.response.agent.AgentSelfRebateRateVO
import com.kzc.mimic.model.response.agent.InviteLinkVO
import com.kzc.mimic.model.response.agent.TeamGameRecordVO
import com.kzc.mimic.model.response.agent.TeamMemberVO
import com.kzc.mimic.model.response.agent.TeamProfitVO
import com.kzc.mimic.model.response.agent.TeamStatsVO
import com.kzc.mimic.repository.Repo
import com.kzc.mimic.service.KzcClient
import com.kzc.mimic.widgets.page_list.PageFetcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * 對應 Flutter `AgentCtrl`。所有 panel 共用的 state hub。
 */
class AgentCtrl(
    private val repo: Repo,
    private val client: KzcClient,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val _tab = MutableStateFlow(AgentTab.account)
    val tab: StateFlow<AgentTab> = _tab

    // Account 區 — agentInfo / selfRebateRates / inviteLinks
    private val _agentInfo = MutableStateFlow<AgentInfoVO?>(null)
    val agentInfo: StateFlow<AgentInfoVO?> = _agentInfo

    private val _selfRebateRates = MutableStateFlow<List<AgentSelfRebateRateVO>>(emptyList())
    val selfRebateRates: StateFlow<List<AgentSelfRebateRateVO>> = _selfRebateRates

    private val _inviteLinks = MutableStateFlow<List<InviteLinkVO>>(emptyList())
    val inviteLinks: StateFlow<List<InviteLinkVO>> = _inviteLinks

    // TeamStats 區
    private val _teamStats = MutableStateFlow<TeamStatsVO?>(null)
    val teamStats: StateFlow<TeamStatsVO?> = _teamStats

    // TeamUsers / Games / Report 三條分頁 fetcher
    val teamMembersApiStream = MutableStateFlow<PageFetcher<TeamMemberVO>?>(null)
    val teamGameRecordsApiStream = MutableStateFlow<PageFetcher<TeamGameRecordVO>?>(null)
    val teamProfitApiStream = MutableStateFlow<PageFetcher<TeamProfitVO>?>(null)

    fun selectTab(t: AgentTab) {
        _tab.value = t
        ensureLoaded(t)
    }

    private fun ensureLoaded(t: AgentTab) {
        when (t) {
            AgentTab.account -> {
                scope.launch { loadAgentInfo() }
                scope.launch { loadSelfRebateRates() }
                scope.launch { loadInviteLinks() }
            }
            AgentTab.teamStats -> scope.launch { loadTeamStats() }
            AgentTab.teamUsers -> if (teamMembersApiStream.value == null) applyTeamMembersFilter()
            AgentTab.teamGames -> if (teamGameRecordsApiStream.value == null) applyTeamGamesFilter()
            AgentTab.teamReport -> if (teamProfitApiStream.value == null) applyTeamReportFilter()
        }
    }

    suspend fun loadAgentInfo() {
        runCatching { client.getAgentInfo().data?.let { _agentInfo.value = it } }
    }
    suspend fun loadSelfRebateRates() {
        runCatching { client.getAgentSelfRebateRates().data?.let { _selfRebateRates.value = it } }
    }
    suspend fun loadInviteLinks() {
        runCatching { client.listInviteLinks().data?.let { _inviteLinks.value = it } }
    }
    suspend fun loadTeamStats(startDate: String? = null, endDate: String? = null) {
        runCatching { client.getTeamStats(startDate, endDate).data?.let { _teamStats.value = it } }
    }

    fun applyTeamMembersFilter(username: String? = null, type: Int? = null, layer: Int? = null) {
        teamMembersApiStream.value = { page ->
            val res = client.getTeamMembers(username, type, layer, page, 20)
            res.data?.list ?: PageResult()
        }
    }

    fun applyTeamGamesFilter(
        startDate: String? = null, endDate: String? = null,
        username: String? = null, merchantCode: String? = null,
    ) {
        teamGameRecordsApiStream.value = { page ->
            (client.getTeamGameRecords(
                startDate, endDate, username, merchantCode, page, 20,
            ).data) ?: PageResult()
        }
    }

    fun applyTeamReportFilter(startDate: String? = null, endDate: String? = null) {
        teamProfitApiStream.value = { page ->
            (client.getTeamProfitReport(startDate, endDate, page, 20).data) ?: PageResult()
        }
    }

    fun dispose() { scope.cancel() }
}

/** Helper：當前 dialog 內共用的 ctrl 實例。 */
internal var agentDialogCtrl: AgentCtrl? = null
fun agentCtrl(): AgentCtrl = agentDialogCtrl ?: error("AgentCtrl not initialized")
