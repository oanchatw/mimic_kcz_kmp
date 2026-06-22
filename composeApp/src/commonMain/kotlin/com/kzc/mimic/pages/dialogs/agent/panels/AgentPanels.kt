package com.kzc.mimic.pages.dialogs.agent.panels

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kzc.mimic.i18n.tr
import com.kzc.mimic.model.response.agent.TeamGameRecordVO
import com.kzc.mimic.model.response.agent.TeamMemberVO
import com.kzc.mimic.model.response.agent.TeamProfitVO
import com.kzc.mimic.pages.dialogs.agent.agentCtrl
import com.kzc.mimic.pages.dialogs.member_center.panels.formatMoney
import com.kzc.mimic.pages.dialogs.member_center.panels.formatTime
import com.kzc.mimic.pages.dialogs.member_center.widgets.BodyCell
import com.kzc.mimic.pages.dialogs.member_center.widgets.HeaderCell
import com.kzc.mimic.pages.dialogs.member_center.widgets.RecordTableHeader
import com.kzc.mimic.pages.dialogs.member_center.widgets.RecordTableRow
import com.kzc.mimic.theme.AppFonts
import com.kzc.mimic.theme.StaticColors
import com.kzc.mimic.widgets.MemberSectionTitle
import com.kzc.mimic.widgets.page_list.CStreamPageListView

/**
 * 對應 Flutter `AgentAccountPanel` — 代理資料概覽 + 自己的 rebate rates + 邀請鏈結列表。
 */
@Composable
fun AgentAccountPanel(modifier: Modifier = Modifier) {
    val ctrl = remember { agentCtrl() }
    val agentInfo by ctrl.agentInfo.collectAsState()
    val rates by ctrl.selfRebateRates.collectAsState()
    val links by ctrl.inviteLinks.collectAsState()
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(end = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        MemberSectionTitle("Agent Info")
        Card {
            InfoLine("Username", agentInfo?.username.orEmpty())
            InfoLine("Agent Level", (agentInfo?.agentLevel ?: 0).toString())
            InfoLine("Direct Subordinates", (agentInfo?.directSubordinateCount ?: 0).toString())
            InfoLine("Total Subordinates", (agentInfo?.totalSubordinateCount ?: 0).toString())
            InfoLine("Total Deposit Count", (agentInfo?.totalDepositCount ?: 0).toString())
            InfoLine("Total Deposit Amount", formatMoney(agentInfo?.totalDepositAmount))
        }
        MemberSectionTitle("Self Rebate Rates")
        Card {
            if (rates.isEmpty()) {
                Text("No rebate rates", color = StaticColors.goldText.copy(alpha = 0.6f))
            } else {
                for (r in rates) {
                    InfoLine(
                        r.categoryName ?: r.categoryCode.orEmpty(),
                        "${r.rate ?: 0.0} / ${r.maxRate ?: 0.0}",
                    )
                }
            }
        }
        MemberSectionTitle("Invite Links")
        Card {
            if (links.isEmpty()) {
                Text("No invite links", color = StaticColors.goldText.copy(alpha = 0.6f))
            } else {
                for (l in links) {
                    InfoLine(l.code.orEmpty(), l.url.orEmpty())
                }
            }
        }
    }
}

@Composable
fun TeamUsersPanel(modifier: Modifier = Modifier) {
    val ctrl = remember { agentCtrl() }
    Column(
        modifier = modifier.fillMaxSize().padding(end = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        MemberSectionTitle("Team User Management")
        RecordTableHeader {
            HeaderCell("Username", 2f)
            HeaderCell("Layer", 1f)
            HeaderCell("Online", 1f)
            HeaderCell("Deposit", 1.5f, alignEnd = true)
            HeaderCell("Withdraw", 1.5f, alignEnd = true)
            HeaderCell("Bet", 1.5f, alignEnd = true)
        }
        Spacer(Modifier.height(2.dp))
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            CStreamPageListView(
                apiStream = ctrl.teamMembersApiStream,
                itemBuilder = { _, v -> TeamMemberRow(v) },
                emptyHint = "No team members",
            )
        }
    }
}

@Composable
fun TeamStatsPanel(modifier: Modifier = Modifier) {
    val ctrl = remember { agentCtrl() }
    val stats by ctrl.teamStats.collectAsState()
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(end = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        MemberSectionTitle("Statistics")
        // KPI cards × 6
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Kpi("Direct", (stats?.directSubordinateCount ?: 0).toString(), Modifier.weight(1f))
            Kpi("Total", (stats?.totalSubordinateCount ?: 0).toString(), Modifier.weight(1f))
            Kpi("New", (stats?.newSubordinateCount ?: 0).toString(), Modifier.weight(1f))
            Kpi("Active", (stats?.activeSubordinateCount ?: 0).toString(), Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Kpi("Deposit", formatMoney(stats?.totalDeposit), Modifier.weight(1f))
            Kpi("Withdraw", formatMoney(stats?.totalWithdraw), Modifier.weight(1f))
            Kpi("Bet", formatMoney(stats?.totalBet), Modifier.weight(1f))
            Kpi("Commission", formatMoney(stats?.totalCommission), Modifier.weight(1f))
        }
    }
}

@Composable
fun TeamGamesPanel(modifier: Modifier = Modifier) {
    val ctrl = remember { agentCtrl() }
    Column(
        modifier = modifier.fillMaxSize().padding(end = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        MemberSectionTitle("Team Game Records")
        RecordTableHeader {
            HeaderCell("Time", 2f)
            HeaderCell("User", 1.5f)
            HeaderCell("Game", 2f)
            HeaderCell("Merchant", 1.5f)
            HeaderCell("Bet", 1f, alignEnd = true)
            HeaderCell("Net", 1f, alignEnd = true)
        }
        Spacer(Modifier.height(2.dp))
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            CStreamPageListView(
                apiStream = ctrl.teamGameRecordsApiStream,
                itemBuilder = { _, v -> TeamGameRow(v) },
                emptyHint = "No game records",
            )
        }
    }
}

@Composable
fun TeamReportPanel(modifier: Modifier = Modifier) {
    val ctrl = remember { agentCtrl() }
    Column(
        modifier = modifier.fillMaxSize().padding(end = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        MemberSectionTitle("P&L Report")
        RecordTableHeader {
            HeaderCell("User", 1.5f)
            HeaderCell("Deposit", 1f, alignEnd = true)
            HeaderCell("Withdraw", 1f, alignEnd = true)
            HeaderCell("Bet", 1f, alignEnd = true)
            HeaderCell("Net", 1f, alignEnd = true)
            HeaderCell("Commission", 1f, alignEnd = true)
        }
        Spacer(Modifier.height(2.dp))
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            CStreamPageListView(
                apiStream = ctrl.teamProfitApiStream,
                itemBuilder = { _, v -> TeamProfitRow(v) },
                emptyHint = "No report data",
            )
        }
    }
}

// ─── Helpers ────────────────────────────────────────────────────────

@Composable
private fun Card(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(StaticColors.panelMaroonDark, RoundedCornerShape(10.dp))
            .border(1.dp, StaticColors.goldDark, RoundedCornerShape(10.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = content,
    )
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            label.tr(),
            modifier = Modifier.weight(1f),
            style = TextStyle(
                fontSize = 12.sp,
                fontWeight = FontWeight.W600,
                color = StaticColors.goldText,
                fontFamily = AppFonts.montserrat(),
            ),
        )
        Text(
            value.ifEmpty { "-" },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(
                fontSize = 12.sp,
                color = StaticColors.parchment,
                fontFamily = AppFonts.montserrat(),
            ),
        )
    }
}

@Composable
private fun Kpi(label: String, value: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(StaticColors.panelMaroonDark, RoundedCornerShape(8.dp))
            .border(1.dp, StaticColors.goldDark, RoundedCornerShape(8.dp))
            .padding(12.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                label.tr(),
                style = TextStyle(
                    fontSize = 10.sp,
                    color = StaticColors.goldText.copy(alpha = 0.7f),
                    fontFamily = AppFonts.montserrat(),
                ),
            )
            Text(
                value,
                style = TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.W800,
                    color = StaticColors.goldText,
                    fontFamily = AppFonts.montserrat(),
                ),
            )
        }
    }
}

@Composable
private fun TeamMemberRow(m: TeamMemberVO) {
    RecordTableRow {
        BodyCell(m.username.orEmpty(), 2f)
        BodyCell((m.layer ?: 0).toString(), 1f)
        BodyCell(
            if (m.isOnline == true) "Online" else "Offline",
            1f,
            color = if (m.isOnline == true) StaticColors.greenLight else StaticColors.goldText.copy(alpha = 0.6f),
        )
        BodyCell(formatMoney(m.totalDeposit), 1.5f, alignEnd = true)
        BodyCell(formatMoney(m.totalWithdraw), 1.5f, alignEnd = true)
        BodyCell(formatMoney(m.totalBet), 1.5f, alignEnd = true)
    }
}

@Composable
private fun TeamGameRow(g: TeamGameRecordVO) {
    RecordTableRow {
        BodyCell(formatTime(g.createdAt), 2f)
        BodyCell(g.username.orEmpty(), 1.5f)
        BodyCell(g.gameName.orEmpty(), 2f)
        BodyCell(g.merchantCode.orEmpty(), 1.5f)
        BodyCell(formatMoney(g.betAmount), 1f, alignEnd = true)
        BodyCell(
            formatMoney(g.netProfit), 1f, alignEnd = true,
            color = if ((g.netProfit ?: 0.0) >= 0) StaticColors.greenLight else StaticColors.redAccent,
        )
    }
}

@Composable
private fun TeamProfitRow(p: TeamProfitVO) {
    RecordTableRow {
        BodyCell(p.username.orEmpty(), 1.5f)
        BodyCell(formatMoney(p.depositAmount), 1f, alignEnd = true)
        BodyCell(formatMoney(p.withdrawAmount), 1f, alignEnd = true)
        BodyCell(formatMoney(p.betAmount), 1f, alignEnd = true)
        BodyCell(
            formatMoney(p.netProfit), 1f, alignEnd = true,
            color = if ((p.netProfit ?: 0.0) >= 0) StaticColors.greenLight else StaticColors.redAccent,
        )
        BodyCell(formatMoney(p.commissionAmount), 1f, alignEnd = true)
    }
}

private typealias ColumnScope = androidx.compose.foundation.layout.ColumnScope
