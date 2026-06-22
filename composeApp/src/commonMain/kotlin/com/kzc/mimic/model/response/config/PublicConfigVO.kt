package com.kzc.mimic.model.response.config

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive

@Serializable
data class PublicConfigVO(
    val currencyCode: String? = null,
    val currencySymbol: String? = null,
    val csUrl: String? = null,
    val depositHours: String? = null,
    val withdrawHours: String? = null,
    @SerialName("forceChooseGameMerchant")
    private val forceChooseGameMerchantRaw: JsonElement? = null,
) {
    /**
     * 後端有時把這個 bool/int 包成字串回（"1" / "true"），所以底層 raw 用
     * [JsonElement] 接，再轉成穩定的 Int 給 UI。對齊原 Flutter
     * `parseFlexibleInt` 容錯。
     */
    val forceChooseGameMerchant: Int
        get() = when (val v = forceChooseGameMerchantRaw) {
            null -> 0
            is JsonPrimitive -> v.content.trim().let { s ->
                when {
                    s.isEmpty() -> 0
                    s.equals("true", ignoreCase = true) -> 1
                    s.equals("false", ignoreCase = true) -> 0
                    else -> s.toIntOrNull() ?: 0
                }
            }
            else -> 0
        }
}
