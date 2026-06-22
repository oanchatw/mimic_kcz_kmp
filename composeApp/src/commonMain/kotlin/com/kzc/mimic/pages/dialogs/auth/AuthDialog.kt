package com.kzc.mimic.pages.dialogs.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kzc.mimic.i18n.tr
import com.kzc.mimic.repository.Repo
import com.kzc.mimic.theme.StaticColors
import com.kzc.mimic.widgets.BtnType
import com.kzc.mimic.widgets.CButton
import com.kzc.mimic.widgets.CDialogFrame
import com.kzc.mimic.widgets.CDialogSize
import com.kzc.mimic.widgets.CInputter
import com.kzc.mimic.widgets.DialogManager
import org.koin.mp.KoinPlatform.getKoin

/**
 * 對應 Flutter `AuthDialog`（Login / Register 兩 tab）。
 *
 * 入口：`showAuthDialog(initialTab)`。
 */
fun showAuthDialog(initialTab: AuthTab = AuthTab.Login) {
    DialogManager.show {
        AuthDialogContent(initialTab = initialTab)
    }
}

@Composable
private fun AuthDialogContent(initialTab: AuthTab) {
    val repo = remember { getKoin().get<Repo>() }
    val ctrl = remember { AuthCtrl(repo).also { it.selectTab(initialTab) } }
    val tab by ctrl.tab.collectAsState()
    val busy by ctrl.busy.collectAsState()
    val error by ctrl.error.collectAsState()
    val success by ctrl.success.collectAsState()

    LaunchedEffect(success) {
        if (success) DialogManager.dismiss()
    }

    CDialogFrame(title = "AUTH".tr(), size = CDialogSize.sm) {
        Row(modifier = Modifier.fillMaxWidth()) {
            AuthTabs.forEach { item ->
                TabPill(
                    label = item.label.tr(),
                    selected = item == tab,
                    onClick = { ctrl.selectTab(item) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        when (tab) {
            AuthTab.Login -> LoginForm(busy = busy, onSubmit = ctrl::login)
            AuthTab.Register -> RegisterForm(busy = busy, onSubmit = ctrl::register)
        }
        if (!error.isNullOrEmpty()) {
            Text(error!!, color = StaticColors.redAccent, fontSize = 12.sp)
        }
    }
}

@Composable
private fun TabPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg = if (selected)
        Brush.verticalGradient(listOf(StaticColors.gold, StaticColors.goldDark))
    else
        Brush.verticalGradient(listOf(StaticColors.panelMaroon, StaticColors.panelMaroonDark))
    val fg = if (selected) StaticColors.redDeep else StaticColors.goldText
    Box(
        modifier = modifier
            .height(36.dp)
            .padding(horizontal = 4.dp)
            .background(bg, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = fg, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}

@Composable
private fun LoginForm(busy: Boolean, onSubmit: (String, String) -> Unit) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Label("Username".tr())
        CInputter(value = username, onValueChange = { username = it }, placeholder = "Username".tr())
        Label("Password".tr())
        CInputter(
            value = password,
            onValueChange = { password = it },
            placeholder = "Password".tr(),
            isPassword = true,
        )
        Spacer(Modifier.height(8.dp))
        CButton(
            text = if (busy) "Loading…".tr() else "Login".tr(),
            onClick = if (busy) null else ({ onSubmit(username, password) }),
            type = BtnType.action,
        )
    }
}

@Composable
private fun RegisterForm(busy: Boolean, onSubmit: (String, String, String, String?) -> Unit) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var invite by remember { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Label("Username".tr())
        CInputter(value = username, onValueChange = { username = it }, placeholder = "Username".tr())
        Label("Password".tr())
        CInputter(value = password, onValueChange = { password = it }, placeholder = "Password".tr(), isPassword = true)
        Label("Confirm Password".tr())
        CInputter(value = confirm, onValueChange = { confirm = it }, placeholder = "Confirm Password".tr(), isPassword = true)
        Label("Invite Code".tr() + " (Optional)")
        CInputter(value = invite, onValueChange = { invite = it }, placeholder = "Invite Code".tr())
        Spacer(Modifier.height(8.dp))
        CButton(
            text = if (busy) "Loading…".tr() else "Register".tr(),
            onClick = if (busy) null else ({ onSubmit(username, password, confirm, invite.ifBlank { null }) }),
            type = BtnType.action,
        )
    }
}

@Composable
private fun Label(text: String) {
    Text(text, color = StaticColors.goldText, fontWeight = FontWeight.Bold, fontSize = 13.sp)
}

private val AuthTabs = listOf(AuthTab.Login, AuthTab.Register)
