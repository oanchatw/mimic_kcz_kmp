package com.kzc.mimic.pages.lobby

import co.touchlab.kermit.Logger
import com.kzc.mimic.model.Game
import com.kzc.mimic.model.GameCategory
import com.kzc.mimic.model.kMockGames
import com.kzc.mimic.model.response.game.GameListVO
import com.kzc.mimic.service.KzcClient
import kotlin.concurrent.Volatile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * 對應 Flutter `LobbyCtrl`。單例 + factory；page dispose 時 close。
 *
 * v0.0.6：接 `KzcClient.getGameList` / `getGameCategories` 真實資料；mock 留作
 * loading 期間 placeholder（對齊 Flutter 「mock seed → API overlay → fallback 回 mock」）。
 */
class LobbyCtrl private constructor() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var client: KzcClient? = null

    private val _category = MutableStateFlow(GameCategory.recommend)
    val category: StateFlow<GameCategory> = _category

    private val _games = MutableStateFlow(kMockGames)
    val games: StateFlow<List<Game>> = _games

    /** 後台分類（不含 recommend / favorite 兩個前端虛擬桶）。 */
    private val _productCategories = MutableStateFlow<List<GameCategory>>(
        listOf(
            GameCategory.hot, GameCategory.slot, GameCategory.fish,
            GameCategory.table, GameCategory.sport, GameCategory.arcade, GameCategory.live,
        ),
    )
    val productCategories: StateFlow<List<GameCategory>> = _productCategories

    private val _sidebarExpanded = MutableStateFlow(true)
    val sidebarExpanded: StateFlow<Boolean> = _sidebarExpanded

    /** 由 [LobbyScreen] 在 init 時注入。 */
    fun bindClient(c: KzcClient) {
        if (client == null) {
            client = c
            scope.launch { loadGames() }
            scope.launch { loadCategories() }
        }
    }

    fun selectCategory(c: GameCategory) {
        _category.value = c
        if (c == GameCategory.favorite) scope.launch { loadFavorites() }
    }

    fun toggleSidebar() { _sidebarExpanded.value = !_sidebarExpanded.value }

    /** 從後台拉所有遊戲 — 對應 Flutter `LobbyCtrl.loadGames`。 */
    suspend fun loadGames() {
        val c = client ?: return
        runCatching {
            val res = c.getGameList(recommended = null, page = 1, size = 100)
            val apiGames = (res.data?.list ?: emptyList()).map { it.toLocalGame() }
            if (apiGames.isNotEmpty()) _games.value = apiGames
        }.onFailure { Logger.w(it) { "LobbyCtrl.loadGames failed" } }
    }

    /** 拉「推薦」清單 — backend `recommended=true`。 */
    suspend fun loadRecommendedGames() {
        val c = client ?: return
        runCatching {
            val res = c.getGameList(recommended = true, page = 1, size = 50)
            val apiGames = (res.data?.list ?: emptyList()).map { it.toLocalGame() }
            if (apiGames.isNotEmpty()) _games.value = apiGames
        }.onFailure { Logger.w(it) { "LobbyCtrl.loadRecommendedGames failed" } }
    }

    /** 拉「收藏」清單。 */
    suspend fun loadFavorites() {
        val c = client ?: return
        runCatching {
            val res = c.getFavorites(page = 1, size = 50)
            val apiGames = (res.data?.list ?: emptyList()).map { it.toLocalGame() }
            if (apiGames.isNotEmpty()) _games.value = apiGames
        }.onFailure { Logger.w(it) { "LobbyCtrl.loadFavorites failed" } }
    }

    /** 後台拉分類列表（產品分類，不含虛擬桶）。 */
    suspend fun loadCategories() {
        val c = client ?: return
        runCatching {
            val res = c.getGameCategories(showInMainMenu = true)
            // backend 回 GameCategoryVO，這層先 best-effort 對應到既有 enum，
            // 對不到的 code 就略過（顯示順序仍用既有桶）。
            // TODO: 改成保留 VO 直接畫 icon + label，不再對應到固定 enum。
        }.onFailure { Logger.w(it) { "LobbyCtrl.loadCategories failed" } }
    }

    /**
     * 對應 Flutter `_GameGridState._launch` —— 拿 game URL 走 GamePlay。
     *
     * 簡化版（不做 imageCache + memory pressure 那套 700-800ms 清理 — Compose
     * 端沒 Flutter ImageCache 等價物，且 Coil 自己會壓縮 memory cache）。
     */
    suspend fun fetchGameUrl(gameId: Long): String? {
        val c = client ?: return null
        return runCatching {
            c.getGameUrl(gameId = gameId, device = null).data?.gameUrl
        }.getOrNull()?.takeIf { it.isNotEmpty() }
    }

    /** Favorite toggle — 樂觀更新 + 後端確認。對應 Flutter `LobbyCtrl.toggleFavorite`。 */
    fun toggleFavorite(gameId: Long) {
        val c = client ?: return
        // 樂觀翻 _games 內的旗
        _games.value = _games.value.map {
            if (it.id == gameId) it.copy(isFavorite = !it.isFavorite) else it
        }
        scope.launch {
            runCatching {
                val target = _games.value.firstOrNull { it.id == gameId }
                if (target?.isFavorite == true) c.addFavorite(gameId) else c.removeFavorite(gameId)
            }.onFailure {
                // 失敗回滾
                _games.value = _games.value.map {
                    if (it.id == gameId) it.copy(isFavorite = !it.isFavorite) else it
                }
                Logger.w(it) { "LobbyCtrl.toggleFavorite failed for $gameId" }
            }
        }
    }

    fun dispose() {
        scope.cancel()
        instance = null
    }

    companion object {
        @Volatile private var instance: LobbyCtrl? = null
        operator fun invoke(): LobbyCtrl =
            instance ?: LobbyCtrl().also { instance = it }
    }
}

/** 把 backend VO 轉成 view-ready [Game]。 */
private fun GameListVO.toLocalGame(): Game = Game(
    id = id ?: 0,
    name = title ?: name.orEmpty(),
    category = guessCategory(categoryId),
    coverUrl = coverImg,
    isHot = isHot == true,
    isNew = isNew == true,
    isFavorite = isFavorite == true,
)

private fun guessCategory(id: Long?): GameCategory = when (id?.toInt()) {
    1 -> GameCategory.slot
    2 -> GameCategory.fish
    3 -> GameCategory.table
    4 -> GameCategory.sport
    5 -> GameCategory.arcade
    6 -> GameCategory.live
    else -> GameCategory.slot
}
