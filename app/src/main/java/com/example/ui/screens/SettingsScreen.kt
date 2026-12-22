package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.ArabicFormatters
import com.example.model.AsrJuristicMethod
import com.example.model.CalculationMethod
import com.example.model.HighLatitudeRule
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
import com.example.ui.theme.SanctuaryGold
import com.example.ui.theme.SapphireCard
import com.example.ui.theme.SubtleGoldBorder
import com.example.ui.theme.SubtleLightBorder
import com.example.ui.theme.TwilightNavy

@Composable
fun SettingsScreen(
    uiState: MainUiState,
    isTvLayout: Boolean,
    onSelectMethod: (CalculationMethod) -> Unit,
    onSelectAsr: (AsrJuristicMethod) -> Unit,
    onSelectHighLat: (HighLatitudeRule) -> Unit,
    onAdjustMinute: (PrayerType, Int) -> Unit,
    onResetAdjustments: () -> Unit,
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

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(MidnightNavy, TwilightNavy, MidnightNavy)))
    ) {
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

            // Calculation Method
            item {
                SettingsSectionCard(title = stringResource(R.string.settings_method_title)) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        CalculationMethod.entries.forEach { method ->
                            val selected = prefs.method == method
                            val angleSummary = if (method.ishaIntervalMinutes != null) {
                                "الفجر ${method.fajrAngle}° • العشاء +${method.ishaIntervalMinutes}د"
                            } else {
                                "الفجر ${method.fajrAngle}° • العشاء ${method.ishaAngle}°"
                            }
                            SelectableOptionRow(
                                title = method.arabicName,
                                subtitle = ArabicFormatters.localizeDigits(angleSummary, prefs.useArabicDigits),
                                selected = selected,
                                onClick = { onSelectMethod(method) },
                                testTag = "method_${method.id}"
                            )
                        }
                    }
                }
            }

            // Asr & High Latitude
            item {
                SettingsSectionCard(title = stringResource(R.string.settings_asr_title)) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AsrJuristicMethod.entries.forEach { asr ->
                            SelectableOptionRow(
                                title = asr.arabicName,
                                subtitle = null,
                                selected = prefs.asrMethod == asr,
                                onClick = { onSelectAsr(asr) },
                                testTag = "asr_${asr.id}"
                            )
                        }
                    }
                }
            }

            item {
                SettingsSectionCard(title = stringResource(R.string.settings_high_lat_title)) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        HighLatitudeRule.entries.forEach { rule ->
                            SelectableOptionRow(
                                title = rule.arabicName,
                                subtitle = null,
                                selected = prefs.highLatitudeRule == rule,
                                onClick = { onSelectHighLat(rule) },
                                testTag = "high_lat_${rule.id}"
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

@Composable
private fun SelectableOptionRow(
    title: String,
    subtitle: String?,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    FocusableSanctuaryCard(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        backgroundBrush = if (selected) {
            Brush.linearGradient(listOf(DeepEmerald, SapphireCard))
        } else {
            Brush.linearGradient(listOf(MidnightNavy.copy(alpha = 0.65f), MidnightNavy.copy(alpha = 0.65f)))
        },
        defaultBorderColor = if (selected) OasisEmerald.copy(alpha = 0.7f) else SubtleLightBorder,
        focusedScale = 1.02f,
        testTag = testTag
    ) { isFocused ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (selected || isFocused) ChampagneFocus else IvoryMoonlight
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MistSlate
                    )
                }
            }
            if (selected) {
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
