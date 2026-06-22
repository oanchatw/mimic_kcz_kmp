package com.kzc.mimic.pages.lobby.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kzc.mimic.model.Game
import com.kzc.mimic.theme.StaticColors
import androidx.compose.foundation.layout.Arrangement

/**
 * 對應 Flutter `game_grid.dart` — 4 欄 grid，含 HOT / NEW 徽章。
 */
@Composable
fun GameGrid(games: List<Game>, onLaunch: (Game) -> Unit, modifier: Modifier = Modifier) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        modifier = modifier.padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(games, key = { it.id }) { g ->
            GameCard(game = g, onClick = { onLaunch(g) })
        }
    }
}

@Composable
private fun GameCard(game: Game, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .background(
                Brush.verticalGradient(listOf(StaticColors.panelMaroon, StaticColors.panelMaroonDark)),
                RoundedCornerShape(12.dp),
            )
            .border(2.dp, StaticColors.gold, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // 上半：徽章列
            Box(modifier = Modifier.fillMaxSize().weight(1f), contentAlignment = Alignment.TopEnd) {
                when {
                    game.isHot -> Badge("HOT", StaticColors.redAccent)
                    game.isNew -> Badge("NEW", StaticColors.greenLight)
                    else -> Spacer(Modifier.height(0.dp))
                }
            }
            // 下半：名字
            Text(
                text = game.name,
                color = StaticColors.goldText,
                fontWeight = FontWeight.Black,
                fontSize = 13.sp,
            )
        }
    }
}

@Composable
private fun Badge(text: String, bg: androidx.compose.ui.graphics.Color) {
    Box(
        modifier = Modifier
            .background(bg, RoundedCornerShape(8.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
    ) {
        Text(text, color = StaticColors.parchment, fontWeight = FontWeight.Black, fontSize = 10.sp)
    }
}
