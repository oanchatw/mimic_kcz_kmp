package com.kzc.mimic.service.ws

import org.hildan.krossbow.websocket.WebSocketClient
import org.hildan.krossbow.websocket.ktor.KtorWebSocketClient

/**
 * Wasm Web — krossbow-websocket-sockjs 只有 JVM。先 fallback 裸 WS。
 *
 * 瀏覽器其實有原生 SockJS（`sockjs-client.js`），長期應該寫一份 JS interop wrapper：
 * `external class SockJS(url: String, ...)`，把 send / close / onmessage map 回
 * krossbow 的 `WebSocketConnection`。
 */
actual fun provideStompWebSocketClient(): WebSocketClient = KtorWebSocketClient()
