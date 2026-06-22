package com.kzc.mimic.pages.dialogs.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kzc.mimic.i18n.tr
import com.kzc.mimic.repository.Repo
import com.kzc.mimic.service.KzcClient
import com.kzc.mimic.service.ws.WsHub
import com.kzc.mimic.theme.AppFonts
import com.kzc.mimic.theme.StaticColors
import com.kzc.mimic.widgets.CDialogFrame
import com.kzc.mimic.widgets.CDialogSize
import com.kzc.mimic.widgets.CInputter
import com.kzc.mimic.widgets.DialogManager
import org.koin.mp.KoinPlatform.getKoin

/** 對應 Flutter `ChatDialog`。入口：[showChatDialog]。 */
fun showChatDialog() {
    DialogManager.show { ChatDialogContent() }
}

@Composable
private fun ChatDialogContent() {
    val repo = remember { getKoin().get<Repo>() }
    val client = remember { getKoin().get<KzcClient>() }
    val hub = remember { getKoin().get<WsHub>() }
    val ctrl = remember { ChatCtrl(repo = repo, client = client, hub = hub) }
    DisposableEffect(Unit) { onDispose { ctrl.dispose() } }
    val tab by ctrl.tab.collectAsState()
    val conversations by ctrl.conversations.collectAsState()
    val currentId by ctrl.currentConvId.collectAsState()
    val messages by ctrl.messages.collectAsState()
    val currentConv = conversations.firstOrNull { it.id == currentId }

    CDialogFrame(title = "CHAT", size = CDialogSize.lg) {
        Row(modifier = Modifier.fillMaxWidth().height(440.dp)) {
            // ── 左欄：top tab + 對應 panel
            Box(modifier = Modifier.width(280.dp).fillMaxHeight()) {
                Column {
                    ChatTopTabs(selected = tab, onSelect = ctrl::selectTab)
                    Spacer(Modifier.height(8.dp))
                    when (tab) {
                        ChatTab.contacts -> ContactsPanel()
                        ChatTab.chatList -> ChatListPanel(
                            conversations = conversations,
                            currentId = currentId,
                            onSelect = ctrl::selectConversation,
                        )
                    }
                }
            }
            Spacer(Modifier.width(13.dp))
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(StaticColors.goldDark),
            )
            Spacer(Modifier.width(13.dp))
            // ── 右欄：對話內容
            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                ConversationPanel(
                    title = currentConv?.title ?: "",
                    messages = messages,
                    allowAttachments = currentConv?.channel != ChatChannel.system,
                    onSend = ctrl::sendText,
                )
            }
        }
    }
}

@Composable
private fun ChatTopTabs(selected: ChatTab, onSelect: (ChatTab) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth()) {
        for (t in ChatTab.values()) {
            val active = t == selected
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = { onSelect(t) })
                    .padding(vertical = 8.dp),
            ) {
                Text(
                    t.label.tr(),
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontWeight = if (active) FontWeight.W800 else FontWeight.W500,
                        color = if (active) StaticColors.goldText else StaticColors.goldText.copy(alpha = 0.6f),
                        fontFamily = AppFonts.montserrat(),
                    ),
                )
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(2.dp)
                        .background(
                            if (active) StaticColors.redAccent else androidx.compose.ui.graphics.Color.Transparent,
                        ),
                )
            }
        }
    }
}

@Composable
private fun ContactsPanel() {
    // v1 殼：聯絡人樹（公眾號 / 上級 / 我的群組 / 下級 accordion）TODO
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
            .background(StaticColors.panelMaroonDark, RoundedCornerShape(8.dp))
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            "Contacts tree (公眾號 / 上級 / 群組 / 下級) — TODO".tr(),
            style = TextStyle(
                fontSize = 12.sp,
                color = StaticColors.goldText.copy(alpha = 0.7f),
                fontFamily = AppFonts.montserrat(),
            ),
        )
    }
}

@Composable
private fun ChatListPanel(
    conversations: List<ChatConversation>,
    currentId: String?,
    onSelect: (String) -> Unit,
) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(conversations, key = { it.id }) { conv ->
            val active = conv.id == currentId
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (active) StaticColors.panel else androidx.compose.ui.graphics.Color.Transparent,
                    )
                    .clickable(onClick = { onSelect(conv.id) })
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(StaticColors.panelMaroon, CircleShape)
                        .border(1.dp, StaticColors.gold, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        conv.title.firstOrNull()?.toString() ?: "?",
                        style = TextStyle(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.W800,
                            color = StaticColors.goldText,
                            fontFamily = AppFonts.montserrat(),
                        ),
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        conv.title,
                        style = TextStyle(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.W700,
                            color = StaticColors.goldText,
                            fontFamily = AppFonts.montserrat(),
                        ),
                    )
                    Text(
                        conv.lastMessage,
                        maxLines = 1,
                        style = TextStyle(
                            fontSize = 11.sp,
                            color = StaticColors.goldText.copy(alpha = 0.6f),
                            fontFamily = AppFonts.montserrat(),
                        ),
                    )
                }
                if (conv.unread > 0) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .background(StaticColors.redAccent, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            if (conv.unread > 99) "99+" else conv.unread.toString(),
                            style = TextStyle(
                                fontSize = 10.sp,
                                color = androidx.compose.ui.graphics.Color.White,
                                fontWeight = FontWeight.W700,
                            ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ConversationPanel(
    title: String,
    messages: List<ChatMessage>,
    allowAttachments: Boolean,
    onSend: (String) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(StaticColors.panelMaroonDark)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                title.ifEmpty { "—" },
                style = TextStyle(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.W700,
                    color = StaticColors.goldText,
                    fontFamily = AppFonts.montserrat(),
                ),
            )
        }
        // Messages
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(messages, key = { it.id }) { m -> MessageBubble(m) }
        }
        // Input bar
        ChatInputBar(allowAttachments = allowAttachments, onSend = onSend)
    }
}

@Composable
private fun MessageBubble(m: ChatMessage) {
    val isSelf = m.role == ChatRole.self
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isSelf) Arrangement.End else Arrangement.Start,
    ) {
        Box(
            modifier = Modifier
                .background(
                    if (isSelf) StaticColors.greenDark else StaticColors.panelMaroon,
                    RoundedCornerShape(10.dp),
                )
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            Text(
                m.content,
                style = TextStyle(
                    fontSize = 13.sp,
                    color = StaticColors.parchment,
                    fontFamily = AppFonts.montserrat(),
                ),
            )
        }
    }
}

@Composable
private fun ChatInputBar(allowAttachments: Boolean, onSend: (String) -> Unit) {
    var text by remember { mutableStateOf("") }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // TODO: 圖片附件 / emoji（need image_picker 等價物）
        Box(modifier = Modifier.weight(1f)) {
            CInputter(
                value = text,
                onValueChange = { text = it },
                placeholder = "Type a message…",
            )
        }
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(StaticColors.redAccent, RoundedCornerShape(8.dp))
                .clickable(onClick = {
                    if (text.isNotBlank()) {
                        onSend(text.trim())
                        text = ""
                    }
                }),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Send,
                contentDescription = "Send",
                tint = StaticColors.parchment,
            )
        }
    }
}
