package com.kzc.mimic.model.response.auth

import kotlinx.serialization.Serializable

/** 對應 Flutter `LoginVO` — `/auth/login` 成功回傳。 */
@Serializable
data class LoginVO(
    val token: String? = null,
    val expireAt: Long? = null,
    val memberId: Long? = null,
    val username: String? = null,
    val nickname: String? = null,
)
