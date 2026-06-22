package com.kzc.mimic.pages.dialogs.member_center

import com.kzc.mimic.resources.Res
import com.kzc.mimic.resources.member_center_icon_mc_account
import com.kzc.mimic.resources.member_center_icon_mc_account_record
import com.kzc.mimic.resources.member_center_icon_mc_betting_record
import com.kzc.mimic.resources.member_center_icon_mc_deposit
import com.kzc.mimic.resources.member_center_icon_mc_profit
import com.kzc.mimic.resources.member_center_icon_mc_withdraw
import org.jetbrains.compose.resources.DrawableResource

/** 對應 Flutter `MemberCenterTab` enum。English label = i18n key。 */
enum class MemberCenterTab(val label: String, val assetIcon: DrawableResource) {
    myAccount("My Account", Res.drawable.member_center_icon_mc_account),
    deposit("Deposit", Res.drawable.member_center_icon_mc_deposit),
    withdrawal("Withdrawal", Res.drawable.member_center_icon_mc_withdraw),
    betRecords("Bet Records", Res.drawable.member_center_icon_mc_betting_record),
    accountRecords("Account Log", Res.drawable.member_center_icon_mc_account_record),
    profitLoss("P/L", Res.drawable.member_center_icon_mc_profit),
}

enum class AccountRecordTab(val label: String) {
    transactions("Transaction Records"),
    deposits("Deposit Records"),
    withdrawals("Withdrawal Records"),
}
