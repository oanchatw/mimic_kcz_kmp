package com.kzc.mimic

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import cafe.adriel.voyager.navigator.Navigator
import cafe.adriel.voyager.transitions.FadeTransition
import com.kzc.mimic.pages.splash.SplashScreen
import com.kzc.mimic.repository.Repo
import com.kzc.mimic.theme.AppTheme
import com.kzc.mimic.theme.DesignCanvas
import com.kzc.mimic.theme.StaticColors
import com.kzc.mimic.widgets.DialogHost
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.koinInject

/**
 * App entry — 對應 Flutter `AppRoot` + `_RouteScaffold`。
 *
 * - 全屏黑底（letter-box 外的留白）
 * - [DesignCanvas] 以 932×430 fixed-canvas 對任意 viewport 等比縮放置中
 * - 內部跑 Voyager Navigator + [DialogHost] overlay
 */
@Composable
@Preview
fun App() {
    AppTheme {
        // 第一次取出 Repo 就 init（從 storage 還原 token / 訂 401 / 載 publicConfig）
        val repo: Repo = koinInject()
        LaunchedEffect(Unit) { repo.init() }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(StaticColors.bgDarkest),
        ) {
            DesignCanvas {
                Navigator(screen = SplashScreen()) { navigator ->
                    FadeTransition(navigator)
                }
                DialogHost()
            }
        }
    }
}
