package com.kzc.mimic.pages.lobby.widgets

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kzc.mimic.i18n.tr
import com.kzc.mimic.resources.Res
import com.kzc.mimic.resources.lobby_img_favorite_bg
import com.kzc.mimic.theme.AppFonts
import com.kzc.mimic.theme.StaticColors
import org.jetbrains.compose.resources.painterResource

/**
 * 對應 Flutter `LobbyFavoriteButton` — 玉牌愛心 + 下方標籤膠囊（PNG 已含兩者）。
 * 設計 63:580 — 70×65。
 */
@Composable
fun LobbyFavoriteButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(LobbyFavoriteButtonWidth, LobbyFavoriteButtonHeight)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Image(
            painter = painterResource(Res.drawable.lobby_img_favorite_bg),
            contentDescription = "Favorite",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds,
        )
        Text(
            text = "FAVORITE".tr(),
            modifier = Modifier.padding(bottom = 5.dp),
            style = TextStyle(
                fontSize = 8.sp,
                fontWeight = FontWeight.W600,
                color = StaticColors.accountCream,
                fontFamily = AppFonts.montserrat(),
            ),
        )
    }
}

val LobbyFavoriteButtonWidth: Dp = 70.dp
val LobbyFavoriteButtonHeight: Dp = 65.dp
