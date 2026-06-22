package com.kzc.mimic.service

import com.kzc.mimic.model.request.ApplyWithdrawRequest
import com.kzc.mimic.model.request.ChangePasswordRequest
import com.kzc.mimic.model.request.CreateDepositRequest
import com.kzc.mimic.model.request.RegisterDownlineRequest
import com.kzc.mimic.model.request.SendPeerMessageRequest
import com.kzc.mimic.model.request.SendRoomMessageRequest
import com.kzc.mimic.model.request.auth.LoginRequest
import com.kzc.mimic.model.request.auth.RegisterRequest
import com.kzc.mimic.model.response.ApiResponse
import com.kzc.mimic.model.response.PageResult
import com.kzc.mimic.model.response.SimpleResponse
import com.kzc.mimic.model.response.agent.AgentInfoVO
import com.kzc.mimic.model.response.agent.AgentReferralVO
import com.kzc.mimic.model.response.agent.AgentSelfRebateRateVO
import com.kzc.mimic.model.response.agent.InviteLinkVO
import com.kzc.mimic.model.response.agent.TeamGameRecordVO
import com.kzc.mimic.model.response.agent.TeamMemberPageVO
import com.kzc.mimic.model.response.agent.TeamProfitVO
import com.kzc.mimic.model.response.agent.TeamStatsVO
import com.kzc.mimic.model.response.agent.TeamTransactionVO
import com.kzc.mimic.model.response.announcement.AnnouncementUnreadCountVO
import com.kzc.mimic.model.response.announcement.AnnouncementVO
import com.kzc.mimic.model.response.announcement.SiteNotificationVO
import com.kzc.mimic.model.response.auth.LoginVO
import com.kzc.mimic.model.response.chat.ChatContactVO
import com.kzc.mimic.model.response.chat.ChatGroupSummaryVO
import com.kzc.mimic.model.response.chat.ContactsBundleVO
import com.kzc.mimic.model.response.chat.RoomMessageVO
import com.kzc.mimic.model.response.chat.RoomVO
import com.kzc.mimic.model.response.config.PublicConfigVO
import com.kzc.mimic.model.response.game.BetRecordVO
import com.kzc.mimic.model.response.game.GameCategoryVO
import com.kzc.mimic.model.response.game.GameListVO
import com.kzc.mimic.model.response.game.GameMerchantVO
import com.kzc.mimic.model.response.game.GameUrlResponse
import com.kzc.mimic.model.response.member.MemberVO
import com.kzc.mimic.model.response.wallet.DepositOrderVO
import com.kzc.mimic.model.response.wallet.TransactionVO
import com.kzc.mimic.model.response.wallet.TurnoverSummaryVO
import com.kzc.mimic.model.response.wallet.WalletVO
import com.kzc.mimic.model.response.wallet.WithdrawOrderVO
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

/**
 * 對應 Flutter `KzcClient` retrofit interface。每支 endpoint 對應一隻 Ktor
 * extension function，呼叫方式同 Flutter 端：`try { client.xxx() } catch (e) {...}`。
 *
 * `Authorization: Bearer` 由 [buildHttpClient] 的 defaultRequest 自動帶。
 */
class KzcClient(private val http: HttpClient) {

    // ─── Auth ─────────────────────────────────────────────────────────
    suspend fun login(req: LoginRequest): ApiResponse<LoginVO> =
        http.post("/api/v1/auth/login") { contentType(ContentType.Application.Json); setBody(req) }.body()

    suspend fun register(req: RegisterRequest): ApiResponse<LoginVO> =
        http.post("/api/v1/auth/register") { contentType(ContentType.Application.Json); setBody(req) }.body()

    suspend fun logout(): SimpleResponse = http.post("/api/v1/auth/logout").body()

    // ─── Member ───────────────────────────────────────────────────────
    suspend fun getMyInfo(): ApiResponse<MemberVO> = http.get("/api/v1/member/me").body()
    suspend fun changePassword(req: ChangePasswordRequest): SimpleResponse =
        http.put("/api/v1/member/password") { contentType(ContentType.Application.Json); setBody(req) }.body()

    // ─── Wallet ───────────────────────────────────────────────────────
    suspend fun getBalance(): ApiResponse<WalletVO> = http.get("/api/v1/wallet/balance").body()
    suspend fun getTurnover(): ApiResponse<TurnoverSummaryVO> = http.get("/api/v1/wallet/turnover").body()
    suspend fun getTransactions(
        startDate: String? = null,
        endDate: String? = null,
        type: Int? = null,
        page: Int = 1,
        size: Int = 20,
    ): ApiResponse<PageResult<TransactionVO>> =
        http.get("/api/v1/wallet/transactions") {
            parameter("startDate", startDate); parameter("endDate", endDate); parameter("type", type)
            parameter("page", page); parameter("size", size)
        }.body()

    // ─── Deposit ──────────────────────────────────────────────────────
    suspend fun createDeposit(req: CreateDepositRequest): ApiResponse<DepositOrderVO> =
        http.post("/api/v1/deposit/orders") { contentType(ContentType.Application.Json); setBody(req) }.body()
    suspend fun getDepositOrders(
        startDate: String? = null, endDate: String? = null, status: Int? = null,
        page: Int = 1, size: Int = 20,
    ): ApiResponse<PageResult<DepositOrderVO>> =
        http.get("/api/v1/deposit/orders") {
            parameter("startDate", startDate); parameter("endDate", endDate); parameter("status", status)
            parameter("page", page); parameter("size", size)
        }.body()

    // ─── Withdrawal ───────────────────────────────────────────────────
    suspend fun applyWithdraw(req: ApplyWithdrawRequest): ApiResponse<WithdrawOrderVO> =
        http.post("/api/v1/withdraw/orders") { contentType(ContentType.Application.Json); setBody(req) }.body()
    suspend fun getWithdrawOrders(
        startDate: String? = null, endDate: String? = null, status: Int? = null,
        page: Int = 1, size: Int = 20,
    ): ApiResponse<PageResult<WithdrawOrderVO>> =
        http.get("/api/v1/withdraw/orders") {
            parameter("startDate", startDate); parameter("endDate", endDate); parameter("status", status)
            parameter("page", page); parameter("size", size)
        }.body()

    // ─── Game ─────────────────────────────────────────────────────────
    suspend fun getGameCategories(showInMainMenu: Boolean? = null): ApiResponse<List<GameCategoryVO>> =
        http.get("/api/v1/game/categories") { parameter("showInMainMenu", showInMainMenu) }.body()
    suspend fun getGameMerchants(categoryId: Long? = null, page: Int = 1, size: Int = 50)
        : ApiResponse<PageResult<GameMerchantVO>> =
        http.get("/api/v1/game/merchants") {
            parameter("categoryId", categoryId); parameter("page", page); parameter("size", size)
        }.body()
    suspend fun getGameList(
        categoryId: Long? = null, merchantId: Long? = null, recommended: Boolean? = null,
        lang: String? = null, page: Int = 1, size: Int = 30,
    ): ApiResponse<PageResult<GameListVO>> =
        http.get("/api/v1/game/list") {
            parameter("categoryId", categoryId); parameter("merchantId", merchantId)
            parameter("recommended", recommended); parameter("lang", lang)
            parameter("page", page); parameter("size", size)
        }.body()
    suspend fun searchGames(keyword: String, lang: String? = null, page: Int = 1, size: Int = 30)
        : ApiResponse<PageResult<GameListVO>> =
        http.get("/api/v1/game/search") {
            parameter("keyword", keyword); parameter("lang", lang)
            parameter("page", page); parameter("size", size)
        }.body()
    suspend fun getGameUrl(gameId: Long, lang: String? = null, device: Int? = null)
        : ApiResponse<GameUrlResponse> =
        http.get("/api/v1/game/launch/$gameId") {
            parameter("lang", lang); parameter("device", device)
        }.body()
    suspend fun addFavorite(gameId: Long): SimpleResponse =
        http.post("/api/v1/game/favorites/$gameId").body()
    suspend fun removeFavorite(gameId: Long): SimpleResponse =
        http.post("/api/v1/game/favorites/$gameId/remove").body()
    suspend fun getFavorites(page: Int = 1, size: Int = 30): ApiResponse<PageResult<GameListVO>> =
        http.get("/api/v1/game/favorites") { parameter("page", page); parameter("size", size) }.body()
    suspend fun getBetRecords(
        startDate: String? = null, endDate: String? = null, merchantCode: String? = null,
        page: Int = 1, size: Int = 20,
    ): ApiResponse<PageResult<BetRecordVO>> =
        http.get("/api/v1/game/bet-records") {
            parameter("startDate", startDate); parameter("endDate", endDate)
            parameter("merchantCode", merchantCode); parameter("page", page); parameter("size", size)
        }.body()

    // ─── Chat ─────────────────────────────────────────────────────────
    suspend fun getChatUnread(): ApiResponse<Int> = http.get("/api/v1/chat/unread").body()
    suspend fun getRooms(): ApiResponse<List<RoomVO>> = http.get("/api/v1/chat/rooms").body()
    suspend fun getRoomMessages(roomId: Long, beforeId: Long? = null, size: Int = 30)
        : ApiResponse<List<RoomMessageVO>> =
        http.get("/api/v1/chat/rooms/$roomId/messages") {
            parameter("beforeId", beforeId); parameter("size", size)
        }.body()
    suspend fun sendRoomMessage(req: SendRoomMessageRequest): ApiResponse<RoomMessageVO> =
        http.post("/api/v1/chat/rooms/${req.roomId}/messages") {
            contentType(ContentType.Application.Json); setBody(req)
        }.body()
    suspend fun sendPeerMessage(req: SendPeerMessageRequest): ApiResponse<RoomMessageVO> =
        http.post("/api/v1/chat/peer/messages") {
            contentType(ContentType.Application.Json); setBody(req)
        }.body()
    suspend fun markRoomRead(roomId: Long): SimpleResponse =
        http.post("/api/v1/chat/rooms/$roomId/read").body()
    suspend fun getContacts(): ApiResponse<ContactsBundleVO> =
        http.get("/api/v1/chat/contacts").body()
    suspend fun getMyGroups(): ApiResponse<List<ChatGroupSummaryVO>> =
        http.get("/api/v1/chat/my-groups").body()

    // ─── Announcement ─────────────────────────────────────────────────
    suspend fun getAnnouncements(page: Int = 1, size: Int = 20): ApiResponse<PageResult<AnnouncementVO>> =
        http.get("/api/v1/announcement/list") {
            parameter("page", page); parameter("size", size)
        }.body()
    suspend fun getAnnouncementUnreadCount(): ApiResponse<AnnouncementUnreadCountVO> =
        http.get("/api/v1/announcement/unread-count").body()
    suspend fun markAnnouncementRead(id: Long): SimpleResponse =
        http.post("/api/v1/announcement/$id/read").body()
    suspend fun getNotifications(page: Int = 1, size: Int = 20): ApiResponse<List<SiteNotificationVO>> =
        http.get("/api/v1/notification/list") {
            parameter("page", page); parameter("size", size)
        }.body()

    // ─── Agent ────────────────────────────────────────────────────────
    suspend fun getAgentInfo(): ApiResponse<AgentInfoVO> = http.get("/api/v1/agent/me").body()
    suspend fun getAgentSelfRebateRates(): ApiResponse<List<AgentSelfRebateRateVO>> =
        http.get("/api/v1/agent/self-rebate-rates").body()
    suspend fun getAgentReferrals(page: Int = 1, size: Int = 20): ApiResponse<PageResult<AgentReferralVO>> =
        http.get("/api/v1/agent/referrals") { parameter("page", page); parameter("size", size) }.body()
    suspend fun registerDownline(req: RegisterDownlineRequest): SimpleResponse =
        http.post("/api/v1/agent/register-downline") {
            contentType(ContentType.Application.Json); setBody(req)
        }.body()
    suspend fun listInviteLinks(): ApiResponse<List<InviteLinkVO>> =
        http.get("/api/v1/agent/invite-links").body()
    suspend fun getTeamStats(startDate: String? = null, endDate: String? = null): ApiResponse<TeamStatsVO> =
        http.get("/api/v1/agent/team/stats") {
            parameter("startDate", startDate); parameter("endDate", endDate)
        }.body()
    suspend fun getTeamMembers(
        username: String? = null, type: Int? = null, layer: Int? = null,
        page: Int = 1, pageSize: Int = 20,
    ): ApiResponse<TeamMemberPageVO> =
        http.get("/api/v1/agent/team/members") {
            parameter("username", username); parameter("type", type); parameter("layer", layer)
            parameter("page", page); parameter("pageSize", pageSize)
        }.body()
    suspend fun getTeamGameRecords(
        startDate: String? = null, endDate: String? = null, username: String? = null,
        merchantCode: String? = null, page: Int = 1, size: Int = 20,
    ): ApiResponse<PageResult<TeamGameRecordVO>> =
        http.get("/api/v1/agent/team/game-records") {
            parameter("startDate", startDate); parameter("endDate", endDate)
            parameter("username", username); parameter("merchantCode", merchantCode)
            parameter("page", page); parameter("size", size)
        }.body()
    suspend fun getTeamProfitReport(
        startDate: String? = null, endDate: String? = null, page: Int = 1, size: Int = 20,
    ): ApiResponse<PageResult<TeamProfitVO>> =
        http.get("/api/v1/agent/team/profit-report") {
            parameter("startDate", startDate); parameter("endDate", endDate)
            parameter("page", page); parameter("size", size)
        }.body()
    suspend fun getTeamTransactions(
        startDate: String? = null, endDate: String? = null, type: Int? = null,
        page: Int = 1, size: Int = 20,
    ): ApiResponse<PageResult<TeamTransactionVO>> =
        http.get("/api/v1/agent/team/transactions") {
            parameter("startDate", startDate); parameter("endDate", endDate)
            parameter("type", type); parameter("page", page); parameter("size", size)
        }.body()

    // ─── Payment ──────────────────────────────────────────────────────
    suspend fun getPaymentChannels(direction: String): ApiResponse<List<com.kzc.mimic.model.response.payment.PaymentChannelVO>> =
        http.get("/api/v1/payment/channels") { parameter("direction", direction) }.body()

    // ─── Config ───────────────────────────────────────────────────────
    suspend fun getPublicConfig(): ApiResponse<PublicConfigVO> =
        http.get("/api/v1/config/public").body()
}
