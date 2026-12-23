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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import java.util.Locale
import com.example.R
import com.example.domain.ArabicFormatters
import com.example.model.LayoutPreference
import com.example.model.PrayerType
import com.example.ui.MainUiState
import com.example.ui.components.FocusableSanctuaryCard
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ChampagneFocus
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.IvoryMoonlight
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MistSlate
import com.example.ui.theme.OasisEmerald
import com.example.ui.theme.PrayerTimeGreen
import com.example.ui.theme.SanctuaryGold
import com.example.ui.theme.SapphireCard
import com.example.ui.theme.SubtleGoldBorder
import com.example.ui.theme.SubtleLightBorder
import com.example.ui.theme.TwilightNavy

@Composable
fun SettingsScreen(
    uiState: MainUiState,
    isTvLayout: Boolean,
    onSaveElevation: (Double) -> Unit,
    onAdjustMinute: (PrayerType, Int) -> Unit,
    onResetAdjustments: () -> Unit,
    onAdjustIqama: (PrayerType, Int) -> Unit,
    onResetIqama: () -> Unit,
    onToggle24h: (Boolean) -> Unit,
    onToggleArabicDigits: (Boolean) -> Unit,
    onToggleShowSeconds: (Boolean) -> Unit,
    onSelectLayout: (LayoutPreference) -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val prefs = uiState.preferences
    val currentElevation = if (prefs.location.elevationMeters.isFinite()) prefs.location.elevationMeters else 0.0
    var elevationInput by rememberSaveable(currentElevation) {
        mutableStateOf(
            if (currentElevation == 0.0) ""
            else if (currentElevation % 1.0 == 0.0) currentElevation.toInt().toString()
            else String.format(Locale.US, "%.1f", currentElevation)
        )
    }
    var elevationSavedNotice by remember { mutableStateOf(false) }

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
                        modifier = Modifier.testTag("settings_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.action_close),
                            tint = SanctuaryGold
                        )
                    }
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.headlineLarge.copy(fontFamily = AmiriFontFamily),
                        color = ChampagneFocus
                    )
                }
            }

            // Display Options
            item {
                SettingsSectionCard(title = stringResource(R.string.settings_display_title)) {
                    SettingsSwitchRow(
                        title = stringResource(R.string.settings_24h_title),
                        subtitle = stringResource(R.string.settings_24h_desc),
                        checked = prefs.use24HourFormat,
                        onCheckedChange = onToggle24h,
                        testTag = "switch_24h"
                    )
                    HorizontalDivider(color = SubtleLightBorder)
                    SettingsSwitchRow(
                        title = stringResource(R.string.settings_arabic_digits_title),
                        subtitle = stringResource(R.string.settings_arabic_digits_desc),
                        checked = prefs.useArabicDigits,
                        onCheckedChange = onToggleArabicDigits,
                        testTag = "switch_arabic_digits"
                    )
                    HorizontalDivider(color = SubtleLightBorder)
                    SettingsSwitchRow(
                        title = stringResource(R.string.settings_show_seconds_title),
                        subtitle = stringResource(R.string.settings_show_seconds_desc),
                        checked = prefs.showSeconds,
                        onCheckedChange = onToggleShowSeconds,
                        testTag = "switch_show_seconds"
                    )
                    HorizontalDivider(color = SubtleLightBorder)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.settings_layout_mode),
                            style = MaterialTheme.typography.titleMedium,
                            color = IvoryMoonlight
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LayoutPreference.entries.forEach { mode ->
                                val selected = prefs.layoutPreference == mode
                                FocusableSanctuaryCard(
                                    onClick = { onSelectLayout(mode) },
                                    shape = RoundedCornerShape(14.dp),
                                    backgroundBrush = if (selected) {
                                        Brush.linearGradient(listOf(DeepEmerald, SapphireCard))
                                    } else {
                                        Brush.linearGradient(listOf(MidnightNavy, MidnightNavy))
                                    },
                                    defaultBorderColor = if (selected) OasisEmerald else SubtleLightBorder,
                                    focusedScale = 1.03f,
                                    testTag = "layout_mode_${mode.id}",
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = mode.arabicName,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) ChampagneFocus else MistSlate,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 12.dp, horizontal = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Elevation parameter (used directly by SALATPC sunset dip formula; defaults to 0 m when empty)
            item {
                SettingsSectionCard(title = stringResource(R.string.settings_elevation_title)) {
                    Text(
                        text = stringResource(R.string.settings_elevation_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MistSlate
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = elevationInput,
                            onValueChange = {
                                elevationInput = it
                                elevationSavedNotice = false
                            },
                            placeholder = { Text(stringResource(R.string.settings_elevation_hint)) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Landscape,
                                    contentDescription = null,
                                    tint = SanctuaryGold
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SanctuaryGold,
                                unfocusedBorderColor = SubtleLightBorder,
                                focusedTextColor = IvoryMoonlight,
                                unfocusedTextColor = IvoryMoonlight,
                                cursorColor = SanctuaryGold
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_elevation_input")
                        )
                        Button(
                            onClick = {
                                val parsed = parseElevationInput(elevationInput)
                                onSaveElevation(parsed)
                                elevationSavedNotice = true
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SanctuaryGold,
                                contentColor = MidnightNavy
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("settings_elevation_save_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(
                                text = stringResource(R.string.settings_elevation_save),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }

                    val activeElevFormatted = if (currentElevation % 1.0 == 0.0) {
                        currentElevation.toInt().toString()
                    } else {
                        String.format(Locale.US, "%.1f", currentElevation)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${stringResource(R.string.settings_elevation_current)}: ${
                                ArabicFormatters.localizeDigits("$activeElevFormatted م", prefs.useArabicDigits)
                            }",
                            style = MaterialTheme.typography.labelLarge,
                            color = OasisEmerald
                        )
                        if (elevationSavedNotice) {
                            Text(
                                text = stringResource(R.string.settings_elevation_saved),
                                style = MaterialTheme.typography.labelMedium,
                                color = ChampagneFocus
                            )
                        }
                    }
                }
            }

            // Active Calculation Engine (SALATPC / IAU 2000B)
            item {
                SettingsSectionCard(title = stringResource(R.string.settings_engine_title)) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MidnightNavy.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, OasisEmerald.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.settings_engine_name),
                                style = MaterialTheme.typography.titleMedium,
                                color = ChampagneFocus
                            )
                            Text(
                                text = ArabicFormatters.localizeDigits(
                                    stringResource(R.string.settings_engine_summary),
                                    prefs.useArabicDigits
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MistSlate
                            )
                        }
                    }
                }
            }

            // Per-prayer manual minute adjustments
            item {
                SettingsSectionCard(title = stringResource(R.string.settings_adjustments_title)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.settings_adjustments_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MistSlate,
                            modifier = Modifier.weight(1f)
                        )
                        if (prefs.adjustments.hasAnyAdjustment) {
                            TextButton(
                                onClick = onResetAdjustments,
                                modifier = Modifier.testTag("reset_adjustments_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.RestartAlt,
                                    contentDescription = null,
                                    tint = SanctuaryGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.size(4.dp))
                                Text(
                                    text = stringResource(R.string.action_reset_adjustments),
                                    color = SanctuaryGold,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        PrayerType.entries.forEach { type ->
                            val offset = prefs.adjustments.forPrayer(type)
                            val offsetLabel = when {
                                offset > 0 -> "+$offset د"
                                offset < 0 -> "$offset د"
                                else -> "0 د"
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = type.arabicName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = IvoryMoonlight
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    IconButton(
                                        onClick = { onAdjustMinute(type, -1) },
                                        modifier = Modifier.testTag("adj_minus_${type.name.lowercase()}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Remove,
                                            contentDescription = stringResource(R.string.cd_decrease_minute),
                                            tint = SanctuaryGold
                                        )
                                    }
                                    Text(
                                        text = ArabicFormatters.localizeDigits(offsetLabel, prefs.useArabicDigits),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (offset == 0) MistSlate else ChampagneFocus,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.widthIn(min = 52.dp)
                                    )
                                    IconButton(
                                        onClick = { onAdjustMinute(type, 1) },
                                        modifier = Modifier.testTag("adj_plus_${type.name.lowercase()}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = stringResource(R.string.cd_increase_minute),
                                            tint = SanctuaryGold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Per-prayer mosque Iqama offset (+mm) shown beside start time in Android TV / landscape mode
            item {
                SettingsSectionCard(title = stringResource(R.string.settings_iqama_title)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.settings_iqama_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MistSlate,
                            modifier = Modifier.weight(1f)
                        )
                        if (prefs.iqamaOffsets.hasAnyOffset) {
                            TextButton(
                                onClick = onResetIqama,
                                modifier = Modifier.testTag("reset_iqama_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.RestartAlt,
                                    contentDescription = null,
                                    tint = SanctuaryGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.size(4.dp))
                                Text(
                                    text = stringResource(R.string.action_reset_iqama),
                                    color = SanctuaryGold,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        PrayerType.entries.filter { it.isObligatory }.forEach { type ->
                            val offset = prefs.iqamaOffsets.forPrayer(type)
                            val offsetLabel = if (offset > 0) {
                                "+${ArabicFormatters.localizeDigits(offset.toString(), prefs.useArabicDigits)}"
                            } else {
                                ArabicFormatters.localizeDigits("0 د", prefs.useArabicDigits)
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = type.arabicName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = IvoryMoonlight
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    IconButton(
                                        onClick = { onAdjustIqama(type, -1) },
                                        enabled = offset > 0,
                                        modifier = Modifier.testTag("iqama_minus_${type.name.lowercase()}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Remove,
                                            contentDescription = stringResource(R.string.cd_decrease_minute),
                                            tint = if (offset > 0) SanctuaryGold else MistSlate.copy(alpha = 0.35f)
                                        )
                                    }
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                        Text(
                                            text = offsetLabel,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = if (offset == 0) MistSlate else PrayerTimeGreen,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.widthIn(min = 52.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { onAdjustIqama(type, 1) },
                                        enabled = offset < 60,
                                        modifier = Modifier.testTag("iqama_plus_${type.name.lowercase()}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = stringResource(R.string.cd_increase_minute),
                                            tint = if (offset < 60) SanctuaryGold else MistSlate.copy(alpha = 0.35f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = SapphireCard.copy(alpha = 0.9f),
        border = BorderStroke(1.dp, SubtleGoldBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = ChampagneFocus
            )
            content()
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = IvoryMoonlight)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = MistSlate)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MidnightNavy,
                checkedTrackColor = SanctuaryGold,
                uncheckedThumbColor = MistSlate,
                uncheckedTrackColor = MidnightNavy
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

private fun parseElevationInput(raw: String): Double {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return 0.0
    val normalized = buildString(trimmed.length) {
        for (ch in trimmed) {
            when (ch) {
                in '٠'..'٩' -> append('0' + (ch - '٠'))
                in '۰'..'۹' -> append('0' + (ch - '۰'))
                '٫', ',' -> append('.')
                '−', '–' -> append('-')
                else -> append(ch)
            }
        }
    }
    return normalized.toDoubleOrNull()?.takeIf { it.isFinite() } ?: 0.0
}
