package com.kzc.mimic.di

import com.kzc.mimic.repository.Repo
import com.kzc.mimic.service.KzcClient
import com.kzc.mimic.service.buildHttpClient
import com.kzc.mimic.service.platformHttpEngine
import com.kzc.mimic.service.ws.WsHub
import com.kzc.mimic.storage.Storage
import com.kzc.mimic.storage.provideSettings
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

/**
 * 對應 Flutter `getIt` 註冊。Koin 啟動入口、各平台 entry point 呼一次：
 * - Android：`Application.onCreate`
 * - iOS：app launch（`MainViewController.kt`）
 * - JVM Desktop：`fun main()` 第一行
 * - Wasm Web：entry composable mount 之前
 */
fun initKoin(extra: KoinAppDeclaration? = null) {
    startKoin {
        extra?.invoke(this)
        modules(appModule)
    }
}

val appModule: Module = module {
    // Persistent storage — `provideSettings()` 由 platform-specific impl
    // 提供（Android = SharedPrefs / iOS = NSUserDefaults / JVM = Prefs /
    // Wasm = localStorage）。
    single { Storage(provideSettings()) }

    // HTTP / API layer — Ktor engine 由各 platform 提供。
    single { buildHttpClient(platformHttpEngine(), get()) }
    single { KzcClient(get()) }

    // 跨頁 state hub — 必須在 KzcClient 之後（Koin 自動排）。
    single { Repo(client = get(), storage = get()) }

    // WebSocket — singleton；caller 用 createSubscription() 取 module-scoped 訂閱。
    single { WsHub(repo = get()) }

    // Per-dialog ctrl — `factory` 每次 inject 新建（dialog 開關獨立）。
    factory { com.kzc.mimic.pages.dialogs.member_center.MemberCenterCtrl(repo = get(), client = get()) }
    factory { com.kzc.mimic.pages.dialogs.agent.AgentCtrl(repo = get(), client = get()) }
}
