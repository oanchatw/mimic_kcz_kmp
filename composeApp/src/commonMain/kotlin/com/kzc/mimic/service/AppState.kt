package com.kzc.mimic.service

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow

/**
 * 對應 Flutter `lib/service/app_state.dart`。Repo 訂 `loginFail` 自動登出。
 */
enum class AppState {
    idle,
    loginFail,
    responseFailed,
    timeout,
    networkError,
}

object AppStateBus {
    private val _events = MutableSharedFlow<AppState>(extraBufferCapacity = 16)
    val events: SharedFlow<AppState> = _events
    fun emit(s: AppState) { _events.tryEmit(s) }
}
