package com.kzc.mimic.widgets.effects

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.scale
import androidx.compose.ui.input.pointer.pointerInput

/**
 * 對應 Flutter `TapScale` — 點擊時下壓 0.96 → 回彈 1.0。
 * 用法：`Modifier.tapScale { onClick() }`
 */
fun Modifier.tapScale(
    pressedScale: Float = 0.96f,
    onTap: () -> Unit,
): Modifier = composed {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (pressed) pressedScale else 1f, label = "tap-scale")
    this
        .scale(scale)
        .pointerInput(Unit) {
            detectTapGestures(
                onPress = {
                    pressed = true
                    val released = tryAwaitRelease()
                    pressed = false
                    if (released) onTap()
                },
            )
        }
}

/** 對應 Flutter `TapScale + DebounceInkWell` 合用：下壓 + 450ms debounce。 */
fun Modifier.tapScaleDebounced(
    pressedScale: Float = 0.96f,
    debounceMs: Long = 450,
    onTap: () -> Unit,
): Modifier = composed {
    var lastTap by remember { mutableStateOf(0L) }
    tapScale(pressedScale = pressedScale) {
        val now = kotlinx.datetime.Clock.System.now().toEpochMilliseconds()
        if (now - lastTap >= debounceMs) {
            lastTap = now
            onTap()
        }
    }
}
