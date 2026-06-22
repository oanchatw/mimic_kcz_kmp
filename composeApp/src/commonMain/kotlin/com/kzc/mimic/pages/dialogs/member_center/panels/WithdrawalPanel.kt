package com.kzc.mimic.pages.dialogs.member_center.panels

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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kzc.mimic.enums.WithdrawStatus
import com.kzc.mimic.i18n.tr
import com.kzc.mimic.model.response.wallet.WithdrawOrderVO
import com.kzc.mimic.pages.dialogs.member_center.memberCenterCtrl
import com.kzc.mimic.pages.dialogs.member_center.widgets.BodyCell
import com.kzc.mimic.pages.dialogs.member_center.widgets.HeaderCell
import com.kzc.mimic.pages.dialogs.member_center.widgets.RecordTableHeader
import com.kzc.mimic.pages.dialogs.member_center.widgets.RecordTableRow
import com.kzc.mimic.repository.Repo
import com.kzc.mimic.theme.AppFonts
import com.kzc.mimic.theme.StaticColors
import com.kzc.mimic.widgets.BtnType
import com.kzc.mimic.widgets.CButton
import com.kzc.mimic.widgets.CInputter
import com.kzc.mimic.widgets.MemberSectionTitle
import com.kzc.mimic.widgets.date_range.DateRangeDropdown
import com.kzc.mimic.widgets.date_range.DateRangeFilter
import com.kzc.mimic.widgets.date_range.DateRangePreset
import com.kzc.mimic.widgets.page_list.CStreamPageListView
import org.koin.mp.KoinPlatform.getKoin

/**
 * 對應 Flutter `WithdrawalPanel` — 提款表單 + 近期紀錄。
 * v1：金額 + 銀行卡 id + 資金密碼 + Submit；近期紀錄走真實分頁清單。
 */
@Composable
fun WithdrawalPanel(modifier: Modifier = Modifier) {
    val ctrl = remember { memberCenterCtrl() }
    val repo = remember { getKoin().get<Repo>() }
    val wallet by repo.wallet.collectAsState()

    var amount by remember { mutableStateOf("") }
    var bankCardId by remember { mutableStateOf("") }
    var fundPassword by remember { mutableStateOf("") }
    val filter = remember { DateRangeFilter(initialPreset = DateRangePreset.last30Days) }

    LaunchedEffect(Unit) {
        ctrl.applyWithdrawOrdersFilter(
            startDate = filter.effectiveRange.startYMdHms,
            endDate = filter.effectiveRange.endYMdHms,
        )
    }

    Column(
        modifier = modifier.fillMaxSize().padding(end = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        MemberSectionTitle("Withdrawal Info")
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Text(
                "Balance: ${formatMoney(wallet?.balance)}",
                style = TextStyle(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.W700,
                    color = StaticColors.goldText,
                    fontFamily = AppFonts.montserrat(),
                ),
            )
        }
        MemberSectionTitle("Amount")
        CInputter(
            value = amount,
            onValueChange = { amount = it.filter { c -> c.isDigit() || c == '.' } },
            placeholder = "Amount",
        )
        MemberSectionTitle("Bank Card")
        CInputter(
            value = bankCardId,
            onValueChange = { bankCardId = it.filter { c -> c.isDigit() } },
            placeholder = "Bank card id (TODO: replace with picker)",
        )
        MemberSectionTitle("Fund Password")
        CInputter(
            value = fundPassword,
            onValueChange = { fundPassword = it },
            placeholder = "Fund password",
            isPassword = true,
        )
        CButton(
            text = "Submit".tr(),
            onClick = { /* TODO call ctrl.submitWithdraw(...) */ },
            type = BtnType.action,
            width = 200,
            height = 40,
        )
        MemberSectionTitle("Recent Withdrawals")
        Row {
            DateRangeDropdown(value = filter.preset, onChanged = {
                filter.selectPreset(it)
                ctrl.applyWithdrawOrdersFilter(
                    startDate = filter.effectiveRange.startYMdHms,
                    endDate = filter.effectiveRange.endYMdHms,
                )
            })
        }
        // Table header
        RecordTableHeader {
            HeaderCell("Time", 2f)
            HeaderCell("Amount", 1.5f, alignEnd = true)
            HeaderCell("Status", 1.5f)
            HeaderCell("Bank", 2f)
        }
        Spacer(Modifier.height(2.dp))
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            CStreamPageListView(
                apiStream = ctrl.withdrawOrdersApiStream,
                itemBuilder = { _, item -> WithdrawRow(item) },
                emptyHint = "No withdrawal records",
            )
        }
    }
}

@Composable
private fun WithdrawRow(o: WithdrawOrderVO) {
    val status = WithdrawStatus.fromCode(o.status)
    RecordTableRow {
        BodyCell(formatTime(o.createdAt), 2f)
        BodyCell(formatMoney(o.amount), 1.5f, alignEnd = true)
        BodyCell(
            status.label.tr(),
            1.5f,
            color = when (status) {
                WithdrawStatus.succeeded -> StaticColors.greenLight
                WithdrawStatus.failed, WithdrawStatus.rejected -> StaticColors.redAccent
                else -> StaticColors.goldText
            },
        )
        BodyCell(o.bankName.orEmpty(), 2f)
    }
}
