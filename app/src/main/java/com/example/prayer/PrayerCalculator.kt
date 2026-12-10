package com.example.prayer

import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

data class PrayerMethod(
    val id: Int,
    val nameEn: String,
    val nameBn: String,
    val fajrAngle: Double,
    val ishaAngle: Double?,
    val ishaFixedMinutesAfterMaghrib: Int? = null
)

data class DailyPrayerTimes(
    val date: LocalDate,
    val fajr: LocalTime,
    val sunrise: LocalTime,
    val dhuhr: LocalTime,
    val asr: LocalTime,
    val maghrib: LocalTime,
    val isha: LocalTime,
    val qiblaBearingDegrees: Double
)

object PrayerCalculator {
    private const val KAABA_LAT = 21.422487
    private const val KAABA_LON = 39.826206

    val methods = listOf(
        PrayerMethod(0, "Karachi (Bangladesh / Hanafi Standard)", "করাচি (বাংলাদেশ স্ট্যান্ডার্ড)", 18.0, 18.0),
        PrayerMethod(1, "Muslim World League (MWL)", "মুসলিম ওয়ার্ল্ড লিগ (MWL)", 18.0, 17.0),
        PrayerMethod(2, "ISNA (North America)", "ইসনা (উত্তর আমেরিকা)", 15.0, 15.0),
        PrayerMethod(3, "Umm al-Qura (Makkah)", "উম্মুল কুরা (মক্কা)", 18.5, null, 90),
        PrayerMethod(4, "Egyptian General Authority", "মিশরীয় সাধারণ কর্তৃপক্ষ", 19.5, 17.5)
    )

    fun calculate(
        date: LocalDate,
        latitude: Double,
        longitude: Double,
        timeZoneId: String,
        methodIndex: Int,
        asrHanafi: Boolean,
        fajrOffsetMin: Int = 0,
        dhuhrOffsetMin: Int = 0,
        asrOffsetMin: Int = 0,
        maghribOffsetMin: Int = 0,
        ishaOffsetMin: Int = 0
    ): DailyPrayerTimes {
        val method = methods.getOrElse(methodIndex) { methods[0] }
        val zone = runCatching { ZoneId.of(timeZoneId) }.getOrDefault(ZoneId.systemDefault())
        val offsetHours = ZonedDateTime.of(date, LocalTime.NOON, zone).offset.totalSeconds / 3600.0

        val jd = julianDate(date.year, date.monthValue, date.dayOfMonth) - longitude / (15.0 * 24.0)
        val (decl, eqTime) = sunPosition(jd + 0.5)

        val dhuhrHours = 12.0 + offsetHours - longitude / 15.0 - eqTime
        val sunriseAngle = 0.8333 // atmospheric refraction + solar radius
        val sunriseHours = dhuhrHours - hourAngle(latitude, decl, sunriseAngle) / 15.0
        val sunsetHours = dhuhrHours + hourAngle(latitude, decl, sunriseAngle) / 15.0
        val fajrHours = dhuhrHours - hourAngle(latitude, decl, method.fajrAngle) / 15.0

        val asrFactor = if (asrHanafi) 2.0 else 1.0
        val asrHours = dhuhrHours + asrHourAngle(latitude, decl, asrFactor) / 15.0

        val ishaHours = if (method.ishaFixedMinutesAfterMaghrib != null) {
            sunsetHours + method.ishaFixedMinutesAfterMaghrib / 60.0
        } else {
            dhuhrHours + hourAngle(latitude, decl, method.ishaAngle ?: 18.0) / 15.0
        }

        val fajr = hoursToLocalTime(fajrHours, fajrOffsetMin)
        val sunrise = hoursToLocalTime(sunriseHours, 0)
        val dhuhr = hoursToLocalTime(dhuhrHours, dhuhrOffsetMin)
        val asr = hoursToLocalTime(asrHours, asrOffsetMin)
        val maghrib = hoursToLocalTime(sunsetHours, maghribOffsetMin)
        val isha = hoursToLocalTime(ishaHours, ishaOffsetMin)

        return DailyPrayerTimes(
            date = date,
            fajr = fajr,
            sunrise = sunrise,
            dhuhr = dhuhr,
            asr = asr,
            maghrib = maghrib,
            isha = isha,
            qiblaBearingDegrees = calculateQiblaBearing(latitude, longitude)
        )
    }

    fun calculateQiblaBearing(latDeg: Double, lonDeg: Double): Double {
        val phi1 = Math.toRadians(latDeg)
        val phi2 = Math.toRadians(KAABA_LAT)
        val dLon = Math.toRadians(KAABA_LON - lonDeg)
        val y = sin(dLon) * cos(phi2)
        val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(dLon)
        val deg = Math.toDegrees(atan2(y, x))
        return (deg + 360.0) % 360.0
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = atan2(cosDeg(e) * sinDeg(l), cosDeg(l)) * 180.0 / PI / 15.0
        val eqTime = q / 15.0 - fixHour(ra)
        val decl = Math.toDegrees(asin(sinDeg(e) * sinDeg(l)))
        return decl to eqTime
    }

    private fun hourAngle(latDeg: Double, declDeg: Double, horizonAngleDeg: Double): Double {
        val cosH = (-sinDeg(horizonAngleDeg) - sinDeg(latDeg) * sinDeg(declDeg)) /
            (cosDeg(latDeg) * cosDeg(declDeg))
        val clamped = cosH.coerceIn(-1.0, 1.0)
        return Math.toDegrees(acos(clamped))
    }

    private fun asrHourAngle(latDeg: Double, declDeg: Double, shadowFactor: Double): Double {
        val angle = -Math.toDegrees(atan(1.0 / (shadowFactor + tan(Math.toRadians(kotlin.math.abs(latDeg - declDeg))))))
        return hourAngle(latDeg, declDeg, angle)
    }

    private fun hoursToLocalTime(hours: Double, extraMinutes: Int): LocalTime {
        val totalMinutes = ((hours * 60.0).toInt() + extraMinutes).let { m ->
            ((m % 1440) + 1440) % 1440
        }
        return LocalTime.of(totalMinutes / 60, totalMinutes % 60)
    }

    private fun sinDeg(d: Double) = sin(Math.toRadians(d))
    private fun cosDeg(d: Double) = cos(Math.toRadians(d))
    private fun fixAngle(a: Double): Double {
        val r = a % 360.0
        return if (r < 0) r + 360.0 else r
    }

    private fun fixHour(h: Double): Double {
        val r = h % 24.0
        return if (r < 0) r + 24.0 else r
    }
}
