package com.kzc.mimic.pages.dialogs.member_center

import com.kzc.mimic.enums.PaymentDirection
import com.kzc.mimic.model.request.CreateDepositRequest
import com.kzc.mimic.model.response.PageResult
import com.kzc.mimic.model.response.game.BetRecordVO
import com.kzc.mimic.model.response.payment.PaymentChannelVO
import com.kzc.mimic.model.response.wallet.DepositOrderVO
import com.kzc.mimic.model.response.wallet.TransactionVO
import com.kzc.mimic.model.response.wallet.WithdrawOrderVO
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

    // ─── Deposit orders ─────────────────────────────────────────────────
    val depositOrdersApiStream = MutableStateFlow<PageFetcher<DepositOrderVO>?>(null)
    private var depositFilter: DateFilter = DateFilter()
    fun applyDepositOrdersFilter(startDate: String? = null, endDate: String? = null, status: Int? = null) {
        depositFilter = DateFilter(startDate, endDate, status)
        val f = depositFilter
        depositOrdersApiStream.value = { page ->
            (client.getDepositOrders(
                startDate = f.startDate, endDate = f.endDate,
                status = f.status, page = page, size = 20,
            ).data) ?: PageResult()
        }
    }

    // ─── Withdraw orders ────────────────────────────────────────────────
    val withdrawOrdersApiStream = MutableStateFlow<PageFetcher<WithdrawOrderVO>?>(null)
    private var withdrawFilter: DateFilter = DateFilter()
    fun applyWithdrawOrdersFilter(startDate: String? = null, endDate: String? = null, status: Int? = null) {
        withdrawFilter = DateFilter(startDate, endDate, status)
        val f = withdrawFilter
        withdrawOrdersApiStream.value = { page ->
            (client.getWithdrawOrders(
                startDate = f.startDate, endDate = f.endDate,
                status = f.status, page = page, size = 20,
            ).data) ?: PageResult()
        }
    }

    // ─── Wallet transactions ────────────────────────────────────────────
    val transactionsApiStream = MutableStateFlow<PageFetcher<TransactionVO>?>(null)
    private var transactionsFilter: DateFilter = DateFilter()
    fun applyTransactionsFilter(startDate: String? = null, endDate: String? = null, type: Int? = null) {
        transactionsFilter = DateFilter(startDate, endDate, type)
        val f = transactionsFilter
        transactionsApiStream.value = { page ->
            (client.getTransactions(
                startDate = f.startDate, endDate = f.endDate,
                type = f.status, page = page, size = 20,
            ).data) ?: PageResult()
        }
    }

    data class DateFilter(
        val startDate: String? = null,
        val endDate: String? = null,
        val status: Int? = null,
    )

    // ─── Deposit 通道清單 + 提交 ──────────────────────────────────────
    private val _depositChannels = MutableStateFlow<List<PaymentChannelVO>>(emptyList())
    val depositChannels: StateFlow<List<PaymentChannelVO>> = _depositChannels

    private val _withdrawChannels = MutableStateFlow<List<PaymentChannelVO>>(emptyList())
    val withdrawChannels: StateFlow<List<PaymentChannelVO>> = _withdrawChannels

    suspend fun loadDepositChannels() {
        runCatching {
            client.getPaymentChannels(PaymentDirection.deposit.code).data?.let {
                _depositChannels.value = it
            }
        }
    }
    suspend fun loadWithdrawChannels() {
        runCatching {
            client.getPaymentChannels(PaymentDirection.withdraw.code).data?.let {
                _withdrawChannels.value = it
            }
        }
    }

    /** @return DepositOrderVO 成功時內含 `payUrl` 給呼叫端打開。 */
    suspend fun submitDeposit(amount: Double, channelId: Long): Result<DepositOrderVO> = runCatching {
        val req = CreateDepositRequest(amount = amount, channelId = channelId)
        val res = client.createDeposit(req)
        res.data ?: error(res.message ?: "deposit failed")
    }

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
