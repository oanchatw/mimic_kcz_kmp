package com.kzc.mimic.storage

import com.russhwolf.settings.Settings
import com.russhwolf.settings.StorageSettings
import kotlinx.browser.localStorage

actual fun provideSettings(): Settings =
    StorageSettings(localStorage)
