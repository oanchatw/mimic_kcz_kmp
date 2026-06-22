package com.kzc.mimic.widgets.date_range

import kotlinx.datetime.Clock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.minus
import kotlinx.datetime.toLocalDateTime

/** 對應 Flutter `DateRangePreset` — 8 個預設 + 自訂。 */
enum class DateRangePreset(val label: String) {
    today("Today"),
    yesterday("Yesterday"),
    thisWeek("This Week"),
    lastWeek("Last Week"),
    thisMonth("This Month"),
    lastMonth("Last Month"),
    last30Days("Last 30 Days"),
    last90Days("Last 90 Days"),
    custom("Custom"),
}

/** 半開區間 `[start, endInclusive]`。`start` 含時分秒 00:00:00；`end` 含 23:59:59。 */
data class DateRange(val start: LocalDate, val endInclusive: LocalDate) {
    val startYMd: String get() = "${start.year}-${pad(start.monthNumber)}-${pad(start.dayOfMonth)}"
    val endYMd: String get() =
        "${endInclusive.year}-${pad(endInclusive.monthNumber)}-${pad(endInclusive.dayOfMonth)}"

    /** `YYYY-MM-DD 00:00:00` — 對應 Flutter `range.startYMdHms`。 */
    val startYMdHms: String get() = "$startYMd 00:00:00"

    /** `YYYY-MM-DD 23:59:59` — 對應 Flutter `range.endYMdHms`。 */
    val endYMdHms: String get() = "$endYMd 23:59:59"

    val display: String get() = "$startYMdHms ~ $endYMdHms"
}

private fun pad(n: Int): String = if (n < 10) "0$n" else n.toString()

private fun today(): LocalDate =
    Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date

/** 對應 Flutter `DateRangePreset.rangeFor(now)`。 */
fun DateRangePreset.rangeFor(today: LocalDate = today()): DateRange = when (this) {
    DateRangePreset.today -> DateRange(today, today)
    DateRangePreset.yesterday -> {
        val y = today.minus(1, DateTimeUnit.DAY)
        DateRange(y, y)
    }
    DateRangePreset.thisWeek -> DateRange(weekStart(today), today)
    DateRangePreset.lastWeek -> {
        val start = weekStart(today).minus(7, DateTimeUnit.DAY)
        val end = start.plusDays(6)
        DateRange(start, end)
    }
    DateRangePreset.thisMonth -> {
        val start = LocalDate(today.year, today.monthNumber, 1)
        DateRange(start, today)
    }
    DateRangePreset.lastMonth -> {
        val lm = if (today.monthNumber == 1) {
            LocalDate(today.year - 1, 12, 1)
        } else {
            LocalDate(today.year, today.monthNumber - 1, 1)
        }
        val end = endOfMonth(lm)
        DateRange(lm, end)
    }
    DateRangePreset.last30Days -> DateRange(today.minus(30, DateTimeUnit.DAY), today)
    DateRangePreset.last90Days -> DateRange(today.minus(90, DateTimeUnit.DAY), today)
    DateRangePreset.custom -> DateRange(today, today) // 預設先給 today，UI 端覆寫
}

private fun weekStart(d: LocalDate): LocalDate {
    // Monday 當 week start（對齊原 Flutter 設計）
    val daysFromMon = ((d.dayOfWeek.isoDayNumber + 6) % 7)
    return d.minus(daysFromMon, DateTimeUnit.DAY)
}

private fun LocalDate.plusDays(n: Int): LocalDate {
    val instant = atStartOfDayIn(TimeZone.UTC)
    return instant
        .plus(kotlin.time.Duration.parse("${n}d"))
        .toLocalDateTime(TimeZone.UTC).date
}

private fun endOfMonth(start: LocalDate): LocalDate {
    val next = if (start.monthNumber == 12) {
        LocalDate(start.year + 1, 1, 1)
    } else {
        LocalDate(start.year, start.monthNumber + 1, 1)
    }
    return next.minus(1, DateTimeUnit.DAY)
}

private val DayOfWeek.isoDayNumber: Int get() = isoDayNumber()
private fun DayOfWeek.isoDayNumber(): Int = when (this) {
    DayOfWeek.MONDAY -> 1; DayOfWeek.TUESDAY -> 2; DayOfWeek.WEDNESDAY -> 3
    DayOfWeek.THURSDAY -> 4; DayOfWeek.FRIDAY -> 5; DayOfWeek.SATURDAY -> 6
    DayOfWeek.SUNDAY -> 7
    else -> 1
}

/**
 * 對應 Flutter `DateRangeFilter` — panel-side state holder。
 *
 * 用法：
 * ```
 * val filter = remember { DateRangeFilter() }
 * filter.preset / filter.effectiveRange / filter.selectPreset(p) / filter.setCustom(r)
 * ```
 */
class DateRangeFilter(
    initialPreset: DateRangePreset = DateRangePreset.today,
) {
    var preset: DateRangePreset = initialPreset
        private set
    var customRange: DateRange? = null
        private set

    val effectiveRange: DateRange
        get() = if (preset == DateRangePreset.custom) {
            customRange ?: DateRangePreset.today.rangeFor()
        } else {
            preset.rangeFor()
        }

    fun selectPreset(p: DateRangePreset) {
        preset = p
        if (p != DateRangePreset.custom) customRange = null
    }

    fun setCustom(r: DateRange) {
        preset = DateRangePreset.custom
        customRange = r
    }
}
