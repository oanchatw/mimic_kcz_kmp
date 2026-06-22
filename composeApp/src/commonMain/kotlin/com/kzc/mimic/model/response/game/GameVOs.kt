package com.kzc.mimic.model.response.game

import kotlinx.serialization.Serializable

@Serializable
data class GameCategoryVO(
    val id: Long? = null,
    val code: String? = null,
    val name: String? = null,
    val iconUrl: String? = null,
    val showInMainMenu: Boolean? = null,
    val sortOrder: Int? = null,
)

@Serializable
data class GameMerchantVO(
    val id: Long? = null,
    val code: String? = null,
    val name: String? = null,
    val logoUrl: String? = null,
    val coverUrl: String? = null,
)

@Serializable
data class GameListVO(
    val id: Long? = null,
    val name: String? = null,
    val title: String? = null,
    val categoryId: Long? = null,
    val merchantId: Long? = null,
    val coverImg: String? = null,
    val isRecommend: Boolean? = null,
    val isHot: Boolean? = null,
    val isNew: Boolean? = null,
    val isFavorite: Boolean? = null,
    val maintaining: Boolean? = null,
    val sortOrder: Int? = null,
)

@Serializable
data class GameUrlResponse(
    val gameUrl: String? = null,
    val processStatus: String? = null,
)

@Serializable
data class BetRecordVO(
    val id: Long? = null,
    val gameId: Long? = null,
    val gameName: String? = null,
    val merchantCode: String? = null,
    val betAmount: Double? = null,
    val validAmount: Double? = null,
    val winAmount: Double? = null,
    val netProfit: Double? = null,
    val createdAt: Long? = null,
)
