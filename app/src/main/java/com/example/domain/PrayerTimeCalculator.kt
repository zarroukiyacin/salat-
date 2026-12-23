package com.example.domain

import com.example.model.AsrJuristicMethod
import com.example.model.CalculationMethod
import com.example.model.DailyPrayerSchedule
import com.example.model.HighLatitudeRule
import com.example.model.PrayerAdjustments
import com.example.model.PrayerEntry
import com.example.model.PrayerType
import com.example.model.SavedLocation
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan

/**
 * Prayer time calculator backed exclusively by [SalatPcCalculator]
 * (exact SALATPC / IAU 2000B / IAU 2006 / ΔT / hpr method).
 */
object PrayerTimeCalculator {

    private const val KAABA_LAT = 21.422487
    private const val KAABA_LNG = 39.826206

    fun calculateForDate(
        year: Int,
        monthZeroBased: Int,
        dayOfMonth: Int,
        location: SavedLocation,
        @Suppress("UNUSED_PARAMETER") method: CalculationMethod = CalculationMethod.MWL,
        @Suppress("UNUSED_PARAMETER") asrMethod: AsrJuristicMethod = AsrJuristicMethod.STANDARD,
        @Suppress("UNUSED_PARAMETER") highLatitudeRule: HighLatitudeRule = HighLatitudeRule.ANGLE_BASED,
        adjustments: PrayerAdjustments = PrayerAdjustments()
    ): DailyPrayerSchedule {
        val tz = TimeZone.getTimeZone(location.timeZoneId)
        val dayCal = Calendar.getInstance(tz).apply {
            set(year, monthZeroBased, dayOfMonth, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val offsetHours = tz.getOffset(dayCal.timeInMillis) / 3_600_000.0
        val isFriday = dayCal.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY

        // Default elevation to 0.0 when unset or non-finite
        val elevation = if (location.elevationMeters.isFinite()) location.elevationMeters else 0.0

        val todaySalat = SalatPcCalculator.compute(
            J = dayOfMonth,
            M = monthZeroBased + 1,
            IA = year,
            FI = location.latitude,
            ALG = location.longitude,
            IC = offsetHours,
            elevationMeters = elevation
        )

        val nextDayCal = (dayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
        val nextOffsetHours = tz.getOffset(nextDayCal.timeInMillis) / 3_600_000.0
        val nextSalat = SalatPcCalculator.compute(
            J = nextDayCal.get(Calendar.DAY_OF_MONTH),
            M = nextDayCal.get(Calendar.MONTH) + 1,
            IA = nextDayCal.get(Calendar.YEAR),
            FI = location.latitude,
            ALG = location.longitude,
            IC = nextOffsetHours,
            elevationMeters = elevation
        )

        fun buildEntry(type: PrayerType, salatTime: SalatPcTime): PrayerEntry {
            val baseHour = if (salatTime.isValid) salatTime.hour else 0
            val baseMinute = if (salatTime.isValid) salatTime.minute else 0
            val adj = adjustments.forPrayer(type)
            val entryCal = Calendar.getInstance(tz).apply {
                set(year, monthZeroBased, dayOfMonth, baseHour, baseMinute, 0)
                set(Calendar.MILLISECOND, 0)
                if (adj != 0) add(Calendar.MINUTE, adj)
            }
            return PrayerEntry(
                type = type,
                displayName = type.displayName(isFriday),
                timeMillis = entryCal.timeInMillis,
                hour24 = entryCal.get(Calendar.HOUR_OF_DAY),
                minute = entryCal.get(Calendar.MINUTE)
            )
        }

        val fajrEntry = buildEntry(PrayerType.FAJR, todaySalat.fajr)
        val sunriseEntry = buildEntry(PrayerType.SUNRISE, todaySalat.sunrise)
        val dhuhrEntry = buildEntry(PrayerType.DHUHR, todaySalat.dhuhr)
        val asrEntry = buildEntry(PrayerType.ASR, todaySalat.asr)
        val maghribEntry = buildEntry(PrayerType.MAGHRIB, todaySalat.maghrib)
        val ishaEntry = buildEntry(PrayerType.ISHA, todaySalat.isha)

        val nextFajrCal = Calendar.getInstance(tz).apply {
            val h = if (nextSalat.fajr.isValid) nextSalat.fajr.hour else 0
            val m = if (nextSalat.fajr.isValid) nextSalat.fajr.minute else 0
            set(
                nextDayCal.get(Calendar.YEAR),
                nextDayCal.get(Calendar.MONTH),
                nextDayCal.get(Calendar.DAY_OF_MONTH),
                h, m, 0
            )
            set(Calendar.MILLISECOND, 0)
            if (adjustments.fajr != 0) add(Calendar.MINUTE, adjustments.fajr)
        }

        val nightDurationMs = (nextFajrCal.timeInMillis - maghribEntry.timeMillis).coerceAtLeast(0L)
        val midnightMillis = maghribEntry.timeMillis + nightDurationMs / 2L
        val lastThirdMillis = nextFajrCal.timeInMillis - nightDurationMs / 3L
        val dayLengthMinutes = ((maghribEntry.timeMillis - sunriseEntry.timeMillis) / 60_000L)
            .toInt()
            .coerceAtLeast(0)

        return DailyPrayerSchedule(
            entries = listOf(fajrEntry, sunriseEntry, dhuhrEntry, asrEntry, maghribEntry, ishaEntry),
            midnightMillis = midnightMillis,
            lastThirdMillis = lastThirdMillis,
            dayLengthMinutes = dayLengthMinutes,
            qiblaBearingDegrees = computeQiblaBearing(location.latitude, location.longitude),
            sunriseMillis = sunriseEntry.timeMillis,
            maghribMillis = maghribEntry.timeMillis,
            isFriday = isFriday
        )
    }

    fun computeQiblaBearing(latitude: Double, longitude: Double): Double {
        val dLon = Math.toRadians(KAABA_LNG - longitude)
        val lat1 = Math.toRadians(latitude)
        val lat2 = Math.toRadians(KAABA_LAT)
        val y = sin(dLon)
        val x = cos(lat1) * tan(lat2) - sin(lat1) * cos(dLon)
        val res = Math.toDegrees(atan2(y, x)) % 360.0
        return if (res < 0) res + 360.0 else res
    }
}
