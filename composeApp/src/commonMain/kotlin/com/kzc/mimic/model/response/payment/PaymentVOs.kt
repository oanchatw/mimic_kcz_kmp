package com.kzc.mimic.model.response.payment

import kotlinx.serialization.Serializable

@Serializable
data class PaymentChannelVO(
    val id: Long? = null,
    val name: String? = null,
    val iconUrl: String? = null,
    val direction: String? = null,  // "deposit" / "withdraw"
    val channelForm: String? = null, // "A" 綁定 / "B" 即時填入
    val minAmount: Double? = null,
    val maxAmount: Double? = null,
    val recommended: Boolean? = null,
)
