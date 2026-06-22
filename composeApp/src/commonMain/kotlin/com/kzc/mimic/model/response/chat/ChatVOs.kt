package com.kzc.mimic.model.response.chat

import kotlinx.serialization.Serializable

@Serializable
data class RoomVO(
    val id: Long? = null,
    val type: Int? = null,
    val title: String? = null,
    val avatarUrl: String? = null,
    val lastMessage: String? = null,
    val lastAt: Long? = null,
    val unread: Int? = null,
    val peerId: Long? = null,
    val peerUsername: String? = null,
)

@Serializable
data class RoomMessageVO(
    val id: Long? = null,
    val roomId: Long? = null,
    val senderId: Long? = null,
    val senderUsername: String? = null,
    val content: String? = null,
    val msgType: Int? = null,
    val createdAt: Long? = null,
)

@Serializable
data class ChatContactVO(
    val memberId: Long? = null,
    val username: String? = null,
    val nickname: String? = null,
    val avatarUrl: String? = null,
    val isOnline: Boolean? = null,
    val unread: Int? = null,
)

@Serializable
data class ChatGroupSummaryVO(
    val roomId: Long? = null,
    val title: String? = null,
    val avatarUrl: String? = null,
    val memberCount: Int? = null,
    val unread: Int? = null,
)

@Serializable
data class ContactsBundleVO(
    val publicAccounts: List<ChatContactVO> = emptyList(),
    val uplines: List<ChatContactVO> = emptyList(),
    val groups: List<ChatGroupSummaryVO> = emptyList(),
    val subordinates: List<ChatContactVO> = emptyList(),
)
