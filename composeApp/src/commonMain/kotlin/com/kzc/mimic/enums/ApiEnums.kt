package com.kzc.mimic.enums

/**
 * 對應 Flutter `lib/enum/api_enums.dart` + 各 `*_status.dart`。
 *
 * **wire-format**：每個 enum 攜帶 `code`（int 或 String）+ `label`（英文 i18n key）。
 * `fromCode(...)` 提供容錯解析（未知值落到 `unknown` / 第一個值），避免 backend
 * 新增碼炸前端。
 */

// ─── Auth / Member / KYC ─────────────────────────────────────────────

enum class AccountType(val code: Int, val label: String) {
    member(1, "Member"),
    agent(2, "Agent");

    companion object {
        fun fromCode(code: Int?): AccountType = when (code) {
            1 -> member
            2 -> agent
            else -> member
        }
    }
}

enum class MemberStatus(val code: Int, val label: String) {
    unknown(0, "Unknown"),
    normal(1, "Enabled"),
    disabled(2, "Disabled");

    val isEnabled: Boolean get() = this == normal

    companion object {
        fun fromCode(code: Int?): MemberStatus = when (code) {
            1 -> normal
            2 -> disabled
            else -> unknown
        }
    }
}

enum class KycStatus(val code: Int, val label: String) {
    unverified(0, "Unverified"),
    pending(1, "Pending"),
    approved(2, "Approved"),
    rejected(3, "Rejected");

    companion object {
        fun fromCode(code: Int?): KycStatus = when (code) {
            0 -> unverified
            1 -> pending
            2 -> approved
            3 -> rejected
            else -> unverified
        }
    }
}

// ─── Wallet TX ───────────────────────────────────────────────────────

/** 對應 Flutter `tx_type.dart` — 會員端錢包 ledger。 */
enum class TxType(val code: Int, val label: String) {
    unknown(0, "Unknown"),
    deposit(1, "Deposit"),
    withdraw(2, "Withdraw"),
    gameTransferIn(3, "Game Transfer In"),
    gameTransferOut(4, "Game Transfer Out"),
    activityBonus(5, "Activity Bonus");

    val isCredit: Boolean
        get() = this == deposit || this == gameTransferIn || this == activityBonus

    companion object {
        fun fromCode(code: Int?): TxType = when (code) {
            1 -> deposit
            2 -> withdraw
            3 -> gameTransferIn
            4 -> gameTransferOut
            5 -> activityBonus
            else -> unknown
        }
    }
}

/** 對應 Flutter `api_enums.dart` TeamTxType（廣於 TxType）。 */
enum class TeamTxType(val code: Int, val label: String) {
    unknown(0, "Unknown"),
    deposit(1, "Deposit"),
    withdraw(2, "Withdraw"),
    gameTransferIn(3, "Game Transfer In"),
    gameTransferOut(4, "Game Transfer Out"),
    activityBonus(5, "Activity Bonus"),
    agentCommission(6, "Agent Commission"),
    adminCredit(7, "Admin Credit"),
    adminDebit(8, "Admin Debit"),
    withdrawConfirmed(9, "Withdraw Confirmed"),
    withdrawRefund(10, "Withdraw Refund"),
    betPlaced(11, "Bet Placed"),
    betPayout(12, "Bet Payout"),
    betVoid(13, "Bet Void");

    val isCredit: Boolean
        get() = this == deposit || this == gameTransferIn || this == activityBonus ||
            this == agentCommission || this == adminCredit ||
            this == withdrawRefund || this == betPayout

    companion object {
        fun fromCode(code: Int?): TeamTxType = when (code) {
            1 -> deposit
            2 -> withdraw
            3 -> gameTransferIn
            4 -> gameTransferOut
            5 -> activityBonus
            6 -> agentCommission
            7 -> adminCredit
            8 -> adminDebit
            9 -> withdrawConfirmed
            10 -> withdrawRefund
            11 -> betPlaced
            12 -> betPayout
            13 -> betVoid
            else -> unknown
        }
    }
}

// ─── Deposit / Withdraw Status ──────────────────────────────────────

enum class DepositStatus(val code: Int, val label: String) {
    unknown(0, "Unknown"),
    pending(1, "Pending"),
    succeeded(2, "Succeeded"),
    failed(3, "Failed"),
    timeout(4, "Timeout"),
    cancelled(5, "Cancelled");

    val isTerminal: Boolean
        get() = this == succeeded || this == failed || this == timeout || this == cancelled

    companion object {
        fun fromCode(code: Int?): DepositStatus = when (code) {
            1 -> pending
            2 -> succeeded
            3 -> failed
            4 -> timeout
            5 -> cancelled
            else -> unknown
        }
    }
}

enum class WithdrawStatus(val code: Int, val label: String) {
    unknown(0, "Unknown"),
    pendingAudit(1, "Pending Audit"),
    audited(2, "Audited"),
    paying(3, "Paying"),
    succeeded(4, "Succeeded"),
    failed(5, "Failed"),
    rejected(6, "Rejected");

    val isTerminal: Boolean
        get() = this == succeeded || this == failed || this == rejected

    companion object {
        fun fromCode(code: Int?): WithdrawStatus = when (code) {
            1 -> pendingAudit
            2 -> audited
            3 -> paying
            4 -> succeeded
            5 -> failed
            6 -> rejected
            else -> unknown
        }
    }
}

// ─── Agent invite link ───────────────────────────────────────────────

enum class InviteLinkStatus(val code: Int, val label: String) {
    disabled(0, "Disabled"),
    enabled(1, "Enabled");

    companion object {
        fun fromCode(code: Int?): InviteLinkStatus = if (code == 1) enabled else disabled
    }
}

// ─── Commission ──────────────────────────────────────────────────────

enum class CommissionStatus(val code: Int, val label: String) {
    pending(0, "Pending"),
    settled(1, "Settled"),
    belowThreshold(2, "Below Threshold");

    companion object {
        fun fromCode(code: Int?): CommissionStatus = when (code) {
            0 -> pending
            1 -> settled
            2 -> belowThreshold
            else -> pending
        }
    }
}

enum class CommissionPeriodType(val code: Int, val label: String) {
    daily(1, "Daily"),
    monthly(2, "Monthly");

    companion object {
        fun fromCode(code: Int?): CommissionPeriodType =
            if (code == 2) monthly else daily
    }
}

// ─── Game ────────────────────────────────────────────────────────────

enum class GameListStatus(val code: Int, val label: String) {
    unknown(0, "Unknown"),
    active(1, "Active"),
    delisted(2, "Delisted"),
    maintenance(3, "Maintenance");

    val isPlayable: Boolean get() = this == active

    companion object {
        fun fromCode(code: Int?): GameListStatus = when (code) {
            1 -> active
            2 -> delisted
            3 -> maintenance
            else -> unknown
        }
    }
}

enum class GameDevice(val code: String) {
    desktop("DESKTOP"),
    mobile("MOBILE"),
}

enum class GameTransferProcessStatus(val code: String) {
    processing("PROCESSING"),
    succeeded("SUCCESS"),
    failed("FAILED"),
    unknown("UNKNOWN");

    companion object {
        fun fromCode(code: String?): GameTransferProcessStatus = when (code) {
            "PROCESSING" -> processing
            "SUCCESS" -> succeeded
            "FAILED" -> failed
            else -> unknown
        }
    }
}

// ─── Promotion / Payment (string code) ───────────────────────────────

enum class PromotionFilter(val code: String) {
    all("all"), active("active"), upcoming("upcoming"), ended("ended"),
}

enum class PaymentDirection(val code: String) {
    deposit("deposit"), withdraw("withdraw"),
}

enum class PaymentChannelForm(val code: String) {
    bound("A"), adhoc("B");
    companion object {
        fun fromCode(code: String?): PaymentChannelForm =
            if (code == "A") bound else adhoc
    }
}

enum class PaymentMethodStatus(val code: String) {
    on("on"), maintain("maintain");
    val isAvailable: Boolean get() = this == on
    companion object {
        fun fromCode(code: String?): PaymentMethodStatus =
            if (code == "maintain") maintain else on
    }
}

enum class FeeType(val code: String) {
    fixed("fixed"), percent("percent");
    companion object {
        fun fromCode(code: String?): FeeType = if (code == "percent") percent else fixed
    }
}
