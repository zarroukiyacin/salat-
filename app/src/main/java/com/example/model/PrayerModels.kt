package com.example.model

enum class PrayerType(
    val arabicName: String,
    val isObligatory: Boolean
) {
    FAJR("الفجر", true),
    SUNRISE("الشروق", false),
    DHUHR("الظهر", true),
    ASR("العصر", true),
    MAGHRIB("المغرب", true),
    ISHA("العشاء", true);

    fun displayName(isFriday: Boolean): String {
        return if (this == DHUHR && isFriday) "الجمعة" else arabicName
    }
}

enum class CalculationMethod(
    val id: String,
    val arabicName: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaIntervalMinutes: Int? = null,
    val dhuhrOffsetMinutes: Int = 0
) {
    UMM_AL_QURA(
        id = "umm_al_qura",
        arabicName = "أم القرى (مكة المكرمة)",
        fajrAngle = 18.5,
        ishaAngle = 0.0,
        ishaIntervalMinutes = 90
    ),
    MWL(
        id = "mwl",
        arabicName = "رابطة العالم الإسلامي",
        fajrAngle = 18.0,
        ishaAngle = 17.0
    ),
    EGYPT(
        id = "egypt",
        arabicName = "الهيئة المصرية العامة للمساحة",
        fajrAngle = 19.5,
        ishaAngle = 17.5
    ),
    MOROCCO(
        id = "morocco",
        arabicName = "وزارة الأوقاف والشؤون الإسلامية (المغرب)",
        fajrAngle = 19.0,
        ishaAngle = 17.0,
        dhuhrOffsetMinutes = 5
    ),
    ALGERIA(
        id = "algeria",
        arabicName = "وزارة الشؤون الدينية (الجزائر)",
        fajrAngle = 18.0,
        ishaAngle = 17.0
    ),
    TUNISIA(
        id = "tunisia",
        arabicName = "وزارة الشؤون الدينية (تونس)",
        fajrAngle = 18.0,
        ishaAngle = 18.0
    ),
    UOIF(
        id = "uoif",
        arabicName = "اتحاد المنظمات الإسلامية (فرنسا)",
        fajrAngle = 12.0,
        ishaAngle = 12.0
    ),
    DUBAI(
        id = "dubai",
        arabicName = "دائرة الشؤون الإسلامية (دبي)",
        fajrAngle = 18.2,
        ishaAngle = 18.2,
        dhuhrOffsetMinutes = 3
    ),
    TURKEY(
        id = "turkey",
        arabicName = "رئاسة الشؤون الدينية (تركيا)",
        fajrAngle = 18.0,
        ishaAngle = 17.0,
        dhuhrOffsetMinutes = 5
    ),
    KARACHI(
        id = "karachi",
        arabicName = "جامعة العلوم الإسلامية بكراتشي",
        fajrAngle = 18.0,
        ishaAngle = 18.0
    ),
    ISNA(
        id = "isna",
        arabicName = "الجمعية الإسلامية بأمريكا الشمالية (ISNA)",
        fajrAngle = 15.0,
        ishaAngle = 15.0
    );

    companion object {
        fun fromId(id: String): CalculationMethod =
            entries.firstOrNull { it.id == id } ?: MWL
    }
}

enum class AsrJuristicMethod(
    val id: String,
    val arabicName: String,
    val shadowFactor: Double
) {
    STANDARD("standard", "الجمهور (الشافعي، المالكي، الحنبلي)", 1.0),
    HANAFI("hanafi", "الحنفي", 2.0);

    companion object {
        fun fromId(id: String): AsrJuristicMethod =
            entries.firstOrNull { it.id == id } ?: STANDARD
    }
}

enum class HighLatitudeRule(
    val id: String,
    val arabicName: String
) {
    MIDDLE_OF_NIGHT("middle", "منتصف الليل"),
    ONE_SEVENTH("seventh", "سُبع الليل"),
    ANGLE_BASED("angle", "حسب زاوية الشمس");

    companion object {
        fun fromId(id: String): HighLatitudeRule =
            entries.firstOrNull { it.id == id } ?: ANGLE_BASED
    }
}

enum class LayoutPreference(
    val id: String,
    val arabicName: String
) {
    AUTO("auto", "تلقائي"),
    MOBILE("mobile", "هاتف"),
    TV("tv", "شاشة تلفاز");

    companion object {
        fun fromId(id: String): LayoutPreference =
            entries.firstOrNull { it.id == id } ?: AUTO
    }
}

enum class LocationSource {
    GPS,
    MANUAL
}

data class SavedLocation(
    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val elevationMeters: Double = 0.0,
    val timeZoneId: String,
    val source: LocationSource = LocationSource.MANUAL
)

data class PrayerAdjustments(
    val fajr: Int = 0,
    val sunrise: Int = 0,
    val dhuhr: Int = 0,
    val asr: Int = 0,
    val maghrib: Int = 0,
    val isha: Int = 0
) {
    fun forPrayer(type: PrayerType): Int = when (type) {
        PrayerType.FAJR -> fajr
        PrayerType.SUNRISE -> sunrise
        PrayerType.DHUHR -> dhuhr
        PrayerType.ASR -> asr
        PrayerType.MAGHRIB -> maghrib
        PrayerType.ISHA -> isha
    }

    fun update(type: PrayerType, delta: Int): PrayerAdjustments = when (type) {
        PrayerType.FAJR -> copy(fajr = (fajr + delta).coerceIn(-60, 60))
        PrayerType.SUNRISE -> copy(sunrise = (sunrise + delta).coerceIn(-60, 60))
        PrayerType.DHUHR -> copy(dhuhr = (dhuhr + delta).coerceIn(-60, 60))
        PrayerType.ASR -> copy(asr = (asr + delta).coerceIn(-60, 60))
        PrayerType.MAGHRIB -> copy(maghrib = (maghrib + delta).coerceIn(-60, 60))
        PrayerType.ISHA -> copy(isha = (isha + delta).coerceIn(-60, 60))
    }

    val hasAnyAdjustment: Boolean
        get() = fajr != 0 || sunrise != 0 || dhuhr != 0 || asr != 0 || maghrib != 0 || isha != 0
}

/**
 * Per-prayer mosque Iqama delay in minutes (+mm) shown beside the start time (HH:mm)
 * in Android TV / landscape mode. Separate from [PrayerAdjustments], which shifts HH:mm itself.
 */
data class IqamaOffsets(
    val fajr: Int = 0,
    val dhuhr: Int = 0,
    val asr: Int = 0,
    val maghrib: Int = 0,
    val isha: Int = 0
) {
    fun forPrayer(type: PrayerType): Int = when (type) {
        PrayerType.FAJR -> fajr
        PrayerType.SUNRISE -> 0
        PrayerType.DHUHR -> dhuhr
        PrayerType.ASR -> asr
        PrayerType.MAGHRIB -> maghrib
        PrayerType.ISHA -> isha
    }

    fun update(type: PrayerType, delta: Int): IqamaOffsets = when (type) {
        PrayerType.FAJR -> copy(fajr = (fajr + delta).coerceIn(0, 60))
        PrayerType.SUNRISE -> this
        PrayerType.DHUHR -> copy(dhuhr = (dhuhr + delta).coerceIn(0, 60))
        PrayerType.ASR -> copy(asr = (asr + delta).coerceIn(0, 60))
        PrayerType.MAGHRIB -> copy(maghrib = (maghrib + delta).coerceIn(0, 60))
        PrayerType.ISHA -> copy(isha = (isha + delta).coerceIn(0, 60))
    }

    val hasAnyOffset: Boolean
        get() = fajr > 0 || dhuhr > 0 || asr > 0 || maghrib > 0 || isha > 0
}

data class AppPreferences(
    val location: SavedLocation,
    val method: CalculationMethod = CalculationMethod.MWL,
    val asrMethod: AsrJuristicMethod = AsrJuristicMethod.STANDARD,
    val highLatitudeRule: HighLatitudeRule = HighLatitudeRule.ANGLE_BASED,
    val adjustments: PrayerAdjustments = PrayerAdjustments(),
    val iqamaOffsets: IqamaOffsets = IqamaOffsets(),
    val use24HourFormat: Boolean = true,
    val useArabicDigits: Boolean = false,
    val showSeconds: Boolean = true,
    val layoutPreference: LayoutPreference = LayoutPreference.AUTO
)

data class PrayerEntry(
    val type: PrayerType,
    val displayName: String,
    val timeMillis: Long,
    val hour24: Int,
    val minute: Int
)

data class DailyPrayerSchedule(
    val entries: List<PrayerEntry>,
    val midnightMillis: Long,
    val lastThirdMillis: Long,
    val dayLengthMinutes: Int,
    val qiblaBearingDegrees: Double,
    val sunriseMillis: Long,
    val maghribMillis: Long,
    val isFriday: Boolean
)

data class CityPreset(
    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String,
    val suggestedMethod: CalculationMethod,
    val elevationMeters: Double = 0.0
)
