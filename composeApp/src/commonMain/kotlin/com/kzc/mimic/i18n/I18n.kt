package com.kzc.mimic.i18n

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * In-memory translation table — 對應 Flutter 的 `lib/locale/i18n.dart`。
 * English 為 key，目標語系拉出對應翻譯；查不到就 fallback 回 key。
 *
 * 用法：`"Login".tr()` 或 `I18n.translate("Login")`.
 */
enum class AppLocale(val code: String) {
    EN("en"),
    ZH_CN("zh-CN"),
    ZH_TW("zh-TW"),
}

object I18n {
    private val _current = MutableStateFlow(AppLocale.EN)

    /** 響應式 locale — UI 訂閱這條，切語系自動 recompose。 */
    val current: StateFlow<AppLocale> = _current

    fun setLocale(locale: AppLocale) {
        _current.value = locale
    }

    fun translate(key: String): String = when (_current.value) {
        AppLocale.EN -> _en[key] ?: key
        AppLocale.ZH_CN -> _zh[key] ?: key
        AppLocale.ZH_TW -> _zhTW[key] ?: key
    }

    // ─── Translation tables — 對齊原 Flutter i18n.dart 的 _en / _zh /
    // _zhTW 三張 map。先放最常用的；後續按 PRD 補。
    private val _en = mapOf(
        "people_suffix" to " people",
        "Reconnecting..." to "Reconnecting...",
        "Entering the game lobby" to "Entering the game lobby",
        "Customer Service" to "Customer Service",
        "Support" to "Support",
        "Chat" to "Chat",
        "Chatting" to "Chatting",
        "Deposit" to "Deposit",
        "Withdraw" to "Withdraw",
        "FAVORITE" to "FAVORITE",
        "Login" to "Login",
        "Register" to "Register",
        "AUTH" to "AUTH",
        "Download" to "Download",
        "Announcements" to "Announcements",
        "Recommend" to "Recommend",
        "Favorite" to "Favorite",
        "HOT" to "HOT",
        "Slot" to "Slot",
        "Fish" to "Fish",
        "Table" to "Table",
        "Sport" to "Sport",
        "Arcade" to "Arcade",
        "Live" to "Live",
    )

    private val _zh = mapOf(
        "people_suffix" to " 人",
        "Login" to "登入",
        "Register" to "注册",
        "AUTH" to "登入",
        "Splash" to "启动",
        "Lobby" to "大厅",
        "Loading..." to "加载中...",
        "Loading…" to "加载中…",
        "Reconnecting..." to "重新连接中...",
        "Confirm" to "确认",
        "Cancel" to "取消",
        "Username" to "账号",
        "Password" to "密码",
        "Confirm Password" to "确认密码",
        "Invite Code" to "邀请码",
        "Entering the game lobby" to "即将进入游戏大厅",
        "Customer Service" to "客服",
        "Support" to "客服",
        "Chat" to "聊天",
        "Chatting" to "聊天",
        "Deposit" to "存款",
        "Withdraw" to "提款",
        "FAVORITE" to "收藏",
        "Download" to "下载",
        "Announcements" to "公告",
        "Recommend" to "推荐",
        "Favorite" to "收藏",
        "HOT" to "热门",
        "Slot" to "电子",
        "Fish" to "捕鱼",
        "Table" to "桌游",
        "Sport" to "体育",
        "Arcade" to "街机",
        "Live" to "真人",
    )

    private val _zhTW = mapOf(
        "people_suffix" to " 人",
        "Login" to "登入",
        "Register" to "註冊",
        "AUTH" to "登入",
        "Splash" to "啟動",
        "Lobby" to "大廳",
        "Loading..." to "載入中...",
        "Loading…" to "載入中…",
        "Reconnecting..." to "重新連線中...",
        "Confirm" to "確認",
        "Cancel" to "取消",
        "Username" to "帳號",
        "Password" to "密碼",
        "Confirm Password" to "確認密碼",
        "Invite Code" to "邀請碼",
        "Entering the game lobby" to "即將進入遊戲大廳",
        "Customer Service" to "客服",
        "Support" to "客服",
        "Chat" to "聊天",
        "Chatting" to "聊天",
        "Deposit" to "存款",
        "Withdraw" to "提款",
        "FAVORITE" to "收藏",
        "Download" to "下載",
        "Announcements" to "公告",
        "Recommend" to "推薦",
        "Favorite" to "收藏",
        "HOT" to "熱門",
        "Slot" to "電子",
        "Fish" to "捕魚",
        "Table" to "桌遊",
        "Sport" to "體育",
        "Arcade" to "街機",
        "Live" to "真人",
    )
}

/**
 * Extension 對應 Flutter `'Login'.locale` 寫法。
 *
 * 注意：呼這支 helper **不是響應式**（不會在 locale 切換時自動 recompose）。
 * 若 widget 要跟著切語系變字，把 `I18n.current` 用 `collectAsState()` 訂閱、
 * 在 composable 內呼 `.tr()`、依當前 state 重新 lookup。
 */
fun String.tr(): String = I18n.translate(this)
