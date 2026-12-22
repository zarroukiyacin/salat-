package com.example.domain

import android.icu.util.IslamicCalendar
import java.util.Calendar
import java.util.TimeZone

object HijriDateHelper {

    private val hijriMonths = listOf(
        "محرّم",
        "صفر",
        "ربيع الأول",
        "ربيع الآخر",
        "جمادى الأولى",
        "جمادى الآخرة",
        "رجب",
        "شعبان",
        "رمضان",
        "شوّال",
        "ذو القعدة",
        "ذو الحجة"
    )

    private val gregorianMonths = listOf(
        "يناير",
        "فبراير",
        "مارس",
        "أبريل",
        "مايو",
        "يونيو",
        "يوليو",
        "أغسطس",
        "سبتمبر",
        "أكتوبر",
        "نوفمبر",
        "ديسمبر"
    )

    private val arabicWeekdays = mapOf(
        Calendar.SUNDAY to "الأحد",
        Calendar.MONDAY to "الإثنين",
        Calendar.TUESDAY to "الثلاثاء",
        Calendar.WEDNESDAY to "الأربعاء",
        Calendar.THURSDAY to "الخميس",
        Calendar.FRIDAY to "الجمعة",
        Calendar.SATURDAY to "السبت"
    )

    fun formatHijri(timeMillis: Long, timeZoneId: String, useArabicDigits: Boolean): String {
        val islamic = IslamicCalendar(android.icu.util.TimeZone.getTimeZone(timeZoneId)).apply {
            timeInMillis = timeMillis
        }
        val day = islamic.get(android.icu.util.Calendar.DAY_OF_MONTH)
        val monthIdx = islamic.get(android.icu.util.Calendar.MONTH).coerceIn(0, 11)
        val year = islamic.get(android.icu.util.Calendar.YEAR)
        val raw = "$day ${hijriMonths[monthIdx]} $year هـ"
        return ArabicFormatters.localizeDigits(raw, useArabicDigits)
    }

    fun formatGregorian(timeMillis: Long, timeZoneId: String, useArabicDigits: Boolean): String {
        val cal = Calendar.getInstance(TimeZone.getTimeZone(timeZoneId)).apply {
            this.timeInMillis = timeMillis
        }
        val weekday = arabicWeekdays[cal.get(Calendar.DAY_OF_WEEK)].orEmpty()
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val monthIdx = cal.get(Calendar.MONTH).coerceIn(0, 11)
        val year = cal.get(Calendar.YEAR)
        val raw = "$weekday، $day ${gregorianMonths[monthIdx]} $year"
        return ArabicFormatters.localizeDigits(raw, useArabicDigits)
    }
}
