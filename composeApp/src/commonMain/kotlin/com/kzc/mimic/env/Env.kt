package com.kzc.mimic.env

/**
 * Build-time / compile-time defaults. 對應原 Flutter `lib/env/index.dart`。
 * Runtime overrides（`customerServiceUrl` / `downloadUrl`）後續走 Repo 從
 * `/api/v1/config/public` 補。
 */
object Env {
    /** Design canvas — iPhone 14 Pro Max landscape (Figma frame)。 */
    const val DESIGN_WIDTH: Float = 932f
    const val DESIGN_HEIGHT: Float = 430f

    /** Backend host — 跨環境就改這條 + i18n 對應 endpoint hosts。 */
    const val HOST_DOMAIN: String = "http://18.182.210.221:8400"

    /** REST base URL（同 host；要走 same-origin reverse proxy 的 web release
     *  靠 platform-specific override，這層先給預設值）。 */
    const val BASE_URL: String = HOST_DOMAIN

    /** WS endpoint — SockJS handshake、HTTP scheme（broker 不接受裸 ws://）。 */
    const val CHAT_WS_URL: String = "$HOST_DOMAIN/ws/chat"

    /** API version header value — 跟原 Flutter 一致。 */
    const val API_VERSION: String = "v1.0.0"

    /** 幣別符號 — 公開 config 拿來覆寫前的預設。 */
    const val CURRENCY_SYMBOL: String = "$"

    /** 靜態圖片 CDN prefix — 後端回相對路徑，前端展開成完整 URL。 */
    const val STATIC_IMAGE_PREFIX: String = "/static"
}
