package com.kzc.mimic.model.response

import kotlinx.serialization.Serializable

/**
 * 後端統一回應殼 — 對應 Flutter `lib/model/response/base_response/base_response.dart`。
 *
 * 後端三種形式：
 * - `SimpleResponse`（ack-only 例如 logout）
 * - `ApiResponse<T>`（normal data response）
 * - `ApiResponse<PageResult<T>>`（paged list）
 */
@Serializable
open class SimpleResponse(
    val success: Boolean? = null,
    val code: Int? = null,
    val message: String? = null,
)

@Serializable
class ApiResponse<T>(
    val success: Boolean? = null,
    val code: Int? = null,
    val message: String? = null,
    val data: T? = null,
)

@Serializable
class PageResult<T>(
    val list: List<T> = emptyList(),
    val total: Long = 0,
    val page: Int = 1,
    val size: Int = 0,
    val pages: Int = 0,
) {
    val isEmpty: Boolean get() = list.isEmpty()
    val isNotEmpty: Boolean get() = list.isNotEmpty()
    val hasNextPage: Boolean get() = page < pages
    val isFirstPage: Boolean get() = page <= 1
    val isLastPage: Boolean get() = page >= pages
}
