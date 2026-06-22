package com.kzc.mimic.pages.lobby.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kzc.mimic.theme.StaticColors

/**
 * 對應 Flutter `LobbyRoundIconButton`。圓形 icon button + 未讀小紅點（可選）+ 斷線雲灰點。
 */
@Composable
fun LobbyRoundIconButton(
    icon: ImageVector,
    onClick: () -> Unit,
    unread: Int = 0,
    disconnected: Boolean = false,
) {
    Box(modifier = Modifier.size(40.dp)) {
        Box(
            modifier = Modifier
                .matchSize()
                .background(StaticColors.panelMaroon, CircleShape)
                .border(width = 1.dp, color = StaticColors.gold, shape = CircleShape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = StaticColors.goldText, modifier = Modifier.size(22.dp))
        }
        if (unread > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(16.dp)
                    .background(StaticColors.redAccent, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (unread > 99) "99+" else unread.toString(),
                    color = StaticColors.parchment,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        if (disconnected) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(10.dp)
                    .background(StaticColors.woodDark, CircleShape)
                    .border(1.dp, StaticColors.gold, CircleShape),
            )
        }
    }
}

@Composable
private fun Modifier.matchSize() = this.then(Modifier.size(40.dp))
