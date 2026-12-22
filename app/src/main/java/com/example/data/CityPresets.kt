package com.example.data

import com.example.model.CalculationMethod
import com.example.model.CityPreset

object CityPresets {
    val all: List<CityPreset> = listOf(
        CityPreset("مكة المكرمة", "السعودية", 21.4225, 39.8262, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA, 277.0),
        CityPreset("المدينة المنورة", "السعودية", 24.4672, 39.6111, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA, 608.0),
        CityPreset("الرياض", "السعودية", 24.7136, 46.6753, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA, 612.0),
        CityPreset("جدة", "السعودية", 21.4858, 39.1925, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA, 12.0),
        CityPreset("الرباط", "المغرب", 34.0209, -6.8416, "Africa/Casablanca", CalculationMethod.MOROCCO, 75.0),
        CityPreset("الدار البيضاء", "المغرب", 33.5731, -7.5898, "Africa/Casablanca", CalculationMethod.MOROCCO, 50.0),
        CityPreset("مراكش", "المغرب", 31.6295, -7.9811, "Africa/Casablanca", CalculationMethod.MOROCCO, 466.0),
        CityPreset("فاس", "المغرب", 34.0181, -5.0078, "Africa/Casablanca", CalculationMethod.MOROCCO, 410.0),
        CityPreset("طنجة", "المغرب", 35.7595, -5.8340, "Africa/Casablanca", CalculationMethod.MOROCCO, 20.0),
        CityPreset("الجزائر", "الجزائر", 36.7538, 3.0588, "Africa/Algiers", CalculationMethod.ALGERIA, 10.0),
        CityPreset("وهران", "الجزائر", 35.6971, -0.6308, "Africa/Algiers", CalculationMethod.ALGERIA, 90.0),
        CityPreset("تونس", "تونس", 36.8065, 10.1815, "Africa/Tunis", CalculationMethod.TUNISIA, 4.0),
        CityPreset("القاهرة", "مصر", 30.0444, 31.2357, "Africa/Cairo", CalculationMethod.EGYPT, 23.0),
        CityPreset("الإسكندرية", "مصر", 31.2001, 29.9187, "Africa/Cairo", CalculationMethod.EGYPT, 5.0),
        CityPreset("القدس", "فلسطين", 31.7683, 35.2137, "Asia/Jerusalem", CalculationMethod.MWL, 754.0),
        CityPreset("عمّان", "الأردن", 31.9454, 35.9284, "Asia/Amman", CalculationMethod.MWL, 800.0),
        CityPreset("دبي", "الإمارات", 25.2048, 55.2708, "Asia/Dubai", CalculationMethod.DUBAI, 5.0),
        CityPreset("أبوظبي", "الإمارات", 24.4539, 54.3773, "Asia/Dubai", CalculationMethod.DUBAI, 6.0),
        CityPreset("الدوحة", "قطر", 25.2854, 51.5310, "Asia/Qatar", CalculationMethod.UMM_AL_QURA, 10.0),
        CityPreset("الكويت", "الكويت", 29.3759, 47.9774, "Asia/Kuwait", CalculationMethod.UMM_AL_QURA, 5.0),
        CityPreset("بغداد", "العراق", 33.3152, 44.3661, "Asia/Baghdad", CalculationMethod.MWL, 34.0),
        CityPreset("بيروت", "لبنان", 33.8938, 35.5018, "Asia/Beirut", CalculationMethod.MWL, 55.0),
        CityPreset("دمشق", "سوريا", 33.5138, 36.2765, "Asia/Damascus", CalculationMethod.MWL, 690.0),
        CityPreset("إسطنبول", "تركيا", 41.0082, 28.9784, "Europe/Istanbul", CalculationMethod.TURKEY, 40.0),
        CityPreset("باريس", "فرنسا", 48.8566, 2.3522, "Europe/Paris", CalculationMethod.UOIF, 35.0),
        CityPreset("ليون", "فرنسا", 45.7640, 4.8357, "Europe/Paris", CalculationMethod.UOIF, 175.0),
        CityPreset("مرسيليا", "فرنسا", 43.2965, 5.3698, "Europe/Paris", CalculationMethod.UOIF, 12.0),
        CityPreset("بروكسل", "بلجيكا", 50.8503, 4.3517, "Europe/Brussels", CalculationMethod.MWL, 13.0),
        CityPreset("لندن", "بريطانيا", 51.5072, -0.1276, "Europe/London", CalculationMethod.MWL, 11.0),
        CityPreset("مدريد", "إسبانيا", 40.4168, -3.7038, "Europe/Madrid", CalculationMethod.MWL, 667.0),
        CityPreset("برلين", "ألمانيا", 52.5200, 13.4050, "Europe/Berlin", CalculationMethod.MWL, 34.0),
        CityPreset("مونتريال", "كندا", 45.5017, -73.5673, "America/Toronto", CalculationMethod.ISNA, 36.0),
        CityPreset("نيويورك", "الولايات المتحدة", 40.7128, -74.0060, "America/New_York", CalculationMethod.ISNA, 10.0),
        CityPreset("كوالالمبور", "ماليزيا", 3.1390, 101.6869, "Asia/Kuala_Lumpur", CalculationMethod.MWL, 22.0),
        CityPreset("جاكرتا", "إندونيسيا", -6.2088, 106.8456, "Asia/Jakarta", CalculationMethod.MWL, 8.0)
    )

    val defaultCity: CityPreset = all.first() // مكة المكرمة
}
