package com.kzc.mimic.service.ws

import org.hildan.krossbow.websocket.WebSocketClient
import org.hildan.krossbow.websocket.sockjs.SockJSClient

/** Android — 同 JVM，走 Spring SockJS client。 */
actual fun provideStompWebSocketClient(): WebSocketClient = SockJSClient()
