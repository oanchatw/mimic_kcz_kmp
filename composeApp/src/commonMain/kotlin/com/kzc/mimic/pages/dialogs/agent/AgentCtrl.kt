package com.kzc.mimic.pages.dialogs.agent

import com.kzc.mimic.repository.Repo
import com.kzc.mimic.service.KzcClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * 對應 Flutter `AgentCtrl`。所有 panel 共用的 state hub。
 * v1 殼：只有 tabSubject + 占位 flow。
 */
class AgentCtrl(
    private val repo: Repo,
    private val client: KzcClient,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val _tab = MutableStateFlow(AgentTab.account)
    val tab: StateFlow<AgentTab> = _tab

    fun selectTab(t: AgentTab) { _tab.value = t }

    fun dispose() { scope.cancel() }
}
