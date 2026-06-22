package com.kzc.mimic.pages.dialogs.setting

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kzc.mimic.i18n.AppLocale
import com.kzc.mimic.i18n.I18n
import com.kzc.mimic.i18n.tr
import com.kzc.mimic.repository.Repo
import com.kzc.mimic.theme.AppFonts
import com.kzc.mimic.theme.StaticColors
import com.kzc.mimic.widgets.BtnType
import com.kzc.mimic.widgets.CButton
import com.kzc.mimic.widgets.CDialogFrame
import com.kzc.mimic.widgets.CDialogSize
import com.kzc.mimic.widgets.DialogManager
import com.kzc.mimic.widgets.MemberSectionTitle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.mp.KoinPlatform.getKoin

/**
 * 對應 Flutter `SettingDialog` — 音效 / 語系 / 登出。
 */
fun showSettingDialog() {
    DialogManager.show { SettingContent() }
}

@Composable
private fun SettingContent() {
    val repo = remember { getKoin().get<Repo>() }
    val locale by I18n.current.collectAsState()
    val isLogin by repo.isLogin.collectAsState()
    val scope = remember { CoroutineScope(SupervisorJob() + Dispatchers.Default) }

    CDialogFrame(title = "Settings", size = CDialogSize.sm) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            MemberSectionTitle("Language")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                LocaleChip(current = locale, target = AppLocale.EN, label = "English") {
                    repo.setLocale(AppLocale.EN)
                }
                LocaleChip(current = locale, target = AppLocale.ZH_CN, label = "简体中文") {
                    repo.setLocale(AppLocale.ZH_CN)
                }
                LocaleChip(current = locale, target = AppLocale.ZH_TW, label = "繁體中文") {
                    repo.setLocale(AppLocale.ZH_TW)
                }
            }
            if (isLogin) {
                MemberSectionTitle("Account")
                CButton(
                    text = "Logout".tr(),
                    onClick = {
                        scope.launch {
                            repo.logout()
                            DialogManager.dismiss()
                        }
                    },
                    type = BtnType.action,
                    width = 160,
                    height = 40,
                )
            }
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.LocaleChip(
    current: AppLocale,
    target: AppLocale,
    label: String,
    onClick: () -> Unit,
) {
    val active = current == target
    Box(
        modifier = Modifier
            .weight(1f)
            .height(40.dp)
            .background(
                if (active) StaticColors.gold else StaticColors.panelMaroonDark,
                RoundedCornerShape(8.dp),
            )
            .border(
                1.dp,
                if (active) StaticColors.borderGlow else StaticColors.goldDark,
                RoundedCornerShape(8.dp),
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            style = TextStyle(
                fontSize = 13.sp,
                fontWeight = FontWeight.W600,
                color = if (active) StaticColors.redDeep else StaticColors.goldText,
                fontFamily = AppFonts.montserrat(),
            ),
        )
    }
}
