package com.kzc.mimic.storage

import com.russhwolf.settings.PreferencesSettings
import com.russhwolf.settings.Settings
import java.util.prefs.Preferences

actual fun provideSettings(): Settings {
    val prefs = Preferences.userRoot().node("com.kzc.mimic")
    return PreferencesSettings(prefs)
}
