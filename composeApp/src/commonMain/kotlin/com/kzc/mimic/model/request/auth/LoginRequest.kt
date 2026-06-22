package com.kzc.mimic.model.request.auth

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val username: String,
    val password: String,
)

@Serializable
data class RegisterRequest(
    val username: String,
    val password: String,
    val confirmPassword: String,
    val inviteCode: String? = null,
    val linkCode: String? = null,
)
