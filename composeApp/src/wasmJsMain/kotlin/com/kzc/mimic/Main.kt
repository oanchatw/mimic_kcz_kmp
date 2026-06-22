package com.kzc.mimic

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import com.kzc.mimic.di.initKoin
import kotlinx.browser.document

/**
 * Wasm web entry — mounts Compose UI into `<body>` (or specific element with
 * id `composeRoot`). Index.html 端要有 `<canvas id="ComposeTarget">` 或讓
 * Compose 自己 append。
 */
@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    initKoin()
    ComposeViewport(document.body!!) {
        App()
    }
}
