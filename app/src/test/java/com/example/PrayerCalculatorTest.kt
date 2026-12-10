package com.example

import com.example.prayer.PrayerCalculator
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class PrayerCalculatorTest {
    @Test
    fun dhakaPrayerTimesAreStrictlyOrderedAndQiblaIsWestNorthWest() {
        val times = PrayerCalculator.calculate(
            date = LocalDate.of(2026, 6, 15),
            latitude = 23.8103,
            longitude = 90.4125,
            timeZoneId = "Asia/Dhaka",
            methodIndex = 0,
            asrHanafi = true
        )
        assertTrue(times.fajr.isBefore(times.sunrise))
        assertTrue(times.sunrise.isBefore(times.dhuhr))
        assertTrue(times.dhuhr.isBefore(times.asr))
        assertTrue(times.asr.isBefore(times.maghrib))
        assertTrue(times.maghrib.isBefore(times.isha))
        // Qibla from Dhaka (~277 deg, WNW)
        assertTrue(times.qiblaBearingDegrees in 265.0..290.0)
    }
}
