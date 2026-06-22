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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kzc.mimic.i18n.tr
import com.kzc.mimic.theme.AppFonts
import com.kzc.mimic.theme.StaticColors
import com.kzc.mimic.widgets.BtnType
import com.kzc.mimic.widgets.CButton
import com.kzc.mimic.widgets.CInputter
import com.kzc.mimic.widgets.MemberSectionTitle

/**
 * 對應 Flutter `DepositPanel` — 存款方式 tabs + 金額輸入 + 通道清單 + 近期紀錄。
 *
 * v1 殼：3 個方式 tab + amount + 通道 placeholder + 模擬提交。
 */
@Composable
fun DepositPanel(modifier: Modifier = Modifier) {
    var method by remember { mutableStateOf(DepositMethod.online) }
    var amount by remember { mutableStateOf("") }
    Column(
        modifier = modifier.fillMaxWidth().padding(end = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        MemberSectionTitle("Deposit Method")
        MethodTabRow(
            options = DepositMethod.values().toList(),
            selected = method,
            labelOf = { it.label },
            onSelect = { method = it },
        )
        MemberSectionTitle("Amount")
        CInputter(
            value = amount,
            onValueChange = { amount = it.filter { c -> c.isDigit() || c == '.' } },
            placeholder = "Amount (10 ~ 50,000)",
        )
        MemberSectionTitle("Payment Channel")
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(StaticColors.panelMaroonDark, RoundedCornerShape(8.dp))
                .border(1.dp, StaticColors.goldDark, RoundedCornerShape(8.dp))
                .padding(16.dp),
        ) {
            Text(
                "Channel list — TODO 接 /payment/channels".tr(),
                style = TextStyle(
                    fontSize = 12.sp,
                    color = StaticColors.goldText.copy(alpha = 0.7f),
                    fontFamily = AppFonts.montserrat(),
                ),
            )
        }
        CButton(
            text = "Confirm".tr(),
            onClick = { /* TODO submit */ },
            type = BtnType.action,
            width = 200,
            height = 40,
        )
    }
}

enum class DepositMethod(val label: String) {
    online("Online"),
    bank("Bank"),
    crypto("Crypto"),
}

@Composable
internal fun <T> MethodTabRow(
    options: List<T>,
    selected: T,
    labelOf: (T) -> String,
    onSelect: (T) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        for (o in options) {
            val active = o == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(
                        if (active) StaticColors.gold else StaticColors.panelMaroonDark,
                        RoundedCornerShape(8.dp),
                    )
                    .border(
                        1.dp,
                        if (active) StaticColors.borderGlow else StaticColors.goldDark,
                        RoundedCornerShape(8.dp),
                    )
                    .clickable(onClick = { onSelect(o) })
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    labelOf(o).tr(),
                    style = TextStyle(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.W600,
                        color = if (active) StaticColors.redDeep else StaticColors.goldText,
                        fontFamily = AppFonts.montserrat(),
                    ),
                )
            }
        }
    }
}
