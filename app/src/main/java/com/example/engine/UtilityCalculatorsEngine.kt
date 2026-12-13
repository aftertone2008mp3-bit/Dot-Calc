package com.example.engine

import java.util.Calendar
import java.util.Locale
import kotlin.math.abs

data class GstBreakdown(
    val netAmount: Double,
    val gstAmount: Double,
    val cgstAmount: Double,
    val sgstAmount: Double,
    val totalAmount: Double
)

data class SimpleDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int    // 1..31
) {
    fun formatIso(): String = String.format(Locale.US, "%04d-%02d-%02d", year, month, day)

    fun dayOfWeekName(): String {
        val cal = toCalendar()
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> "MONDAY"
            Calendar.TUESDAY -> "TUESDAY"
            Calendar.WEDNESDAY -> "WEDNESDAY"
            Calendar.THURSDAY -> "THURSDAY"
            Calendar.FRIDAY -> "FRIDAY"
            Calendar.SATURDAY -> "SATURDAY"
            Calendar.SUNDAY -> "SUNDAY"
            else -> ""
        }
    }

    fun toCalendar(): Calendar {
        return Calendar.getInstance().apply {
            clear()
            set(year, month - 1, day, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }

    companion object {
        fun today(): SimpleDate {
            val cal = Calendar.getInstance()
            return SimpleDate(
                year = cal.get(Calendar.YEAR),
                month = cal.get(Calendar.MONTH) + 1,
                day = cal.get(Calendar.DAY_OF_MONTH)
            )
        }

        fun fromMillis(millis: Long): SimpleDate {
            val cal = Calendar.getInstance().apply { timeInMillis = millis }
            return SimpleDate(
                year = cal.get(Calendar.YEAR),
                month = cal.get(Calendar.MONTH) + 1,
                day = cal.get(Calendar.DAY_OF_MONTH)
            )
        }
    }
}

data class DateDifference(
    val totalDays: Long,
    val years: Int,
    val months: Int,
    val days: Int,
    val totalWeeks: Double,
    val totalHours: Long,
    val isNegative: Boolean
)

object UtilityCalculatorsEngine {

    // Percentage tools
    fun percentOf(percent: Double, total: Double): Double = (percent / 100.0) * total

    fun applyPercentChange(base: Double, percent: Double, isIncrease: Boolean): Double {
        val delta = (percent / 100.0) * base
        return if (isIncrease) base + delta else base - delta
    }

    fun percentChangeBetween(from: Double, to: Double): Double? {
        if (from == 0.0) return null
        return ((to - from) / abs(from)) * 100.0
    }

    fun whatPercentOf(part: Double, total: Double): Double? {
        if (total == 0.0) return null
        return (part / total) * 100.0
    }

    // GST tools
    fun calculateGst(amount: Double, gstRatePercent: Double, isInclusive: Boolean): GstBreakdown {
        val safeRate = gstRatePercent.coerceAtLeast(0.0)
        val safeAmount = amount.coerceAtLeast(0.0)
        val net: Double
        val gst: Double
        val total: Double

        if (isInclusive) {
            net = safeAmount / (1.0 + safeRate / 100.0)
            gst = safeAmount - net
            total = safeAmount
        } else {
            net = safeAmount
            gst = safeAmount * (safeRate / 100.0)
            total = safeAmount + gst
        }

        return GstBreakdown(
            netAmount = net,
            gstAmount = gst,
            cgstAmount = gst / 2.0,
            sgstAmount = gst / 2.0,
            totalAmount = total
        )
    }

    // Date tools (API 24+ safe Julian Day / Calendar arithmetic)
    private fun toJulianDay(d: SimpleDate): Long {
        val a = (14 - d.month) / 12
        val y = d.year + 4800 - a
        val m = d.month + 12 * a - 3
        return d.day.toLong() + (153L * m + 2L) / 5L + 365L * y + y / 4L - y / 100L + y / 400L - 32045L
    }

    private fun daysInMonth(year: Int, month: Int): Int {
        return when (month) {
            1, 3, 5, 7, 8, 10, 12 -> 31
            4, 6, 9, 11 -> 30
            2 -> if ((year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)) 29 else 28
            else -> 30
        }
    }

    fun dateDifference(start: SimpleDate, end: SimpleDate): DateDifference {
        val j1 = toJulianDay(start)
        val j2 = toJulianDay(end)
        val diffDays = abs(j2 - j1)
        val isNegative = j2 < j1

        val earlier = if (j1 <= j2) start else end
        val later = if (j1 <= j2) end else start

        var years = later.year - earlier.year
        var months = later.month - earlier.month
        var days = later.day - earlier.day

        if (days < 0) {
            months -= 1
            val prevMonth = if (later.month == 1) 12 else later.month - 1
            val prevYear = if (later.month == 1) later.year - 1 else later.year
            days += daysInMonth(prevYear, prevMonth)
        }
        if (months < 0) {
            years -= 1
            months += 12
        }

        return DateDifference(
            totalDays = diffDays,
            years = years,
            months = months,
            days = days,
            totalWeeks = diffDays / 7.0,
            totalHours = diffDays * 24L,
            isNegative = isNegative
        )
    }

    fun addDays(start: SimpleDate, daysToAdd: Int): SimpleDate {
        val cal = start.toCalendar()
        cal.add(Calendar.DAY_OF_MONTH, daysToAdd)
        return SimpleDate(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH)
        )
    }
}
