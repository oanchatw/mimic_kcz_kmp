package com.kzc.mimic.pages.dialogs.member_center.panels

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kzc.mimic.i18n.tr
import com.kzc.mimic.theme.AppFonts
import com.kzc.mimic.theme.StaticColors
import com.kzc.mimic.widgets.MemberSectionTitle

/**
 * v1 殼 — Withdrawal / BetRecords / AccountRecords / ProfitLoss panel 都是大宗
 * 表單 + 分頁清單，需要先把 enum + request/response model + CStreamPageListView
 * 都對應完才能寫實內容。這裡先放 placeholder 讓 dialog 切換能跑。
 */
@Composable
fun WithdrawalPanel(modifier: Modifier = Modifier) =
    StubPanelBody("Withdrawal", "提款表單 + 銀行卡選擇 + 流水檢驗（TODO）", modifier)

@Composable
fun AccountRecordsPanel(modifier: Modifier = Modifier) =
    StubPanelBody("Account Log", "帳變紀錄 — 交易 / 存款 / 提款三子頁 + 篩選 + 分頁（TODO）", modifier)

@Composable
fun ProfitLossPanel(modifier: Modifier = Modifier) =
    StubPanelBody("P/L", "個人盈虧 — 日期區間 + 廠商篩選 + 統計卡片 + 趨勢圖（TODO）", modifier)

@Composable
private fun StubPanelBody(title: String, hint: String, modifier: Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(end = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        MemberSectionTitle(title)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(StaticColors.panelMaroonDark, RoundedCornerShape(10.dp))
                .border(1.dp, StaticColors.goldDark, RoundedCornerShape(10.dp))
                .padding(24.dp),
        ) {
            Text(
                hint.tr(),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                style = TextStyle(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.W500,
                    color = StaticColors.goldText.copy(alpha = 0.75f),
                    fontFamily = AppFonts.montserrat(),
                ),
            )
        }
    }
}
