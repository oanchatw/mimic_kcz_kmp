package com.kzc.mimic.pages.splash

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import coil3.compose.LocalPlatformContext
import coil3.compose.LocalAsyncImagePreviewHandler
import coil3.compose.AsyncImagePainter
import coil3.SingletonImageLoader
import com.kzc.mimic.i18n.tr
import com.kzc.mimic.pages.lobby.LobbyScreen
import com.kzc.mimic.resources.Res
import com.kzc.mimic.resources.splash_loading_bg
import com.kzc.mimic.service.KzcClient
import com.kzc.mimic.theme.AppFonts
import com.kzc.mimic.theme.StaticColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject
import kotlin.math.sin

/**
 * 對應 Flutter `SplashPage` — 全屏 `loading_bg.png` + 底部「即將進入遊戲大廳」
 * 文案 + 跳動 dots。實際資源預載交給 [com.kzc.mimic.repository.Repo.init]，
 * 這層只負責「最少看到 1.1 秒」+ navigate。
 */
class SplashScreen : Screen {
    @Composable
    override fun Content() {
        val nav = LocalNavigator.currentOrThrow
        val client: KzcClient = koinInject()
        val platformContext = LocalPlatformContext.current
        LaunchedEffect(Unit) {
            // 並行：min splash 時間 + 預載前 30 個 game cover
            kotlinx.coroutines.coroutineScope {
                launch { delay(1500) }
                launch {
                    warmGameCovers(
                        client = client,
                        imageLoader = SingletonImageLoader.get(platformContext),
                        platformContext = platformContext,
                        limit = 30,
                    )
                }
            }
            nav.replace(LobbyScreen())
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(StaticColors.bgDarkest),
            contentAlignment = Alignment.Center,
        ) {
            // (1) Loading 背景圖 — `BoxFit.contain` 對齊 HTML CSS letter-box 行為。
            Image(
                painter = painterResource(Res.drawable.splash_loading_bg),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
            )
            // (2) 下半部暗色漸層 — 給文案穩定對比。
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Transparent,
                            0.5f to Color.Transparent,
                            1f to Color.Black.copy(alpha = 0.45f),
                        ),
                    ),
            )
            // (3) 底部置中文案 + 跳動 dots。
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "Entering the game lobby".tr(),
                    style = TextStyle(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.W600,
                        color = StaticColors.goldText,
                        letterSpacing = 2.sp,
                        fontFamily = AppFonts.montserrat(),
                    ),
                )
                Spacer(Modifier.height(10.dp))
                BouncingDots()
            }
        }
    }
}

/**
 * 三顆金色小圓，相位差 0.18 圈、sin 鐘形軌跡上下跳 — 對應 Flutter
 * `_BouncingDots`。同步原 HTML boot loader 的 `.dots span` 視覺。
 */
@Composable
private fun BouncingDots() {
    val infinite = rememberInfiniteTransition(label = "dots")
    val t by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "phase",
    )
    Row(verticalAlignment = Alignment.Bottom) {
        repeat(3) { i ->
            // 每顆相位差 0.18 圈。
            val phase = ((t - i * 0.18f) % 1f + 1f) % 1f
            val lift = when {
                phase < 0.4f -> phase / 0.4f
                phase < 0.8f -> 1f - (phase - 0.4f) / 0.4f
                else -> 0f
            }
            Box(
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .height(12.dp),
                contentAlignment = Alignment.BottomCenter,
            ) {
                Box(
                    modifier = Modifier
                        .padding(bottom = (6 * lift).dp)
                        .size(6.dp)
                        .alpha(0.4f + 0.6f * lift)
                        .background(StaticColors.gold, CircleShape),
                )
            }
        }
    }
}
