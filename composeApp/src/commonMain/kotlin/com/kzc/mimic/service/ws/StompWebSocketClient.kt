package com.kzc.mimic.service.ws

import org.hildan.krossbow.websocket.WebSocketClient

/**
 * 為什麼要 expect / actual：
 *
 * 後端的 `/ws/chat` 是 Spring **SockJS** endpoint —— 不是裸 WebSocket。
 * 直接用 `KtorWebSocketClient` 打過去後端 HTTP upgrade 階段就回 403
 * （endpoint 期待 SockJS 的 `/info` + `/{server}/{session}/websocket` 路徑）。
 *
 * 解法：在握手層包一層 SockJS。krossbow 的 `SockJSClient` 走 Spring `sockjs-client`
 * 實作 —— **只在 JVM 上有**（android / desktop）。iOS / wasm 暫時 fallback 到裸 WS
 * （連得通要等後端開純 STOMP-over-WS endpoint，或我們自己重寫 SockJS handshake）。
 *
 * 平台對應：
 * - desktop (JVM) / android  → `SockJSClient` (krossbow-websocket-sockjs)
 * - iOS / wasm → 裸 `KtorWebSocketClient`（TODO — 要連 backend 待補）
 */
expect fun provideStompWebSocketClient(): WebSocketClient
