package com.kzc.mimic.pages.dialogs.member_center.panels

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.datetime.toLocalDateTime
import com.kzc.mimic.model.response.game.BetRecordVO
import com.kzc.mimic.pages.dialogs.member_center.memberCenterCtrl
import com.kzc.mimic.theme.AppFonts
import com.kzc.mimic.theme.StaticColors
import com.kzc.mimic.widgets.BtnType
import com.kzc.mimic.widgets.CButton
import com.kzc.mimic.widgets.MemberSectionTitle
import com.kzc.mimic.widgets.date_range.DateRangeDisplay
import com.kzc.mimic.widgets.date_range.DateRangeDropdown
import com.kzc.mimic.widgets.date_range.DateRangeFilter
import com.kzc.mimic.widgets.date_range.DateRangePreset
import com.kzc.mimic.widgets.page_list.CStreamPageListView

/**
 * 對應 Flutter `BetRecordsPanel` — 日期區間 + 廠商 filter + 分頁表。
 * 真實串到 `KzcClient.getBetRecords` 透過 ctrl 暴露的 fetcher StateFlow。
 */
@Composable
fun BetRecordsPanel(modifier: Modifier = Modifier) {
    val ctrl = remember { memberCenterCtrl() }
    val filter = remember { DateRangeFilter(initialPreset = DateRangePreset.last30Days) }
    var presetTick by remember { androidx.compose.runtime.mutableStateOf(0) }

    // 第一次掛載 → 套預設 filter 觸發抓資料
    LaunchedEffect(Unit) {
        ctrl.applyBetRecordsFilter(
            startDate = filter.effectiveRange.startYMdHms,
            endDate = filter.effectiveRange.endYMdHms,
        )
    }

    Column(
        modifier = modifier.fillMaxSize().padding(end = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        MemberSectionTitle("Bet Records")
        // Filter row：日期 preset + 區間顯示 + Search
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DateRangeDropdown(
                value = filter.preset,
                onChanged = { p ->
                    filter.selectPreset(p)
                    presetTick++
                },
            )
            Spacer(Modifier.width(8.dp))
            DateRangeDisplay(range = filter.effectiveRange, onTap = { /* TODO custom picker */ })
            Spacer(Modifier.weight(1f))
            CButton(
                text = "Search",
                onClick = {
                    ctrl.applyBetRecordsFilter(
                        startDate = filter.effectiveRange.startYMdHms,
                        endDate = filter.effectiveRange.endYMdHms,
                    )
                },
                type = BtnType.action,
                width = 100,
                height = 36,
            )
        }
        // 表頭
        BetTableHeader()
        Spacer(Modifier.height(2.dp))
        // 表內容
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            CStreamPageListView(
                apiStream = ctrl.betRecordsApiStream,
                itemBuilder = { _, item -> BetRow(item) },
                emptyHint = "No bet records",
            )
        }
    }
}

@Composable
private fun BetTableHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(StaticColors.panel, RoundedCornerShape(6.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HeaderCell("Time", weight = 2f)
        HeaderCell("Game", weight = 2f)
        HeaderCell("Merchant", weight = 1.5f)
        HeaderCell("Bet", weight = 1f, alignEnd = true)
        HeaderCell("Win", weight = 1f, alignEnd = true)
        HeaderCell("Net", weight = 1f, alignEnd = true)
    }
}

@Composable
private fun BetRow(record: BetRecordVO) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(StaticColors.panelMaroonDark, RoundedCornerShape(6.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BodyCell(formatTime(record.createdAt), weight = 2f)
        BodyCell(record.gameName.orEmpty(), weight = 2f)
        BodyCell(record.merchantCode.orEmpty(), weight = 1.5f)
        BodyCell(formatMoney(record.betAmount), weight = 1f, alignEnd = true)
        BodyCell(formatMoney(record.winAmount), weight = 1f, alignEnd = true)
        BodyCell(
            formatMoney(record.netProfit),
            weight = 1f,
            alignEnd = true,
            color = (record.netProfit ?: 0.0).let {
                if (it >= 0) StaticColors.greenLight else StaticColors.redAccent
            },
        )
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.HeaderCell(
    label: String,
    weight: Float,
    alignEnd: Boolean = false,
) {
    Text(
        text = label,
        modifier = Modifier.weight(weight),
        textAlign = if (alignEnd) androidx.compose.ui.text.style.TextAlign.End
                    else androidx.compose.ui.text.style.TextAlign.Start,
        style = TextStyle(
            fontSize = 11.sp,
            fontWeight = FontWeight.W700,
            color = StaticColors.goldText,
            fontFamily = AppFonts.montserrat(),
        ),
    )
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.BodyCell(
    label: String,
    weight: Float,
    alignEnd: Boolean = false,
    color: androidx.compose.ui.graphics.Color = StaticColors.parchment,
) {
    Text(
        text = label,
        modifier = Modifier.weight(weight),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = if (alignEnd) androidx.compose.ui.text.style.TextAlign.End
                    else androidx.compose.ui.text.style.TextAlign.Start,
        style = TextStyle(
            fontSize = 11.sp,
            color = color,
            fontFamily = AppFonts.montserrat(),
        ),
    )
}

private fun formatTime(ms: Long?): String {
    if (ms == null || ms == 0L) return "-"
    val dt = kotlinx.datetime.Instant.fromEpochMilliseconds(ms)
        .toLocalDateTime(kotlinx.datetime.TimeZone.UTC)
    return "${dt.year}-${pad(dt.monthNumber)}-${pad(dt.dayOfMonth)} " +
        "${pad(dt.hour)}:${pad(dt.minute)}"
}
private fun pad(n: Int): String = if (n < 10) "0$n" else n.toString()

private fun formatMoney(d: Double?): String {
    val v = d ?: return "-"
    val cents = (v * 100).toLong()
    val sign = if (cents < 0) "-" else ""
    val abs = if (cents < 0) -cents else cents
    val whole = abs / 100
    val frac = abs % 100
    val wholeStr = whole.toString().reversed().chunked(3).joinToString(",").reversed()
    val fracStr = frac.toString().padStart(2, '0')
    return "$sign$wholeStr.$fracStr"
}
