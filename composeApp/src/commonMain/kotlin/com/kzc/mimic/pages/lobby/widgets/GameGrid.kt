package com.kzc.mimic.pages.lobby.widgets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kzc.mimic.i18n.tr
import com.kzc.mimic.model.Game
import com.kzc.mimic.theme.AppFonts
import com.kzc.mimic.theme.StaticColors

/**
 * 對應 Flutter `game_grid.dart` — **橫向**捲動 carousel，不是 vertical grid。
 *
 * 設計（932 Figma）：
 * - `ListView.separated(scrollDirection: Axis.horizontal, ...)` → Compose `LazyRow`
 * - 卡片 `AspectRatio(173/268)`，高跟著容器、寬由比例導出
 * - 卡片間距 8.dp（separator）
 * - 外層 padding 左右 21.dp、上下 4.dp
 * - 兩側 fade 沒入遮罩（左右各 20.dp）— `ShaderMask + BlendMode.DstIn`：
 *   - 左側已 scroll 過 → 左 20.dp 漸層淡入
 *   - 右側還有卡片 → 右 20.dp 漸層淡出
 * - 空狀態：icon + "No data"（icon 按 category 切：搜尋 / 收藏 / 一般）
 */
@Composable
fun GameGrid(
    games: List<Game>,
    onLaunch: (Game) -> Unit,
    onFavorite: (Game) -> Unit,
    modifier: Modifier = Modifier,
    isFavoriteCategory: Boolean = false,
) {
    if (games.isEmpty()) {
        EmptyState(isFavorite = isFavoriteCategory, modifier = modifier)
        return
    }
    val listState = rememberLazyListState()
    // 左右兩端是否還有餘量（容差 1px）
    val hasHead by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 ||
                listState.firstVisibleItemScrollOffset > 1
        }
    }
    val hasTail by remember {
        derivedStateOf {
            val info = listState.layoutInfo
            val last = info.visibleItemsInfo.lastOrNull()
            val total = info.totalItemsCount
            last != null && last.index < total - 1 ||
                (last != null && last.offset + last.size > info.viewportEndOffset + 1)
        }
    }

    LazyRow(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .edgeFadeMask(hasHead = hasHead, hasTail = hasTail),
        contentPadding = PaddingValues(horizontal = 21.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(games, key = { it.id }) { g ->
            // 高度跟容器、寬由 aspectRatio 173/268 在 GameCard 內導出
            Box(modifier = Modifier.fillMaxHeight()) {
                GameCard(
                    game = g,
                    onClick = { onLaunch(g) },
                    onFavorite = { onFavorite(g) },
                )
            }
        }
    }
}

/**
 * 對應 Flutter ShaderMask 兩側 fade — 用 `Modifier.drawWithContent + BlendMode.DstIn`
 * 把已畫好的內容跟線性漸層取 alpha 交集，達到端緣淡出效果。
 *
 * - `hasHead = true` → 左 20.dp 透明 → 不透明（內容從左淡入）
 * - `hasTail = true` → 右 20.dp 不透明 → 透明（內容向右淡出）
 */
private fun Modifier.edgeFadeMask(hasHead: Boolean, hasTail: Boolean): Modifier =
    this.drawWithContent {
        drawContent()
        if (!hasHead && !hasTail) return@drawWithContent
        val fadePx = 20.dp.toPx()
        val w = size.width
        if (w <= 0f) return@drawWithContent
        val leftStop = (fadePx / w).coerceIn(0f, 0.5f)
        val rightStop = 1f - leftStop
        val brush = Brush.linearGradient(
            colorStops = arrayOf(
                0f to (if (hasHead) Color.Transparent else Color.White),
                leftStop to Color.White,
                rightStop to Color.White,
                1f to (if (hasTail) Color.Transparent else Color.White),
            ),
            start = Offset(0f, size.height / 2),
            end = Offset(w, size.height / 2),
            tileMode = TileMode.Clamp,
        )
        drawRect(brush = brush, blendMode = BlendMode.DstIn)
    }

/** 對應 Flutter `_EmptyState` — icon 按情境切，文字一律 "No data"。 */
@Composable
private fun EmptyState(
    isFavorite: Boolean,
    modifier: Modifier = Modifier,
) {
    val icon = if (isFavorite) Icons.Rounded.FavoriteBorder else Icons.Rounded.Inbox
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                icon,
                contentDescription = null,
                tint = StaticColors.goldText.copy(alpha = 0.5f),
                modifier = Modifier.size(56.dp),
            )
            Spacer(Modifier.height(10.dp))
            Text(
                "No data".tr(),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 17.dp),
                style = TextStyle(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.W600,
                    color = StaticColors.goldText.copy(alpha = 0.7f),
                    fontFamily = AppFonts.montserrat(),
                ),
            )
        }
    }
}
