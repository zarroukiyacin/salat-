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
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/**
 * High-precision offline astronomical prayer time calculator based on Jean Meeus solar algorithms
 * and standard Islamic jurisprudential twilight angles.
 */
object PrayerTimeCalculator {

    private const val KAABA_LAT = 21.422487
    private const val KAABA_LNG = 39.826206

    fun calculateForDate(
        year: Int,
        monthZeroBased: Int,
        dayOfMonth: Int,
        location: SavedLocation,
        method: CalculationMethod,
        asrMethod: AsrJuristicMethod,
        highLatitudeRule: HighLatitudeRule,
        adjustments: PrayerAdjustments
    ): DailyPrayerSchedule {
        val tz = TimeZone.getTimeZone(location.timeZoneId)
        val dayCal = Calendar.getInstance(tz).apply {
            set(year, monthZeroBased, dayOfMonth, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val offsetHours = tz.getOffset(dayCal.timeInMillis) / 3_600_000.0
        val isFriday = dayCal.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY

        val lat = location.latitude.coerceIn(-66.5, 66.5)
        val lng = location.longitude
        val elevation = location.elevationMeters.coerceAtLeast(0.0)

        val jdBase = julianDate(year, monthZeroBased + 1, dayOfMonth) - lng / (15.0 * 24.0)

        val solar = computeSolarTimes(
            jdBase = jdBase,
            lat = lat,
            lng = lng,
            elevation = elevation,
            offsetHours = offsetHours,
            method = method,
            asrMethod = asrMethod,
            highLatitudeRule = highLatitudeRule
        )

        // Compute tomorrow's Fajr for exact midnight & last-third-of-night calculations
        val nextDayCal = (dayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
        val nextOffsetHours = tz.getOffset(nextDayCal.timeInMillis) / 3_600_000.0
        val nextJd = julianDate(
            nextDayCal.get(Calendar.YEAR),
            nextDayCal.get(Calendar.MONTH) + 1,
            nextDayCal.get(Calendar.DAY_OF_MONTH)
        ) - lng / (15.0 * 24.0)
        val nextSolar = computeSolarTimes(
            jdBase = nextJd,
            lat = lat,
            lng = lng,
            elevation = elevation,
            offsetHours = nextOffsetHours,
            method = method,
            asrMethod = asrMethod,
            highLatitudeRule = highLatitudeRule
        )

        fun buildEntry(type: PrayerType, solarCivilHour: Double): PrayerEntry {
            val adjustedMinutes = (solarCivilHour * 60.0).roundToInt() + adjustments.forPrayer(type)
            val entryCal = Calendar.getInstance(tz).apply {
                set(year, monthZeroBased, dayOfMonth, 0, 0, 0)
                set(Calendar.MILLISECOND, 0)
                add(Calendar.MINUTE, adjustedMinutes)
            }
            return PrayerEntry(
                type = type,
                displayName = type.displayName(isFriday),
                timeMillis = entryCal.timeInMillis,
                hour24 = entryCal.get(Calendar.HOUR_OF_DAY),
                minute = entryCal.get(Calendar.MINUTE)
            )
        }

        val fajrEntry = buildEntry(PrayerType.FAJR, solar.fajr)
        val sunriseEntry = buildEntry(PrayerType.SUNRISE, solar.sunrise)
        val dhuhrEntry = buildEntry(PrayerType.DHUHR, solar.dhuhr)
        val asrEntry = buildEntry(PrayerType.ASR, solar.asr)
        val maghribEntry = buildEntry(PrayerType.MAGHRIB, solar.maghrib)
        val ishaEntry = buildEntry(PrayerType.ISHA, solar.isha)

        val nextFajrCal = Calendar.getInstance(tz).apply {
            set(
                nextDayCal.get(Calendar.YEAR),
                nextDayCal.get(Calendar.MONTH),
                nextDayCal.get(Calendar.DAY_OF_MONTH),
                0, 0, 0
            )
            set(Calendar.MILLISECOND, 0)
            add(Calendar.MINUTE, (nextSolar.fajr * 60.0).roundToInt() + adjustments.fajr)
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
        return fixAngle(Math.toDegrees(atan2(y, x)))
    }

    private data class SolarCivilHours(
        val fajr: Double,
        val sunrise: Double,
        val dhuhr: Double,
        val asr: Double,
        val maghrib: Double,
        val isha: Double
    )

    private fun computeSolarTimes(
        jdBase: Double,
        lat: Double,
        lng: Double,
        elevation: Double,
        offsetHours: Double,
        method: CalculationMethod,
        asrMethod: AsrJuristicMethod,
        highLatitudeRule: HighLatitudeRule
    ): SolarCivilHours {
        val horizonAngle = 0.833 + 0.0347 * sqrt(elevation)

        // Initial approximations (fractions of day)
        var fajr = 5.0 / 24.0
        var sunrise = 6.0 / 24.0
        var dhuhr = 12.0 / 24.0
        var asr = 15.0 / 24.0
        var maghrib = 18.0 / 24.0
        var isha = 19.5 / 24.0

        // Two refinement iterations for sub-minute accuracy
        repeat(2) {
            val midDay = computeMidDay(jdBase + dhuhr)
            dhuhr = (midDay + method.dhuhrOffsetMinutes / 60.0) / 24.0

            val sunriseDiff = sunAngleHourOffset(jdBase + sunrise, horizonAngle, lat)
            sunrise = if (sunriseDiff != null) (computeMidDay(jdBase + sunrise) - sunriseDiff) / 24.0 else 6.0 / 24.0

            val maghribDiff = sunAngleHourOffset(jdBase + maghrib, horizonAngle, lat)
            maghrib = if (maghribDiff != null) (computeMidDay(jdBase + maghrib) + maghribDiff) / 24.0 else 18.0 / 24.0

            val fajrDiff = sunAngleHourOffset(jdBase + fajr, method.fajrAngle, lat)
            fajr = if (fajrDiff != null) (computeMidDay(jdBase + fajr) - fajrDiff) / 24.0 else Double.NaN

            val asrDiff = asrHourOffset(jdBase + asr, asrMethod.shadowFactor, lat)
            asr = if (asrDiff != null) (computeMidDay(jdBase + asr) + asrDiff) / 24.0 else (midDay + 3.0) / 24.0

            isha = if (method.ishaIntervalMinutes != null) {
                maghrib + (method.ishaIntervalMinutes / 60.0) / 24.0
            } else {
                val ishaDiff = sunAngleHourOffset(jdBase + isha, method.ishaAngle, lat)
                if (ishaDiff != null) (computeMidDay(jdBase + isha) + ishaDiff) / 24.0 else Double.NaN
            }
        }

        // Shift from local solar time to civil timezone time
        val shift = offsetHours - lng / 15.0
        var fajrH = fajr * 24.0 + shift
        val sunriseH = sunrise * 24.0 + shift
        val dhuhrH = dhuhr * 24.0 + shift
        val asrH = asr * 24.0 + shift
        val maghribH = maghrib * 24.0 + shift
        var ishaH = isha * 24.0 + shift

        // Apply high-latitude fallback if twilight angles do not intersect horizon
        val nightLength = fixHour(sunriseH - maghribH)
        if (fajrH.isNaN() || fixHour(sunriseH - fajrH) > nightPortion(method.fajrAngle, highLatitudeRule) * nightLength) {
            fajrH = sunriseH - nightPortion(method.fajrAngle, highLatitudeRule) * nightLength
        }
        if (method.ishaIntervalMinutes == null) {
            if (ishaH.isNaN() || fixHour(ishaH - maghribH) > nightPortion(method.ishaAngle, highLatitudeRule) * nightLength) {
                ishaH = maghribH + nightPortion(method.ishaAngle, highLatitudeRule) * nightLength
            }
        }

        return SolarCivilHours(
            fajr = fajrH,
            sunrise = sunriseH,
            dhuhr = dhuhrH,
            asr = asrH,
            maghrib = maghribH,
            isha = ishaH
        )
    }

    private fun nightPortion(angle: Double, rule: HighLatitudeRule): Double = when (rule) {
        HighLatitudeRule.MIDDLE_OF_NIGHT -> 0.5
        HighLatitudeRule.ONE_SEVENTH -> 1.0 / 7.0
        HighLatitudeRule.ANGLE_BASED -> angle / 60.0
    }

    private data class SunPosition(val declination: Double, val equationOfTime: Double)

    private fun sunPosition(jd: Double): SunPosition {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * dsin(g) + 0.020 * dsin(2.0 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = fixHour(darctan2(dcos(e) * dsin(l), dcos(l)) / 15.0)
        val decl = darcsin(dsin(e) * dsin(l))
        var eqt = q / 15.0 - ra
        // Normalize EqT safely into [-12, 12] hours
        while (eqt > 12.0) eqt -= 24.0
        while (eqt < -12.0) eqt += 24.0
        return SunPosition(declination = decl, equationOfTime = eqt)
    }

    private fun computeMidDay(jd: Double): Double {
        val eqt = sunPosition(jd).equationOfTime
        return fixHour(12.0 - eqt)
    }

    private fun sunAngleHourOffset(jd: Double, depressionAngle: Double, lat: Double): Double? {
        val decl = sunPosition(jd).declination
        val denom = dcos(lat) * dcos(decl)
        if (abs(denom) < 1e-9) return null
        val cosH = (-dsin(depressionAngle) - dsin(lat) * dsin(decl)) / denom
        if (cosH < -1.0 || cosH > 1.0) return null
        return darccos(cosH) / 15.0
    }

    private fun asrHourOffset(jd: Double, shadowFactor: Double, lat: Double): Double? {
        val decl = sunPosition(jd).declination
        val altitude = darccot(shadowFactor + dtan(abs(lat - decl)))
        val denom = dcos(lat) * dcos(decl)
        if (abs(denom) < 1e-9) return null
        val cosH = (dsin(altitude) - dsin(lat) * dsin(decl)) / denom
        if (cosH < -1.0 || cosH > 1.0) return null
        return darccos(cosH) / 15.0
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun dsin(d: Double) = sin(d * PI / 180.0)
    private fun dcos(d: Double) = cos(d * PI / 180.0)
    private fun dtan(d: Double) = tan(d * PI / 180.0)
    private fun darcsin(x: Double) = asin(x.coerceIn(-1.0, 1.0)) * 180.0 / PI
    private fun darccos(x: Double) = acos(x.coerceIn(-1.0, 1.0)) * 180.0 / PI
    private fun darctan2(y: Double, x: Double) = atan2(y, x) * 180.0 / PI
    private fun darccot(x: Double) = atan(1.0 / x) * 180.0 / PI

    private fun fixAngle(a: Double): Double {
        val res = a % 360.0
        return if (res < 0) res + 360.0 else res
    }

    private fun fixHour(a: Double): Double {
        val res = a % 24.0
        return if (res < 0) res + 24.0 else res
    }
}
