package com.example.domain

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

/**
 * Lightweight, API-24-safe date representation avoiding desugaring overhead.
 */
data class MathraDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int    // 1..31
) : Comparable<MathraDate> {

    fun toIsoString(): String = String.format(Locale.US, "%04d-%02d-%02d", year, month, day)

    override fun compareTo(other: MathraDate): Int {
        if (year != other.year) return year.compareTo(other.year)
        if (month != other.month) return month.compareTo(other.month)
        return day.compareTo(other.day)
    }

    fun toCalendar(hour: Int = 0, minute: Int = 0, second: Int = 0): Calendar {
        return Calendar.getInstance().apply {
            clear()
            set(year, month - 1, day, hour, minute, second)
            set(Calendar.MILLISECOND, 0)
        }
    }

    /** 1 = Sunday, 2 = Monday, ... 7 = Saturday */
    fun dayOfWeek(): Int = toCalendar().get(Calendar.DAY_OF_WEEK)

    fun dayOfWeekName(language: AppLanguage, short: Boolean = false): String {
        val index = (dayOfWeek() - 1).coerceIn(0, 6)
        return when (language) {
            AppLanguage.SINHALA -> if (short) DAY_SI_SHORT[index] else DAY_SI[index]
            AppLanguage.TAMIL -> if (short) DAY_TA_SHORT[index] else DAY_TA[index]
            AppLanguage.ENGLISH -> if (short) DAY_EN_SHORT[index] else DAY_EN[index]
        }
    }

    fun monthName(language: AppLanguage, short: Boolean = false): String {
        val index = (month - 1).coerceIn(0, 11)
        return when (language) {
            AppLanguage.SINHALA -> if (short) MONTH_SI_SHORT[index] else MONTH_SI[index]
            AppLanguage.TAMIL -> if (short) MONTH_TA_SHORT[index] else MONTH_TA[index]
            AppLanguage.ENGLISH -> if (short) MONTH_EN_SHORT[index] else MONTH_EN[index]
        }
    }

    fun formatReadable(language: AppLanguage): String = when (language) {
        AppLanguage.SINHALA -> "$year ${monthName(language)} $day"
        AppLanguage.TAMIL -> "$day ${monthName(language)} $year"
        AppLanguage.ENGLISH -> "${monthName(language)} $day, $year"
    }

    fun daysInMonth(): Int {
        val cal = Calendar.getInstance().apply {
            clear()
            set(year, month - 1, 1)
        }
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    fun plusDays(delta: Int): MathraDate {
        val cal = toCalendar().apply { add(Calendar.DAY_OF_MONTH, delta) }
        return MathraDate(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun plusMonths(delta: Int): MathraDate {
        val cal = Calendar.getInstance().apply {
            clear()
            set(year, month - 1, 1)
            add(Calendar.MONTH, delta)
        }
        val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        return MathraDate(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            day.coerceAtMost(maxDay)
        )
    }

    fun daysUntil(target: MathraDate): Long {
        val utc = TimeZone.getTimeZone("UTC")
        val a = Calendar.getInstance(utc).apply {
            clear()
            set(year, month - 1, day)
        }.timeInMillis
        val b = Calendar.getInstance(utc).apply {
            clear()
            set(target.year, target.month - 1, target.day)
        }.timeInMillis
        return (b - a) / 86_400_000L
    }

    /**
     * Traditional Sinhala lunar month name associated with the Gregorian month & approximate Buddhist Era year.
     */
    fun sinhalaCalendarInfo(): String {
        val sinhalaMonth = SINHALA_LUNAR_MONTHS[(month - 1).coerceIn(0, 11)]
        val buddhistEra = if (month > 4 || (month == 4 && day >= 14)) year + 544 else year + 543
        return "$sinhalaMonth මස • බු.ව. $buddhistEra"
    }

    fun sinhalaMonthOnly(): String = SINHALA_LUNAR_MONTHS[(month - 1).coerceIn(0, 11)]

    /**
     * Traditional Tamil solar calendar month & approximate day (solar ingress transitions near the 14th of each Gregorian month).
     */
    fun tamilCalendarInfo(): String {
        val transitions = intArrayOf(14, 13, 14, 14, 14, 15, 16, 17, 17, 17, 16, 16)
        val tIndex = month - 1
        val cutoff = transitions[tIndex]
        return if (day >= cutoff) {
            val tamilMonth = TAMIL_MONTHS[tIndex]
            val tamilDay = day - cutoff + 1
            "$tamilMonth $tamilDay"
        } else {
            val prevIndex = if (tIndex == 0) 11 else tIndex - 1
            val prevCutoff = transitions[prevIndex]
            val prevDate = plusMonths(-1)
            val tamilDay = (prevDate.daysInMonth() - prevCutoff + 1) + day
            "${TAMIL_MONTHS[prevIndex]} $tamilDay"
        }
    }

    companion object {
        fun today(): MathraDate {
            val cal = Calendar.getInstance()
            return MathraDate(
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH)
            )
        }

        fun parse(iso: String): MathraDate {
            val parts = iso.trim().split("-")
            if (parts.size == 3) {
                val y = parts[0].toIntOrNull()
                val m = parts[1].toIntOrNull()
                val d = parts[2].toIntOrNull()
                if (y != null && m != null && d != null && m in 1..12 && d in 1..31) {
                    return MathraDate(y, m, d)
                }
            }
            return today()
        }

        fun countdownTo(targetDate: MathraDate, targetHour: Int = 0, targetMinute: Int = 0): CountdownBreakdown {
            val nowMs = System.currentTimeMillis()
            val targetMs = targetDate.toCalendar(targetHour, targetMinute, 0).timeInMillis
            val diff = targetMs - nowMs
            val isPast = diff < 0
            val totalSeconds = abs(diff) / 1000L
            val days = totalSeconds / 86400L
            val hours = (totalSeconds % 86400L) / 3600L
            val minutes = (totalSeconds % 3600L) / 60L
            val seconds = totalSeconds % 60L
            return CountdownBreakdown(days, hours, minutes, seconds, isPast)
        }

        val MONTH_EN = arrayOf(
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        )
        val MONTH_EN_SHORT = arrayOf(
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
        )
        val MONTH_SI = arrayOf(
            "ජනවාරි", "පෙබරවාරි", "මාර්තු", "අප්‍රේල්", "මැයි", "ජූනි",
            "ජූලි", "අගෝස්තු", "සැප්තැම්බර්", "ඔක්තෝබර්", "නොවැම්බර්", "දෙසැම්බර්"
        )
        val MONTH_SI_SHORT = arrayOf(
            "ජන", "පෙබ", "මාර්", "අප්‍රේ", "මැයි", "ජූනි",
            "ජූලි", "අගෝ", "සැප්", "ඔක්", "නොවැ", "දෙසැ"
        )
        val MONTH_TA = arrayOf(
            "ஜனவரி", "பிப்ரவரி", "மார்ச்", "ஏப்ரல்", "மே", "ஜூன்",
            "ஜூலை", "ஆகஸ்ட்", "செப்டம்பர்", "அக்டோபர்", "நவம்பர்", "டிசம்பர்"
        )
        val MONTH_TA_SHORT = arrayOf(
            "ஜன", "பிப்", "மார்", "ஏப்", "மே", "ஜூன்",
            "ஜூலை", "ஆக", "செப்", "அக்", "நவ", "டிச"
        )

        val DAY_EN = arrayOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
        val DAY_EN_SHORT = arrayOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
        val DAY_SI = arrayOf("ඉරිදා", "සඳුදා", "අඟහරුවාදා", "බදාදා", "බ්‍රහස්පතින්දා", "සිකුරාදා", "සෙනසුරාදා")
        val DAY_SI_SHORT = arrayOf("ඉරි", "සඳු", "අඟ", "බදා", "බ්‍රහ", "සිකු", "සෙන")
        val DAY_TA = arrayOf("ஞாயிறு", "திங்கள்", "செவ்வாய்", "புதன்", "வியாழன்", "வெள்ளி", "சனி")
        val DAY_TA_SHORT = arrayOf("ஞா", "தி", "செ", "பு", "வி", "வெ", "ச")

        private val SINHALA_LUNAR_MONTHS = arrayOf(
            "දුරුතු", "නවම්", "මැදින්", "බක්", "වෙසක්", "පොසොන්",
            "ඇසළ", "නිකිණි", "බිනර", "වප්", "ඉල්", "උඳුවප්"
        )

        private val TAMIL_MONTHS = arrayOf(
            "தை", "மாசி", "பங்குனி", "சித்திரை", "வைகாசி", "ஆனி",
            "ஆடி", "ஆவணி", "புரட்டாசி", "ஐப்பசி", "கார்த்திகை", "மார்கழி"
        )
    }
}
