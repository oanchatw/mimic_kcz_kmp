package com.kzc.mimic

import androidx.compose.ui.window.ComposeUIViewController
import com.kzc.mimic.di.initKoin

/**
 * iOS entry — Swift 端 `SwiftUI.UIViewControllerRepresentable` 包這條
 * UIViewController 進 SwiftUI tree。
 *
 * Koin init 在這條第一次被呼時 lazy 啟動（[doInitKoinOnce] 內部 guard）。
 */
fun MainViewController() = ComposeUIViewController(
    configure = {
        doInitKoinOnce()
    },
) {
    App()
}

private var koinInited = false
private fun doInitKoinOnce() {
    if (koinInited) return
    koinInited = true
    initKoin()
}
