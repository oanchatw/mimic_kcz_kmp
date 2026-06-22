package com.kzc.mimic.pages.dialogs.member_center.panels

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kzc.mimic.enums.DepositStatus
import com.kzc.mimic.enums.TxType
import com.kzc.mimic.enums.WithdrawStatus
import com.kzc.mimic.i18n.tr
import com.kzc.mimic.model.response.wallet.DepositOrderVO
import com.kzc.mimic.model.response.wallet.TransactionVO
import com.kzc.mimic.model.response.wallet.WithdrawOrderVO
import com.kzc.mimic.pages.dialogs.member_center.AccountRecordTab
import com.kzc.mimic.pages.dialogs.member_center.memberCenterCtrl
import com.kzc.mimic.pages.dialogs.member_center.widgets.BodyCell
import com.kzc.mimic.pages.dialogs.member_center.widgets.HeaderCell
import com.kzc.mimic.pages.dialogs.member_center.widgets.RecordTableHeader
import com.kzc.mimic.pages.dialogs.member_center.widgets.RecordTableRow
import com.kzc.mimic.theme.AppFonts
import com.kzc.mimic.theme.StaticColors
import com.kzc.mimic.widgets.MemberSectionTitle
import com.kzc.mimic.widgets.date_range.DateRangeDropdown
import com.kzc.mimic.widgets.date_range.DateRangeFilter
import com.kzc.mimic.widgets.date_range.DateRangePreset
import com.kzc.mimic.widgets.page_list.CStreamPageListView

/**
 * 對應 Flutter `AccountRecordsPanel` — 三子頁（交易 / 存款 / 提款）+ 日期 filter。
 */
@Composable
fun AccountRecordsPanel(modifier: Modifier = Modifier) {
    val ctrl = remember { memberCenterCtrl() }
    val subTab by ctrl.accountRecordTab.collectAsState()
    val filter = remember { DateRangeFilter(initialPreset = DateRangePreset.last30Days) }

    LaunchedEffect(subTab, filter.preset) {
        val r = filter.effectiveRange
        when (subTab) {
            AccountRecordTab.transactions -> ctrl.applyTransactionsFilter(r.startYMdHms, r.endYMdHms)
            AccountRecordTab.deposits -> ctrl.applyDepositOrdersFilter(r.startYMdHms, r.endYMdHms)
            AccountRecordTab.withdrawals -> ctrl.applyWithdrawOrdersFilter(r.startYMdHms, r.endYMdHms)
        }
    }

    Column(
        modifier = modifier.fillMaxSize().padding(end = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        MemberSectionTitle("Account Log")
        SubTabs(selected = subTab, onSelect = ctrl::selectAccountRecordTab)
        Row {
            DateRangeDropdown(value = filter.preset, onChanged = {
                filter.selectPreset(it)
                val r = filter.effectiveRange
                when (subTab) {
                    AccountRecordTab.transactions -> ctrl.applyTransactionsFilter(r.startYMdHms, r.endYMdHms)
                    AccountRecordTab.deposits -> ctrl.applyDepositOrdersFilter(r.startYMdHms, r.endYMdHms)
                    AccountRecordTab.withdrawals -> ctrl.applyWithdrawOrdersFilter(r.startYMdHms, r.endYMdHms)
                }
            })
        }
        when (subTab) {
            AccountRecordTab.transactions -> TransactionsBody()
            AccountRecordTab.deposits -> DepositsBody()
            AccountRecordTab.withdrawals -> WithdrawalsBody()
        }
    }
}

@Composable
private fun SubTabs(selected: AccountRecordTab, onSelect: (AccountRecordTab) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth()) {
        for (t in AccountRecordTab.values()) {
            val active = t == selected
            Column(
                modifier = Modifier.weight(1f).clickable(onClick = { onSelect(t) }).padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    t.label.tr(),
                    style = TextStyle(
                        fontSize = 13.sp,
                        fontWeight = if (active) FontWeight.W800 else FontWeight.W500,
                        color = if (active) StaticColors.goldText else StaticColors.goldText.copy(alpha = 0.6f),
                        fontFamily = AppFonts.montserrat(),
                    ),
                )
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(2.dp)
                        .background(
                            if (active) StaticColors.redAccent else Color.Transparent,
                        ),
                )
            }
        }
    }
}

@Composable
private fun ColumnScope.TransactionsBody() {
    val ctrl = memberCenterCtrl()
    RecordTableHeader {
        HeaderCell("Time", 2f)
        HeaderCell("Type", 1.5f)
        HeaderCell("Amount", 1f, alignEnd = true)
        HeaderCell("Balance", 1.5f, alignEnd = true)
        HeaderCell("Remark", 2f)
    }
    Spacer(Modifier.height(2.dp))
    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
        CStreamPageListView(
            apiStream = ctrl.transactionsApiStream,
            itemBuilder = { _, v -> TxRow(v) },
            emptyHint = "No transactions",
        )
    }
}

@Composable
private fun ColumnScope.DepositsBody() {
    val ctrl = memberCenterCtrl()
    RecordTableHeader {
        HeaderCell("Time", 2f)
        HeaderCell("Order No", 2f)
        HeaderCell("Amount", 1f, alignEnd = true)
        HeaderCell("Status", 1.5f)
        HeaderCell("Channel", 1.5f)
    }
    Spacer(Modifier.height(2.dp))
    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
        CStreamPageListView(
            apiStream = ctrl.depositOrdersApiStream,
            itemBuilder = { _, v -> DepositRow(v) },
            emptyHint = "No deposit records",
        )
    }
}

@Composable
private fun ColumnScope.WithdrawalsBody() {
    val ctrl = memberCenterCtrl()
    RecordTableHeader {
        HeaderCell("Time", 2f)
        HeaderCell("Order No", 2f)
        HeaderCell("Amount", 1f, alignEnd = true)
        HeaderCell("Status", 1.5f)
        HeaderCell("Bank", 1.5f)
    }
    Spacer(Modifier.height(2.dp))
    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
        CStreamPageListView(
            apiStream = ctrl.withdrawOrdersApiStream,
            itemBuilder = { _, v -> WithdrawalRowSimple(v) },
            emptyHint = "No withdrawal records",
        )
    }
}

@Composable
private fun TxRow(v: TransactionVO) {
    val type = TxType.fromCode(v.type)
    RecordTableRow {
        BodyCell(formatTime(v.createdAt), 2f)
        BodyCell(type.label.tr(), 1.5f)
        BodyCell(
            formatMoney(v.amount), 1f, alignEnd = true,
            color = if (type.isCredit) StaticColors.greenLight else StaticColors.redAccent,
        )
        BodyCell(formatMoney(v.balanceAfter), 1.5f, alignEnd = true)
        BodyCell(v.remark.orEmpty(), 2f)
    }
}

@Composable
private fun DepositRow(o: DepositOrderVO) {
    val status = DepositStatus.fromCode(o.status)
    RecordTableRow {
        BodyCell(formatTime(o.createdAt), 2f)
        BodyCell(o.orderNo.orEmpty(), 2f)
        BodyCell(formatMoney(o.amount), 1f, alignEnd = true)
        BodyCell(
            status.label.tr(), 1.5f,
            color = when (status) {
                DepositStatus.succeeded -> StaticColors.greenLight
                DepositStatus.failed, DepositStatus.cancelled, DepositStatus.timeout -> StaticColors.redAccent
                else -> StaticColors.goldText
            },
        )
        BodyCell(o.channelName.orEmpty(), 1.5f)
    }
}

@Composable
private fun WithdrawalRowSimple(o: WithdrawOrderVO) {
    val status = WithdrawStatus.fromCode(o.status)
    RecordTableRow {
        BodyCell(formatTime(o.createdAt), 2f)
        BodyCell(o.orderNo.orEmpty(), 2f)
        BodyCell(formatMoney(o.amount), 1f, alignEnd = true)
        BodyCell(
            status.label.tr(), 1.5f,
            color = when (status) {
                WithdrawStatus.succeeded -> StaticColors.greenLight
                WithdrawStatus.failed, WithdrawStatus.rejected -> StaticColors.redAccent
                else -> StaticColors.goldText
            },
        )
        BodyCell(o.bankName.orEmpty(), 1.5f)
    }
}

typealias ColumnScope = androidx.compose.foundation.layout.ColumnScope
