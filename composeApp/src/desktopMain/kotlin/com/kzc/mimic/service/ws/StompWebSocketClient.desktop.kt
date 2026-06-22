package com.kzc.mimic.service.ws

import org.hildan.krossbow.websocket.WebSocketClient
import org.hildan.krossbow.websocket.sockjs.SockJSClient

/**
 * Desktop — Spring SockJS handshake（`/info` 探測 → `/{server}/{session}/websocket`
 * 真正升級 WS）。對齊 Flutter `stomp_dart_client` + `useSockJS = true`。
 */
actual fun provideStompWebSocketClient(): WebSocketClient = SockJSClient()
