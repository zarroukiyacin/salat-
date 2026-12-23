package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CityPresets
import com.example.domain.ArabicFormatters
import com.example.model.CityPreset
import com.example.model.LocationSource
import com.example.ui.GpsStatus
import com.example.ui.MainUiState
import com.example.ui.components.FocusableSanctuaryCard
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ChampagneFocus
import com.example.ui.theme.DawnAmber
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.IvoryMoonlight
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MistSlate
import com.example.ui.theme.OasisEmerald
import com.example.ui.theme.SanctuaryGold
import com.example.ui.theme.SapphireCard
import com.example.ui.theme.SubtleGoldBorder
import com.example.ui.theme.SubtleLightBorder
import com.example.ui.theme.TwilightNavy
import java.util.Locale
import java.util.TimeZone

private val commonTimeZones = listOf(
    "Asia/Riyadh" to "الرياض / مكة (UTC+3)",
    "Africa/Casablanca" to "المغرب (Casablanca)",
    "Africa/Algiers" to "الجزائر (Algiers)",
    "Africa/Tunis" to "تونس (Tunis)",
    "Africa/Cairo" to "القاهرة (Cairo)",
    "Asia/Jerusalem" to "القدس (Jerusalem)",
    "Asia/Amman" to "عمّان (Amman)",
    "Asia/Dubai" to "دبي (Dubai)",
    "Asia/Qatar" to "الدوحة (Qatar)",
    "Asia/Kuwait" to "الكويت (Kuwait)",
    "Asia/Baghdad" to "بغداد (Baghdad)",
    "Asia/Beirut" to "بيروت (Beirut)",
    "Europe/Istanbul" to "إسطنبول (Istanbul)",
    "Europe/Paris" to "باريس / بروكسل (CET)",
    "Europe/London" to "لندن (GMT/BST)",
    "Europe/Berlin" to "برلين (Berlin)",
    "Europe/Madrid" to "مدريد (Madrid)",
    "America/Toronto" to "مونتريال / تورونتو",
    "America/New_York" to "نيويورك (EST/EDT)",
    "Asia/Kuala_Lumpur" to "كوالالمبور (MYT)",
    "Asia/Jakarta" to "جاكرتا (WIB)"
)

@Composable
fun LocationScreen(
    uiState: MainUiState,
    isTvLayout: Boolean,
    onRequestGps: () -> Unit,
    onSaveManual: (name: String, lat: Double, lng: Double, elev: Double, tzId: String) -> Unit,
    onSelectPreset: (CityPreset) -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val prefs = uiState.preferences
    val currentLoc = prefs.location

    var cityNameInput by rememberSaveable(currentLoc.name) { mutableStateOf(currentLoc.name) }
    var latInput by rememberSaveable(currentLoc.latitude) {
        mutableStateOf(String.format(Locale.US, "%.4f", currentLoc.latitude))
    }
    var lngInput by rememberSaveable(currentLoc.longitude) {
        mutableStateOf(String.format(Locale.US, "%.4f", currentLoc.longitude))
    }
    var elevInput by rememberSaveable(currentLoc.elevationMeters) {
        mutableStateOf(if (currentLoc.elevationMeters > 0) currentLoc.elevationMeters.toInt().toString() else "0")
    }
    var selectedTzId by rememberSaveable(currentLoc.timeZoneId) { mutableStateOf(currentLoc.timeZoneId) }
    var tzDropdownExpanded by remember { mutableStateOf(false) }

    var latError by remember { mutableStateOf<String?>(null) }
    var lngError by remember { mutableStateOf<String?>(null) }
    var searchQuery by rememberSaveable { mutableStateOf("") }

    val filteredPresets = remember(searchQuery) {
        if (searchQuery.isBlank()) {
            CityPresets.all
        } else {
            val q = searchQuery.trim()
            CityPresets.all.filter { it.name.contains(q) || it.country.contains(q) }
        }
    }

    val invalidNumberMsg = stringResource(R.string.error_invalid_number)
    val invalidLatMsg = stringResource(R.string.error_invalid_latitude)
    val invalidLngMsg = stringResource(R.string.error_invalid_longitude)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MidnightNavy)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_mosque_bg),
            contentDescription = stringResource(R.string.cd_hero_sky),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.32f)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MidnightNavy.copy(alpha = 0.68f),
                            TwilightNavy.copy(alpha = 0.78f),
                            MidnightNavy.copy(alpha = 0.88f)
                        )
                    )
                )
        )
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .widthIn(max = if (isTvLayout) 1180.dp else 640.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(
                start = if (isTvLayout) 36.dp else 16.dp,
                end = if (isTvLayout) 36.dp else 16.dp,
                top = if (isTvLayout) 20.dp else 10.dp,
                bottom = contentPadding.calculateBottomPadding() + 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("location_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.action_close),
                            tint = SanctuaryGold
                        )
                    }
                    Column {
                        Text(
                            text = stringResource(R.string.location_title),
                            style = MaterialTheme.typography.headlineLarge.copy(fontFamily = AmiriFontFamily),
                            color = ChampagneFocus
                        )
                        Text(
                            text = "${currentLoc.name}  •  ${
                                ArabicFormatters.formatCoordinates(
                                    currentLoc.latitude,
                                    currentLoc.longitude,
                                    prefs.useArabicDigits
                                )
                            }",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MistSlate
                        )
                    }
                }
            }

            // Auto GPS Card
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = SapphireCard.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, if (currentLoc.source == LocationSource.GPS) OasisEmerald.copy(alpha = 0.6f) else SubtleGoldBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(OasisEmerald.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.GpsFixed,
                                    contentDescription = null,
                                    tint = OasisEmerald
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.location_auto_title),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = IvoryMoonlight
                                )
                                Text(
                                    text = stringResource(R.string.location_auto_desc),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MistSlate
                                )
                            }
                        }

                        GpsStatusBanner(uiState.gpsStatus)

                        Button(
                            onClick = onRequestGps,
                            enabled = uiState.gpsStatus !is GpsStatus.Locating,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SanctuaryGold,
                                contentColor = MidnightNavy
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("gps_locate_button")
                        ) {
                            if (uiState.gpsStatus is GpsStatus.Locating) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = MidnightNavy,
                                    strokeWidth = 2.5.dp
                                )
                                Spacer(modifier = Modifier.size(10.dp))
                                Text(stringResource(R.string.location_status_locating))
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.MyLocation,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.size(8.dp))
                                Text(
                                    text = stringResource(R.string.action_refresh_gps),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }
            }

            // Manual Coordinates Form
            item {
                val fieldColors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SanctuaryGold,
                    unfocusedBorderColor = SubtleLightBorder,
                    focusedLabelColor = SanctuaryGold,
                    unfocusedLabelColor = MistSlate,
                    focusedTextColor = IvoryMoonlight,
                    unfocusedTextColor = IvoryMoonlight,
                    cursorColor = SanctuaryGold,
                    errorBorderColor = ErrorCoral,
                    errorLabelColor = ErrorCoral
                )

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = SapphireCard.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, SubtleGoldBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.location_manual_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = IvoryMoonlight
                        )
                        Text(
                            text = stringResource(R.string.location_manual_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MistSlate
                        )

                        OutlinedTextField(
                            value = cityNameInput,
                            onValueChange = { cityNameInput = it },
                            label = { Text(stringResource(R.string.location_city_label)) },
                            placeholder = { Text(stringResource(R.string.location_city_placeholder)) },
                            singleLine = true,
                            colors = fieldColors,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("manual_city_input")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = latInput,
                                onValueChange = {
                                    latInput = it
                                    latError = null
                                },
                                label = { Text(stringResource(R.string.location_latitude_label)) },
                                isError = latError != null,
                                supportingText = latError?.let { msg -> { Text(msg, color = ErrorCoral) } },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                colors = fieldColors,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("manual_lat_input")
                            )
                            OutlinedTextField(
                                value = lngInput,
                                onValueChange = {
                                    lngInput = it
                                    lngError = null
                                },
                                label = { Text(stringResource(R.string.location_longitude_label)) },
                                isError = lngError != null,
                                supportingText = lngError?.let { msg -> { Text(msg, color = ErrorCoral) } },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                colors = fieldColors,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("manual_lng_input")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = elevInput,
                                onValueChange = { elevInput = it },
                                label = { Text(stringResource(R.string.location_elevation_label)) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = fieldColors,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(0.9f)
                                    .testTag("manual_elev_input")
                            )

                            Box(modifier = Modifier.weight(1.1f)) {
                                OutlinedButton(
                                    onClick = { tzDropdownExpanded = true },
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, SubtleGoldBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(54.dp)
                                        .testTag("timezone_selector_button")
                                ) {
                                    Text(
                                        text = selectedTzId.substringAfterLast('/'),
                                        color = ChampagneFocus,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                DropdownMenu(
                                    expanded = tzDropdownExpanded,
                                    onDismissRequest = { tzDropdownExpanded = false },
                                    containerColor = SapphireCard
                                ) {
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                "${stringResource(R.string.action_use_device_tz)} (${TimeZone.getDefault().id})",
                                                color = OasisEmerald
                                            )
                                        },
                                        onClick = {
                                            selectedTzId = TimeZone.getDefault().id
                                            tzDropdownExpanded = false
                                        }
                                    )
                                    commonTimeZones.forEach { (id, label) ->
                                        DropdownMenuItem(
                                            text = { Text(label, color = IvoryMoonlight) },
                                            onClick = {
                                                selectedTzId = id
                                                tzDropdownExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = {
                                val parsedLat = parseLocalizedDouble(latInput)
                                val parsedLng = parseLocalizedDouble(lngInput)
                                val parsedElev = parseLocalizedDouble(elevInput) ?: 0.0

                                when {
                                    parsedLat == null -> latError = invalidNumberMsg
                                    parsedLat !in -90.0..90.0 -> latError = invalidLatMsg
                                }
                                when {
                                    parsedLng == null -> lngError = invalidNumberMsg
                                    parsedLng !in -180.0..180.0 -> lngError = invalidLngMsg
                                }

                                if (parsedLat != null && parsedLat in -90.0..90.0 &&
                                    parsedLng != null && parsedLng in -180.0..180.0
                                ) {
                                    onSaveManual(cityNameInput, parsedLat, parsedLng, parsedElev, selectedTzId)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = OasisEmerald,
                                contentColor = MidnightNavy
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("save_manual_coords_button")
                        ) {
                            Icon(imageVector = Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = stringResource(R.string.action_save),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }

            // Preset Cities Search Header
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.location_presets_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = ChampagneFocus
                    )
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text(stringResource(R.string.location_search_placeholder)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = SanctuaryGold
                            )
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SanctuaryGold,
                            unfocusedBorderColor = SubtleLightBorder,
                            focusedTextColor = IvoryMoonlight,
                            unfocusedTextColor = IvoryMoonlight,
                            cursorColor = SanctuaryGold
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("preset_search_input")
                    )
                }
            }

            // Presets list (chunked into 2 columns on TV/wide screens)
            if (isTvLayout) {
                items(filteredPresets.chunked(2)) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { city ->
                            PresetCityItem(
                                city = city,
                                isSelected = city.name == currentLoc.name && currentLoc.source == LocationSource.MANUAL,
                                useArabicDigits = prefs.useArabicDigits,
                                onClick = { onSelectPreset(city) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            } else {
                items(filteredPresets, key = { "${it.name}_${it.country}" }) { city ->
                    PresetCityItem(
                        city = city,
                        isSelected = city.name == currentLoc.name && currentLoc.source == LocationSource.MANUAL,
                        useArabicDigits = prefs.useArabicDigits,
                        onClick = { onSelectPreset(city) }
                    )
                }
            }
        }
    }
}

@Composable
private fun GpsStatusBanner(status: GpsStatus) {
    val (message, color, icon) = when (status) {
        GpsStatus.Idle, GpsStatus.Locating -> return
        is GpsStatus.Success -> Triple(
            "${stringResource(R.string.location_status_updated)}: ${status.locationName}",
            OasisEmerald,
            Icons.Rounded.Check
        )
        GpsStatus.PermissionDenied -> Triple(
            stringResource(R.string.location_status_permission_needed),
            DawnAmber,
            Icons.Rounded.WarningAmber
        )
        GpsStatus.ProviderDisabled -> Triple(
            stringResource(R.string.location_status_gps_disabled),
            DawnAmber,
            Icons.Rounded.WarningAmber
        )
        GpsStatus.Failed -> Triple(
            stringResource(R.string.location_status_failed),
            ErrorCoral,
            Icons.Rounded.WarningAmber
        )
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
            Text(text = message, style = MaterialTheme.typography.bodyMedium, color = IvoryMoonlight)
        }
    }
}

@Composable
private fun PresetCityItem(
    city: CityPreset,
    isSelected: Boolean,
    useArabicDigits: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FocusableSanctuaryCard(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        backgroundBrush = if (isSelected) {
            Brush.linearGradient(listOf(DeepEmerald, SapphireCard))
        } else {
            Brush.linearGradient(listOf(SapphireCard.copy(alpha = 0.85f), SapphireCard.copy(alpha = 0.85f)))
        },
        defaultBorderColor = if (isSelected) OasisEmerald.copy(alpha = 0.6f) else SubtleLightBorder,
        focusedScale = 1.02f,
        modifier = modifier.fillMaxWidth()
    ) { isFocused ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = null,
                    tint = if (isSelected || isFocused) ChampagneFocus else SanctuaryGold,
                    modifier = Modifier.size(20.dp)
                )
                Column {
                    Text(
                        text = "${city.name}، ${city.country}",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isSelected || isFocused) ChampagneFocus else IvoryMoonlight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = ArabicFormatters.formatCoordinates(city.latitude, city.longitude, useArabicDigits),
                        style = MaterialTheme.typography.labelSmall,
                        color = MistSlate,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (isSelected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = OasisEmerald,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

private fun parseLocalizedDouble(raw: String): Double? {
    val normalized = buildString(raw.length) {
        for (ch in raw.trim()) {
            when (ch) {
                in '٠'..'٩' -> append('0' + (ch - '٠'))
                in '۰'..'۹' -> append('0' + (ch - '۰'))
                '٫', ',' -> append('.')
                '−', '–' -> append('-')
                else -> append(ch)
            }
        }
    }
    return normalized.toDoubleOrNull()
}
