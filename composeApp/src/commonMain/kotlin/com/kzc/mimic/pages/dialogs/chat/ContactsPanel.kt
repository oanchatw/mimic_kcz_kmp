package com.kzc.mimic.pages.dialogs.chat

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kzc.mimic.i18n.tr
import com.kzc.mimic.model.response.chat.ChatContactVO
import com.kzc.mimic.model.response.chat.ChatGroupSummaryVO
import com.kzc.mimic.theme.AppFonts
import com.kzc.mimic.theme.StaticColors

/**
 * 對應 Flutter `ContactsPanel` — 四段 accordion：公眾號 / 上級 / 我的群組 / 下級。
 */
@Composable
fun ContactsPanel(ctrl: ChatCtrl) {
    val contacts by ctrl.contacts.collectAsState()
    LaunchedEffect(Unit) { ctrl.loadContactsAsync() }
    val expanded = remember { mutableStateMapOf<String, Boolean>().apply {
        put("public", true); put("upline", true); put("groups", true); put("subs", false)
    } }
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        AccordionSection(
            title = "Public Accounts",
            expanded = expanded["public"] == true,
            onToggle = { expanded["public"] = !(expanded["public"] ?: false) },
        ) {
            (contacts?.publicAccounts.orEmpty()).forEach { ContactRow(it) }
            if (contacts?.publicAccounts.isNullOrEmpty()) EmptyHint()
        }
        AccordionSection(
            title = "Upline",
            expanded = expanded["upline"] == true,
            onToggle = { expanded["upline"] = !(expanded["upline"] ?: false) },
        ) {
            (contacts?.uplines.orEmpty()).forEach { ContactRow(it) }
            if (contacts?.uplines.isNullOrEmpty()) EmptyHint()
        }
        AccordionSection(
            title = "My Groups",
            expanded = expanded["groups"] == true,
            onToggle = { expanded["groups"] = !(expanded["groups"] ?: false) },
        ) {
            (contacts?.groups.orEmpty()).forEach { GroupRow(it) }
            if (contacts?.groups.isNullOrEmpty()) EmptyHint()
        }
        AccordionSection(
            title = "Subordinates",
            expanded = expanded["subs"] == true,
            onToggle = { expanded["subs"] = !(expanded["subs"] ?: false) },
        ) {
            (contacts?.subordinates.orEmpty()).forEach { ContactRow(it) }
            if (contacts?.subordinates.isNullOrEmpty()) EmptyHint()
        }
    }
}

@Composable
private fun AccordionSection(
    title: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(StaticColors.panelMaroonDark, RoundedCornerShape(6.dp))
                .clickable(onClick = onToggle)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                title.tr(),
                modifier = Modifier.weight(1f),
                style = TextStyle(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.W800,
                    color = StaticColors.goldText,
                    fontFamily = AppFonts.montserrat(),
                ),
            )
            Icon(
                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = null,
                tint = StaticColors.goldText,
                modifier = Modifier.size(20.dp),
            )
        }
        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier.padding(start = 8.dp, top = 4.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) { content() }
        }
    }
}

@Composable
private fun ContactRow(c: ChatContactVO) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .background(StaticColors.panelMaroon, CircleShape)
                .border(1.dp, StaticColors.gold, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                (c.nickname ?: c.username).orEmpty().firstOrNull()?.toString() ?: "?",
                style = TextStyle(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.W800,
                    color = StaticColors.goldText,
                    fontFamily = AppFonts.montserrat(),
                ),
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            (c.nickname ?: c.username).orEmpty(),
            modifier = Modifier.weight(1f),
            style = TextStyle(
                fontSize = 12.sp,
                color = StaticColors.parchment,
                fontFamily = AppFonts.montserrat(),
            ),
        )
        if (c.isOnline == true) {
            Box(modifier = Modifier.size(8.dp).background(StaticColors.greenLight, CircleShape))
        }
        if ((c.unread ?: 0) > 0) {
            Spacer(Modifier.width(4.dp))
            Box(
                modifier = Modifier
                    .background(StaticColors.redAccent, RoundedCornerShape(10.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            ) {
                Text(
                    if ((c.unread ?: 0) > 99) "99+" else "${c.unread}",
                    style = TextStyle(
                        fontSize = 9.sp,
                        color = androidx.compose.ui.graphics.Color.White,
                        fontWeight = FontWeight.W700,
                    ),
                )
            }
        }
    }
}

@Composable
private fun GroupRow(g: ChatGroupSummaryVO) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .background(StaticColors.panelMaroon, RoundedCornerShape(6.dp))
                .border(1.dp, StaticColors.gold, RoundedCornerShape(6.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                g.title.orEmpty().firstOrNull()?.toString() ?: "G",
                style = TextStyle(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.W800,
                    color = StaticColors.goldText,
                    fontFamily = AppFonts.montserrat(),
                ),
            )
        }
        Spacer(Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                g.title.orEmpty(),
                style = TextStyle(
                    fontSize = 12.sp,
                    color = StaticColors.parchment,
                    fontFamily = AppFonts.montserrat(),
                ),
            )
            Text(
                "${g.memberCount ?: 0} members",
                style = TextStyle(
                    fontSize = 10.sp,
                    color = StaticColors.goldText.copy(alpha = 0.6f),
                    fontFamily = AppFonts.montserrat(),
                ),
            )
        }
    }
}

@Composable
private fun EmptyHint() {
    Text(
        "No contacts".tr(),
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
        style = TextStyle(
            fontSize = 11.sp,
            color = StaticColors.goldText.copy(alpha = 0.5f),
            fontFamily = AppFonts.montserrat(),
        ),
    )
}

