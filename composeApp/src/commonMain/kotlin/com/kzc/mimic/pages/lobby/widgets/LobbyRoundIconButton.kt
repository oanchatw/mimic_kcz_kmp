package com.kzc.mimic.pages.lobby.widgets

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kzc.mimic.i18n.tr
import com.kzc.mimic.theme.AppFonts
import com.kzc.mimic.theme.StaticColors
import com.kzc.mimic.widgets.effects.tapScaleDebounced
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/**
 * 對應 Flutter `LobbyRoundIconButton` — 圓形插畫 PNG 按鈕（棕底金邊已在圖上），
 * 可選右上未讀紅泡 + 左下 cloud-off 斷線指示 + 下方標題。
 */
@Composable
fun LobbyRoundIconButton(
    asset: DrawableResource,
    label: String,
    onClick: () -> Unit,
    size: Dp = 44.dp,
    unread: Int = 0,
    disconnected: Boolean = false,
    caption: String? = null,
    captionGap: Dp = 2.dp,
) {
    val content: @Composable () -> Unit = {
        Box(modifier = Modifier.size(size)) {
            Image(
                painter = painterResource(asset),
                contentDescription = label,
                modifier = Modifier.size(size),
            )
            if (unread > 0) {
                val text = if (unread > 99) "99+" else unread.toString()
                val dim = when (text.length) {
                    1 -> 15.dp
                    2 -> 18.dp
                    else -> 21.dp
                }
                val fs = if (text.length >= 3) 8.sp else 9.sp
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(dim)
                        .background(StaticColors.redAccent, CircleShape)
                        .border(1.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = text,
                        style = TextStyle(
                            fontSize = fs,
                            fontWeight = FontWeight.W500,
                            color = Color.White,
                        ),
                    )
                }
            }
            if (disconnected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .offset((-1).dp, 1.dp)
                        .size(11.dp)
                        .background(StaticColors.panelMaroonDark, CircleShape)
                        .border(1.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CloudOff,
                        contentDescription = null,
                        tint = StaticColors.goldMuted,
                        modifier = Modifier.size(7.dp),
                    )
                }
            }
        }
    }

    val outer: @Composable () -> Unit = {
        if (caption == null) {
            content()
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                content()
                Box(
                    modifier = Modifier.offset(y = captionGap),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = caption.tr(),
                        style = TextStyle(
                            fontSize = 8.sp,
                            fontWeight = FontWeight.W600,
                            color = StaticColors.accountCream,
                            fontFamily = AppFonts.montserrat(),
                        ),
                    )
                }
            }
        }
    }

    Box(
        modifier = Modifier.tapScaleDebounced(onTap = onClick),
    ) { outer() }
}
