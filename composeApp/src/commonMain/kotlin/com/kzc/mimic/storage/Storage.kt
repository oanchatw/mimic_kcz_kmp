package com.kzc.mimic.storage

import com.russhwolf.settings.Settings

/**
 * Typed wrapper over [Settings]（multiplatform-settings）— 對應 Flutter
 * `Storage` (`lib/storage/local_storage.dart`)。
 *
 * 每個平台用對應後端：
 * - Android → SharedPreferences
 * - iOS → NSUserDefaults
 * - JVM Desktop → java.util.prefs.Preferences
 * - Wasm web → localStorage
 *
 * 各平台對應 [Settings] 實例由 [provideSettings] expect 拿，註冊在 Koin。
 */
class Storage(private val settings: Settings) {

    var token: String?
        get() = settings.getStringOrNull(K_TOKEN)
        set(v) { if (v == null) settings.remove(K_TOKEN) else settings.putString(K_TOKEN, v) }

    var memberId: Long?
        get() = if (settings.hasKey(K_MEMBER_ID)) settings.getLong(K_MEMBER_ID, 0L) else null
        set(v) { if (v == null) settings.remove(K_MEMBER_ID) else settings.putLong(K_MEMBER_ID, v) }

    var username: String?
        get() = settings.getStringOrNull(K_USERNAME)
        set(v) { if (v == null) settings.remove(K_USERNAME) else settings.putString(K_USERNAME, v) }

    var nickname: String?
        get() = settings.getStringOrNull(K_NICKNAME)
        set(v) { if (v == null) settings.remove(K_NICKNAME) else settings.putString(K_NICKNAME, v) }

    var locale: String?
        get() = settings.getStringOrNull(K_LOCALE)
        set(v) { if (v == null) settings.remove(K_LOCALE) else settings.putString(K_LOCALE, v) }

    var soundOn: Boolean
        get() = settings.getBoolean(K_SOUND_ON, true)
        set(v) { settings.putBoolean(K_SOUND_ON, v) }

    /** 對應 Flutter `clearAuth()` — 登出時把 per-account 欄位全清掉。
     *  locale / soundOn 屬使用者偏好、不在這條清除路徑內。 */
    fun clearAuth() {
        settings.remove(K_TOKEN)
        settings.remove(K_MEMBER_ID)
        settings.remove(K_USERNAME)
        settings.remove(K_NICKNAME)
    }

    private companion object Keys {
        const val K_TOKEN = "auth.token"
        const val K_MEMBER_ID = "auth.memberId"
        const val K_USERNAME = "auth.username"
        const val K_NICKNAME = "auth.nickname"
        const val K_LOCALE = "pref.locale"
        const val K_SOUND_ON = "pref.soundOn"
    }
}

/**
 * Per-platform Settings instance：
 * - Android → SharedPreferencesSettings(context.getSharedPreferences(...))
 * - iOS → NSUserDefaultsSettings(NSUserDefaults.standardUserDefaults)
 * - JVM → PreferencesSettings(Preferences.userRoot().node("com.kzc.mimic"))
 * - Wasm → StorageSettings(window.localStorage)
 */
expect fun provideSettings(): Settings
