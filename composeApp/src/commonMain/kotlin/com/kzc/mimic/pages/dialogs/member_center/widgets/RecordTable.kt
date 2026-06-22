package com.kzc.mimic.pages.dialogs.member_center.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kzc.mimic.i18n.tr
import com.kzc.mimic.theme.AppFonts
import com.kzc.mimic.theme.StaticColors

/**
 * 對應 Flutter `member_center/widgets/record_table.dart` —— 統一表頭 + body row。
 *
 * Header 用 maroon 暗色底，body row 用 panelMaroonDark + 圓角，cell 跑 `.weight(...)`。
 */
@Composable
fun RecordTableHeader(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(StaticColors.panel, RoundedCornerShape(6.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

@Composable
fun RecordTableRow(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(StaticColors.panelMaroonDark, RoundedCornerShape(6.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

@Composable
fun RowScope.HeaderCell(label: String, weight: Float, alignEnd: Boolean = false) {
    Text(
        text = label.tr(),
        modifier = Modifier.weight(weight),
        textAlign = if (alignEnd) TextAlign.End else TextAlign.Start,
        style = TextStyle(
            fontSize = 11.sp,
            fontWeight = FontWeight.W700,
            color = StaticColors.goldText,
            fontFamily = AppFonts.montserrat(),
        ),
    )
}

@Composable
fun RowScope.BodyCell(
    text: String,
    weight: Float,
    alignEnd: Boolean = false,
    color: Color = StaticColors.parchment,
) {
    Text(
        text = text,
        modifier = Modifier.weight(weight),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = if (alignEnd) TextAlign.End else TextAlign.Start,
        style = TextStyle(
            fontSize = 11.sp,
            color = color,
            fontFamily = AppFonts.montserrat(),
        ),
    )
}
