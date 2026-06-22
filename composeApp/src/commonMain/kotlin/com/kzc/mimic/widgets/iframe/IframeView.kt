package com.kzc.mimic.widgets.iframe

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * 對應 Flutter `IframeView` — 內嵌外部 web 內容（客服 / 下載 / GamePlay）。
 *
 * 平台對應：
 * - Android → `WebView`（android.webkit）
 * - iOS → `WKWebView`
 * - Desktop → JCEF（`KCEF`）
 * - Wasm → HTML `<iframe>` interop
 */
@Composable
expect fun IframeView(url: String, modifier: Modifier = Modifier)
