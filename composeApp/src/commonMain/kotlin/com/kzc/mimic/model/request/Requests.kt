package com.kzc.mimic.model.request

import kotlinx.serialization.Serializable

@Serializable
data class CreateDepositRequest(
    val amount: Double,
    val channelId: Long,
    val channelForm: String? = null,
)

@Serializable
data class ApplyWithdrawRequest(
    val amount: Double,
    val bankCardId: Long,
    val fundPassword: String,
)

@Serializable
data class SendRoomMessageRequest(
    val roomId: Long,
    val content: String,
    val msgType: Int = 1,
)

@Serializable
data class SendPeerMessageRequest(
    val receiverId: Long,
    val content: String,
    val msgType: Int = 1,
)

@Serializable
data class RegisterDownlineRequest(
    val username: String,
    val password: String,
    val confirmPassword: String,
    val accountType: Int,
    val rebateRates: Map<String, Double> = emptyMap(),
)

@Serializable
data class ChangePasswordRequest(
    val oldPassword: String,
    val newPassword: String,
    val confirmPassword: String,
)
