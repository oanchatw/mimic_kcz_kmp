package com.kzc.mimic.repository

import com.kzc.mimic.env.Env
import com.kzc.mimic.i18n.AppLocale
import com.kzc.mimic.i18n.I18n
import com.kzc.mimic.model.request.auth.LoginRequest
import com.kzc.mimic.model.request.auth.RegisterRequest
import com.kzc.mimic.model.response.auth.LoginVO
import com.kzc.mimic.model.response.config.PublicConfigVO
import com.kzc.mimic.model.response.member.MemberVO
import com.kzc.mimic.model.response.wallet.WalletVO
import com.kzc.mimic.service.AppState
import com.kzc.mimic.service.AppStateBus
import com.kzc.mimic.service.KzcClient
import com.kzc.mimic.storage.Storage
import co.touchlab.kermit.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

/**
 * 全 app 共用 state hub — 對應 Flutter `lib/repository/repo.dart`。
 *
 * 在 [init] 把：
 * - `isLogin` 從 token 推算
 * - locale 從 storage 還原
 * - 訂閱 [AppStateBus] → loginFail 自動 logout
 *
 * State 用 [MutableStateFlow]（對應 BehaviorSubject.seeded）。
 */
class Repo(
    private val client: KzcClient,
    private val storage: Storage,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    // ─── Auth state ───────────────────────────────────────────────────
    private val _isLogin = MutableStateFlow(false)
    val isLogin: StateFlow<Boolean> = _isLogin

    private val _user = MutableStateFlow<LoginVO?>(null)
    val user: StateFlow<LoginVO?> = _user

    private val _member = MutableStateFlow<MemberVO?>(null)
    val member: StateFlow<MemberVO?> = _member

    private val _wallet = MutableStateFlow<WalletVO?>(null)
    val wallet: StateFlow<WalletVO?> = _wallet

    private val _chatUnread = MutableStateFlow(0)
    val chatUnread: StateFlow<Int> = _chatUnread

    private val _publicConfig = MutableStateFlow(
        PublicConfigVO(currencySymbol = Env.CURRENCY_SYMBOL),
    )
    val publicConfig: StateFlow<PublicConfigVO> = _publicConfig

    // ─── Lifecycle ────────────────────────────────────────────────────
    fun init() {
        // 從 storage 還原 locale。
        storage.locale?.let { code ->
            AppLocale.values().firstOrNull { it.code == code }?.let { I18n.setLocale(it) }
        }
        // token 存在表示已登入；後續 loadMember 失敗會被 401 interceptor 推 loginFail。
        val token = storage.token
        if (!token.isNullOrEmpty()) {
            _isLogin.value = true
            _user.value = LoginVO(
                token = token,
                memberId = storage.memberId,
                username = storage.username,
                nickname = storage.nickname,
            )
            scope.launch { loadMember(silent = true) }
            scope.launch { loadWallet(silent = true) }
        }
        // 監聽 401 → 強登出。
        AppStateBus.events
            .filter { it == AppState.loginFail }
            .distinctUntilChanged()
            .onEach { if (_isLogin.value) clearLocalAuth() }
            .launchIn(scope)
        // 拉公共設定（幣別 / 客服 / forceChooseGameMerchant）。
        scope.launch { loadPublicConfig() }
    }

    // ─── Auth flows ───────────────────────────────────────────────────
    suspend fun login(req: LoginRequest): Result<LoginVO> = runCatching {
        val res = client.login(req)
        val vo = res.data ?: error(res.message ?: "login failed")
        persistAuth(vo)
        loadMember()
        loadWallet()
        vo
    }.onFailure { Logger.w(it) { "Repo.login failed" } }

    suspend fun register(req: RegisterRequest): Result<LoginVO> = runCatching {
        val res = client.register(req)
        val vo = res.data ?: error(res.message ?: "register failed")
        persistAuth(vo)
        loadMember()
        loadWallet()
        vo
    }.onFailure { Logger.w(it) { "Repo.register failed" } }

    suspend fun logout(): Result<Unit> = runCatching {
        runCatching { client.logout() } // 後端失敗也要清本地
        clearLocalAuth()
    }

    private fun persistAuth(vo: LoginVO) {
        storage.token = vo.token
        storage.memberId = vo.memberId
        storage.username = vo.username
        storage.nickname = vo.nickname
        _user.value = vo
        _isLogin.value = true
    }

    private fun clearLocalAuth() {
        storage.clearAuth()
        _user.value = null
        _member.value = null
        _wallet.value = null
        _chatUnread.value = 0
        _isLogin.value = false
    }

    // ─── Data loads ───────────────────────────────────────────────────
    suspend fun loadMember(silent: Boolean = false): Result<MemberVO?> = runCatching {
        val res = client.getMyInfo()
        val vo = res.data
        _member.value = vo
        vo
    }.onFailure { if (!silent) Logger.w(it) { "Repo.loadMember failed" } }

    suspend fun loadWallet(silent: Boolean = false): Result<WalletVO?> = runCatching {
        val res = client.getBalance()
        val vo = res.data
        _wallet.value = vo
        vo
    }.onFailure { if (!silent) Logger.w(it) { "Repo.loadWallet failed" } }

    suspend fun loadPublicConfig(): Result<PublicConfigVO> = runCatching {
        val res = client.getPublicConfig()
        val vo = res.data ?: _publicConfig.value
        _publicConfig.value = vo
        vo
    }.onFailure { Logger.w(it) { "Repo.loadPublicConfig failed" } }

    suspend fun refreshChatUnread(silent: Boolean = false): Result<Int> = runCatching {
        val res = client.getChatUnread()
        val n = res.data ?: 0
        _chatUnread.value = n
        n
    }.onFailure { if (!silent) Logger.w(it) { "Repo.refreshChatUnread failed" } }

    // ─── Locale ───────────────────────────────────────────────────────
    fun setLocale(locale: AppLocale) {
        I18n.setLocale(locale)
        storage.locale = locale.code
    }
}
