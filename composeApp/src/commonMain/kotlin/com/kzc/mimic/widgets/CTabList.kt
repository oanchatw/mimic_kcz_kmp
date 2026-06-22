package com.kzc.mimic.widgets

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kzc.mimic.i18n.tr
import com.kzc.mimic.theme.AppFonts
import com.kzc.mimic.theme.StaticColors
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/**
 * 對應 Flutter `CTabList<T>` — 共用左 rail。每個 row 是彩色 pill；active 米黃、
 * inactive 暗棕。active 寬度 +13.dp 突出。
 */
@Composable
fun <T> CTabList(
    items: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    labelOf: (T) -> String,
    iconOf: ((T) -> ImageVector)? = null,
    assetIconOf: ((T) -> DrawableResource?)? = null,
    iconSize: Int = 31,
    subtitleOf: ((T) -> String?)? = null,
    trailingOf: (@Composable (T) -> Unit)? = null,
    rowGap: Int = 8,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(rowGap.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        for (t in items) {
            CTabRow(
                selected = t == selected,
                label = labelOf(t),
                icon = iconOf?.invoke(t),
                assetIcon = assetIconOf?.invoke(t),
                iconSize = iconSize,
                subtitle = subtitleOf?.invoke(t),
                trailing = trailingOf?.let { { it(t) } },
                onClick = { onSelect(t) },
            )
        }
    }
}

@Composable
private fun CTabRow(
    selected: Boolean,
    label: String,
    icon: ImageVector?,
    assetIcon: DrawableResource?,
    iconSize: Int,
    subtitle: String?,
    trailing: (@Composable () -> Unit)?,
    onClick: () -> Unit,
) {
    // active 突出 13.dp、inactive 內縮 13.dp（凹凸效果）
    val rightInset by animateDpAsState(
        targetValue = if (selected) 0.dp else 13.dp,
        label = "tab-right-inset",
    )
    val bg by animateColorAsState(
        targetValue = if (selected) StaticColors.tabSelectedBg else StaticColors.panelMaroonDark,
        label = "tab-bg",
    )
    val fg = if (selected) StaticColors.tabSelectedText else StaticColors.goldText
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(end = rightInset)
            .height(48.dp)
            .background(bg, RoundedCornerShape(topEnd = 12.dp, bottomEnd = 12.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Icon
            Box(modifier = Modifier.size(iconSize.dp)) {
                if (assetIcon != null) {
                    Image(
                        painter = painterResource(assetIcon),
                        contentDescription = null,
                        modifier = Modifier.size(iconSize.dp),
                    )
                } else if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = fg,
                        modifier = Modifier.size(iconSize.dp),
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label.tr(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.W600,
                        color = fg,
                        fontFamily = AppFonts.montserrat(),
                    ),
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle.tr(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(
                            fontSize = 10.sp,
                            color = fg.copy(alpha = 0.7f),
                            fontFamily = AppFonts.montserrat(),
                        ),
                    )
                }
            }
            if (trailing != null) trailing()
        }
    }
}
