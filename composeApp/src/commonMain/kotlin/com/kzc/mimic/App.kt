package com.kzc.mimic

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
import com.kzc.mimic.widgets.DialogHost
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.koinInject

/**
 * App entry — 各平台 entry point 呼這條。
 *
 * - Android：`MainActivity.setContent { App() }`
 * - iOS：`ComposeUIViewController { App() }`
 * - JVM Desktop：`Window { App() }`
 * - Wasm Web：`ComposeViewport { App() }`
 *
 * 不在這層做 Koin init — 各平台 entry 自己在最早時機呼 [initKoin]，
 * 因為 platform-specific 構件（Android Context、iOS app bundle）有時要傳入。
 */
@Composable
@Preview
fun App() {
    AppTheme {
        // Repo 第一次取出就 init —— 從 storage 還原 token / 訂閱 401。
        val repo: Repo = koinInject()
        LaunchedEffect(Unit) { repo.init() }

        Box(Modifier.fillMaxSize()) {
            Navigator(screen = SplashScreen()) { navigator ->
                FadeTransition(navigator)
            }
            // Dialog overlay — show on top of everything.
            DialogHost()
        }
    }
}
