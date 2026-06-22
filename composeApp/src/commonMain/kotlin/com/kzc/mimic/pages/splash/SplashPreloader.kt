package com.kzc.mimic.pages.splash

import co.touchlab.kermit.Logger
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.request.ImageRequest
import com.kzc.mimic.extension.fullImageUrl
import com.kzc.mimic.service.KzcClient
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withTimeoutOrNull

/**
 * 對應 Flutter `splash_page.dart::_warmGameCovers` —— 拉前 N 個遊戲 cover 預載
 * 進 Coil 的 memory cache。整批給 6s timeout 安全網。
 *
 * 平台 [PlatformContext]：
 * - Android `Context`、iOS `NSObject()`、JVM/wasm `PlatformContext.INSTANCE`
 */
suspend fun warmGameCovers(
    client: KzcClient,
    imageLoader: ImageLoader,
    platformContext: PlatformContext,
    limit: Int = 30,
) {
    runCatching {
        withTimeoutOrNull(6_000) {
            val urls = mutableSetOf<String>()
            // 推薦 + 一般 兩條清單並行
            coroutineScope {
                listOf(
                    async {
                        runCatching {
                            client.getGameList(recommended = true, page = 1, size = limit)
                                .data?.list.orEmpty()
                        }.getOrElse { emptyList() }
                    },
                    async {
                        runCatching {
                            client.getGameList(recommended = null, page = 1, size = limit)
                                .data?.list.orEmpty()
                        }.getOrElse { emptyList() }
                    },
                ).awaitAll().forEach { list ->
                    list.forEach { vo -> vo.coverImg.fullImageUrl?.let { urls.add(it) } }
                }
            }
            if (urls.isEmpty()) return@withTimeoutOrNull
            Logger.i { "[Splash] warming ${urls.size} game covers" }
            // 平行 enqueue — Coil 自己管 concurrency。
            coroutineScope {
                urls.map { url ->
                    async {
                        runCatching {
                            imageLoader.execute(
                                ImageRequest.Builder(platformContext)
                                    .data(url)
                                    .build(),
                            )
                        }
                    }
                }.awaitAll()
            }
        }
    }
}
