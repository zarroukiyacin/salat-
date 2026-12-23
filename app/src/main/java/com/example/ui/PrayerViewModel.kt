package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CityPresets
import com.example.data.GpsFetchResult
import com.example.data.LocationHelper
import com.example.data.RemoteMessageRepository
import com.example.data.RemoteTickerMessage
import com.example.data.SettingsRepository
import com.example.domain.ArabicFormatters
import com.example.domain.HijriDateHelper
import com.example.domain.PrayerTimeCalculator
import com.example.model.AppPreferences
import com.example.model.AsrJuristicMethod
import com.example.model.CalculationMethod
import com.example.model.CityPreset
import com.example.model.DailyPrayerSchedule
import com.example.model.HighLatitudeRule
import com.example.model.IqamaOffsets
import com.example.model.LayoutPreference
import com.example.model.LocationSource
import com.example.model.PrayerAdjustments
import com.example.model.PrayerEntry
import com.example.model.PrayerType
import com.example.model.SavedLocation
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone

sealed class GpsStatus {
    data object Idle : GpsStatus()
    data object Locating : GpsStatus()
    data class Success(val locationName: String) : GpsStatus()
    data object PermissionDenied : GpsStatus()
    data object ProviderDisabled : GpsStatus()
    data object Failed : GpsStatus()
}

data class NextPrayerInfo(
    val entry: PrayerEntry,
    val remainingMillis: Long,
    val progressFraction: Float,
    val isTomorrow: Boolean
)

data class MainUiState(
    val preferences: AppPreferences = AppPreferences(
        location = SavedLocation(
            name = CityPresets.defaultCity.name,
            country = CityPresets.defaultCity.country,
            latitude = CityPresets.defaultCity.latitude,
            longitude = CityPresets.defaultCity.longitude,
            elevationMeters = 0.0,
            timeZoneId = CityPresets.defaultCity.timeZoneId
        )
    ),
    val nowMillis: Long = System.currentTimeMillis(),
    val dayOffset: Int = 0,
    val schedule: DailyPrayerSchedule? = null,
    val nextPrayer: NextPrayerInfo? = null,
    val sunProgressFraction: Float = 0f,
    val isDaytime: Boolean = false,
    val hijriDateText: String = "",
    val gregorianDateText: String = "",
    val currentTimeText: String = "",
    val utcOffsetText: String = "",
    val gpsStatus: GpsStatus = GpsStatus.Idle,
    val tickerMessage: RemoteTickerMessage? = null,
    val isLoaded: Boolean = false
)

class PrayerViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SettingsRepository(application)
    private val tickerRepository = RemoteMessageRepository(application)

    private val nowMillisFlow = MutableStateFlow(System.currentTimeMillis())
    private val dayOffsetFlow = MutableStateFlow(0)
    private val gpsStatusFlow = MutableStateFlow<GpsStatus>(GpsStatus.Idle)

    val uiState: StateFlow<MainUiState> = combine(
        repository.preferencesFlow,
        nowMillisFlow,
        dayOffsetFlow,
        gpsStatusFlow,
        tickerRepository.cachedMessageFlow
    ) { prefs, nowMs, dayOffset, gpsStatus, tickerMessage ->
        buildUiState(prefs, nowMs, dayOffset, gpsStatus, tickerMessage)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = buildUiState(
            prefs = AppPreferences(
                location = SavedLocation(
                    name = CityPresets.defaultCity.name,
                    country = CityPresets.defaultCity.country,
                    latitude = CityPresets.defaultCity.latitude,
                    longitude = CityPresets.defaultCity.longitude,
                    elevationMeters = 0.0,
                    timeZoneId = CityPresets.defaultCity.timeZoneId
                ),
                method = CityPresets.defaultCity.suggestedMethod
            ),
            nowMs = System.currentTimeMillis(),
            dayOffset = 0,
            gpsStatus = GpsStatus.Idle,
            tickerMessage = null,
            isLoaded = false
        )
    )

    init {
        viewModelScope.launch {
            while (isActive) {
                nowMillisFlow.value = System.currentTimeMillis()
                delay(1_000L)
            }
        }
        // Poll remote JSON announcement immediately and then every 5 minutes
        viewModelScope.launch {
            while (isActive) {
                tickerRepository.fetchAndCacheMessage()
                delay(5 * 60 * 1_000L)
            }
        }
    }

    private fun buildUiState(
        prefs: AppPreferences,
        nowMs: Long,
        dayOffset: Int,
        gpsStatus: GpsStatus,
        tickerMessage: RemoteTickerMessage?,
        isLoaded: Boolean = true
    ): MainUiState {
        val tz = TimeZone.getTimeZone(prefs.location.timeZoneId)
        val todayCal = Calendar.getInstance(tz).apply { timeInMillis = nowMs }
        val viewedCal = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, dayOffset) }

        val viewedSchedule = PrayerTimeCalculator.calculateForDate(
            year = viewedCal.get(Calendar.YEAR),
            monthZeroBased = viewedCal.get(Calendar.MONTH),
            dayOfMonth = viewedCal.get(Calendar.DAY_OF_MONTH),
            location = prefs.location,
            method = prefs.method,
            asrMethod = prefs.asrMethod,
            highLatitudeRule = prefs.highLatitudeRule,
            adjustments = prefs.adjustments
        )

        val todaySchedule = if (dayOffset == 0) {
            viewedSchedule
        } else {
            PrayerTimeCalculator.calculateForDate(
                year = todayCal.get(Calendar.YEAR),
                monthZeroBased = todayCal.get(Calendar.MONTH),
                dayOfMonth = todayCal.get(Calendar.DAY_OF_MONTH),
                location = prefs.location,
                method = prefs.method,
                asrMethod = prefs.asrMethod,
                highLatitudeRule = prefs.highLatitudeRule,
                adjustments = prefs.adjustments
            )
        }

        val nextPrayer = computeNextPrayer(todayCal, todaySchedule, nowMs, prefs)

        val daySpan = (todaySchedule.maghribMillis - todaySchedule.sunriseMillis).coerceAtLeast(1L)
        val isDaytime = nowMs in todaySchedule.sunriseMillis..todaySchedule.maghribMillis
        val sunProgress = when {
            nowMs <= todaySchedule.sunriseMillis -> 0f
            nowMs >= todaySchedule.maghribMillis -> 1f
            else -> ((nowMs - todaySchedule.sunriseMillis).toFloat() / daySpan.toFloat()).coerceIn(0f, 1f)
        }

        return MainUiState(
            preferences = prefs,
            nowMillis = nowMs,
            dayOffset = dayOffset,
            schedule = viewedSchedule,
            nextPrayer = nextPrayer,
            sunProgressFraction = sunProgress,
            isDaytime = isDaytime,
            hijriDateText = HijriDateHelper.formatHijri(
                viewedCal.timeInMillis,
                prefs.location.timeZoneId,
                prefs.useArabicDigits
            ),
            gregorianDateText = HijriDateHelper.formatGregorian(
                viewedCal.timeInMillis,
                prefs.location.timeZoneId,
                prefs.useArabicDigits
            ),
            currentTimeText = ArabicFormatters.formatTimeMillis(
                timeMillis = nowMs,
                timeZoneId = prefs.location.timeZoneId,
                use24Hour = prefs.use24HourFormat,
                useArabicDigits = prefs.useArabicDigits,
                showSeconds = prefs.showSeconds
            ),
            utcOffsetText = ArabicFormatters.formatUtcOffset(prefs.location.timeZoneId, nowMs),
            gpsStatus = gpsStatus,
            tickerMessage = tickerMessage,
            isLoaded = isLoaded
        )
    }

    private fun computeNextPrayer(
        todayCal: Calendar,
        todaySchedule: DailyPrayerSchedule,
        nowMs: Long,
        prefs: AppPreferences
    ): NextPrayerInfo {
        val nextToday = todaySchedule.entries.firstOrNull { it.timeMillis > nowMs }
        if (nextToday != null) {
            val idx = todaySchedule.entries.indexOf(nextToday)
            val prevMs = if (idx > 0) {
                todaySchedule.entries[idx - 1].timeMillis
            } else {
                val yesterdayCal = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }
                val yesterdaySchedule = PrayerTimeCalculator.calculateForDate(
                    year = yesterdayCal.get(Calendar.YEAR),
                    monthZeroBased = yesterdayCal.get(Calendar.MONTH),
                    dayOfMonth = yesterdayCal.get(Calendar.DAY_OF_MONTH),
                    location = prefs.location,
                    method = prefs.method,
                    asrMethod = prefs.asrMethod,
                    highLatitudeRule = prefs.highLatitudeRule,
                    adjustments = prefs.adjustments
                )
                yesterdaySchedule.entries.last().timeMillis
            }
            val span = (nextToday.timeMillis - prevMs).coerceAtLeast(1L)
            val progress = ((nowMs - prevMs).toFloat() / span.toFloat()).coerceIn(0f, 1f)
            return NextPrayerInfo(
                entry = nextToday,
                remainingMillis = (nextToday.timeMillis - nowMs).coerceAtLeast(0L),
                progressFraction = progress,
                isTomorrow = false
            )
        } else {
            val tomorrowCal = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
            val tomorrowSchedule = PrayerTimeCalculator.calculateForDate(
                year = tomorrowCal.get(Calendar.YEAR),
                monthZeroBased = tomorrowCal.get(Calendar.MONTH),
                dayOfMonth = tomorrowCal.get(Calendar.DAY_OF_MONTH),
                location = prefs.location,
                method = prefs.method,
                asrMethod = prefs.asrMethod,
                highLatitudeRule = prefs.highLatitudeRule,
                adjustments = prefs.adjustments
            )
            val tomorrowFajr = tomorrowSchedule.entries.first()
            val prevIsha = todaySchedule.entries.last().timeMillis
            val span = (tomorrowFajr.timeMillis - prevIsha).coerceAtLeast(1L)
            val progress = ((nowMs - prevIsha).toFloat() / span.toFloat()).coerceIn(0f, 1f)
            return NextPrayerInfo(
                entry = tomorrowFajr,
                remainingMillis = (tomorrowFajr.timeMillis - nowMs).coerceAtLeast(0L),
                progressFraction = progress,
                isTomorrow = true
            )
        }
    }

    fun shiftDay(delta: Int) {
        dayOffsetFlow.value = (dayOffsetFlow.value + delta).coerceIn(-365, 365)
    }

    fun resetToToday() {
        dayOffsetFlow.value = 0
    }

    fun fetchLocationViaGps() {
        if (gpsStatusFlow.value is GpsStatus.Locating) return
        viewModelScope.launch {
            gpsStatusFlow.value = GpsStatus.Locating
            when (val result = LocationHelper.fetchCurrentLocation(getApplication())) {
                is GpsFetchResult.Success -> {
                    repository.saveLocation(result.location)
                    gpsStatusFlow.value = GpsStatus.Success(result.location.name)
                }
                GpsFetchResult.ProviderDisabled -> gpsStatusFlow.value = GpsStatus.ProviderDisabled
                GpsFetchResult.Unavailable -> gpsStatusFlow.value = GpsStatus.Failed
            }
        }
    }

    fun onLocationPermissionDenied() {
        gpsStatusFlow.value = GpsStatus.PermissionDenied
    }

    fun clearGpsStatus() {
        gpsStatusFlow.value = GpsStatus.Idle
    }

    fun selectPresetCity(city: CityPreset) {
        viewModelScope.launch {
            repository.saveLocation(
                location = SavedLocation(
                    name = city.name,
                    country = city.country,
                    latitude = city.latitude,
                    longitude = city.longitude,
                    elevationMeters = city.elevationMeters,
                    timeZoneId = city.timeZoneId,
                    source = LocationSource.MANUAL
                ),
                suggestedMethod = city.suggestedMethod
            )
            gpsStatusFlow.value = GpsStatus.Success(city.name)
        }
    }

    fun saveManualCoordinates(
        name: String,
        latitude: Double,
        longitude: Double,
        elevationMeters: Double,
        timeZoneId: String
    ) {
        viewModelScope.launch {
            val resolvedName = name.trim().ifEmpty { "إحداثيات مخصّصة" }
            val safeElev = if (elevationMeters.isFinite()) elevationMeters else 0.0
            repository.saveLocation(
                SavedLocation(
                    name = resolvedName,
                    country = "",
                    latitude = latitude,
                    longitude = longitude,
                    elevationMeters = safeElev,
                    timeZoneId = timeZoneId,
                    source = LocationSource.MANUAL
                )
            )
            gpsStatusFlow.value = GpsStatus.Success(resolvedName)
        }
    }

    fun updateElevation(elevationMeters: Double) {
        viewModelScope.launch {
            val safeElev = if (elevationMeters.isFinite()) elevationMeters else 0.0
            repository.saveElevation(safeElev)
        }
    }

    fun updateMethod(method: CalculationMethod) {
        viewModelScope.launch { repository.saveMethod(method) }
    }

    fun updateAsrMethod(method: AsrJuristicMethod) {
        viewModelScope.launch { repository.saveAsrMethod(method) }
    }

    fun updateHighLatitudeRule(rule: HighLatitudeRule) {
        viewModelScope.launch { repository.saveHighLatitudeRule(rule) }
    }

    fun adjustPrayerMinute(type: PrayerType, delta: Int) {
        viewModelScope.launch {
            val current = uiState.value.preferences.adjustments
            repository.saveAdjustments(current.update(type, delta))
        }
    }

    fun resetAdjustments() {
        viewModelScope.launch { repository.saveAdjustments(PrayerAdjustments()) }
    }

    fun adjustIqamaOffset(type: PrayerType, delta: Int) {
        viewModelScope.launch {
            val current = uiState.value.preferences.iqamaOffsets
            repository.saveIqamaOffsets(current.update(type, delta))
        }
    }

    fun resetIqamaOffsets() {
        viewModelScope.launch { repository.saveIqamaOffsets(IqamaOffsets()) }
    }

    fun updateDisplayOptions(
        use24HourFormat: Boolean? = null,
        useArabicDigits: Boolean? = null,
        showSeconds: Boolean? = null,
        layoutPreference: LayoutPreference? = null
    ) {
        viewModelScope.launch {
            val p = uiState.value.preferences
            repository.saveDisplayOptions(
                use24HourFormat = use24HourFormat ?: p.use24HourFormat,
                useArabicDigits = useArabicDigits ?: p.useArabicDigits,
                showSeconds = showSeconds ?: p.showSeconds,
                layoutPreference = layoutPreference ?: p.layoutPreference
            )
        }
    }
}
