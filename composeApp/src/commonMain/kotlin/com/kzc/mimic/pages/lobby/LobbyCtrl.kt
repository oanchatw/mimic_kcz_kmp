package com.kzc.mimic.pages.lobby

import com.kzc.mimic.model.Game
import com.kzc.mimic.model.GameCategory
import com.kzc.mimic.model.kMockGames
import kotlin.concurrent.Volatile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * 對應 Flutter `LobbyCtrl`。單例 + factory；page dispose 時 close。
 */
class LobbyCtrl private constructor() {
    private val _category = MutableStateFlow(GameCategory.recommend)
    val category: StateFlow<GameCategory> = _category

    private val _games = MutableStateFlow(kMockGames)
    val games: StateFlow<List<Game>> = _games

    private val _sidebarExpanded = MutableStateFlow(true)
    val sidebarExpanded: StateFlow<Boolean> = _sidebarExpanded

    fun selectCategory(c: GameCategory) { _category.value = c }
    fun toggleSidebar() { _sidebarExpanded.value = !_sidebarExpanded.value }

    fun dispose() {
        instance = null
    }

    companion object {
        @Volatile private var instance: LobbyCtrl? = null
        operator fun invoke(): LobbyCtrl =
            instance ?: LobbyCtrl().also { instance = it }
    }
}
