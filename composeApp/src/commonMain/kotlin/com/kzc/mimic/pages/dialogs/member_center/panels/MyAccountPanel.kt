package com.kzc.mimic.pages.dialogs.member_center.panels

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kzc.mimic.i18n.tr
import com.kzc.mimic.repository.Repo
import com.kzc.mimic.theme.AppFonts
import com.kzc.mimic.theme.StaticColors
import com.kzc.mimic.widgets.MemberSectionTitle
import org.koin.mp.KoinPlatform.getKoin

/**
 * 對應 Flutter `MyAccountPanel` — 個人資料（id / username / nickname / phone /
 * email / 上次登入）+ 安全等級 + 設定列。
 * v1 殼：直接讀 Repo.member 顯示基本資料。
 */
@Composable
fun MyAccountPanel(modifier: Modifier = Modifier) {
    val repo = remember { getKoin().get<Repo>() }
    val member by repo.member.collectAsState()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(end = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        MemberSectionTitle("Account Info")
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(StaticColors.panelMaroonDark, RoundedCornerShape(10.dp))
                .border(1.dp, StaticColors.goldDark, RoundedCornerShape(10.dp))
                .padding(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Avatar
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(StaticColors.panel, CircleShape)
                        .border(2.dp, StaticColors.gold, CircleShape),
                )
                Column(
                    modifier = Modifier.padding(start = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = member?.nickname?.takeIf { it.isNotEmpty() }
                            ?: member?.username.orEmpty(),
                        style = TextStyle(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.W800,
                            color = StaticColors.goldText,
                            fontFamily = AppFonts.montserrat(),
                        ),
                    )
                    Text(
                        text = "ID: ${member?.id ?: "-"}",
                        style = TextStyle(
                            fontSize = 11.sp,
                            color = StaticColors.goldText.copy(alpha = 0.7f),
                            fontFamily = AppFonts.montserrat(),
                        ),
                    )
                }
            }
        }
        MemberSectionTitle("Contact Info")
        InfoRow("Phone", member?.phone.orEmpty())
        InfoRow("Email", member?.email.orEmpty())
        InfoRow("Invite Code", member?.inviteCode.orEmpty())
        MemberSectionTitle("Security Center")
        InfoRow("KYC Status", member?.kycStatus?.toString() ?: "-")
        InfoRow("Last Login", member?.lastLoginAt.orEmpty())
        InfoRow("Last Login IP", member?.lastLoginIp.orEmpty())
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(StaticColors.panelMaroonDark, RoundedCornerShape(8.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label.tr(),
            modifier = Modifier.weight(1f),
            style = TextStyle(
                fontSize = 13.sp,
                fontWeight = FontWeight.W600,
                color = StaticColors.goldText,
                fontFamily = AppFonts.montserrat(),
            ),
        )
        Text(
            text = value.ifEmpty { "-" },
            style = TextStyle(
                fontSize = 13.sp,
                color = StaticColors.parchment,
                fontFamily = AppFonts.montserrat(),
            ),
        )
    }
}
