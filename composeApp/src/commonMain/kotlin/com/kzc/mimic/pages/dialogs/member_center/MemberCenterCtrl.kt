package com.kzc.mimic.pages.dialogs.member_center

import com.kzc.mimic.model.response.PageResult
import com.kzc.mimic.model.response.game.BetRecordVO
import com.kzc.mimic.repository.Repo
import com.kzc.mimic.service.KzcClient
import com.kzc.mimic.widgets.page_list.PageFetcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * 對應 Flutter `MemberCenterCtrl`。所有 panel 共用的 state hub — tab 選擇、
 * recent deposit / withdrawal 清單、分頁清單 fetcher 等。
 */
class MemberCenterCtrl(
    private val repo: Repo,
    private val client: KzcClient,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val _tab = MutableStateFlow(MemberCenterTab.myAccount)
    val tab: StateFlow<MemberCenterTab> = _tab

    private val _accountRecordTab = MutableStateFlow(AccountRecordTab.transactions)
    val accountRecordTab: StateFlow<AccountRecordTab> = _accountRecordTab

    // Recent lists placeholder
    private val _recentDeposits = MutableStateFlow<List<Any>>(emptyList())
    val recentDeposits: StateFlow<List<Any>> = _recentDeposits

    private val _recentWithdrawals = MutableStateFlow<List<Any>>(emptyList())
    val recentWithdrawals: StateFlow<List<Any>> = _recentWithdrawals

    // ─── BetRecords 分頁 fetcher（對應 Flutter `betRecordsApiStream`） ─────────
    val betRecordsApiStream = MutableStateFlow<PageFetcher<BetRecordVO>?>(null)
    private var betFilter: BetFilter = BetFilter()

    data class BetFilter(
        val startDate: String? = null,
        val endDate: String? = null,
        val merchantCode: String? = null,
    )

    fun applyBetRecordsFilter(
        startDate: String? = betFilter.startDate,
        endDate: String? = betFilter.endDate,
        merchantCode: String? = betFilter.merchantCode,
    ) {
        betFilter = BetFilter(startDate, endDate, merchantCode)
        val f = betFilter
        val fetcher: PageFetcher<BetRecordVO> = { page ->
            val res = client.getBetRecords(
                startDate = f.startDate,
                endDate = f.endDate,
                merchantCode = f.merchantCode,
                page = page,
                size = 20,
            )
            res.data ?: PageResult()
        }
        betRecordsApiStream.value = fetcher
    }

    fun reloadBetRecords() = applyBetRecordsFilter()

    fun selectTab(t: MemberCenterTab) { _tab.value = t }
    fun selectAccountRecordTab(t: AccountRecordTab) { _accountRecordTab.value = t }

    suspend fun loadRecentDeposits() {
        runCatching {
            val res = client.getDepositOrders(page = 1, size = 5)
            res.data?.list?.let { _recentDeposits.value = it }
        }
    }

    suspend fun loadRecentWithdrawals() {
        runCatching {
            val res = client.getWithdrawOrders(page = 1, size = 5)
            res.data?.list?.let { _recentWithdrawals.value = it }
        }
    }

    fun dispose() { scope.cancel() }
}
