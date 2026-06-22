package com.kzc.mimic.service.ws

import org.hildan.krossbow.websocket.WebSocketClient
import org.hildan.krossbow.websocket.ktor.KtorWebSocketClient

/**
 * iOS — krossbow-websocket-sockjs 只有 JVM。先 fallback 裸 WS；要連 production
 * 後端需待之一：
 *  (a) backend 增開純 STOMP-over-WS endpoint（無 SockJS 包裝）
 *  (b) 我們自己手寫 SockJS handshake（`GET /info` + WS upgrade 到
 *      `/{server}/{session}/websocket`）
 */
actual fun provideStompWebSocketClient(): WebSocketClient = KtorWebSocketClient()
