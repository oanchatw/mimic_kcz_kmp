package com.kzc.mimic.pages.lobby.widgets

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kzc.mimic.env.Env
import com.kzc.mimic.i18n.tr
import com.kzc.mimic.repository.Repo
import com.kzc.mimic.resources.Res
import com.kzc.mimic.resources.lobby_icon_lobby_gold
import com.kzc.mimic.resources.lobby_icon_lobby_withdraw
import com.kzc.mimic.resources.lobby_icon_personal_default_avator
import com.kzc.mimic.resources.lobby_img_personal_avator_bg
import com.kzc.mimic.resources.lobby_img_personal_info_bg
import com.kzc.mimic.resources.lobby_img_personal_info_not_login_bg
import com.kzc.mimic.theme.AppFonts
import com.kzc.mimic.theme.StaticColors
import org.jetbrains.compose.resources.painterResource
import org.koin.mp.KoinPlatform.getKoin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * 對應 Flutter `LobbyMemberInfo` — 左下會員資訊區。
 * 290×85 整塊；訪客顯示 Login 牌匾 + 預設頭像 + 提款鈕；登入顯示頭像 + 帳號 +
 * 刷新 + 元寶 + 餘額框 + 提款鈕。
 */
@Composable
fun LobbyMemberInfo(
    onClick: () -> Unit,
    onWithdraw: () -> Unit,
) {
    val repo = remember { getKoin().get<Repo>() }
    val isLogin by repo.isLogin.collectAsState()
    val member by repo.member.collectAsState()
    val wallet by repo.wallet.collectAsState()

    Box(
        modifier = Modifier
            .size(290.dp, 85.dp)
            .clickable(onClick = onClick),
    ) {
        // 頭像（固定左下）
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .size(90.dp, 85.dp),
        ) {
            Image(
                painter = painterResource(Res.drawable.lobby_img_personal_avator_bg),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
            )
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(54.dp)
                    .background(StaticColors.bgDarkest, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(Res.drawable.lobby_icon_personal_default_avator),
                    contentDescription = null,
                    modifier = Modifier.size(50.dp),
                    contentScale = ContentScale.Fit,
                )
            }
        }

        // 中段 / 提款鈕（按登入態切換）。
        if (isLogin) {
            LoggedInBlock(
                username = member?.username ?: "",
                balance = wallet?.balance ?: 0.0,
                onRefresh = {
                    CoroutineScope(Dispatchers.Default).launch { repo.loadWallet() }
                },
            )
        } else {
            NotLoggedInBlock()
        }

        // 提款鈕（固定右側 — 41×45）
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(41.dp, 45.dp)
                .clickable(onClick = onWithdraw),
        ) {
            Image(
                painter = painterResource(Res.drawable.lobby_icon_lobby_withdraw),
                contentDescription = "Withdraw",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
            )
        }
    }
}

@Composable
private fun NotLoggedInBlock() {
    Box(
        modifier = Modifier
            .padding(start = 36.dp, bottom = 18.dp)
            .size(151.dp, 36.dp),
    ) {
        Image(
            painter = painterResource(Res.drawable.lobby_img_personal_info_not_login_bg),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds,
        )
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "Login".tr(),
                style = TextStyle(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.W800,
                    color = StaticColors.parchment,
                    fontFamily = AppFonts.montserrat(),
                ),
            )
        }
    }
}

@Composable
private fun LoggedInBlock(
    username: String,
    balance: Double,
    onRefresh: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize().padding(start = 60.dp)) {
        // 帳號 + 刷新
        Row(
            modifier = Modifier.padding(top = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = username,
                style = TextStyle(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.W800,
                    color = StaticColors.goldText,
                    fontFamily = AppFonts.montserrat(),
                ),
            )
            Spacer(Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = "Refresh",
                tint = StaticColors.gold,
                modifier = Modifier
                    .size(16.dp)
                    .clickable(onClick = onRefresh),
            )
        }
        // 餘額框（_kInfoBg）
        Box(
            modifier = Modifier
                .padding(top = 44.dp)
                .size(131.dp, 19.dp),
        ) {
            Image(
                painter = painterResource(Res.drawable.lobby_img_personal_info_bg),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds,
            )
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    painter = painterResource(Res.drawable.lobby_icon_lobby_gold),
                    contentDescription = null,
                    modifier = Modifier.size(23.dp, 17.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "${Env.CURRENCY_SYMBOL}${balance.formatMoney()}",
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.W800,
                        color = StaticColors.goldText,
                        fontFamily = AppFonts.montserrat(),
                    ),
                )
            }
        }
    }
}

private fun Double.formatMoney(): String {
    val cents = (this * 100).toLong()
    val whole = cents / 100
    val frac = cents % 100
    val wholeStr = whole.toString().reversed().chunked(3).joinToString(",").reversed()
    val fracStr = frac.toString().padStart(2, '0')
    return "$wholeStr.$fracStr"
}
