package com.kzc.mimic.widgets.date_range

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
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

/** 對應 Flutter `DateRangeDropdown`。 */
@Composable
fun DateRangeDropdown(
    value: DateRangePreset,
    onChanged: (DateRangePreset) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        Row(
            modifier = Modifier
                .height(36.dp)
                .background(StaticColors.panelMaroonDark, RoundedCornerShape(8.dp))
                .border(1.dp, StaticColors.goldDark, RoundedCornerShape(8.dp))
                .clickable { expanded = true }
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                value.label.tr(),
                style = TextStyle(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.W600,
                    color = StaticColors.goldText,
                    fontFamily = AppFonts.montserrat(),
                ),
            )
            Spacer(Modifier.width(6.dp))
            Icon(
                Icons.Rounded.ArrowDropDown,
                contentDescription = null,
                tint = StaticColors.goldText,
                modifier = Modifier.size(18.dp),
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            for (p in DateRangePreset.values()) {
                DropdownMenuItem(
                    text = { Text(p.label.tr()) },
                    onClick = {
                        expanded = false
                        onChanged(p)
                    },
                )
            }
        }
    }
}

/** 對應 Flutter `DateRangeDisplay`。 */
@Composable
fun DateRangeDisplay(range: DateRange, onTap: () -> Unit) {
    Row(
        modifier = Modifier
            .height(36.dp)
            .background(StaticColors.panelMaroonDark, RoundedCornerShape(8.dp))
            .border(1.dp, StaticColors.goldDark, RoundedCornerShape(8.dp))
            .clickable(onClick = onTap)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            Icons.Rounded.CalendarMonth,
            contentDescription = null,
            tint = StaticColors.goldText,
            modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(6.dp))
        Text(
            range.display,
            style = TextStyle(
                fontSize = 11.sp,
                fontWeight = FontWeight.W500,
                color = StaticColors.goldText.copy(alpha = 0.85f),
                fontFamily = AppFonts.montserrat(),
            ),
        )
    }
}
