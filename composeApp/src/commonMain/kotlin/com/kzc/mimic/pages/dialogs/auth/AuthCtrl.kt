package com.kzc.mimic.pages.dialogs.auth

import com.kzc.mimic.model.request.auth.LoginRequest
import com.kzc.mimic.model.request.auth.RegisterRequest
import com.kzc.mimic.repository.Repo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

enum class AuthTab(val label: String) { Login("Login"), Register("Register") }

/**
 * 對應 Flutter 的 auth dialog ctrl — 表單 state + submit；錯誤 / loading
 * 透過 [error] / [busy] 流暴露給 view。
 */
class AuthCtrl(private val repo: Repo) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val _tab = MutableStateFlow(AuthTab.Login)
    val tab: StateFlow<AuthTab> = _tab

    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _success = MutableStateFlow(false)
    val success: StateFlow<Boolean> = _success

    fun selectTab(t: AuthTab) { _tab.value = t; _error.value = null }

    fun login(username: String, password: String) {
        if (_busy.value) return
        if (username.isBlank() || password.isBlank()) {
            _error.value = "Please enter username and password"
            return
        }
        _busy.value = true
        _error.value = null
        scope.launch {
            val res = repo.login(LoginRequest(username = username.trim(), password = password))
            res.onSuccess { _success.value = true }
                .onFailure { _error.value = it.message ?: "Login failed" }
            _busy.value = false
        }
    }

    fun register(username: String, password: String, confirm: String, invite: String?) {
        if (_busy.value) return
        if (username.isBlank() || password.isBlank() || confirm.isBlank()) {
            _error.value = "Please fill all required fields"
            return
        }
        if (password != confirm) {
            _error.value = "Passwords do not match"
            return
        }
        _busy.value = true
        _error.value = null
        scope.launch {
            val res = repo.register(
                RegisterRequest(
                    username = username.trim(),
                    password = password,
                    confirmPassword = confirm,
                    inviteCode = invite?.trim()?.ifBlank { null },
                ),
            )
            res.onSuccess { _success.value = true }
                .onFailure { _error.value = it.message ?: "Register failed" }
            _busy.value = false
        }
    }
}
