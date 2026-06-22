package com.kzc.mimic.model.response.wallet

import kotlinx.serialization.Serializable

@Serializable
data class TransactionVO(
    val id: Long? = null,
    val type: Int? = null,
    val amount: Double? = null,
    val balanceBefore: Double? = null,
    val balanceAfter: Double? = null,
    val remark: String? = null,
    val createdAt: Long? = null,
)

@Serializable
data class DepositOrderVO(
    val id: Long? = null,
    val orderNo: String? = null,
    val amount: Double? = null,
    val status: Int? = null,
    val channelName: String? = null,
    val payUrl: String? = null,
    val createdAt: Long? = null,
    val updatedAt: Long? = null,
)

@Serializable
data class WithdrawOrderVO(
    val id: Long? = null,
    val orderNo: String? = null,
    val amount: Double? = null,
    val fee: Double? = null,
    val status: Int? = null,
    val bankCardId: Long? = null,
    val bankName: String? = null,
    val bankAccountNo: String? = null,
    val createdAt: Long? = null,
    val updatedAt: Long? = null,
)

@Serializable
data class TurnoverSummaryVO(
    val totalTurnover: Double? = null,
    val unfulfilledTurnover: Double? = null,
    val withdrawableAmount: Double? = null,
)
