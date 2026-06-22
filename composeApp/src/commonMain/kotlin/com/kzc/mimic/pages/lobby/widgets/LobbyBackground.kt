package com.kzc.mimic.pages.lobby.widgets

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import com.kzc.mimic.resources.Res
import com.kzc.mimic.resources.lobby_img_lobby_bg
import org.jetbrains.compose.resources.painterResource

/**
 * 對應 Flutter `LobbyBackground` — 全屏寺廟藝術背景圖（letter-box 內 cover）。
 */
@Composable
fun LobbyBackground() {
    Image(
        painter = painterResource(Res.drawable.lobby_img_lobby_bg),
        contentDescription = null,
        modifier = Modifier.fillMaxSize(),
        contentScale = ContentScale.Crop,
    )
}
