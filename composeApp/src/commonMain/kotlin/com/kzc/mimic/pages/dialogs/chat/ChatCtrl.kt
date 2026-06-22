package com.kzc.mimic.pages.dialogs.chat

import com.kzc.mimic.repository.Repo
import com.kzc.mimic.service.KzcClient
import com.kzc.mimic.service.ws.WsHub
import com.kzc.mimic.service.ws.WsInbound
import com.kzc.mimic.service.ws.WsOutbound
import com.kzc.mimic.service.ws.WsSubscription
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * 對應 Flutter `ChatCtrl`。
 *
 * - 訂閱 WsHub 的 peer / group / unread tick / read receipt / room dismissed
 *   / publish error / system broadcast / site notification 共 8 條流
 * - 對外暴露 conversations / currentMessages / unread state
 * - send → 樂觀插入 pending → publish 走 WsHub → echo 回來標 sent
 *
 * v1 殼：流接齊、send 跑 mock 直接 sent；conversations 直接讀 mock。
 */
class ChatCtrl(
    private val repo: Repo,
    private val client: KzcClient,
    private val hub: WsHub,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val ws: WsSubscription = hub.createSubscription("chat_ctrl")

    private val _tab = MutableStateFlow(ChatTab.chatList)
    val tab: StateFlow<ChatTab> = _tab

    private val _conversations = MutableStateFlow(kMockConversations)
    val conversations: StateFlow<List<ChatConversation>> = _conversations

    private val _contacts = MutableStateFlow<com.kzc.mimic.model.response.chat.ContactsBundleVO?>(null)
    val contacts: StateFlow<com.kzc.mimic.model.response.chat.ContactsBundleVO?> = _contacts

    suspend fun loadContacts() {
        runCatching { client.getContacts().data?.let { _contacts.value = it } }
    }

    /** fire-and-forget — view 端的 `LaunchedEffect` 呼這條。 */
    fun loadContactsAsync() {
        scope.launch { loadContacts() }
    }

    private val _currentConvId = MutableStateFlow<String?>("system")
    val currentConvId: StateFlow<String?> = _currentConvId

    private val _messages = MutableStateFlow(kMockMessages)
    val messages: StateFlow<List<ChatMessage>> = _messages

    init {
        ws.listen<WsInbound.PeerMessage>(ws.peerMessageStream) { onPeer(it) }
        ws.listen<WsInbound.GroupMessage>(ws.groupMessageStream) { onGroup(it) }
        ws.listen<WsInbound.UnreadTick>(ws.unreadTickStream) { onUnread(it) }
        ws.listen<WsInbound.ReadReceipt>(ws.readReceiptStream) { onReadReceipt(it) }
        ws.listen<WsInbound.RoomDismissed>(ws.roomDismissedStream) { onRoomDismissed(it) }
        ws.listen<WsInbound.PublishError>(ws.publishErrorStream) { onPublishError(it) }
        ws.listen<WsInbound.SystemBroadcast>(ws.systemBroadcastStream) { onSystemBroadcast(it) }
        ws.listen<WsInbound.SiteNotification>(ws.siteNotificationStream) { onSiteNotification(it) }
        ws.ensureAttached()
    }

    fun selectTab(t: ChatTab) { _tab.value = t }

    fun selectConversation(id: String) {
        _currentConvId.value = id
        // TODO: client.getMessages(roomId=..., peerId=...)
    }

    fun sendText(content: String) {
        if (content.isBlank()) return
        val conv = _conversations.value.firstOrNull { it.id == _currentConvId.value } ?: return
        val pending = ChatMessage(
            id = "pending-${kotlinx.datetime.Clock.System.now().toEpochMilliseconds()}",
            role = ChatRole.self,
            content = content,
            createdAt = kotlinx.datetime.Clock.System.now().toEpochMilliseconds(),
            status = MessageStatus.pending,
        )
        _messages.value = _messages.value + pending
        scope.launch {
            // 客服 / 系統頻道 → REST `/chat/send`；群組 / peer → WS `/app/chat.send`。
            if (conv.roomId != null) {
                ws.publish(WsOutbound.SendRoomMessage(WsOutbound.RoomMessage(roomId = conv.roomId, content = content)))
            } else {
                // TODO: client.sendMessage(...)
            }
        }
    }

    private fun onPeer(msg: WsInbound.PeerMessage) {
        _messages.value = _messages.value + ChatMessage(
            id = "p${msg.id}",
            role = ChatRole.peer,
            content = msg.content,
            createdAt = msg.createdAt,
        )
    }

    private fun onGroup(msg: WsInbound.GroupMessage) {
        _messages.value = _messages.value + ChatMessage(
            id = "g${msg.id}",
            role = if (msg.senderId == repo.user.value?.memberId) ChatRole.self else ChatRole.peer,
            content = msg.content,
            createdAt = msg.createdAt,
            senderName = msg.senderUsername,
        )
    }

    private fun onUnread(tick: WsInbound.UnreadTick) {
        // TODO: update conversation.unread
    }

    private fun onReadReceipt(r: WsInbound.ReadReceipt) {
        // TODO: mark messages <= readUpTo as sent
    }

    private fun onRoomDismissed(r: WsInbound.RoomDismissed) {
        // TODO: drop conv + reset current
    }

    private fun onPublishError(e: WsInbound.PublishError) {
        // TODO: toast + mark last pending → failed
    }

    private fun onSystemBroadcast(b: WsInbound.SystemBroadcast) {
        // TODO: prepend to system conv
    }

    private fun onSiteNotification(n: WsInbound.SiteNotification) {
        // TODO: prepend to system conv + bump unread
    }

    fun dispose() {
        ws.dispose()
        scope.cancel()
    }
}
