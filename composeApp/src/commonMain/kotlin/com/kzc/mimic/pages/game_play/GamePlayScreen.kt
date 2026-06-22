package com.kzc.mimic.pages.game_play

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.kzc.mimic.theme.StaticColors
import com.kzc.mimic.widgets.effects.tapScaleDebounced
import com.kzc.mimic.widgets.iframe.IframeView

/**
 * 對應 Flutter `GamePlayPage` — 全屏遊戲 iframe / WebView + 右上角返回鍵。
 *
 * 設計刻意走 raw viewport（不套 [DesignCanvas]）— 第三方遊戲頁有自己的縮放
 * 邏輯，强制 932×430 letter-box 會讓遊戲變小一團。
 *
 * 對應原 Flutter `_RouteScaffold` 的 opt-out：`gamePlay` / `customerService`
 * 兩條路由不套縮放。
 */
class GamePlayScreen(private val url: String) : Screen {
    @Composable
    override fun Content() {
        val nav = LocalNavigator.currentOrThrow
        Box(modifier = Modifier.fillMaxSize().background(StaticColors.bgDarkest)) {
            IframeView(url = url, modifier = Modifier.fillMaxSize())
            // 右上角關閉鈕（raw logical px，不吃 DesignCanvas 縮放）
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .size(40.dp)
                    .background(StaticColors.redAccent, CircleShape)
                    .border(2.dp, StaticColors.gold, CircleShape)
                    .tapScaleDebounced(onTap = { nav.pop() }),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Close game",
                    tint = StaticColors.parchment,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}
