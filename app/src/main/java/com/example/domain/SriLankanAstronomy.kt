package com.example.domain

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

object SriLankanAstronomy {

    private const val SYNODIC_MONTH = 29.530588853
    // Known new moon epoch: 2000-01-06 18:14 UTC
    private const val NEW_MOON_EPOCH_MS = 947182440000L

    fun moonPhase(date: MathraDate): MoonPhaseInfo {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Colombo")).apply {
            clear()
            set(date.year, date.month - 1, date.day, 18, 0, 0)
        }
        val daysSince = (cal.timeInMillis - NEW_MOON_EPOCH_MS) / 86_400_000.0
        var phase = (daysSince % SYNODIC_MONTH) / SYNODIC_MONTH
        if (phase < 0) phase += 1.0
        val illum = ((1.0 - cos(2.0 * PI * phase)) / 2.0 * 100.0).roundToInt().coerceIn(0, 100)

        val (en, si, ta) = when {
            phase < 0.04 || phase > 0.96 -> Triple("New Moon", "අමාවක", "அமாவாசை")
            phase < 0.22 -> Triple("Waxing Crescent", "පුර පක්ෂය", "வளர்பிறை")
            phase < 0.28 -> Triple("First Quarter", "පුර අටවක", "வளர்பிறை அஷ்டமி")
            phase < 0.46 -> Triple("Waxing Gibbous", "පුර පෑළවිය", "வளர்பிறை")
            phase < 0.54 -> Triple("Full Moon (Poya)", "පුර පසළොස්වක (පෝය)", "பௌர்ணமி (போயா)")
            phase < 0.72 -> Triple("Waning Gibbous", "අව පක්ෂය", "தேய்பிறை")
            phase < 0.78 -> Triple("Last Quarter", "අව අටවක", "தேய்பிறை அஷ்டமி")
            else -> Triple("Waning Crescent", "අව තුදුස්වක", "தேய்பிறை")
        }
        return MoonPhaseInfo(phase, illum, en, si, ta)
    }

    /**
     * NOAA-based approximate sunrise/sunset calculation for any Sri Lankan city coordinate.
     * Returns Asia/Colombo (UTC+5:30) formatted times.
     */
    fun calculateSolarTimes(date: MathraDate, lat: Double, lon: Double): SolarTimes {
        val cal = date.toCalendar(12, 0, 0)
        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
        val gamma = 2.0 * PI / 365.0 * (dayOfYear - 1)

        val eqTime = 229.18 * (
            0.000075 +
                0.001868 * cos(gamma) -
                0.032077 * sin(gamma) -
                0.014615 * cos(2 * gamma) -
                0.040849 * sin(2 * gamma)
            )
        val decl = 0.006918 -
            0.399912 * cos(gamma) +
            0.070257 * sin(gamma) -
            0.006758 * cos(2 * gamma) +
            0.000907 * sin(2 * gamma) -
            0.002697 * cos(3 * gamma) +
            0.00148 * sin(3 * gamma)

        val latRad = Math.toRadians(lat)
        val zenithRad = Math.toRadians(90.833)
        val cosHa = (cos(zenithRad) / (cos(latRad) * cos(decl)) - tan(latRad) * tan(decl))
            .coerceIn(-1.0, 1.0)
        val haDeg = Math.toDegrees(acos(cosHa))

        val tzOffsetMin = 330.0 // Asia/Colombo UTC+5:30
        val sunriseMin = (720.0 - 4.0 * (lon + haDeg) - eqTime + tzOffsetMin).roundToInt()
        val sunsetMin = (720.0 - 4.0 * (lon - haDeg) - eqTime + tzOffsetMin).roundToInt()

        val nowColombo = Calendar.getInstance(TimeZone.getTimeZone("Asia/Colombo"))
        val nowMin = nowColombo.get(Calendar.HOUR_OF_DAY) * 60 + nowColombo.get(Calendar.MINUTE)
        val progress = ((nowMin - sunriseMin).toFloat() / (sunsetMin - sunriseMin).coerceAtLeast(1)).coerceIn(0f, 1f)

        return SolarTimes(
            sunriseText = formatMinutes(sunriseMin),
            sunsetText = formatMinutes(sunsetMin),
            daylightProgress = progress
        )
    }

    private fun formatMinutes(totalMin: Int): String {
        val m = ((totalMin % 1440) + 1440) % 1440
        val h24 = m / 60
        val min = m % 60
        val suffix = if (h24 >= 12) "PM" else "AM"
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        return String.format(Locale.US, "%d:%02d %s", h12, min, suffix)
    }
}
