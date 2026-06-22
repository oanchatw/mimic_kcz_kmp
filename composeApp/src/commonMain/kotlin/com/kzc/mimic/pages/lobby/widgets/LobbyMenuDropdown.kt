package com.kzc.mimic.pages.lobby.widgets

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kzc.mimic.i18n.tr
import com.kzc.mimic.repository.Repo
import com.kzc.mimic.resources.Res
import com.kzc.mimic.resources.settings_icon_settings
import com.kzc.mimic.theme.AppFonts
import com.kzc.mimic.theme.StaticColors
import com.kzc.mimic.widgets.effects.tapScaleDebounced
import org.jetbrains.compose.resources.painterResource
import org.koin.mp.KoinPlatform.getKoin

/**
 * 對應 Flutter `LobbyMenuDropdown` — 齒輪 icon 點開 PopupMenu 三項：
 * 1. **資訊中心** — 開 HelpCenter dialog
 * 2. **代理中心** — 開 Agent dialog（gated：member.agentLevel > 0）
 * 3. **設定** — 開 Setting dialog
 */
@Composable
fun LobbyMenuDropdown(
    onHelp: () -> Unit,
    onAgent: () -> Unit,
    onSettings: () -> Unit,
) {
    val repo = remember { getKoin().get<Repo>() }
    val member by repo.member.collectAsState()
    val isAgent = (member?.agentLevel ?: 0) > 0
    var expanded by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .size(46.dp, 60.dp)
            .tapScaleDebounced(onTap = { expanded = true }),
    ) {
        Image(
            painter = painterResource(Res.drawable.settings_icon_settings),
            contentDescription = "Menu",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit,
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            DropdownMenuItem(
                text = { MenuLabel("Help Center") },
                onClick = { expanded = false; onHelp() },
            )
            if (isAgent) {
                DropdownMenuItem(
                    text = { MenuLabel("Agent Center") },
                    onClick = { expanded = false; onAgent() },
                )
            }
            DropdownMenuItem(
                text = { MenuLabel("Settings") },
                onClick = { expanded = false; onSettings() },
            )
        }
    }
}

@Composable
private fun MenuLabel(key: String) {
    Text(
        text = key.tr(),
        style = TextStyle(
            fontSize = 13.sp,
            fontWeight = FontWeight.W600,
            color = StaticColors.goldText,
            fontFamily = AppFonts.montserrat(),
        ),
    )
}
