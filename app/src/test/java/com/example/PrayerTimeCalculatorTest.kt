package com.example

import com.example.data.CityPresets
import com.example.domain.ArabicFormatters
import com.example.domain.PrayerTimeCalculator
import com.example.domain.SalatPcCalculator
import com.example.model.PrayerAdjustments
import com.example.model.SavedLocation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PrayerTimeCalculatorTest {

    @Test
    fun calculatesStrictlyOrderedPrayerTimesForMajorCities() {
        val citiesToCheck = listOf("مكة المكرمة", "الرباط", "تونس", "القاهرة", "باريس")
        for (cityName in citiesToCheck) {
            val preset = CityPresets.all.first { it.name == cityName }
            val location = SavedLocation(
                name = preset.name,
                country = preset.country,
                latitude = preset.latitude,
                longitude = preset.longitude,
                elevationMeters = preset.elevationMeters,
                timeZoneId = preset.timeZoneId
            )

            val schedule = PrayerTimeCalculator.calculateForDate(
                year = 2026,
                monthZeroBased = 11,
                dayOfMonth = 23,
                location = location,
                adjustments = PrayerAdjustments()
            )

            assertEquals(6, schedule.entries.size)
            for (i in 0 until schedule.entries.lastIndex) {
                val current = schedule.entries[i]
                val next = schedule.entries[i + 1]
                assertTrue(
                    "Expected ${current.type} (${current.hour24}:${current.minute}) before ${next.type} (${next.hour24}:${next.minute}) in $cityName",
                    current.timeMillis < next.timeMillis
                )
            }
        }
    }

    @Test
    fun matchesSalatPcCalculatorOutputExactly() {
        // Tunis, 23 Dec 2026, UTC+1, elevation = 0 m
        val direct = SalatPcCalculator.compute(
            J = 23,
            M = 12,
            IA = 2026,
            FI = 36.8065,
            ALG = 10.1815,
            IC = 1.0,
            elevationMeters = 0.0
        )

        val schedule = PrayerTimeCalculator.calculateForDate(
            year = 2026,
            monthZeroBased = 11,
            dayOfMonth = 23,
            location = SavedLocation(
                name = "تونس",
                country = "تونس",
                latitude = 36.8065,
                longitude = 10.1815,
                elevationMeters = 0.0,
                timeZoneId = "Africa/Tunis"
            )
        )

        assertEquals(direct.fajr.hour, schedule.entries[0].hour24)
        assertEquals(direct.fajr.minute, schedule.entries[0].minute)
        assertEquals(direct.sunrise.hour, schedule.entries[1].hour24)
        assertEquals(direct.sunrise.minute, schedule.entries[1].minute)
        assertEquals(direct.dhuhr.hour, schedule.entries[2].hour24)
        assertEquals(direct.dhuhr.minute, schedule.entries[2].minute)
        assertEquals(direct.asr.hour, schedule.entries[3].hour24)
        assertEquals(direct.asr.minute, schedule.entries[3].minute)
        assertEquals(direct.maghrib.hour, schedule.entries[4].hour24)
        assertEquals(direct.maghrib.minute, schedule.entries[4].minute)
        assertEquals(direct.isha.hour, schedule.entries[5].hour24)
        assertEquals(direct.isha.minute, schedule.entries[5].minute)
    }

    @Test
    fun elevationShiftsSunsetLaterAndDefaultsNonFiniteToZero() {
        val seaLevel = SalatPcCalculator.compute(23, 12, 2026, 36.8065, 10.1815, 1.0, 0.0)
        val nanElev = SalatPcCalculator.compute(23, 12, 2026, 36.8065, 10.1815, 1.0, Double.NaN)
        val mountain = SalatPcCalculator.compute(23, 12, 2026, 36.8065, 10.1815, 1.0, 1500.0)

        // NaN defaults safely to 0.0
        assertEquals(seaLevel.maghrib, nanElev.maghrib)
        assertEquals(seaLevel.fajr, nanElev.fajr)

        // Higher elevation produces later sunset (COUCHER) and identical Fajr/Dhuhr/Asr/Isha
        val seaSunsetMin = seaLevel.maghrib.hour * 60 + seaLevel.maghrib.minute
        val mtnSunsetMin = mountain.maghrib.hour * 60 + mountain.maghrib.minute
        assertTrue("Expected mountain sunset ($mtnSunsetMin) later than sea level ($seaSunsetMin)", mtnSunsetMin > seaSunsetMin)
        assertEquals(seaLevel.fajr, mountain.fajr)
        assertEquals(seaLevel.sunrise, mountain.sunrise)
        assertEquals(seaLevel.dhuhr, mountain.dhuhr)
        assertEquals(seaLevel.asr, mountain.asr)
        assertEquals(seaLevel.isha, mountain.isha)
    }

    @Test
    fun verifiesQiblaDirectionFromParisIsSouthEast() {
        val qibla = PrayerTimeCalculator.computeQiblaBearing(48.8566, 2.3522)
        assertTrue("Expected Paris Qibla ~119°, got $qibla", qibla in 115.0..124.0)
    }

    @Test
    fun localizesEasternArabicDigits() {
        assertEquals("٠٥:٣٤", ArabicFormatters.localizeDigits("05:34", true))
        assertEquals("05:34", ArabicFormatters.localizeDigits("05:34", false))
    }
}
