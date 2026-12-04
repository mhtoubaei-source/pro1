package com.example.util

import java.util.Calendar
import java.util.TimeZone

data class PersianDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int,   // 1..31
    val dayOfWeek: Int, // 0 = Shanbeh (Sat) .. 6 = Jomeh (Fri)
    val epochDay: Long,
) {
    val monthName: String get() = JalaliCalendar.monthName(month)
    val weekdayName: String get() = JalaliCalendar.weekdayName(dayOfWeek)
    val shortWeekdayName: String get() = JalaliCalendar.shortWeekdayName(dayOfWeek)

    fun formatFull(): String =
        "$weekdayName ${JalaliCalendar.toPersianDigits(day)} $monthName ${JalaliCalendar.toPersianDigits(year)}"

    fun formatShort(): String =
        "${JalaliCalendar.toPersianDigits(day)} $monthName"

    fun formatNumeric(): String =
        "${JalaliCalendar.toPersianDigits(year)}/${JalaliCalendar.toPersianDigits(month.toString().padStart(2, '0'))}/${JalaliCalendar.toPersianDigits(day.toString().padStart(2, '0'))}"
}

object JalaliCalendar {

    private val MONTH_NAMES = listOf(
        "فروردین", "اردیبهشت", "خرداد",
        "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر",
        "دی", "بهمن", "اسفند"
    )

    val WEEKDAY_NAMES = listOf(
        "شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه"
    )

    val SHORT_WEEKDAY_NAMES = listOf(
        "ش", "ی", "د", "س", "چ", "پ", "ج"
    )

    fun monthName(month: Int): String = MONTH_NAMES.getOrElse(month - 1) { "" }
    fun weekdayName(dayOfWeek: Int): String = WEEKDAY_NAMES.getOrElse(dayOfWeek) { "" }
    fun shortWeekdayName(dayOfWeek: Int): String = SHORT_WEEKDAY_NAMES.getOrElse(dayOfWeek) { "" }

    fun toPersianDigits(input: Int): String = toPersianDigits(input.toString())
    fun toPersianDigits(input: Long): String = toPersianDigits(input.toString())

    fun toPersianDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            sb.append(
                when (ch) {
                    in '0'..'9' -> ('۰'.code + (ch.code - '0'.code)).toChar()
                    else -> ch
                }
            )
        }
        return sb.toString()
    }

    fun formatDurationFa(totalSeconds: Long): String {
        val safeSeconds = totalSeconds.coerceAtLeast(0L)
        val totalMinutes = safeSeconds / 60L
        val hours = totalMinutes / 60L
        val minutes = totalMinutes % 60L
        return when {
            hours > 0 && minutes > 0 -> "${toPersianDigits(hours)} ساعت و ${toPersianDigits(minutes)} دقیقه"
            hours > 0 -> "${toPersianDigits(hours)} ساعت"
            totalMinutes > 0 -> "${toPersianDigits(minutes)} دقیقه"
            safeSeconds > 0 -> "${toPersianDigits(safeSeconds)} ثانیه"
            else -> "۰ دقیقه"
        }
    }

    fun formatMinutesFa(totalMinutes: Int): String {
        val safe = totalMinutes.coerceAtLeast(0)
        val h = safe / 60
        val m = safe % 60
        return when {
            h > 0 && m > 0 -> "${toPersianDigits(h)} س و ${toPersianDigits(m)} د"
            h > 0 -> "${toPersianDigits(h)} ساعت"
            else -> "${toPersianDigits(m)} دقیقه"
        }
    }

    fun formatShortHoursFa(totalMinutes: Int): String {
        val hours = totalMinutes / 60.0
        val formatted = if (hours >= 10.0 || hours == 0.0) {
            String.format(java.util.Locale.US, "%.0f", hours)
        } else {
            String.format(java.util.Locale.US, "%.1f", hours).removeSuffix(".0")
        }
        return "${toPersianDigits(formatted)} س"
    }

    fun formatClockTimer(totalSeconds: Long): String {
        val safe = totalSeconds.coerceAtLeast(0L)
        val h = safe / 3600L
        val m = (safe % 3600L) / 60L
        val s = safe % 60L
        val raw = if (h > 0) {
            String.format(java.util.Locale.US, "%02d:%02d:%02d", h, m, s)
        } else {
            String.format(java.util.Locale.US, "%02d:%02d", m, s)
        }
        return toPersianDigits(raw)
    }

    fun formatPrecisionClock(totalSeconds: Long): String {
        val safe = totalSeconds.coerceAtLeast(0L)
        val h = safe / 3600L
        val m = (safe % 3600L) / 60L
        val s = safe % 60L
        return toPersianDigits(String.format(java.util.Locale.US, "%02d:%02d:%02d", h, m, s))
    }

    fun formatSignedMinutesFa(varianceMinutes: Int): String {
        val absMinutes = kotlin.math.abs(varianceMinutes)
        val base = formatMinutesFa(absMinutes)
        return when {
            varianceMinutes > 0 -> "+$base"
            varianceMinutes < 0 -> "−$base"
            else -> "۰ دقیقه"
        }
    }

    fun formatTimeOfDay(minuteOfDay: Int): String {
        val clamped = minuteOfDay.coerceIn(0, 1439)
        val h = clamped / 60
        val m = clamped % 60
        return toPersianDigits(String.format(java.util.Locale.US, "%02d:%02d", h, m))
    }

    fun todayEpochDay(): Long = epochDayFromMillis(System.currentTimeMillis())

    fun epochDayFromMillis(millis: Long): Long {
        val cal = Calendar.getInstance(TimeZone.getDefault())
        cal.timeInMillis = millis
        return gregorianToEpochDay(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun minuteOfDayFromMillis(millis: Long): Int {
        val cal = Calendar.getInstance(TimeZone.getDefault())
        cal.timeInMillis = millis
        return cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    }

    fun dayOfWeekFromEpochDay(epochDay: Long): Int =
        (((epochDay + 5L) % 7L + 7L) % 7L).toInt()

    fun fromEpochDay(epochDay: Long): PersianDate {
        val (gy, gm, gd) = epochDayToGregorian(epochDay)
        val (jy, jm, jd) = gregorianToJalali(gy, gm, gd)
        return PersianDate(
            year = jy,
            month = jm,
            day = jd,
            dayOfWeek = dayOfWeekFromEpochDay(epochDay),
            epochDay = epochDay,
        )
    }

    fun toEpochDay(jy: Int, jm: Int, jd: Int): Long {
        val (gy, gm, gd) = jalaliToGregorian(jy, jm, jd)
        return gregorianToEpochDay(gy, gm, gd)
    }

    fun startOfWeekEpochDay(epochDay: Long): Long =
        epochDay - dayOfWeekFromEpochDay(epochDay)

    fun isJalaliLeapYear(jy: Int): Boolean {
        val breaks = intArrayOf(
            -61, 9, 38, 199, 426, 686, 756, 818, 1111, 1181, 1210,
            1635, 2060, 2097, 2192, 2262, 2324, 2394, 2456, 3178
        )
        var bl = breaks.size
        var jp = breaks[0]
        var jump = 0
        for (i in 1 until bl) {
            val jm = breaks[i]
            jump = jm - jp
            if (jy < jm) break
            jp = jm
        }
        var n = jy - jp
        if (jump - n < 6) n = n - jump + ((jump + 4) / 33) * 33
        var leap = ((n + 1) % 33 - 1) % 4
        if (leap == -1) leap = 4
        return leap == 0
    }

    fun daysInJalaliMonth(jy: Int, jm: Int): Int = when {
        jm in 1..6 -> 31
        jm in 7..11 -> 30
        jm == 12 -> if (isJalaliLeapYear(jy)) 30 else 29
        else -> 30
    }

    fun shiftJalaliMonth(jy: Int, jm: Int, offset: Int): Pair<Int, Int> {
        val totalMonths = (jy * 12 + (jm - 1)) + offset
        val newYear = Math.floorDiv(totalMonths, 12)
        val newMonth = Math.floorMod(totalMonths, 12) + 1
        return newYear to newMonth
    }

    fun gregorianToEpochDay(gy: Int, gm: Int, gd: Int): Long {
        val y = gy - (if (gm <= 2) 1 else 0)
        val era = if (y >= 0) y / 400 else (y - 399) / 400
        val yoe = y - era * 400
        val doy = (153 * (gm + (if (gm > 2) -3 else 9)) + 2) / 5 + gd - 1
        val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
        return (era * 146097 + doe - 719468).toLong()
    }

    fun epochDayToGregorian(epochDay: Long): Triple<Int, Int, Int> {
        val z = epochDay + 719468L
        val era = (if (z >= 0) z else z - 146096L) / 146097L
        val doe = (z - era * 146097L).toInt()
        val yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365
        val y = yoe + era.toInt() * 400
        val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
        val mp = (5 * doy + 2) / 153
        val d = doy - (153 * mp + 2) / 5 + 1
        val m = mp + (if (mp < 10) 3 else -9)
        val gy = y + (if (m <= 2) 1 else 0)
        return Triple(gy, m, d)
    }

    fun gregorianToJalali(gy: Int, gm: Int, gd: Int): Triple<Int, Int, Int> {
        val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        val gy2 = if (gm > 2) gy + 1 else gy
        var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) + ((gy2 + 399) / 400) + gd + gdm[gm - 1]
        var jy = -1595 + (33 * (days / 12053))
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }
        val jm = if (days < 186) 1 + (days / 31) else 7 + ((days - 186) / 30)
        val jd = 1 + if (days < 186) (days % 31) else ((days - 186) % 30)
        return Triple(jy, jm, jd)
    }

    fun jalaliToGregorian(jy: Int, jm: Int, jd: Int): Triple<Int, Int, Int> {
        val jy1 = jy + 1595
        var days = -355668 + (365 * jy1) + ((jy1 / 33) * 8) + (((jy1 % 33) + 3) / 4) + jd +
            (if (jm < 7) (jm - 1) * 31 else ((jm - 7) * 30) + 186)
        var gy = 400 * (days / 146097)
        days %= 146097
        if (days > 36524) {
            gy += 100 * (--days / 36524)
            days %= 36524
            if (days >= 365) days++
        }
        gy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            gy += (days - 1) / 365
            days = (days - 1) % 365
        }
        var gd = days + 1
        val salA = intArrayOf(
            0, 31,
            if ((gy % 4 == 0 && gy % 100 != 0) || (gy % 400 == 0)) 29 else 28,
            31, 30, 31, 30, 31, 31, 30, 31, 30, 31
        )
        var gm = 0
        while (gm < 13 && gd > salA[gm]) {
            gd -= salA[gm]
            gm++
        }
        return Triple(gy, gm, gd)
    }
}
