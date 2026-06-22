package com.kzc.mimic.theme

import androidx.compose.ui.graphics.Color

/**
 * Casino palette — 對應原 Flutter `lib/themes/static_colors.dart`。
 * 直接給 widget 拿來畫裝飾性 chrome（game card 框、按鈕漸層、dialog panel）。
 * 語義性 token（bg / text / panel...）走 [AppColors]。
 */
object StaticColors {
    // ─── Wood / sidebar 系列 ─────────────────────────────────────────
    val woodLight = Color(0xFF6B3F26)
    val woodDark = Color(0xFF3B2010)

    // ─── Gold / 金色系 ─────────────────────────────────────────────
    val gold = Color(0xFFE8B84B)
    val goldLight = Color(0xFFFFE8A8)
    val goldText = Color(0xFFE7C170)
    val goldDark = Color(0xFF8C6A2E)
    val goldMuted = Color(0xFFB29460)

    // ─── Parchment（捲軸 / SHOP 標題 plaque）── ─────────────────────
    val parchment = Color(0xFFF1DFB4)
    val parchmentDark = Color(0xFFE0C68F)
    val accountCream = Color(0xFFF3E7CE)

    // ─── Red（HOT badge / close button / send pill）── ──────────────
    val redTitle = Color(0xFFB12D2A)
    val redAccent = Color(0xFFD64B2A)
    val redDeep = Color(0xFF8C1F1F)

    // ─── Green（primary action button / 線上指示）── ───────────────
    val greenLight = Color(0xFF3FAE6B)
    val greenDark = Color(0xFF1F6D3E)
    val success = Color(0xFF38C172)

    // ─── Panel maroon（dialog 暗框）── ──────────────────────────────
    val panel = Color(0xFF3D1A14)
    val panelMaroon = Color(0xFF4B201B)
    val panelMaroonDark = Color(0xFF2C100C)

    // ─── Misc ─────────────────────────────────────────────────────────
    val borderGlow = Color(0xFFFFD27A)
    val bgDarkest = Color(0xFF1A0905)
    val error = Color(0xFFD64B4B)
    val controlOff = Color(0xFF5A5048)

    // ─── Tab list (Setting / Member Center / Agent 左 rail) ─────────
    val tabSelectedBg = parchment
    val tabSelectedText = Color(0xFF3F2912)
    val tabNormalBg = Color(0x33000000)
}
