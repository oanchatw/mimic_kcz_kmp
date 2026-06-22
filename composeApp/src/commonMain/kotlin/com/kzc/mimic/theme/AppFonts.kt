package com.kzc.mimic.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.kzc.mimic.resources.Res
import com.kzc.mimic.resources.HarmonyOSSansSC_Bold
import com.kzc.mimic.resources.HarmonyOSSansSC_Regular
import com.kzc.mimic.resources.Montserrat
import org.jetbrains.compose.resources.Font

/**
 * 對應 Flutter `pubspec.yaml` 內 font family 宣告 — Montserrat（英文）+
 * HarmonyOSSansSC（中文）。Compose 端用 `FontFamily(...)` 集中管理。
 */
object AppFonts {
    @Composable
    fun montserrat(): FontFamily = FontFamily(
        Font(Res.font.Montserrat, FontWeight.Normal),
        Font(Res.font.Montserrat, FontWeight.W500),
        Font(Res.font.Montserrat, FontWeight.W600),
        Font(Res.font.Montserrat, FontWeight.Bold),
        Font(Res.font.Montserrat, FontWeight.W800),
        Font(Res.font.Montserrat, FontWeight.Black),
    )

    @Composable
    fun harmony(): FontFamily = FontFamily(
        Font(Res.font.HarmonyOSSansSC_Regular, FontWeight.Normal),
        Font(Res.font.HarmonyOSSansSC_Bold, FontWeight.Bold),
        Font(Res.font.HarmonyOSSansSC_Bold, FontWeight.W800),
        Font(Res.font.HarmonyOSSansSC_Bold, FontWeight.Black),
    )

    /**
     * 對應 Flutter `fontFamily: 'Montserrat', fontFamilyFallback: ['HarmonyOSSansSC']`。
     * Compose 不支援單 family 自動 fallback —— 我們用 [montserrat] 當預設，
     * 中文字段（i18n 動態 lookup）需要中文 glyph 時，view 端直接指定 [harmony]。
     */
    @Composable
    fun default(): FontFamily = montserrat()
}
