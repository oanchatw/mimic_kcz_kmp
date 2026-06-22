package com.kzc.mimic.pages.lobby.widgets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kzc.mimic.model.Game

/**
 * 對應 Flutter `GameGrid` — 設計 932 frame 上的橫向遊戲卡 grid。
 * 簡化版：用 5 欄 LazyVerticalGrid（原 Flutter 是 carousel + page indicator）。
 * 完整 carousel 留 TODO。
 */
@Composable
fun GameGrid(games: List<Game>, onLaunch: (Game) -> Unit, modifier: Modifier = Modifier) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(5),
        modifier = modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(games, key = { it.id }) { g ->
            GameCard(
                game = g,
                onClick = { onLaunch(g) },
                onFavorite = { /* TODO toggle favorite */ },
            )
        }
    }
}
