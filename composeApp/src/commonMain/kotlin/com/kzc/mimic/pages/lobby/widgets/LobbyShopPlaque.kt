package com.kzc.mimic.pages.lobby.widgets

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kzc.mimic.i18n.tr
import com.kzc.mimic.resources.Res
import com.kzc.mimic.resources.lobby_img_shop_bg
import com.kzc.mimic.theme.AppFonts
import com.kzc.mimic.theme.StaticColors
import com.kzc.mimic.widgets.effects.SparkleOverlay
import com.kzc.mimic.widgets.effects.tapScale
import org.jetbrains.compose.resources.painterResource

/**
 * 對應 Flutter `LobbyShopPlaque` — 存款捲軸 PNG + "DEPOSIT" 紅字 label。
 * 沒做 `SparkleOverlay` 星點裝飾（要逐幀繪製，留 TODO）。
 */
@Composable
fun LobbyShopPlaque(onClick: () -> Unit) {
    SparkleOverlay(count = 7, minSizeDp = 7f, maxSizeDp = 16f) {
        Box(
            modifier = Modifier
                .width(360.dp)
                .tapScale(onTap = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(Res.drawable.lobby_img_shop_bg),
                contentDescription = "Deposit",
                modifier = Modifier.fillMaxWidth(),
                contentScale = ContentScale.Fit,
            )
            // 標籤位於捲軸羊皮紙中下方（top=45.dp 原 Flutter）。
            Box(
                modifier = Modifier.padding(top = 45.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Deposit".tr().uppercase(),
                    style = TextStyle(
                        fontSize = 24.sp,
                        fontWeight = FontWeight.W800,
                        color = StaticColors.redTitle,
                        letterSpacing = 1.sp,
                        fontFamily = AppFonts.montserrat(),
                    ),
                )
            }
        }
    }
}
