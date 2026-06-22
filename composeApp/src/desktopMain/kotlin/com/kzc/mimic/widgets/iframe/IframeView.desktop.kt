package com.kzc.mimic.widgets.iframe

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.kzc.mimic.theme.StaticColors
import dev.datlag.kcef.KCEF
import dev.datlag.kcef.KCEFBrowser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Desktop — JCEF（KCEF）真實 WebView。第一次跑要下載 CEF runtime（~150 MB），
 * 由 `Main.kt` 在 app 啟動時 `KCEF.initBlocking(...)` 提前完成（這層只 newClient）。
 *
 * 若 init 還沒完成，先顯示載入中。
 */
@Composable
actual fun IframeView(url: String, modifier: Modifier) {
    var browser by remember { mutableStateOf<KCEFBrowser?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(url) {
        runCatching {
            withContext(Dispatchers.IO) {
                val client = KCEF.newClientOrNullBlocking()
                    ?: error("KCEF client not ready — KCEF.initBlocking(...) 沒呼叫過？")
                browser = client.createBrowser(url)
            }
        }.onFailure { error = it.message }
    }

    Box(
        modifier = modifier.fillMaxSize().background(StaticColors.bgDarkest),
        contentAlignment = Alignment.Center,
    ) {
        val b = browser
        if (b != null) {
            // KCEF 1.x 暴露 `Content { ... }` Composable —— 直接放在 Compose 樹上。
            // 不同小版本 API 可能不同；最差走 `b.uiComponentPanel.SwingPanel{...}` interop。
            b.Content(modifier = Modifier.fillMaxSize())
        } else if (error != null) {
            Text("WebView error: $error", color = StaticColors.redAccent)
        } else {
            CircularProgressIndicator(color = StaticColors.gold)
        }
    }
}
