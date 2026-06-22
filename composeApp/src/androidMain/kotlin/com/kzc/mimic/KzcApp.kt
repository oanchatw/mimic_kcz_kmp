package com.kzc.mimic

import android.app.Application
import com.kzc.mimic.di.initKoin
import org.koin.android.ext.koin.androidContext

/**
 * Android Application — Koin init 入口（要把 Android `Context` 注進去給
 * Settings impl）。對應 Flutter 的 `init_app.dart` Android 分支。
 */
class KzcApp : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidContext(this@KzcApp)
        }
    }
}
