package com.kzc.mimic.pages.dialogs.agent.panels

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
 * v1 殼 — 五個 Agent panel。每個 panel 真實內容（PRD 代理中心 v1.2 §2~7）需先
 * 對應 swagger 補齊 enum + request/response model + CStreamPageListView，再回頭
 * 填內容。先放可切換的 placeholder。
 */
@Composable
fun AgentAccountPanel(modifier: Modifier = Modifier) = AgentStubBody(
    title = "Agent Account",
    hint = "註冊下線（accountType / 直屬上級 / rebateRates）+ 鏈結管理（TODO，需 register-downline + invite-link API）",
    modifier = modifier,
)

@Composable
fun TeamUsersPanel(modifier: Modifier = Modifier) = AgentStubBody(
    title = "Users",
    hint = "團隊用戶管理 — 用戶名 / 帳號類型 / 層級 filter + 分頁表 + 直屬子集 action（TODO，需 /agent/team/members + CStreamPageListView<T>）",
    modifier = modifier,
)

@Composable
fun TeamStatsPanel(modifier: Modifier = Modifier) = AgentStubBody(
    title = "Statistics",
    hint = "團隊統計分析 — KPI cards × 6 + 走勢圖（TODO，需 /agent/team/stats + koalaplot）",
    modifier = modifier,
)

@Composable
fun TeamGamesPanel(modifier: Modifier = Modifier) = AgentStubBody(
    title = "Game Records",
    hint = "團隊遊戲紀錄 — 日期區間 + 廠商 / 遊戲 filter + 分頁表（TODO，需 /agent/team/game-records）",
    modifier = modifier,
)

@Composable
fun TeamReportPanel(modifier: Modifier = Modifier) = AgentStubBody(
    title = "P&L Report",
    hint = "團隊盈虧報表 — 個人 + 下級團隊兩段、15 欄寬表、水平 scroll + 永遠顯示 scrollbar（TODO）",
    modifier = modifier,
)

@Composable
private fun AgentStubBody(title: String, hint: String, modifier: Modifier) {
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
