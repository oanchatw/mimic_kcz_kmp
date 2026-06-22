package com.kzc.mimic.model.response.agent

import com.kzc.mimic.model.response.PageResult
import kotlinx.serialization.Serializable

@Serializable
data class AgentInfoVO(
    val memberId: Long? = null,
    val username: String? = null,
    val agentLevel: Int? = null,
    val directSubordinateCount: Int? = null,
    val totalSubordinateCount: Int? = null,
    val totalDepositCount: Int? = null,
    val totalDepositAmount: Double? = null,
)

@Serializable
data class AgentSelfRebateRateVO(
    val categoryId: Long? = null,
    val categoryName: String? = null,
    val categoryCode: String? = null,
    val rate: Double? = null,
    val maxRate: Double? = null,
)

@Serializable
data class TeamStatsVO(
    val directSubordinateCount: Int? = null,
    val totalSubordinateCount: Int? = null,
    val newSubordinateCount: Int? = null,
    val activeSubordinateCount: Int? = null,
    val totalDeposit: Double? = null,
    val totalWithdraw: Double? = null,
    val totalBet: Double? = null,
    val totalCommission: Double? = null,
)

@Serializable
data class TeamMemberVO(
    val memberId: Long? = null,
    val username: String? = null,
    val nickname: String? = null,
    val accountType: Int? = null,
    val layer: Int? = null,
    val isOnline: Boolean? = null,
    val isDirectSubordinate: Boolean? = null,
    val hasSubordinates: Boolean? = null,
    val totalDeposit: Double? = null,
    val totalWithdraw: Double? = null,
    val totalBet: Double? = null,
    val createdAt: Long? = null,
    val lastActiveAt: Long? = null,
)

@Serializable
data class TeamMemberPageVO(
    val target: TeamMemberVO? = null,
    val list: PageResult<TeamMemberVO>? = null,
)

@Serializable
data class TeamProfitVO(
    val memberId: Long? = null,
    val username: String? = null,
    val depositAmount: Double? = null,
    val withdrawAmount: Double? = null,
    val betAmount: Double? = null,
    val winAmount: Double? = null,
    val netProfit: Double? = null,
    val commissionAmount: Double? = null,
)

@Serializable
data class TeamTransactionVO(
    val id: Long? = null,
    val memberId: Long? = null,
    val username: String? = null,
    val type: Int? = null,
    val amount: Double? = null,
    val balanceBefore: Double? = null,
    val balanceAfter: Double? = null,
    val createdAt: Long? = null,
)

@Serializable
data class TeamGameRecordVO(
    val id: Long? = null,
    val memberId: Long? = null,
    val username: String? = null,
    val gameId: Long? = null,
    val gameName: String? = null,
    val merchantCode: String? = null,
    val betAmount: Double? = null,
    val winAmount: Double? = null,
    val netProfit: Double? = null,
    val createdAt: Long? = null,
)

@Serializable
data class InviteLinkVO(
    val id: Long? = null,
    val code: String? = null,
    val url: String? = null,
    val accountType: Int? = null,
    val status: Int? = null,
    val createdAt: Long? = null,
    val expireAt: Long? = null,
    val usedCount: Int? = null,
)

@Serializable
data class AgentReferralVO(
    val memberId: Long? = null,
    val username: String? = null,
    val accountType: Int? = null,
    val createdAt: Long? = null,
)
