package com.kzc.mimic.service

import com.kzc.mimic.model.request.auth.LoginRequest
import com.kzc.mimic.model.request.auth.RegisterRequest
import com.kzc.mimic.model.response.ApiResponse
import com.kzc.mimic.model.response.SimpleResponse
import com.kzc.mimic.model.response.auth.LoginVO
import com.kzc.mimic.model.response.config.PublicConfigVO
import com.kzc.mimic.model.response.member.MemberVO
import com.kzc.mimic.model.response.wallet.WalletVO
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

/**
 * 對應 Flutter `KzcClient` retrofit interface。Compose 端不需要 codegen —
 * 用 Ktor `HttpClient` extension function 一支一支寫即可。
 *
 * v0.0.1 先放 4 隻最常用的：
 * - `POST /auth/login`
 * - `POST /auth/register`
 * - `GET /member/me`
 * - `GET /wallet/balance`
 * - `GET /config/public`
 *
 * 後續按 swagger 陸續補。整套 retrofit 對應請看原 Flutter 的
 * `lib/service/kzc_client.dart`。
 */
class KzcClient(private val http: HttpClient) {

    // ─── Auth ─────────────────────────────────────────────────────────
    suspend fun login(req: LoginRequest): ApiResponse<LoginVO> =
        http.post("/api/v1/auth/login") {
            contentType(ContentType.Application.Json)
            setBody(req)
        }.body()

    suspend fun register(req: RegisterRequest): ApiResponse<LoginVO> =
        http.post("/api/v1/auth/register") {
            contentType(ContentType.Application.Json)
            setBody(req)
        }.body()

    suspend fun logout(): SimpleResponse =
        http.post("/api/v1/auth/logout").body()

    // ─── Member ───────────────────────────────────────────────────────
    suspend fun getMyInfo(): ApiResponse<MemberVO> =
        http.get("/api/v1/member/me").body()

    // ─── Wallet ───────────────────────────────────────────────────────
    suspend fun getBalance(): ApiResponse<WalletVO> =
        http.get("/api/v1/wallet/balance").body()

    // ─── Config ───────────────────────────────────────────────────────
    suspend fun getPublicConfig(): ApiResponse<PublicConfigVO> =
        http.get("/api/v1/config/public").body()
}
