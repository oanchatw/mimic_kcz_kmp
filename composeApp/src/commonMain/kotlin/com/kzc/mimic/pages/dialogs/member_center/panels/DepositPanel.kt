package com.kzc.mimic.pages.dialogs.member_center.panels

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kzc.mimic.i18n.tr
import com.kzc.mimic.model.response.payment.PaymentChannelVO
import com.kzc.mimic.pages.dialogs.member_center.memberCenterCtrl
import com.kzc.mimic.theme.AppFonts
import com.kzc.mimic.theme.StaticColors
import com.kzc.mimic.widgets.BtnType
import com.kzc.mimic.widgets.CButton
import com.kzc.mimic.widgets.CInputter
import com.kzc.mimic.widgets.MemberSectionTitle
import kotlinx.coroutines.launch

/**
 * 對應 Flutter `DepositPanel` — 真實接 `getPaymentChannels(deposit)` 顯示通道列表
 * + `createDeposit` 提交。
 */
@Composable
fun DepositPanel(modifier: Modifier = Modifier) {
    val ctrl = remember { memberCenterCtrl() }
    val channels by ctrl.depositChannels.collectAsState()
    val scope = rememberCoroutineScope()
    var amount by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<PaymentChannelVO?>(null) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var successOrderNo by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) { scope.launch { ctrl.loadDepositChannels() } }
    LaunchedEffect(channels) {
        if (selected == null) selected = channels.firstOrNull()
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(end = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        MemberSectionTitle("Amount")
        CInputter(
            value = amount,
            onValueChange = { amount = it.filter { c -> c.isDigit() || c == '.' } },
            placeholder = "Amount",
        )
        MemberSectionTitle("Payment Channel")
        if (channels.isEmpty()) {
            ChannelHint("No channels available — TODO 待後端開通通道")
        } else {
            channels.forEach { ch ->
                ChannelRow(
                    channel = ch,
                    active = ch.id == selected?.id,
                    onClick = { selected = ch },
                )
            }
        }
        if (!error.isNullOrEmpty()) {
            Text(error!!, color = StaticColors.redAccent, fontSize = 12.sp)
        }
        if (successOrderNo != null) {
            Text(
                "Deposit submitted (#$successOrderNo)".tr(),
                color = StaticColors.greenLight,
                fontSize = 12.sp,
            )
        }
        val canSubmit = !busy && selected != null && amount.isNotBlank()
        CButton(
            text = if (busy) "Submitting…" else "Confirm".tr(),
            onClick = if (!canSubmit) null else ({
                val v = amount.toDoubleOrNull()
                if (v == null) {
                    error = "Invalid amount"
                } else {
                    val c = selected!!
                    busy = true; error = null; successOrderNo = null
                    scope.launch {
                        val res = ctrl.submitDeposit(v, c.id ?: -1)
                        res.onSuccess { vo -> successOrderNo = vo.orderNo }
                            .onFailure { error = it.message ?: "Submit failed" }
                        busy = false
                    }
                }
            }),
            type = BtnType.action,
            width = 200,
            height = 40,
        )
    }
}

@Composable
private fun ChannelRow(channel: PaymentChannelVO, active: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (active) StaticColors.gold else StaticColors.panelMaroonDark,
                RoundedCornerShape(8.dp),
            )
            .border(
                1.dp,
                if (active) StaticColors.borderGlow else StaticColors.goldDark,
                RoundedCornerShape(8.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                channel.name.orEmpty(),
                style = TextStyle(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.W700,
                    color = if (active) StaticColors.redDeep else StaticColors.goldText,
                    fontFamily = AppFonts.montserrat(),
                ),
            )
            Text(
                "${formatMoney(channel.minAmount)} ~ ${formatMoney(channel.maxAmount)}",
                style = TextStyle(
                    fontSize = 10.sp,
                    color = if (active)
                        StaticColors.redDeep.copy(alpha = 0.7f)
                    else
                        StaticColors.goldText.copy(alpha = 0.7f),
                    fontFamily = AppFonts.montserrat(),
                ),
            )
        }
        if (channel.recommended == true) {
            Text(
                "HOT".tr(),
                style = TextStyle(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.W800,
                    color = StaticColors.redAccent,
                    fontFamily = AppFonts.montserrat(),
                ),
            )
        }
    }
}

@Composable
private fun ChannelHint(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(StaticColors.panelMaroonDark, RoundedCornerShape(8.dp))
            .border(1.dp, StaticColors.goldDark, RoundedCornerShape(8.dp))
            .padding(16.dp),
    ) {
        Text(
            text.tr(),
            style = TextStyle(
                fontSize = 12.sp,
                color = StaticColors.goldText.copy(alpha = 0.7f),
                fontFamily = AppFonts.montserrat(),
            ),
        )
    }
}
