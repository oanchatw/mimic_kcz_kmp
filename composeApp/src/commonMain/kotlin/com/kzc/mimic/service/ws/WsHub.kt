package com.kzc.mimic.service.ws

import co.touchlab.kermit.Logger
import com.kzc.mimic.env.Env
import com.kzc.mimic.repository.Repo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.hildan.krossbow.stomp.StompClient
import org.hildan.krossbow.stomp.StompSession
import org.hildan.krossbow.stomp.config.HeartBeat
import org.hildan.krossbow.stomp.config.StompConfig
import org.hildan.krossbow.stomp.headers.StompConnectHeaders
import org.hildan.krossbow.stomp.headers.StompSubscribeHeaders
import org.hildan.krossbow.stomp.sendText
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.serialization.json.Json

/**
 * App-wide singleton STOMP hub。對應 Flutter `lib/service/ws/ws_hub.dart`。
 *
 * 流程：
 * - Repo.isLogin → true：connect
 * - 連上後 subscribe `/topic/user/{me}` / `/topic/broadcast` /
 *   `/user/queue/errors`
 * - 每收一筆 frame body → `WsInbound.parse(...)` → 按 sealed type 分流到
 *   對應 [MutableSharedFlow] 廣播
 * - Repo.isLogin → false：disconnect
 *
 * Module 端用 [WsSubscription] 來 `listen()`，自己管 dispose，hub 不受影響。
 */
class WsHub(private val repo: Repo) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    // 用 platform-specific WS client：JVM / Android = SockJS（對齊後端 Spring
    // SockJS endpoint）；iOS / wasm 暫 fallback 裸 WS。
    private val client = StompClient(provideStompWebSocketClient()) {
        connectionTimeout = 15_000.milliseconds
        heartBeat = HeartBeat(20_000.milliseconds, 20_000.milliseconds)
        autoReceipt = false
    }
    private var session: StompSession? = null
    private var connectJob: Job? = null
    private var reconnectAttempt = 0

    private val _connectionState = MutableStateFlow(WsConnectionState.idle)
    val connectionState: StateFlow<WsConnectionState> = _connectionState

    private val _peerMessage = MutableSharedFlow<WsInbound.PeerMessage>(extraBufferCapacity = 64)
    val peerMessageStream: SharedFlow<WsInbound.PeerMessage> = _peerMessage

    private val _groupMessage = MutableSharedFlow<WsInbound.GroupMessage>(extraBufferCapacity = 64)
    val groupMessageStream: SharedFlow<WsInbound.GroupMessage> = _groupMessage

    private val _systemBroadcast = MutableSharedFlow<WsInbound.SystemBroadcast>(extraBufferCapacity = 32)
    val systemBroadcastStream: SharedFlow<WsInbound.SystemBroadcast> = _systemBroadcast

    private val _siteNotification = MutableSharedFlow<WsInbound.SiteNotification>(extraBufferCapacity = 32)
    val siteNotificationStream: SharedFlow<WsInbound.SiteNotification> = _siteNotification

    private val _unreadTick = MutableSharedFlow<WsInbound.UnreadTick>(extraBufferCapacity = 32)
    val unreadTickStream: SharedFlow<WsInbound.UnreadTick> = _unreadTick

    private val _readReceipt = MutableSharedFlow<WsInbound.ReadReceipt>(extraBufferCapacity = 32)
    val readReceiptStream: SharedFlow<WsInbound.ReadReceipt> = _readReceipt

    private val _roomDismissed = MutableSharedFlow<WsInbound.RoomDismissed>(extraBufferCapacity = 16)
    val roomDismissedStream: SharedFlow<WsInbound.RoomDismissed> = _roomDismissed

    private val _publishError = MutableSharedFlow<WsInbound.PublishError>(extraBufferCapacity = 16)
    val publishErrorStream: SharedFlow<WsInbound.PublishError> = _publishError

    private val _presenceChange = MutableSharedFlow<WsInbound.PresenceChange>(extraBufferCapacity = 32)
    val presenceChangeStream: SharedFlow<WsInbound.PresenceChange> = _presenceChange

    private var attached = false

    /** 啟動聽 Repo login 狀態。idempotent — 多次呼叫只第一次生效。 */
    fun attach() {
        if (attached) return
        attached = true
        repo.isLogin
            .onEach { logged -> if (logged) connect() else disconnect() }
            .launchIn(scope)
    }

    /** 建一條 module-scoped 訂閱。dispose 不會影響別人。 */
    fun createSubscription(debugLabel: String): WsSubscription =
        WsSubscription(this, debugLabel)

    // ─── Outbound ─────────────────────────────────────────────────────
    suspend fun publish(out: WsOutbound) {
        val s = session ?: run {
            Logger.w { "WsHub.publish skipped — no session ($out)" }
            return
        }
        val body = Json.encodeToString(WsOutbound.RoomMessage.serializer(), out.payload as WsOutbound.RoomMessage)
        s.sendText(out.destination, body)
    }

    // ─── Lifecycle ────────────────────────────────────────────────────
    private fun connect() {
        if (connectJob?.isActive == true) return
        val me = repo.user.value?.memberId
        if (me == null) {
            Logger.w { "WsHub.connect skipped — no memberId" }
            return
        }
        _connectionState.value = WsConnectionState.connecting
        connectJob = scope.launch {
            runCatching {
                val token = repo.user.value?.token
                val s = client.connect(
                    url = Env.CHAT_WS_URL,
                    customStompConnectHeaders = mapOf(
                        "memberId" to me.toString(),
                        "Authorization" to "Bearer ${token.orEmpty()}",
                    ),
                )
                session = s
                _connectionState.value = WsConnectionState.open
                reconnectAttempt = 0
                subscribeUserTopics(s, me)
            }.onFailure {
                Logger.w(it) { "WsHub.connect failed" }
                _connectionState.value = WsConnectionState.error
                scheduleReconnect()
            }
        }
    }

    private suspend fun subscribeUserTopics(s: StompSession, me: Long) {
        listOf(
            "/topic/user/$me",
            "/topic/broadcast",
            "/user/queue/errors",
        ).forEach { dest ->
            launchSubscription(s, dest)
        }
    }

    private fun launchSubscription(s: StompSession, destination: String) {
        scope.launch {
            runCatching {
                s.subscribe(StompSubscribeHeaders(destination = destination))
                    .collect { msg -> dispatchInbound(WsInbound.parse(msg.bodyAsText)) }
            }.onFailure { Logger.w(it) { "WsHub subscribe $destination failed" } }
        }
    }

    private fun dispatchInbound(inbound: WsInbound) {
        when (inbound) {
            is WsInbound.PeerMessage -> _peerMessage.tryEmit(inbound)
            is WsInbound.GroupMessage -> _groupMessage.tryEmit(inbound)
            is WsInbound.SystemBroadcast -> _systemBroadcast.tryEmit(inbound)
            is WsInbound.SiteNotification -> _siteNotification.tryEmit(inbound)
            is WsInbound.UnreadTick -> _unreadTick.tryEmit(inbound)
            is WsInbound.ReadReceipt -> _readReceipt.tryEmit(inbound)
            is WsInbound.RoomDismissed -> _roomDismissed.tryEmit(inbound)
            is WsInbound.PublishError -> _publishError.tryEmit(inbound)
            is WsInbound.PresenceChange -> _presenceChange.tryEmit(inbound)
            is WsInbound.Unknown -> Logger.d { "WsHub unknown inbound: ${inbound.raw}" }
        }
    }

    private fun scheduleReconnect() {
        val attempt = (++reconnectAttempt).coerceAtMost(6)
        val delayMs = (1_000L shl (attempt - 1)).coerceAtMost(60_000L)
        scope.launch {
            delay(delayMs)
            if (repo.isLogin.value) connect()
        }
    }

    private fun disconnect() {
        connectJob?.cancel()
        scope.launch {
            runCatching { session?.disconnect() }
            session = null
            _connectionState.value = WsConnectionState.closed
        }
    }

    fun shutdown() {
        disconnect()
        scope.cancel()
    }

    companion object {
    }
}
