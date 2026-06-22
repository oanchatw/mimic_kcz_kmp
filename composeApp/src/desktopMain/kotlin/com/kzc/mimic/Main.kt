package com.kzc.mimic

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.kzc.mimic.di.initKoin
import com.kzc.mimic.env.Env

/**
 * Desktop entry — Windows / Linux / macOS（JVM 三平台共用）。
 *
 * 視窗預設用 Figma design ratio（932×430）的整數倍，使用者可自由 resize。
 */
fun main() = application {
    initKoin()
    val state = rememberWindowState(
        size = DpSize(Env.DESIGN_WIDTH.dp * 1.4f, Env.DESIGN_HEIGHT.dp * 1.4f),
    )
    Window(
        onCloseRequest = ::exitApplication,
        title = "MimicKzc",
        state = state,
    ) {
        App()
    }
}
