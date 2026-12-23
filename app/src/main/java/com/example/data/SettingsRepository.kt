package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppPreferences
import com.example.model.AsrJuristicMethod
import com.example.model.CalculationMethod
import com.example.model.HighLatitudeRule
import com.example.model.IqamaOffsets
import com.example.model.LayoutPreference
import com.example.model.LocationSource
import com.example.model.PrayerAdjustments
import com.example.model.SavedLocation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.prayerDataStore: DataStore<Preferences> by preferencesDataStore(name = "al_mawaqit_prefs")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val LOC_NAME = stringPreferencesKey("loc_name")
        val LOC_COUNTRY = stringPreferencesKey("loc_country")
        val LOC_LAT = doublePreferencesKey("loc_lat")
        val LOC_LNG = doublePreferencesKey("loc_lng")
        val LOC_ELEV = doublePreferencesKey("loc_elev")
        val LOC_TZ = stringPreferencesKey("loc_tz")
        val LOC_SOURCE = stringPreferencesKey("loc_source")

        val METHOD = stringPreferencesKey("calc_method")
        val ASR_METHOD = stringPreferencesKey("asr_method")
        val HIGH_LAT = stringPreferencesKey("high_lat")

        val ADJ_FAJR = intPreferencesKey("adj_fajr")
        val ADJ_SUNRISE = intPreferencesKey("adj_sunrise")
        val ADJ_DHUHR = intPreferencesKey("adj_dhuhr")
        val ADJ_ASR = intPreferencesKey("adj_asr")
        val ADJ_MAGHRIB = intPreferencesKey("adj_maghrib")
        val ADJ_ISHA = intPreferencesKey("adj_isha")

        val IQAMA_FAJR = intPreferencesKey("iqama_fajr")
        val IQAMA_DHUHR = intPreferencesKey("iqama_dhuhr")
        val IQAMA_ASR = intPreferencesKey("iqama_asr")
        val IQAMA_MAGHRIB = intPreferencesKey("iqama_maghrib")
        val IQAMA_ISHA = intPreferencesKey("iqama_isha")

        val USE_24H = booleanPreferencesKey("use_24h")
        val USE_ARABIC_DIGITS = booleanPreferencesKey("use_arabic_digits")
        val SHOW_SECONDS = booleanPreferencesKey("show_seconds")
        val LAYOUT_PREF = stringPreferencesKey("layout_pref")
    }

    val preferencesFlow: Flow<AppPreferences> = context.prayerDataStore.data.map { prefs ->
        val defaultCity = CityPresets.defaultCity
        val location = SavedLocation(
            name = prefs[Keys.LOC_NAME] ?: defaultCity.name,
            country = prefs[Keys.LOC_COUNTRY] ?: defaultCity.country,
            latitude = prefs[Keys.LOC_LAT] ?: defaultCity.latitude,
            longitude = prefs[Keys.LOC_LNG] ?: defaultCity.longitude,
            elevationMeters = prefs[Keys.LOC_ELEV] ?: 0.0,
            timeZoneId = prefs[Keys.LOC_TZ] ?: defaultCity.timeZoneId,
            source = runCatching {
                LocationSource.valueOf(prefs[Keys.LOC_SOURCE] ?: LocationSource.MANUAL.name)
            }.getOrDefault(LocationSource.MANUAL)
        )
        AppPreferences(
            location = location,
            method = CalculationMethod.fromId(prefs[Keys.METHOD] ?: defaultCity.suggestedMethod.id),
            asrMethod = AsrJuristicMethod.fromId(prefs[Keys.ASR_METHOD] ?: AsrJuristicMethod.STANDARD.id),
            highLatitudeRule = HighLatitudeRule.fromId(prefs[Keys.HIGH_LAT] ?: HighLatitudeRule.ANGLE_BASED.id),
            adjustments = PrayerAdjustments(
                fajr = prefs[Keys.ADJ_FAJR] ?: 0,
                sunrise = prefs[Keys.ADJ_SUNRISE] ?: 0,
                dhuhr = prefs[Keys.ADJ_DHUHR] ?: 0,
                asr = prefs[Keys.ADJ_ASR] ?: 0,
                maghrib = prefs[Keys.ADJ_MAGHRIB] ?: 0,
                isha = prefs[Keys.ADJ_ISHA] ?: 0
            ),
            iqamaOffsets = IqamaOffsets(
                fajr = (prefs[Keys.IQAMA_FAJR] ?: 0).coerceIn(0, 60),
                dhuhr = (prefs[Keys.IQAMA_DHUHR] ?: 0).coerceIn(0, 60),
                asr = (prefs[Keys.IQAMA_ASR] ?: 0).coerceIn(0, 60),
                maghrib = (prefs[Keys.IQAMA_MAGHRIB] ?: 0).coerceIn(0, 60),
                isha = (prefs[Keys.IQAMA_ISHA] ?: 0).coerceIn(0, 60)
            ),
            use24HourFormat = prefs[Keys.USE_24H] ?: true,
            useArabicDigits = prefs[Keys.USE_ARABIC_DIGITS] ?: false,
            showSeconds = prefs[Keys.SHOW_SECONDS] ?: true,
            layoutPreference = LayoutPreference.fromId(prefs[Keys.LAYOUT_PREF] ?: LayoutPreference.AUTO.id)
        )
    }

    suspend fun saveLocation(location: SavedLocation, suggestedMethod: CalculationMethod? = null) {
        context.prayerDataStore.edit { prefs ->
            prefs[Keys.LOC_NAME] = location.name
            prefs[Keys.LOC_COUNTRY] = location.country
            prefs[Keys.LOC_LAT] = location.latitude
            prefs[Keys.LOC_LNG] = location.longitude
            prefs[Keys.LOC_ELEV] = location.elevationMeters
            prefs[Keys.LOC_TZ] = location.timeZoneId
            prefs[Keys.LOC_SOURCE] = location.source.name
            if (suggestedMethod != null) {
                prefs[Keys.METHOD] = suggestedMethod.id
            }
        }
    }

    suspend fun saveElevation(elevationMeters: Double) {
        val safeValue = if (elevationMeters.isFinite()) elevationMeters else 0.0
        context.prayerDataStore.edit { prefs ->
            prefs[Keys.LOC_ELEV] = safeValue
        }
    }

    suspend fun saveMethod(method: CalculationMethod) {
        context.prayerDataStore.edit { it[Keys.METHOD] = method.id }
    }

    suspend fun saveAsrMethod(method: AsrJuristicMethod) {
        context.prayerDataStore.edit { it[Keys.ASR_METHOD] = method.id }
    }

    suspend fun saveHighLatitudeRule(rule: HighLatitudeRule) {
        context.prayerDataStore.edit { it[Keys.HIGH_LAT] = rule.id }
    }

    suspend fun saveAdjustments(adjustments: PrayerAdjustments) {
        context.prayerDataStore.edit { prefs ->
            prefs[Keys.ADJ_FAJR] = adjustments.fajr
            prefs[Keys.ADJ_SUNRISE] = adjustments.sunrise
            prefs[Keys.ADJ_DHUHR] = adjustments.dhuhr
            prefs[Keys.ADJ_ASR] = adjustments.asr
            prefs[Keys.ADJ_MAGHRIB] = adjustments.maghrib
            prefs[Keys.ADJ_ISHA] = adjustments.isha
        }
    }

    suspend fun saveIqamaOffsets(offsets: IqamaOffsets) {
        context.prayerDataStore.edit { prefs ->
            prefs[Keys.IQAMA_FAJR] = offsets.fajr
            prefs[Keys.IQAMA_DHUHR] = offsets.dhuhr
            prefs[Keys.IQAMA_ASR] = offsets.asr
            prefs[Keys.IQAMA_MAGHRIB] = offsets.maghrib
            prefs[Keys.IQAMA_ISHA] = offsets.isha
        }
    }

    suspend fun saveDisplayOptions(
        use24HourFormat: Boolean,
        useArabicDigits: Boolean,
        showSeconds: Boolean,
        layoutPreference: LayoutPreference
    ) {
        context.prayerDataStore.edit { prefs ->
            prefs[Keys.USE_24H] = use24HourFormat
            prefs[Keys.USE_ARABIC_DIGITS] = useArabicDigits
            prefs[Keys.SHOW_SECONDS] = showSeconds
            prefs[Keys.LAYOUT_PREF] = layoutPreference.id
        }
    }
}
