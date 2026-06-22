package com.kzc.mimic.service.ws

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

/**
 * Module-scoped 訂閱 wrapper — 對應 Flutter `WsSubscription`。
 *
 * 每個 feature ctrl 拿一條，自己的所有 `listen<T>(stream, onData)` 都進
 * `subs`，`dispose()` 一次清乾淨；hub 不受影響。
 */
class WsSubscription internal constructor(
    private val hub: WsHub,
    @Suppress("unused") val debugLabel: String,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val subs = mutableListOf<Job>()

    val peerMessageStream: SharedFlow<WsInbound.PeerMessage> get() = hub.peerMessageStream
    val groupMessageStream: SharedFlow<WsInbound.GroupMessage> get() = hub.groupMessageStream
    val systemBroadcastStream: SharedFlow<WsInbound.SystemBroadcast> get() = hub.systemBroadcastStream
    val siteNotificationStream: SharedFlow<WsInbound.SiteNotification> get() = hub.siteNotificationStream
    val unreadTickStream: SharedFlow<WsInbound.UnreadTick> get() = hub.unreadTickStream
    val readReceiptStream: SharedFlow<WsInbound.ReadReceipt> get() = hub.readReceiptStream
    val roomDismissedStream: SharedFlow<WsInbound.RoomDismissed> get() = hub.roomDismissedStream
    val publishErrorStream: SharedFlow<WsInbound.PublishError> get() = hub.publishErrorStream
    val presenceChangeStream: SharedFlow<WsInbound.PresenceChange> get() = hub.presenceChangeStream
    val connectionStateStream: StateFlow<WsConnectionState> get() = hub.connectionState

    fun <T> listen(stream: Flow<T>, onData: (T) -> Unit) {
        subs += stream.onEach(onData).launchIn(scope)
    }

    fun ensureAttached() = hub.attach()

    suspend fun publish(out: WsOutbound) = hub.publish(out)

    fun dispose() {
        subs.forEach { it.cancel() }
        subs.clear()
        scope.cancel()
    }
}
