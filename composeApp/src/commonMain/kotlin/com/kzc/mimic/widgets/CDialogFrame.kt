package com.kzc.mimic.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kzc.mimic.theme.StaticColors

/**
 * 對應 Flutter `CDialogFrame` — parchment scroll header + glowing maroon
 * panel + 紅色 X 關閉鈕。
 */
@Composable
fun CDialogFrame(
    title: String,
    onClose: () -> Unit = { DialogManager.dismiss() },
    width: Dp = 560.dp,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .width(width)
            .background(
                Brush.verticalGradient(listOf(StaticColors.panelMaroon, StaticColors.panelMaroonDark)),
                RoundedCornerShape(16.dp),
            )
            .border(2.dp, StaticColors.gold, RoundedCornerShape(16.dp))
            .padding(2.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Parchment scroll header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .background(
                        Brush.verticalGradient(listOf(StaticColors.parchment, StaticColors.parchmentDark)),
                        RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = title,
                    color = StaticColors.redTitle,
                    fontWeight = FontWeight.Black,
                    fontSize = 22.sp,
                )
                Box(
                    modifier = Modifier.fillMaxWidth().padding(end = 8.dp),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(
                                Brush.verticalGradient(listOf(StaticColors.redAccent, StaticColors.redDeep)),
                                RoundedCornerShape(16.dp),
                            )
                            .clickable(onClick = onClose),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = StaticColors.parchment,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(2.dp))
            // Body
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) { content() }
        }
    }
}
