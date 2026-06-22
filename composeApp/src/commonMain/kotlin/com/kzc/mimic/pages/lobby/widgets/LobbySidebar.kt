package com.kzc.mimic.pages.lobby.widgets

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Recommend
import androidx.compose.material.icons.rounded.SportsBaseball
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SportsTennis
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kzc.mimic.i18n.tr
import com.kzc.mimic.model.GameCategory
import com.kzc.mimic.resources.Res
import com.kzc.mimic.resources.lobby_img_menu_close_bg
import com.kzc.mimic.resources.lobby_img_menu_extend_bg
import com.kzc.mimic.resources.lobby_img_menu_item_bg
import com.kzc.mimic.resources.lobby_img_menu_item_selected_bg
import com.kzc.mimic.theme.AppFonts
import com.kzc.mimic.theme.StaticColors
import com.kzc.mimic.widgets.effects.CometBorder
import com.kzc.mimic.widgets.effects.debounceClickable
import com.kzc.mimic.widgets.effects.inkBloomReveal
import com.kzc.mimic.widgets.effects.tapScale
import org.jetbrains.compose.resources.painterResource

/**
 * 對應 Flutter `LobbySidebar` — 932 Figma：item 收合 65 / 展開 144、高 45；
 * 容器寬 = item + 8 突出量 = 73 / 152。
 *
 * 簡化版：
 * - 沒有「墨暈綻放」radial reveal（StoredColor mask + ShaderMask 對 Compose
 *   要重寫成 BlendMode + Brush.radialGradient）
 * - 沒有「彗星尾流光描邊」（需 Canvas + path metric 持續逐幀繪製）
 * - 沒有 `TapScale` 下壓回彈
 *
 * 視覺主幹（背圖 PNG 切換、寬度動畫、icon + label）保持對應。
 */
@Composable
fun LobbySidebar(
    selected: GameCategory,
    onSelect: (GameCategory) -> Unit,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val width by animateDpAsState(
        targetValue = if (expanded) 152.dp else 73.dp,
        animationSpec = tween(220),
        label = "sidebar-w",
    )
    Box(modifier = modifier.width(width).fillMaxHeight()) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(top = 8.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            for (cat in Categories) {
                SidebarItem(
                    category = cat,
                    active = cat == selected,
                    expanded = expanded,
                    onClick = { onSelect(cat) },
                )
            }
        }
        // 收 / 展鈕 — 探出 sidebar 右側 8.dp 凸出量。
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(top = 30.dp)
                .size(36.dp, 37.dp)
                .clickable(onClick = onToggle),
        ) {
            Image(
                painter = painterResource(
                    if (expanded) Res.drawable.lobby_img_menu_close_bg
                    else Res.drawable.lobby_img_menu_extend_bg,
                ),
                contentDescription = if (expanded) "Collapse" else "Expand",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
            )
        }
    }
}

@Composable
private fun SidebarItem(
    category: GameCategory,
    active: Boolean,
    expanded: Boolean,
    onClick: () -> Unit,
) {
    val itemColor = if (active) StaticColors.tabSelectedText else StaticColors.goldText
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(45.dp)
            .padding(end = 8.dp)
            .tapScale(onTap = onClick),
    ) {
        // 未選背圖（一直畫）+ 選中背圖（套墨暈綻放入場）
        Image(
            painter = painterResource(Res.drawable.lobby_img_menu_item_bg),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds,
        )
        if (active) {
            Image(
                painter = painterResource(Res.drawable.lobby_img_menu_item_selected_bg),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .inkBloomReveal(triggerKey = category),
                contentScale = ContentScale.FillBounds,
            )
        }
        // 選中時掛流光邊框（彗星尾跑邊）
        if (active) {
            CometBorder(modifier = Modifier.fillMaxSize())
        }
        // 內容（收合置中 / 展開 icon + label）。
        if (expanded) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Spacer(Modifier.width(12.dp))
                Icon(
                    imageVector = categoryIcon(category),
                    contentDescription = null,
                    tint = itemColor,
                    modifier = Modifier.size(30.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = category.label.tr(),
                    maxLines = 1,
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.W800,
                        letterSpacing = 0.3.sp,
                        color = itemColor,
                        fontFamily = AppFonts.montserrat(),
                    ),
                )
                Spacer(Modifier.width(8.dp))
            }
        } else {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = categoryIcon(category),
                    contentDescription = null,
                    tint = itemColor,
                    modifier = Modifier.size(30.dp),
                )
            }
        }
    }
}

private val Categories: List<GameCategory> = listOf(
    GameCategory.recommend,
    GameCategory.hot,
    GameCategory.slot,
    GameCategory.fish,
    GameCategory.table,
    GameCategory.sport,
    GameCategory.arcade,
    GameCategory.live,
)

private fun categoryIcon(c: GameCategory): ImageVector = when (c) {
    GameCategory.favorite -> Icons.Rounded.Favorite
    GameCategory.recommend -> Icons.Rounded.Recommend
    GameCategory.hot -> Icons.Rounded.LocalFireDepartment
    GameCategory.slot -> Icons.Rounded.Casino
    GameCategory.fish -> Icons.Rounded.SportsTennis
    GameCategory.table -> Icons.Rounded.Star
    GameCategory.sport -> Icons.Rounded.SportsBaseball
    GameCategory.arcade -> Icons.Rounded.SportsEsports
    GameCategory.live -> Icons.Rounded.LiveTv
}
