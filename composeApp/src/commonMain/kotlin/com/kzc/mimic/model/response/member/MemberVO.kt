package com.kzc.mimic.model.response.member

import kotlinx.serialization.Serializable

/** 對應 Flutter `MemberVO` — `/member/me`。 */
@Serializable
data class MemberVO(
    val id: Long? = null,
    val username: String? = null,
    val nickname: String? = null,
    val phone: String? = null,
    val phoneCountryCode: String? = null,
    val email: String? = null,
    val avatarUrl: String? = null,
    val userPhoto: Int? = null,
    val status: Int? = null,
    val kycStatus: Int? = null,
    val inviteCode: String? = null,
    val agentLevel: Int? = null,
    val fundPasswordSet: Boolean? = null,
    val lastLoginAt: String? = null,
    val lastLoginIp: String? = null,
    val pendingDepositCount: Int? = null,
    val pendingWithdrawCount: Int? = null,
    val realName: String? = null,
    val birthday: String? = null,
    val facebook: String? = null,
    val telegram: String? = null,
    val isSystemRoot: Boolean? = null,
    val uplineIsSystemRoot: Boolean? = null,
) {
    val displayName: String
        get() = nickname?.takeIf { it.isNotEmpty() }
            ?: username?.takeIf { it.isNotEmpty() }
            ?: ""
}
