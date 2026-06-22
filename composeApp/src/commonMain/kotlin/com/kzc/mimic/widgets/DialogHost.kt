package com.kzc.mimic.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

/**
 * 對應 Flutter `flutter_smart_dialog`（`showCDialog` / `dismissCDialog`）。
 *
 * Compose 端做法：app root 套一個 [DialogHost]，[DialogManager] 維護一個
 * `Composable` stack；feature 端呼 `DialogManager.show { ... }` push 一張，
 * `dismiss()` 清掉最上面那張，全部用 `clear()`。
 *
 * 為什麼不直接用 Compose 內建 `Dialog`？
 * - desktop / wasm 內建 Dialog 行為差異不小；
 * - 我們要支援 lobby chrome 仍可見的「半透明遮罩 + 自繪 panel」風格；
 * - 多張 dialog stacking 比 Material `Dialog` 直覺。
 */
object DialogManager {
    val stack = mutableStateListOf<@Composable () -> Unit>()

    fun show(content: @Composable () -> Unit) { stack.add(content) }
    fun dismiss() { if (stack.isNotEmpty()) stack.removeAt(stack.lastIndex) }
    fun clear() { stack.clear() }
}

@Composable
fun DialogHost() {
    val items = DialogManager.stack
    if (items.isEmpty()) return
    items.forEachIndexed { _, content ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.6f))
                // 點背景 → 關最上面那層
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { DialogManager.dismiss() },
                ),
            contentAlignment = Alignment.Center,
        ) {
            // 真正的 panel 阻擋穿透點擊
            Box(
                modifier = Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                ),
            ) {
                content()
            }
        }
    }
}
