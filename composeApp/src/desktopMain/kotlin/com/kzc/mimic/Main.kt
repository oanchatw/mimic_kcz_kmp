package com.kzc.mimic

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.kzc.mimic.di.initKoin
import com.kzc.mimic.env.Env
import dev.datlag.kcef.KCEF
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.io.File

/**
 * Desktop entry — Windows / Linux / macOS（JVM 三平台共用）。
 *
 * 視窗預設用 Figma design ratio（932×430）的整數倍，使用者可自由 resize。
 *
 * 額外做：
 * - **JCEF 預啟動** —— 在背景下載 / 安裝 CEF runtime（首次跑大概 150 MB，
 *   慢一點），這樣 [IframeView] 真正被用到時 `KCEF.newClient...` 就已 ready。
 *   下載放 `~/.kcef/` 預設位置；後續啟動會直接 reuse。
 */
fun main() = application {
    initKoin()
    val kcefScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    kcefScope.launch {
        runCatching {
            KCEF.init(
                builder = {
                    progress {
                        onDownloading { co.touchlab.kermit.Logger.i { "[KCEF] download $it%" } }
                        onInitialized { co.touchlab.kermit.Logger.i { "[KCEF] initialized" } }
                    }
                    installDir(File(System.getProperty("user.home"), ".kcef"))
                },
                onError = { co.touchlab.kermit.Logger.w(it) { "[KCEF] init error" } },
                onRestartRequired = { co.touchlab.kermit.Logger.w { "[KCEF] restart required" } },
            )
        }.onFailure { co.touchlab.kermit.Logger.w(it) { "[KCEF] init failed" } }
    }

    val state = rememberWindowState(
        size = DpSize(Env.DESIGN_WIDTH.dp * 1.4f, Env.DESIGN_HEIGHT.dp * 1.4f),
    )
    Window(
        onCloseRequest = {
            runCatching { KCEF.disposeBlocking() }
            exitApplication()
        },
        title = "MimicKzc",
        state = state,
    ) {
        App()
    }
}
