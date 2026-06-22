package com.kzc.mimic.model.response.wallet

import kotlinx.serialization.Serializable

@Serializable
data class WalletVO(
    val id: Long? = null,
    val balance: Double? = null,
    val frozenAmount: Double? = null,
    val totalDeposit: Double? = null,
    val totalWithdraw: Double? = null,
    val totalBonus: Double? = null,
    val updatedAt: String? = null,
)
