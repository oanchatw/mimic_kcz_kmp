package com.kzc.mimic.widgets

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kzc.mimic.i18n.tr
import com.kzc.mimic.resources.Res
import com.kzc.mimic.resources.member_center_icon_section_dot
import com.kzc.mimic.theme.AppFonts
import com.kzc.mimic.theme.StaticColors
import org.jetbrains.compose.resources.painterResource

/**
 * 對應 Flutter `MemberSectionTitle` — 綠寶石 dot + 金色 heading。
 * MemberCenter / Agent / Setting 共用。
 */
@Composable
fun MemberSectionTitle(title: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(Res.drawable.member_center_icon_section_dot),
            contentDescription = null,
            modifier = Modifier.size(17.dp),
        )
        Spacer(Modifier.width(7.dp))
        Text(
            text = title.tr(),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(
                fontSize = 14.sp,
                fontWeight = FontWeight.W600,
                color = StaticColors.goldText,
                fontFamily = AppFonts.montserrat(),
            ),
        )
    }
}
