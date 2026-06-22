package com.kzc.mimic.pages.lobby.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Headset
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Recommend
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SportsTennis
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kzc.mimic.model.GameCategory
import com.kzc.mimic.theme.StaticColors

/**
 * 對應 Flutter `lib/pages/lobby/widgets/lobby_sidebar.dart`。
 */
@Composable
fun LobbySidebar(
    selected: GameCategory,
    onSelect: (GameCategory) -> Unit,
    expanded: Boolean,
    modifier: Modifier = Modifier,
) {
    val width = if (expanded) 120.dp else 64.dp
    Column(
        modifier = modifier
            .width(width)
            .fillMaxHeight()
            .background(Brush.verticalGradient(listOf(StaticColors.woodLight, StaticColors.woodDark)))
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Items.forEach { (cat, icon) ->
            SidebarItem(
                icon = icon,
                label = cat.label,
                selected = cat == selected,
                expanded = expanded,
                onClick = { onSelect(cat) },
            )
            Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
private fun SidebarItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    expanded: Boolean,
    onClick: () -> Unit,
) {
    val bg = if (selected) {
        Brush.verticalGradient(listOf(StaticColors.greenLight, StaticColors.greenDark))
    } else {
        Brush.verticalGradient(listOf(StaticColors.panelMaroon, StaticColors.panelMaroonDark))
    }
    val iconTint = if (selected) StaticColors.parchment else StaticColors.goldText
    Row(
        modifier = Modifier
            .padding(horizontal = 6.dp)
            .height(48.dp)
            .background(bg, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (expanded) Arrangement.Start else Arrangement.Center,
    ) {
        Icon(icon, contentDescription = label, tint = iconTint, modifier = Modifier.size(22.dp))
        if (expanded) {
            Spacer(Modifier.width(8.dp))
            Text(
                text = label,
                color = iconTint,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
            )
        }
    }
}

private val Items: List<Pair<GameCategory, ImageVector>> = listOf(
    GameCategory.favorite to Icons.Rounded.Favorite,
    GameCategory.recommend to Icons.Rounded.Recommend,
    GameCategory.hot to Icons.Rounded.LocalFireDepartment,
    GameCategory.slot to Icons.Rounded.Casino,
    GameCategory.fish to Icons.Rounded.SportsTennis,
    GameCategory.table to Icons.Rounded.Star,
    GameCategory.sport to Icons.Rounded.Headset,
    GameCategory.arcade to Icons.Rounded.SportsEsports,
    GameCategory.live to Icons.Rounded.LiveTv,
)
