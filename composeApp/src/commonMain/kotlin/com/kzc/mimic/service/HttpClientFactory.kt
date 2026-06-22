package com.kzc.mimic.service

import com.kzc.mimic.env.Env
import com.kzc.mimic.i18n.I18n
import com.kzc.mimic.storage.Storage
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpResponseValidator
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.http.URLProtocol
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/**
 * 對應 Flutter `lib/service/custom_client.dart` 的 `buildKzcDio` —
 * Ktor 統一 client 工廠，全 platform 共用。
 *
 * 兩條 interceptor：
 * 1. defaultRequest 階段：自動帶 `Authorization` / `Accept-Language` /
 *    `api-version` header；組 base URL。
 * 2. responseValidator：401/403 推 `AppState.loginFail`；其他 non-2xx
 *    推 `responseFailed`；對應 Flutter 的 `_EnvelopeInterceptor`。
 */
fun buildHttpClient(engine: HttpClientEngine, storage: Storage): HttpClient {
    val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
        explicitNulls = false
    }
    return HttpClient(engine) {
        expectSuccess = false

        install(ContentNegotiation) {
            json(json)
        }

        install(HttpTimeout) {
            requestTimeoutMillis = 30_000
            connectTimeoutMillis = 15_000
            socketTimeoutMillis = 30_000
        }

        install(Logging) {
            level = LogLevel.INFO
            logger = object : Logger {
                override fun log(message: String) {
                    co.touchlab.kermit.Logger.i { message }
                }
            }
        }

        defaultRequest {
            // 自動 prefix host — caller 寫 `/api/v1/...` 即可。
            url {
                if (host.isEmpty()) {
                    takeFrom(Env.BASE_URL)
                }
            }
            header("api-version", Env.API_VERSION)
            header("Accept-Language", I18n.current.value.code)
            storage.token?.let { token ->
                header("Authorization", "Bearer $token")
            }
        }

        HttpResponseValidator {
            validateResponse { response ->
                when (response.status) {
                    HttpStatusCode.Unauthorized,
                    HttpStatusCode.Forbidden -> {
                        AppStateBus.emit(AppState.loginFail)
                    }
                    else -> if (response.status.value !in 200..299) {
                        AppStateBus.emit(AppState.responseFailed)
                    }
                }
            }
        }
    }
}

/** 各平台選自己的 engine（OkHttp / Darwin / Java / Js）— 在 platform module 註冊。 */
expect fun platformHttpEngine(): HttpClientEngine

private fun io.ktor.http.URLBuilder.takeFrom(value: String): io.ktor.http.URLBuilder {
    val url = io.ktor.http.Url(value)
    protocol = URLProtocol.byName[url.protocol.name] ?: url.protocol
    host = url.host
    port = url.port
    encodedPathSegments = url.segments
    return this
}
