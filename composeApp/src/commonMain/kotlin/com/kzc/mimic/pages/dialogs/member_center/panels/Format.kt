package com.kzc.mimic.pages.dialogs.member_center.panels

import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/** `YYYY-MM-DD HH:mm`，null / 0 → `"-"`。 */
fun formatTime(ms: Long?): String {
    if (ms == null || ms == 0L) return "-"
    val dt = Instant.fromEpochMilliseconds(ms).toLocalDateTime(TimeZone.currentSystemDefault())
    return "${dt.year}-${pad(dt.monthNumber)}-${pad(dt.dayOfMonth)} ${pad(dt.hour)}:${pad(dt.minute)}"
}

internal fun pad(n: Int): String = if (n < 10) "0$n" else n.toString()

/** 帶千分位 + 小數兩位，null → `"-"`。 */
fun formatMoney(d: Double?): String {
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
