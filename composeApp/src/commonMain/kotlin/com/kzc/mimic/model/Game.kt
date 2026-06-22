package com.kzc.mimic.model

/**
 * UI 端遊戲卡 model — 對應 Flutter `lib/model/game.dart` 的 `Game`。
 */
data class Game(
    val id: Long,
    val name: String,
    val category: GameCategory,
    val coverUrl: String? = null,
    val isHot: Boolean = false,
    val isNew: Boolean = false,
    val isFavorite: Boolean = false,
)

enum class GameCategory(val category: Int, val label: String) {
    favorite(0, "Favorite"),
    recommend(1, "Recommend"),
    hot(2, "HOT"),
    slot(3, "Slot"),
    fish(4, "Fish"),
    table(5, "Table"),
    sport(6, "Sport"),
    arcade(7, "Arcade"),
    live(8, "Live"),
}

/** 啟動時的 placeholder 資料，等 API 回來再覆蓋。 */
val kMockGames: List<Game> = listOf(
    Game(1, "Lucky 7", GameCategory.slot, isHot = true),
    Game(2, "Golden Fish", GameCategory.fish),
    Game(3, "Roulette King", GameCategory.table, isNew = true),
    Game(4, "Dragon Tiger", GameCategory.live, isHot = true),
    Game(5, "Sport Pro", GameCategory.sport),
    Game(6, "Slot Royal", GameCategory.slot, isFavorite = true),
    Game(7, "Live Baccarat", GameCategory.live),
    Game(8, "Arcade Pop", GameCategory.arcade, isNew = true),
)
