package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.ArabicFormatters
import com.example.model.LocationSource
import com.example.model.PrayerEntry
import com.example.model.PrayerType
import com.example.ui.GpsStatus
import com.example.ui.MainUiState
import com.example.ui.components.AppHeaderLogo
import com.example.ui.components.FocusableSanctuaryCard
import com.example.ui.components.NightTelemetryGrid
import com.example.ui.components.SolarArcCard
import com.example.ui.components.TvActionPill
import com.example.ui.components.prayerAccentColor
import com.example.ui.components.prayerIcon
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ChampagneFocus
import com.example.ui.theme.DawnAmber
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.EmeraldHighlightBorder
import com.example.ui.theme.IvoryMoonlight
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MistSlate
import com.example.ui.theme.OasisEmerald
import com.example.ui.theme.QuietSlate
import com.example.ui.theme.SanctuaryEmerald
import com.example.ui.theme.SanctuaryGold
import com.example.ui.theme.SapphireCard
import com.example.ui.theme.SubtleGoldBorder
import com.example.ui.theme.SubtleLightBorder

/**
 * 10-foot Leanback Android TV Prayer Dashboard optimized for widescreen living room displays
 * and full D-pad remote control focus navigation.
 */
@Composable
fun TvHomeScreen(
    uiState: MainUiState,
    onRefreshGps: () -> Unit,
    onOpenLocation: () -> Unit,
    onOpenSettings: () -> Unit,
    onPrevDay: () -> Unit,
    onNextDay: () -> Unit,
    onResetToday: () -> Unit,
    modifier: Modifier = Modifier
) {
    val prefs = uiState.preferences
    val schedule = uiState.schedule
    val nextPrayer = uiState.nextPrayer
    val initialFocusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        runCatching { initialFocusRequester.requestFocus() }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MidnightNavy)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_sky_hero),
            contentDescription = stringResource(R.string.cd_hero_sky),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.38f)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MidnightNavy.copy(alpha = 0.72f),
                            MidnightNavy.copy(alpha = 0.56f),
                            MidnightNavy.copy(alpha = 0.90f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 36.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top TV Header Bar with D-pad action pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    AppHeaderLogo(
                        height = 54.dp,
                        maxWidth = 188.dp,
                        fallbackSize = 44.dp
                    )
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 30.sp
                                ),
                                color = ChampagneFocus
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = SapphireCard.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, SubtleGoldBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (prefs.location.source == LocationSource.GPS) {
                                            Icons.Rounded.GpsFixed
                                        } else {
                                            Icons.Rounded.LocationOn
                                        },
                                        contentDescription = null,
                                        tint = if (prefs.location.source == LocationSource.GPS) OasisEmerald else SanctuaryGold,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = prefs.location.name,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = IvoryMoonlight
                                    )
                                }
                            }
                        }
                        Text(
                            text = "${uiState.hijriDateText}  •  ${uiState.gregorianDateText}  •  ${prefs.method.arabicName}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MistSlate,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Remote-friendly action strip
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TvActionPill(
                        icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        label = stringResource(R.string.action_prev_day),
                        onClick = onPrevDay,
                        testTag = "tv_prev_day_pill"
                    )
                    if (uiState.dayOffset != 0) {
                        TvActionPill(
                            icon = Icons.Rounded.Today,
                            label = stringResource(R.string.action_today),
                            onClick = onResetToday,
                            highlighted = true,
                            testTag = "tv_today_pill"
                        )
                    }
                    TvActionPill(
                        icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        label = stringResource(R.string.action_next_day),
                        onClick = onNextDay,
                        testTag = "tv_next_day_pill"
                    )
                    TvActionPill(
                        icon = Icons.Rounded.MyLocation,
                        label = if (uiState.gpsStatus is GpsStatus.Locating) {
                            "جاري التحديد…"
                        } else {
                            stringResource(R.string.location_mode_gps)
                        },
                        onClick = onRefreshGps,
                        testTag = "tv_gps_pill"
                    )
                    TvActionPill(
                        icon = Icons.Rounded.LocationOn,
                        label = stringResource(R.string.nav_location),
                        onClick = onOpenLocation,
                        testTag = "tv_location_pill",
                        modifier = Modifier.focusRequester(initialFocusRequester)
                    )
                    TvActionPill(
                        icon = Icons.Rounded.Settings,
                        label = stringResource(R.string.nav_settings),
                        onClick = onOpenSettings,
                        testTag = "tv_settings_pill"
                    )
                }
            }

            // Main Widescreen Split Content
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Start Panel (Right side in RTL): Giant clock + Next prayer countdown spotlight
                Surface(
                    modifier = Modifier
                        .weight(1.15f)
                        .fillMaxHeight(),
                    shape = RoundedCornerShape(30.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.5.dp, SubtleGoldBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        DeepEmerald.copy(alpha = 0.88f),
                                        SapphireCard.copy(alpha = 0.86f),
                                        MidnightNavy.copy(alpha = 0.90f)
                                    )
                                )
                            )
                            .padding(horizontal = 32.dp, vertical = 24.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.label_current_time),
                                style = MaterialTheme.typography.titleMedium,
                                color = MistSlate
                            )
                            Text(
                                text = uiState.utcOffsetText,
                                style = MaterialTheme.typography.labelLarge,
                                color = SanctuaryGold
                            )
                        }

                        Text(
                            text = uiState.currentTimeText,
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontFamily = MaterialTheme.typography.displayMedium.fontFamily,
                                fontSize = 64.sp,
                                lineHeight = 72.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = IvoryMoonlight
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column {
                                Text(
                                    text = if (nextPrayer?.entry?.type == PrayerType.SUNRISE) {
                                        stringResource(R.string.label_next_event_sunrise)
                                    } else {
                                        stringResource(R.string.label_next_prayer)
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = OasisEmerald
                                )
                                Text(
                                    text = nextPrayer?.entry?.displayName.orEmpty(),
                                    style = MaterialTheme.typography.displayLarge.copy(
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 48.sp,
                                        lineHeight = 56.sp
                                    ),
                                    color = if (nextPrayer?.entry?.type == PrayerType.SUNRISE) {
                                        DawnAmber
                                    } else {
                                        ChampagneFocus
                                    }
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = stringResource(R.string.label_time_remaining),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MistSlate
                                )
                                Text(
                                    text = nextPrayer?.let {
                                        ArabicFormatters.formatCountdown(
                                            it.remainingMillis,
                                            prefs.useArabicDigits,
                                            prefs.showSeconds
                                        )
                                    }.orEmpty(),
                                    style = MaterialTheme.typography.displayMedium.copy(
                                        fontSize = 42.sp,
                                        lineHeight = 50.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = ChampagneFocus
                                )
                            }
                        }

                        LinearProgressIndicator(
                            progress = { (nextPrayer?.progressFraction ?: 0f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(50)),
                            color = if (nextPrayer?.entry?.type == PrayerType.SUNRISE) DawnAmber else SanctuaryGold,
                            trackColor = IvoryMoonlight.copy(alpha = 0.14f),
                            strokeCap = StrokeCap.Round
                        )
                    }
                }

                // End Panel (Left side in RTL): Solar arc & night/Qibla tiles
                if (schedule != null) {
                    val sunriseEntry = schedule.entries.first { it.type == PrayerType.SUNRISE }
                    val maghribEntry = schedule.entries.first { it.type == PrayerType.MAGHRIB }
                    Column(
                        modifier = Modifier
                            .weight(0.95f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        SolarArcCard(
                            sunriseLabel = ArabicFormatters.formatClock(
                                sunriseEntry.hour24,
                                sunriseEntry.minute,
                                prefs.use24HourFormat,
                                prefs.useArabicDigits
                            ),
                            maghribLabel = ArabicFormatters.formatClock(
                                maghribEntry.hour24,
                                maghribEntry.minute,
                                prefs.use24HourFormat,
                                prefs.useArabicDigits
                            ),
                            dayLengthLabel = ArabicFormatters.formatDurationArabic(
                                schedule.dayLengthMinutes,
                                prefs.useArabicDigits
                            ),
                            sunProgress = uiState.sunProgressFraction,
                            isDaytime = uiState.isDaytime,
                            arcHeight = 112.dp,
                            modifier = Modifier.weight(1f)
                        )

                        NightTelemetryGrid(
                            midnightText = ArabicFormatters.formatTimeMillis(
                                schedule.midnightMillis,
                                prefs.location.timeZoneId,
                                prefs.use24HourFormat,
                                prefs.useArabicDigits
                            ),
                            lastThirdText = ArabicFormatters.formatTimeMillis(
                                schedule.lastThirdMillis,
                                prefs.location.timeZoneId,
                                prefs.use24HourFormat,
                                prefs.useArabicDigits
                            ),
                            dayLengthText = ArabicFormatters.formatDurationArabic(
                                schedule.dayLengthMinutes,
                                prefs.useArabicDigits
                            ),
                            qiblaText = ArabicFormatters.formatQibla(
                                schedule.qiblaBearingDegrees,
                                prefs.useArabicDigits
                            )
                        )
                    }
                }
            }

            // Bottom 6-column Prayer Strip (Full D-pad focusable!)
            if (schedule != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    schedule.entries.forEach { entry ->
                        val isNextToday = uiState.dayOffset == 0 &&
                            nextPrayer != null &&
                            !nextPrayer.isTomorrow &&
                            nextPrayer.entry.type == entry.type
                        val isPassed = uiState.dayOffset == 0 && entry.timeMillis < uiState.nowMillis

                        TvPrayerCard(
                            entry = entry,
                            formattedTime = ArabicFormatters.formatClock(
                                entry.hour24,
                                entry.minute,
                                prefs.use24HourFormat,
                                prefs.useArabicDigits
                            ),
                            isNext = isNextToday,
                            isPassed = isPassed,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TvPrayerCard(
    entry: PrayerEntry,
    formattedTime: String,
    isNext: Boolean,
    isPassed: Boolean,
    modifier: Modifier = Modifier
) {
    val isSunrise = entry.type == PrayerType.SUNRISE
    val accent = prayerAccentColor(entry.type)

    val bgBrush = when {
        isNext -> Brush.verticalGradient(listOf(SanctuaryEmerald, DeepEmerald))
        isSunrise -> Brush.verticalGradient(listOf(DawnAmber.copy(alpha = 0.20f), SapphireCard.copy(alpha = 0.92f)))
        else -> Brush.verticalGradient(listOf(SapphireCard.copy(alpha = 0.92f), MidnightNavy.copy(alpha = 0.94f)))
    }
    val borderColor = when {
        isNext -> EmeraldHighlightBorder
        isSunrise -> DawnAmber.copy(alpha = 0.48f)
        else -> SubtleLightBorder
    }

    FocusableSanctuaryCard(
        onClick = {},
        shape = RoundedCornerShape(22.dp),
        backgroundBrush = bgBrush,
        defaultBorderColor = borderColor,
        focusedScale = 1.05f,
        testTag = "tv_prayer_card_${entry.type.name.lowercase()}",
        modifier = modifier
    ) { isFocused ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        if (isNext || isFocused) SanctuaryGold.copy(alpha = 0.22f)
                        else accent.copy(alpha = 0.14f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = prayerIcon(entry.type),
                    contentDescription = null,
                    tint = when {
                        isNext || isFocused -> ChampagneFocus
                        isPassed -> QuietSlate
                        else -> accent
                    },
                    modifier = Modifier.size(22.dp)
                )
            }

            Text(
                text = entry.displayName,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = AmiriFontFamily,
                    fontSize = 24.sp
                ),
                color = when {
                    isNext || isFocused -> ChampagneFocus
                    isSunrise -> DawnAmber
                    isPassed -> MistSlate.copy(alpha = 0.68f)
                    else -> IvoryMoonlight
                },
                textAlign = TextAlign.Center,
                maxLines = 1
            )

            Text(
                text = formattedTime,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = when {
                    isNext || isFocused -> IvoryMoonlight
                    isSunrise -> DawnAmber
                    isPassed -> MistSlate.copy(alpha = 0.68f)
                    else -> IvoryMoonlight
                },
                textAlign = TextAlign.Center,
                maxLines = 1
            )

            if (isNext) {
                Text(
                    text = stringResource(R.string.label_next_prayer),
                    style = MaterialTheme.typography.labelSmall,
                    color = OasisEmerald,
                    maxLines = 1
                )
            } else if (isPassed) {
                Text(
                    text = stringResource(R.string.label_passed),
                    style = MaterialTheme.typography.labelSmall,
                    color = QuietSlate,
                    maxLines = 1
                )
            } else {
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}
