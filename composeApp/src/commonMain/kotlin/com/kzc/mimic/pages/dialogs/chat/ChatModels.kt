package com.kzc.mimic.pages.dialogs.chat

/**
 * 對應 Flutter 端 chat 用的本地 UI model。等接到後端 swagger 後可以替換成真正
 * 的 `ConversationVO` / `ChatMessageVO`。
 */
data class ChatConversation(
    val id: String,
    val channel: ChatChannel,
    val title: String,
    val lastMessage: String,
    val lastAt: Long,
    val unread: Int,
    val peerId: Long? = null,
    val roomId: Long? = null,
)

data class ChatMessage(
    val id: String,
    val role: ChatRole,
    val content: String,
    val createdAt: Long,
    val status: MessageStatus = MessageStatus.sent,
    val senderName: String? = null,
)

/** 訪客 / 啟動時的 placeholder。 */
val kMockConversations: List<ChatConversation> = listOf(
    ChatConversation(
        id = "system",
        channel = ChatChannel.system,
        title = "System Notifications",
        lastMessage = "Welcome to KZC",
        lastAt = 0,
        unread = 1,
    ),
    ChatConversation(
        id = "cs",
        channel = ChatChannel.customerService,
        title = "Customer Service",
        lastMessage = "How can we help you?",
        lastAt = 0,
        unread = 0,
    ),
)

val kMockMessages: List<ChatMessage> = listOf(
    ChatMessage(
        id = "m1",
        role = ChatRole.peer,
        content = "Welcome to KZC!",
        createdAt = 0,
        senderName = "System",
    ),
)
