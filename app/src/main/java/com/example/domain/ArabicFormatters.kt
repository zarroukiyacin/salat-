package com.example.domain

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

object ArabicFormatters {

    private val arabicIndicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

    fun localizeDigits(input: String, useArabicDigits: Boolean): String {
        if (!useArabicDigits) return input
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(arabicIndicDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun formatClock(
        hour24: Int,
        minute: Int,
        use24Hour: Boolean,
        useArabicDigits: Boolean
    ): String {
        val raw = if (use24Hour) {
            String.format(Locale.US, "%02d:%02d", hour24, minute)
        } else {
            val h12 = when {
                hour24 == 0 -> 12
                hour24 > 12 -> hour24 - 12
                else -> hour24
            }
            val suffix = if (hour24 < 12) "ص" else "م"
            String.format(Locale.US, "%02d:%02d %s", h12, minute, suffix)
        }
        return localizeDigits(raw, useArabicDigits)
    }

    fun formatTimeMillis(
        timeMillis: Long,
        timeZoneId: String,
        use24Hour: Boolean,
        useArabicDigits: Boolean,
        showSeconds: Boolean = false
    ): String {
        val cal = Calendar.getInstance(TimeZone.getTimeZone(timeZoneId)).apply {
            this.timeInMillis = timeMillis
        }
        val hour24 = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)
        val second = cal.get(Calendar.SECOND)

        val raw = if (use24Hour) {
            if (showSeconds) {
                String.format(Locale.US, "%02d:%02d:%02d", hour24, minute, second)
            } else {
                String.format(Locale.US, "%02d:%02d", hour24, minute)
            }
        } else {
            val h12 = when {
                hour24 == 0 -> 12
                hour24 > 12 -> hour24 - 12
                else -> hour24
            }
            val suffix = if (hour24 < 12) "ص" else "م"
            if (showSeconds) {
                String.format(Locale.US, "%02d:%02d:%02d %s", h12, minute, second, suffix)
            } else {
                String.format(Locale.US, "%02d:%02d %s", h12, minute, suffix)
            }
        }
        return localizeDigits(raw, useArabicDigits)
    }

    fun formatCountdown(
        remainingMillis: Long,
        useArabicDigits: Boolean,
        showSeconds: Boolean
    ): String {
        val totalSeconds = (remainingMillis / 1000L).coerceAtLeast(0L)
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        val raw = if (showSeconds) {
            String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%02d:%02d", hours, minutes)
        }
        return localizeDigits(raw, useArabicDigits)
    }

    fun formatDurationArabic(minutes: Int, useArabicDigits: Boolean): String {
        val h = minutes / 60
        val m = minutes % 60
        return localizeDigits("${h}س ${m}د", useArabicDigits)
    }

    fun formatCoordinates(lat: Double, lng: Double, useArabicDigits: Boolean): String {
        val latDir = if (lat >= 0) "ش" else "ج"
        val lngDir = if (lng >= 0) "ق" else "غ"
        val raw = String.format(Locale.US, "%.3f° %s ، %.3f° %s", kotlin.math.abs(lat), latDir, kotlin.math.abs(lng), lngDir)
        return localizeDigits(raw, useArabicDigits)
    }

    fun formatUtcOffset(timeZoneId: String, nowMillis: Long): String {
        val tz = TimeZone.getTimeZone(timeZoneId)
        val offsetMinutes = tz.getOffset(nowMillis) / 60_000
        val sign = if (offsetMinutes >= 0) "+" else "-"
        val absMinutes = kotlin.math.abs(offsetMinutes)
        val h = absMinutes / 60
        val m = absMinutes % 60
        return if (m == 0) {
            "UTC$sign$h"
        } else {
            String.format(Locale.US, "UTC%s%d:%02d", sign, h, m)
        }
    }

    fun formatQibla(degrees: Double, useArabicDigits: Boolean): String {
        val dir = when (((degrees + 22.5) / 45.0).toInt() % 8) {
            0 -> "شمال"
            1 -> "شمال شرق"
            2 -> "شرق"
            3 -> "جنوب شرق"
            4 -> "جنوب"
            5 -> "جنوب غرب"
            6 -> "غرب"
            else -> "شمال غرب"
        }
        val raw = String.format(Locale.US, "%.0f° (%s)", degrees, dir)
        return localizeDigits(raw, useArabicDigits)
    }
}
