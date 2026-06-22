package com.kzc.mimic.pages.dialogs.announcement

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kzc.mimic.model.response.announcement.AnnouncementVO
import com.kzc.mimic.service.KzcClient
import com.kzc.mimic.theme.AppFonts
import com.kzc.mimic.theme.StaticColors
import com.kzc.mimic.widgets.CDialogFrame
import com.kzc.mimic.widgets.CDialogSize
import com.kzc.mimic.widgets.DialogManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import org.koin.mp.KoinPlatform.getKoin

/**
 * 對應 Flutter `AnnouncementDialog` — 左 list + 右 body。
 * 訪客也可開（PRD §1.2）。
 */
fun showAnnouncementDialog() {
    DialogManager.show { AnnouncementContent() }
}

@Composable
private fun AnnouncementContent() {
    val client = remember { getKoin().get<KzcClient>() }
    val items = remember { MutableStateFlow<List<AnnouncementVO>>(emptyList()) }
    val current = remember { MutableStateFlow<AnnouncementVO?>(null) }
    val scope = remember { CoroutineScope(SupervisorJob() + Dispatchers.Default) }
    DisposableEffect(Unit) {
        scope.launch {
            runCatching {
                val res = client.getAnnouncements(page = 1, size = 30)
                val list = res.data?.list ?: emptyList()
                items.value = list
                current.value = list.firstOrNull()
            }
        }
        onDispose { scope.cancel() }
    }
    val list by items.collectAsState()
    val sel by current.collectAsState()
    CDialogFrame(title = "Announcements", size = CDialogSize.lg) {
        Row(modifier = Modifier.fillMaxWidth().height(440.dp)) {
            Box(modifier = Modifier.width(260.dp).fillMaxHeight()) {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(list, key = { it.id ?: it.title.orEmpty().hashCode().toLong() }) { item ->
                        val active = sel?.id == item.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (active) StaticColors.panel
                                    else androidx.compose.ui.graphics.Color.Transparent,
                                )
                                .clickable { current.value = item }
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (item.isRead != true) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(StaticColors.redAccent, CircleShape),
                                )
                                Spacer(Modifier.width(8.dp))
                            }
                            Text(
                                item.title.orEmpty(),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = TextStyle(
                                    fontSize = 13.sp,
                                    fontWeight = if (active) FontWeight.W700 else FontWeight.W500,
                                    color = StaticColors.goldText,
                                    fontFamily = AppFonts.montserrat(),
                                ),
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.width(13.dp))
            Box(
                modifier = Modifier.width(1.dp).fillMaxHeight().background(StaticColors.goldDark),
            )
            Spacer(Modifier.width(13.dp))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
                    .padding(end = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val s = sel
                if (s == null) {
                    Text(
                        "Select an announcement",
                        style = TextStyle(
                            fontSize = 13.sp,
                            color = StaticColors.goldText.copy(alpha = 0.6f),
                            fontFamily = AppFonts.montserrat(),
                        ),
                    )
                } else {
                    Text(
                        s.title.orEmpty(),
                        style = TextStyle(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.W800,
                            color = StaticColors.goldText,
                            fontFamily = AppFonts.montserrat(),
                        ),
                    )
                    Text(
                        s.content.orEmpty(),
                        style = TextStyle(
                            fontSize = 13.sp,
                            color = StaticColors.parchment,
                            fontFamily = AppFonts.montserrat(),
                        ),
                    )
                }
            }
        }
    }
}
