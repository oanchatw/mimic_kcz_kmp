package com.kzc.mimic.extension

import com.kzc.mimic.env.Env

/**
 * 對應 Flutter `String?.fullImageUrl` extension —— 後端只回相對路徑
 * （如 `/img/game_icon/abc.png`），view 端把它展成 `<host><staticPrefix><relativePath>`。
 *
 * - null / 空字串 → null
 * - 已是絕對 URL（`http(s)://...`） → 原樣回
 * - 開頭 `/static/...` → 直接拼 host
 * - 其他相對路徑 → 拼 `<host>/static/<path>`
 */
val String?.fullImageUrl: String?
    get() {
        val raw = this?.trim().orEmpty()
        if (raw.isEmpty()) return null
        if (raw.startsWith("http://") || raw.startsWith("https://")) return raw
        val host = Env.HOST_DOMAIN
        return when {
            raw.startsWith("/static/") -> "$host$raw"
            raw.startsWith("/") -> "$host${Env.STATIC_IMAGE_PREFIX}$raw"
            else -> "$host${Env.STATIC_IMAGE_PREFIX}/$raw"
        }
    }
