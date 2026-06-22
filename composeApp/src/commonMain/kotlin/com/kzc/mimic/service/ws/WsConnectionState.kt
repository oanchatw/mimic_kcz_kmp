package com.kzc.mimic.service.ws

enum class WsConnectionState {
    idle,
    connecting,
    open,
    closed,
    error,
}
