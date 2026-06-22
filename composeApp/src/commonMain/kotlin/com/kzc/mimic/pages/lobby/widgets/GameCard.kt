package com.kzc.mimic.pages.lobby.widgets

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.kzc.mimic.extension.fullImageUrl
import com.kzc.mimic.model.Game
import com.kzc.mimic.resources.Res
import com.kzc.mimic.resources.game_icon_game_heart
import com.kzc.mimic.resources.game_icon_game_heart_select
import com.kzc.mimic.resources.game_icon_game_hot
import com.kzc.mimic.resources.game_icon_game_new
import com.kzc.mimic.resources.game_img_game_bg
import com.kzc.mimic.resources.game_img_game_mask
import com.kzc.mimic.theme.AppFonts
import com.kzc.mimic.theme.StaticColors
import com.kzc.mimic.widgets.effects.HeartBurst
import com.kzc.mimic.widgets.effects.StrokedGradientText
import com.kzc.mimic.widgets.effects.shimmerSweep
import com.kzc.mimic.widgets.effects.tapScale
import org.jetbrains.compose.resources.painterResource

/**
 * 對應 Flutter `GameCard` — 木質金邊外框（中央透明）疊在封面上、底部
 * 漸層遮罩、HOT / NEW 徽章、左上收藏愛心、底部標題。
 *
 * 設計比例 173:268（Figma KZC Copy 281:16158）。
 *
 * v1 簡化：
 * - 無 ShimmerSweep（NEW 徽章閃光）
 * - 無收藏按讚爆裂效果
 * - 標題只用單層 stroke + drop shadow（Compose 沒有 Flutter `foreground: Paint` 等價物）
 */
@Composable
fun GameCard(
    game: Game,
    onClick: () -> Unit,
    onFavorite: () -> Unit,
) {
    Box(
        modifier = Modifier
            .aspectRatio(173f / 268f)
            .tapScale(onTap = onClick),
    ) {
        // ── 縮圖 — 內縮到外框內窗（左右 6.5%、上 5.5%、下 6.5%）
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 6.dp, end = 6.dp, top = 5.dp, bottom = 6.dp)
                .clip(RoundedCornerShape(8.dp)),
        ) {
            // Placeholder gradient（cover 載入前 / 載失敗）
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                StaticColors.panelMaroon,
                                StaticColors.panelMaroonDark,
                            ),
                        ),
                    ),
            )
            // 後端 cover（透過 `String?.fullImageUrl` 展開）。Coil 失敗 / loading
            // 自動退回 placeholder（上面那層蓋著）。
            val coverUrl = game.coverUrl.fullImageUrl
            if (coverUrl != null) {
                AsyncImage(
                    model = coverUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            }
            // 底部漸層遮罩（mask 圖）
            Image(
                painter = painterResource(Res.drawable.game_img_game_mask),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        }
        // ── 木質外框
        Image(
            painter = painterResource(Res.drawable.game_img_game_bg),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds,
        )
        // ── 遊戲名稱 — 雙層 stroke + 漸層 fill（對應 Flutter `_StrokedGameTitle`）
        StrokedGradientText(
            text = game.name,
            fontSize = 13.sp,
            strokeWidth = 2.5f,
            fontFamily = AppFonts.montserrat(),
            shadowOffsetY = 1.2f,
            shadowBlur = 4f,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(start = 12.dp, end = 12.dp, bottom = 14.dp),
        )
        // ── 左上角愛心（收藏）+ 收藏成立時周圍 7 顆心爆裂
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = 6.dp)
                .size(34.dp)
                .clickable(onClick = onFavorite),
            contentAlignment = Alignment.Center,
        ) {
            // false → true 時 triggerKey 變 true 觸發爆裂；true → false 不爆。
            HeartBurst(
                triggerKey = if (game.isFavorite) game.id else null,
                size = 34.dp,
            )
            Image(
                painter = painterResource(
                    if (game.isFavorite) Res.drawable.game_icon_game_heart_select
                    else Res.drawable.game_icon_game_heart,
                ),
                contentDescription = "Favorite",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
            )
        }
        // ── 右上角徽章（HOT / NEW）
        val badge = when {
            game.isHot -> Res.drawable.game_icon_game_hot
            game.isNew -> Res.drawable.game_icon_game_new
            else -> null
        }
        if (badge != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 4.dp)
                    .size(36.dp)
                    // NEW 徽章疊閃光帶；HOT 保持靜態
                    .let { if (game.isNew) it.shimmerSweep() else it },
            ) {
                Image(
                    painter = painterResource(badge),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit,
                )
            }
        }
    }
}
