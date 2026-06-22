package com.kzc.mimic.storage

import android.content.Context
import com.russhwolf.settings.Settings
import com.russhwolf.settings.SharedPreferencesSettings
import org.koin.mp.KoinPlatform.getKoin

actual fun provideSettings(): Settings {
    val context = getKoin().get<Context>()
    val prefs = context.getSharedPreferences("kzc.prefs", Context.MODE_PRIVATE)
    return SharedPreferencesSettings(prefs)
}
