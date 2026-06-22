package com.kzc.mimic.widgets.effects

import androidx.compose.foundation.clickable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import kotlinx.datetime.Clock

/**
 * 對應 Flutter `DebounceInkWell` — 450 ms 內第二次點擊忽略。
 * 用法：`Modifier.debounceClickable { onClick() }`
 */
fun Modifier.debounceClickable(
    durationMs: Long = 450,
    onClick: () -> Unit,
): Modifier = composed {
    var lastTap by remember { mutableStateOf(0L) }
    this.clickable {
        val now = Clock.System.now().toEpochMilliseconds()
        if (now - lastTap >= durationMs) {
            lastTap = now
            onClick()
        }
    }
}
