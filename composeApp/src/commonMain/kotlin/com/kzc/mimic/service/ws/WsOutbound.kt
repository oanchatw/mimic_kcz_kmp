package com.kzc.mimic.service.ws

import kotlinx.serialization.Serializable

/** 對應 Flutter `lib/service/ws/ws_outbound.dart`。 */
sealed interface WsOutbound {
    /** 目的 destination — 推到 STOMP `/app/...`。 */
    val destination: String
    val payload: Any

    @Serializable
    data class RoomMessage(
        val roomId: Long,
        val content: String,
        val contentType: Int = 1,
    )

    data class SendRoomMessage(
        val message: RoomMessage,
    ) : WsOutbound {
        override val destination = "/app/chat.send"
        override val payload = message
    }
}
