package com.kzc.mimic.pages.lobby.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Settings
import com.kzc.mimic.theme.StaticColors

/**
 * 對應 Flutter `lib/pages/lobby/widgets/lobby_top_bar.dart`。
 * 木紋底色 + brand + balance + 公告 / 下載 / 設定 三顆圓 icon 按鈕。
 *
 * 未登入時顯示 Login 圓鈕，登入後顯示 balance pill。
 */
@Composable
fun LobbyTopBar(
    isLogin: Boolean,
    balance: String,
    onLogin: () -> Unit,
    onDeposit: () -> Unit,
    onAnnouncement: () -> Unit,
    onDownload: () -> Unit,
    onSettings: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .background(Brush.verticalGradient(listOf(StaticColors.woodLight, StaticColors.woodDark)))
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "KZC",
            color = StaticColors.goldText,
            fontWeight = FontWeight.Black,
            fontSize = 22.sp,
        )
        Spacer(Modifier.weight(1f))
        if (isLogin) {
            BalancePill(balance = balance, onDeposit = onDeposit)
        } else {
            LobbyRoundIconButton(icon = Icons.Rounded.Login, onClick = onLogin)
        }
        Spacer(Modifier.width(12.dp))
        LobbyRoundIconButton(icon = Icons.Rounded.Campaign, onClick = onAnnouncement)
        Spacer(Modifier.width(8.dp))
        LobbyRoundIconButton(icon = Icons.Rounded.Download, onClick = onDownload)
        Spacer(Modifier.width(8.dp))
        LobbyRoundIconButton(icon = Icons.Rounded.Settings, onClick = onSettings)
    }
}

@Composable
private fun BalancePill(balance: String, onDeposit: () -> Unit) {
    Row(
        modifier = Modifier
            .height(32.dp)
            .background(StaticColors.panelMaroonDark, RoundedCornerShape(16.dp))
            .padding(start = 12.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Rounded.AccountBalanceWallet,
            contentDescription = null,
            tint = StaticColors.goldText,
            modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(6.dp))
        Text(balance, color = StaticColors.goldText, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(
                    Brush.verticalGradient(listOf(StaticColors.redAccent, StaticColors.redDeep)),
                    RoundedCornerShape(12.dp),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Deposit",
                tint = StaticColors.parchment,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}
