package com.kzc.mimic.widgets

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kzc.mimic.resources.Res
import com.kzc.mimic.resources.dialog_img_dialog_lg
import com.kzc.mimic.resources.dialog_img_dialog_md
import com.kzc.mimic.resources.dialog_img_dialog_sm
import com.kzc.mimic.resources.icon_close
import com.kzc.mimic.theme.AppFonts
import com.kzc.mimic.theme.StaticColors
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/**
 * 對應 Flutter `CDialogFrame` — 三種尺寸（sm / md / lg）對應 PNG 外框。
 * 上方羊皮紙標題 + 紅圓 X 關閉鈕已內建在 PNG 上，title 文字疊在 header。
 */
enum class CDialogSize(val width: Dp, val asset: DrawableResource) {
    sm(540.dp, Res.drawable.dialog_img_dialog_sm),
    md(720.dp, Res.drawable.dialog_img_dialog_md),
    lg(1080.dp, Res.drawable.dialog_img_dialog_lg),
}

@Composable
fun CDialogFrame(
    title: String,
    onClose: () -> Unit = { DialogManager.dismiss() },
    size: CDialogSize = CDialogSize.md,
    content: @Composable () -> Unit,
) {
    Box(modifier = Modifier.width(size.width)) {
        Image(
            painter = painterResource(size.asset),
            contentDescription = null,
            modifier = Modifier.fillMaxWidth(),
            contentScale = ContentScale.FillWidth,
        )
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header 羊皮紙標題（已畫在 PNG 上，只疊文字）
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = title,
                    style = TextStyle(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.W900,
                        color = StaticColors.redTitle,
                        fontFamily = AppFonts.montserrat(),
                    ),
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 16.dp)
                        .size(32.dp)
                        .clickable(onClick = onClose),
                ) {
                    Image(
                        painter = painterResource(Res.drawable.icon_close),
                        contentDescription = "Close",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit,
                    )
                }
            }
            // Body
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) { content() }
        }
    }
}
