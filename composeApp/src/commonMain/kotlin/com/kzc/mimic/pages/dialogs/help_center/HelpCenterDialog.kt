package com.kzc.mimic.pages.dialogs.help_center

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.kzc.mimic.theme.AppFonts
import com.kzc.mimic.theme.StaticColors
import com.kzc.mimic.widgets.CDialogFrame
import com.kzc.mimic.widgets.CDialogSize
import com.kzc.mimic.widgets.DialogManager

/**
 * 對應 Flutter `HelpCenterDialog` — 8 個 section + 右 body。
 *
 * v1 殼：內容簡化成 4 個 section，每個一段 paragraph。
 */
fun showHelpCenterDialog() {
    DialogManager.show { HelpCenterContent() }
}

private enum class HelpSection(val label: String, val body: String) {
    aboutUs("About Us", "KZC is a casino lobby — your one-stop entertainment portal."),
    deposit("Deposit FAQ", "Multiple payment channels supported. Minimum 10, maximum 50,000."),
    withdrawal("Withdrawal FAQ", "Bind bank card → audit → pay. Typical 1-24 hours."),
    games("Games", "Slots / Fish / Table / Sport / Live / Arcade — over 1000 titles."),
    terms("Terms & Conditions", "Players must be 18+. Responsible gambling enforced."),
    privacy("Privacy Policy", "Your data is encrypted and never sold."),
    faq("FAQ", "Common questions..."),
    responsible("Responsible Gaming", "Set deposit / time / session limits in Settings."),
}

@Composable
private fun HelpCenterContent() {
    var section by remember { mutableStateOf(HelpSection.aboutUs) }
    CDialogFrame(title = "Help Center", size = CDialogSize.lg) {
        Row(modifier = Modifier.fillMaxWidth().height(440.dp)) {
            Column(modifier = Modifier.width(240.dp).fillMaxHeight()) {
                for (s in HelpSection.values()) {
                    val active = s == section
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .background(
                                if (active) StaticColors.redAccent else StaticColors.panelMaroonDark,
                                RoundedCornerShape(topEnd = 10.dp, bottomEnd = 10.dp),
                            )
                            .clickable { section = s }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                    ) {
                        Text(
                            s.label.tr(),
                            style = TextStyle(
                                fontSize = 13.sp,
                                fontWeight = if (active) FontWeight.W700 else FontWeight.W500,
                                color = if (active) StaticColors.parchment else StaticColors.goldText,
                                fontFamily = AppFonts.montserrat(),
                            ),
                        )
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
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    section.label.tr(),
                    style = TextStyle(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.W800,
                        color = StaticColors.goldText,
                        fontFamily = AppFonts.montserrat(),
                    ),
                )
                Text(
                    section.body.tr(),
                    style = TextStyle(
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        color = StaticColors.parchment,
                        fontFamily = AppFonts.montserrat(),
                    ),
                )
            }
        }
    }
}
