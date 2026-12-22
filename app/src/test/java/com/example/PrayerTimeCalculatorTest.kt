package com.example

import com.example.data.CityPresets
import com.example.domain.ArabicFormatters
import com.example.domain.PrayerTimeCalculator
import com.example.model.AsrJuristicMethod
import com.example.model.HighLatitudeRule
import com.example.model.PrayerAdjustments
import com.example.model.SavedLocation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PrayerTimeCalculatorTest {

    @Test
    fun calculatesStrictlyOrderedPrayerTimesForMajorCities() {
        val citiesToCheck = listOf("مكة المكرمة", "الرباط", "القاهرة", "باريس", "لندن")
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
                monthZeroBased = 11, // December
                dayOfMonth = 22,
                location = location,
                method = preset.suggestedMethod,
                asrMethod = AsrJuristicMethod.STANDARD,
                highLatitudeRule = HighLatitudeRule.ANGLE_BASED,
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
            assertTrue("Expected positive day length in $cityName", schedule.dayLengthMinutes in 360..1080)
        }
    }

    @Test
    fun verifiesRabatDecemberSolarSanity() {
        val rabat = CityPresets.all.first { it.name == "الرباط" }
        val schedule = PrayerTimeCalculator.calculateForDate(
            year = 2026,
            monthZeroBased = 11,
            dayOfMonth = 22,
            location = SavedLocation(
                name = rabat.name,
                country = rabat.country,
                latitude = rabat.latitude,
                longitude = rabat.longitude,
                elevationMeters = rabat.elevationMeters,
                timeZoneId = rabat.timeZoneId
            ),
            method = rabat.suggestedMethod,
            asrMethod = AsrJuristicMethod.STANDARD,
            highLatitudeRule = HighLatitudeRule.ANGLE_BASED,
            adjustments = PrayerAdjustments()
        )

        val fajr = schedule.entries[0]
        val sunrise = schedule.entries[1]
        val dhuhr = schedule.entries[2]
        val maghrib = schedule.entries[4]

        assertTrue("Rabat Fajr in Dec should be 5-7 AM, got ${fajr.hour24}:${fajr.minute}", fajr.hour24 in 5..7)
        assertTrue("Rabat Sunrise in Dec should be 7-9 AM, got ${sunrise.hour24}:${sunrise.minute}", sunrise.hour24 in 7..9)
        assertTrue("Rabat Dhuhr in Dec should be 12-14, got ${dhuhr.hour24}:${dhuhr.minute}", dhuhr.hour24 in 12..14)
        assertTrue("Rabat Maghrib in Dec should be 17-19, got ${maghrib.hour24}:${maghrib.minute}", maghrib.hour24 in 17..19)
    }

    @Test
    fun verifiesQiblaDirectionFromParisIsSouthEast() {
        val qibla = PrayerTimeCalculator.computeQiblaBearing(48.8566, 2.3522)
        // Paris -> Makkah is ~119° (ESE)
        assertTrue("Expected Paris Qibla ~119°, got $qibla", qibla in 115.0..124.0)
    }

    @Test
    fun localizesEasternArabicDigits() {
        assertEquals("٠٥:٣٤", ArabicFormatters.localizeDigits("05:34", true))
        assertEquals("05:34", ArabicFormatters.localizeDigits("05:34", false))
    }
}
