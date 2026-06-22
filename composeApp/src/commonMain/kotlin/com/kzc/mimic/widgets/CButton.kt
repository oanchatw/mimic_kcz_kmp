package com.kzc.mimic.widgets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kzc.mimic.theme.StaticColors

/**
 * 對應 Flutter `CButton`。
 * - [BtnType.primary] (default)：綠漸層、主動作（SHOP / REDEEM）
 * - [BtnType.secondary]：金漸層、輔動作
 * - [BtnType.outline]：透明 + 金邊、tertiary 動作
 * - [BtnType.action]：紅漸層 redBadge、品牌 CTA
 * - [BtnType.disable]：灰階；`onClick == null` 自動 disable（outline 例外維持透明）
 */
enum class BtnType { primary, secondary, outline, action, disable }

@Composable
fun CButton(
    text: String,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    type: BtnType = BtnType.primary,
    width: Int = 110,
    height: Int = 36,
    fontSize: Int = 13,
) {
    val resolved = if (onClick == null && type != BtnType.outline) BtnType.disable else type
    val shape = RoundedCornerShape(8.dp)
    val border: BorderStroke? = when (resolved) {
        BtnType.outline -> BorderStroke(1.dp, StaticColors.gold)
        BtnType.action, BtnType.secondary -> BorderStroke(1.dp, StaticColors.borderGlow)
        else -> null
    }
    val brush: Brush? = when (resolved) {
        BtnType.primary -> Brush.verticalGradient(
            listOf(StaticColors.greenLight, StaticColors.greenDark),
        )
        BtnType.secondary -> Brush.verticalGradient(
            listOf(StaticColors.gold, StaticColors.goldDark),
        )
        BtnType.action -> Brush.verticalGradient(
            listOf(StaticColors.redAccent, StaticColors.redDeep),
        )
        BtnType.outline, BtnType.disable -> null
    }
    val bgColor: Color = when (resolved) {
        BtnType.outline -> Color.Transparent
        BtnType.disable -> StaticColors.controlOff
        else -> Color.Transparent
    }
    val textColor: Color = when (resolved) {
        BtnType.outline -> StaticColors.goldText
        BtnType.disable -> StaticColors.goldText.copy(alpha = 0.6f)
        else -> Color.White
    }

    Box(
        modifier = modifier
            .width(width.dp)
            .height(height.dp)
            .clip(shape)
            .let { m ->
                if (brush != null) m.background(brush, shape)
                else m.background(bgColor, shape)
            }
            .let { m -> if (border != null) m.border(border, shape) else m }
            .let { m -> if (onClick != null) m.clickable { onClick() } else m.alpha(0.7f) },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = TextStyle(
                fontSize = fontSize.sp,
                fontWeight = FontWeight.W800,
                color = textColor,
            ),
        )
    }
}
