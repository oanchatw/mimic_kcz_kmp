package com.kzc.mimic.pages.splash

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.kzc.mimic.i18n.tr
import com.kzc.mimic.pages.lobby.LobbyScreen
import com.kzc.mimic.theme.LocalAppColors
import com.kzc.mimic.theme.StaticColors
import com.kzc.mimic.widgets.CScaffold
import kotlinx.coroutines.delay

/**
 * 啟動畫面 — 對應 Flutter `SplashPage`。1.1s 動畫 + 預載 lobby 模組（KMP
 * 沒有 Flutter 的 deferred-as 機制，直接 navigate 過去）。
 */
class SplashScreen : Screen {
    @Composable
    override fun Content() {
        val nav = LocalNavigator.currentOrThrow
        val colors = LocalAppColors.current

        LaunchedEffect(Unit) {
            // Mimic 原版 splash 動畫長度（v1 先固定，未來接 Repo.init 進度替換）。
            delay(1100)
            nav.replace(LobbyScreen())
        }

        CScaffold {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "KZC",
                    style = TextStyle(
                        fontSize = 56.sp,
                        fontWeight = FontWeight.W900,
                        color = StaticColors.goldText,
                    ),
                )
                Text(
                    text = "Splash".tr(),
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.W600,
                        color = colors.textSecondary,
                    ),
                )
                CircularProgressIndicator(
                    color = StaticColors.gold,
                )
            }
        }
    }
}
