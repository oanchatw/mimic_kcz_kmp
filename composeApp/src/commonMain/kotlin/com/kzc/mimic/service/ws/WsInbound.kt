package com.kzc.mimic.service.ws

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull

/**
 * 對應 Flutter `lib/service/ws/ws_inbound.dart` sealed inbound。
 *
 * 加新 type：
 * 1. 加一個 `data class` extends [WsInbound]
 * 2. 在 [WsInbound.parse] 的 `when` 多一個 arm
 * 3. 在 [WsHub] 加 broadcast flow + `WsSubscription` 對應 getter
 * 4. 在 `_dispatchInbound` exhaustive `when` 加 arm
 */
sealed interface WsInbound {
    data class PeerMessage(
        val id: Long,
        val senderId: Long,
        val recipientId: Long,
        val content: String,
        val contentType: Int,
        val createdAt: Long,
    ) : WsInbound

    data class GroupMessage(
        val id: Long,
        val roomId: Long,
        val senderId: Long,
        val senderUsername: String?,
        val content: String,
        val contentType: Int,
        val createdAt: Long,
    ) : WsInbound

    data class SystemBroadcast(
        val title: String?,
        val body: String?,
        val createdAt: Long,
    ) : WsInbound

    data class SiteNotification(
        val id: Long,
        val title: String?,
        val body: String?,
        val createdAt: Long,
    ) : WsInbound

    data class UnreadTick(
        val roomId: Long?,
        val peerId: Long?,
        val unread: Int,
    ) : WsInbound

    data class ReadReceipt(
        val peerId: Long,
        val readUpTo: Long,
    ) : WsInbound

    data class RoomDismissed(val roomId: Long) : WsInbound

    data class PublishError(
        val reason: String?,
        val code: Int?,
    ) : WsInbound

    data class PresenceChange(
        val memberId: Long,
        val online: Boolean,
    ) : WsInbound

    data class Unknown(val raw: JsonElement?) : WsInbound

    companion object {
        private val json = Json { ignoreUnknownKeys = true; isLenient = true }

        /** 後端 STOMP MESSAGE 的 body 是純 JSON；用 `type` 欄位分流。 */
        fun parse(body: String?): WsInbound = runCatching {
            if (body.isNullOrBlank()) return Unknown(null)
            val el = json.parseToJsonElement(body)
            val obj = el as? JsonObject ?: return Unknown(el)
            val type = obj["type"]?.jsonPrimitive?.contentOrNull
            when (type) {
                "peer_message" -> PeerMessage(
                    id = obj.l("id"),
                    senderId = obj.l("senderId"),
                    recipientId = obj.l("recipientId"),
                    content = obj.s("content"),
                    contentType = obj.i("contentType"),
                    createdAt = obj.l("createdAt"),
                )
                "group_message" -> GroupMessage(
                    id = obj.l("id"),
                    roomId = obj.l("roomId"),
                    senderId = obj.l("senderId"),
                    senderUsername = obj["senderUsername"]?.jsonPrimitive?.contentOrNull,
                    content = obj.s("content"),
                    contentType = obj.i("contentType"),
                    createdAt = obj.l("createdAt"),
                )
                "system_notice" -> SystemBroadcast(
                    title = obj["title"]?.jsonPrimitive?.contentOrNull,
                    body = obj["body"]?.jsonPrimitive?.contentOrNull,
                    createdAt = obj.l("createdAt"),
                )
                "site_notification" -> SiteNotification(
                    id = obj.l("id"),
                    title = obj["title"]?.jsonPrimitive?.contentOrNull,
                    body = obj["body"]?.jsonPrimitive?.contentOrNull,
                    createdAt = obj.l("createdAt"),
                )
                "unread_tick" -> UnreadTick(
                    roomId = obj["roomId"]?.jsonPrimitive?.longOrNull,
                    peerId = obj["peerId"]?.jsonPrimitive?.longOrNull,
                    unread = obj.i("unread"),
                )
                "read_receipt" -> ReadReceipt(
                    peerId = obj.l("peerId"),
                    readUpTo = obj.l("readUpTo"),
                )
                "room_dismissed" -> RoomDismissed(roomId = obj.l("roomId"))
                "publish_error" -> PublishError(
                    reason = obj["reason"]?.jsonPrimitive?.contentOrNull,
                    code = obj["code"]?.jsonPrimitive?.content?.toIntOrNull(),
                )
                "presence_change" -> PresenceChange(
                    memberId = obj.l("memberId"),
                    online = obj["online"]?.jsonPrimitive?.content == "true",
                )
                else -> Unknown(el)
            }
        }.getOrElse { Unknown(null) }

        private fun JsonObject.l(k: String): Long =
            this[k]?.jsonPrimitive?.longOrNull ?: 0L

        private fun JsonObject.i(k: String): Int =
            this[k]?.jsonPrimitive?.content?.toIntOrNull() ?: 0

        private fun JsonObject.s(k: String): String =
            this[k]?.jsonPrimitive?.contentOrNull ?: ""
    }
}
