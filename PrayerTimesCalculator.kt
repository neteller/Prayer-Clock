package app.expressiveclock.prayer

import java.time.LocalDate
import java.time.LocalTime
import kotlin.math.*

/**
 * Offline prayer-time calculation for Khemis El Khechna, Algeria.
 * Algeria convention: Fajr 18°, Isha 17°, Maliki Asr (shadow factor 1),
 * and a 3-minute precaution after sunset for Maghrib.
 */
object PrayerTimesCalculator {
    private const val LATITUDE = 36.65
    private const val LONGITUDE = 3.33
    private const val UTC_OFFSET = 1.0
    private const val FAJR_ANGLE = 18.0
    private const val ISHA_ANGLE = 17.0

    data class Times(
        val fajr: LocalTime,
        val dhuhr: LocalTime,
        val asr: LocalTime,
        val maghrib: LocalTime,
        val isha: LocalTime
    )

    fun calculate(date: LocalDate = LocalDate.now()): Times {
        val jd = julianDay(date.year, date.monthValue, date.dayOfMonth)
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(rad(g)) + 0.020 * sin(2 * rad(g)))
        val e = 23.439 - 0.00000036 * d
        val decl = asin(sin(rad(e)) * sin(rad(l)))
        val ra = fixAngle(deg(atan2(cos(rad(e)) * sin(rad(l)), cos(rad(l))))) / 15.0
        val eqt = q / 15.0 - ra
        val noon = 12.0 - eqt + UTC_OFFSET - LONGITUDE / 15.0

        fun angleTime(angle: Double): Double {
            val numerator = -sin(rad(angle)) - sin(rad(LATITUDE)) * sin(decl)
            val denominator = cos(rad(LATITUDE)) * cos(decl)
            val c = (numerator / denominator).coerceIn(-1.0, 1.0)
            return deg(acos(c)) / 15.0
        }
        fun asrTime(factor: Double): Double {
            val altitude = atan(1.0 / (factor + tan(rad(abs(LATITUDE - deg(decl))))))
            val numerator = sin(altitude) - sin(rad(LATITUDE)) * sin(decl)
            val denominator = cos(rad(LATITUDE)) * cos(decl)
            return deg(acos((numerator / denominator).coerceIn(-1.0, 1.0))) / 15.0
        }
        fun toTime(hours: Double): LocalTime {
            val minutes = (hours * 60.0).roundToInt()
            return LocalTime.MIDNIGHT.plusMinutes(minutes.toLong())
        }

        val sunset = noon + angleTime(0.833)
        return Times(
            fajr = toTime(noon - angleTime(FAJR_ANGLE)),
            dhuhr = toTime(noon + 1.0 / 60.0),
            asr = toTime(noon + asrTime(1.0)),
            maghrib = toTime(sunset + 3.0 / 60.0),
            isha = toTime(noon + angleTime(ISHA_ANGLE))
        )
    }

    private fun julianDay(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) { y--; m += 12 }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }
    private fun rad(v: Double) = Math.toRadians(v)
    private fun deg(v: Double) = Math.toDegrees(v)
    private fun fixAngle(v: Double) = ((v % 360.0) + 360.0) % 360.0
}
