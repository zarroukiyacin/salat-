package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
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
import com.example.ui.theme.IqamaBadgeBg
import com.example.ui.theme.IqamaBadgeBorder
import com.example.ui.theme.IvoryMoonlight
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MistSlate
import com.example.ui.theme.OasisEmerald
import com.example.ui.theme.PrayerTimeGreen
import com.example.ui.theme.PrayerTimeGreenBright
import com.example.ui.theme.PrayerTimeGreenMuted
import com.example.ui.theme.QuietSlate
import com.example.ui.theme.SanctuaryEmerald
import com.example.ui.theme.SanctuaryGold
import com.example.ui.theme.SapphireCard
import com.example.ui.theme.SubtleGoldBorder
import com.example.ui.theme.SubtleLightBorder

/**
 * 10-foot Leanback Android TV & landscape phone Prayer Dashboard optimized for widescreen
 * displays, D-pad remote focus navigation, and guaranteed prayer-strip visibility above
 * the scrolling ticker banner across all landscape heights.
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
            painter = painterResource(id = R.drawable.img_mosque_bg),
            contentDescription = stringResource(R.string.cd_hero_sky),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.50f)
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

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
        ) {
            val isCompactHeight = maxHeight < 500.dp
            val isUltraCompact = maxHeight < 360.dp
            val showSolarArc = maxHeight >= 490.dp
            val showCompactSunStrip = !showSolarArc && maxHeight >= 415.dp

            val outerHPad = if (isCompactHeight) 18.dp else 32.dp
            val outerVPad = when {
                isUltraCompact -> 6.dp
                isCompactHeight -> 10.dp
                else -> 18.dp
            }
            val sectionGap = when {
                isUltraCompact -> 6.dp
                isCompactHeight -> 10.dp
                else -> 14.dp
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = outerHPad, vertical = outerVPad),
                verticalArrangement = Arrangement.spacedBy(sectionGap)
            ) {
                // Top TV Header Bar with D-pad action pills (always stays single-row)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(if (isCompactHeight) 10.dp else 14.dp)
                    ) {
                        AppHeaderLogo(
                            height = when {
                                isUltraCompact -> 34.dp
                                isCompactHeight -> 42.dp
                                else -> 50.dp
                            },
                            maxWidth = when {
                                isUltraCompact -> 110.dp
                                isCompactHeight -> 140.dp
                                else -> 180.dp
                            },
                            fallbackSize = if (isUltraCompact) 30.dp else 40.dp
                        )
                        Column(modifier = Modifier.weight(1f, fill = false)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.headlineLarge.copy(
                                        fontFamily = AmiriFontFamily,
                                        fontSize = when {
                                            isUltraCompact -> 20.sp
                                            isCompactHeight -> 24.sp
                                            else -> 28.sp
                                        },
                                        lineHeight = when {
                                            isUltraCompact -> 24.sp
                                            isCompactHeight -> 28.sp
                                            else -> 34.sp
                                        }
                                    ),
                                    color = ChampagneFocus,
                                    maxLines = 1
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = SapphireCard.copy(alpha = 0.85f),
                                    border = BorderStroke(1.dp, SubtleGoldBorder)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(
                                            horizontal = if (isCompactHeight) 8.dp else 12.dp,
                                            vertical = if (isCompactHeight) 2.dp else 4.dp
                                        ),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (prefs.location.source == LocationSource.GPS) {
                                                Icons.Rounded.GpsFixed
                                            } else {
                                                Icons.Rounded.LocationOn
                                            },
                                            contentDescription = null,
                                            tint = if (prefs.location.source == LocationSource.GPS) OasisEmerald else SanctuaryGold,
                                            modifier = Modifier.size(if (isCompactHeight) 13.dp else 15.dp)
                                        )
                                        Text(
                                            text = prefs.location.name,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontSize = if (isCompactHeight) 12.sp else 14.sp
                                            ),
                                            color = IvoryMoonlight,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            if (!isUltraCompact) {
                                Text(
                                    text = "${uiState.hijriDateText}  •  ${uiState.gregorianDateText}  •  ${stringResource(R.string.settings_engine_name)}",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = if (isCompactHeight) 11.sp else 13.sp
                                    ),
                                    color = MistSlate,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Remote-friendly horizontally scrollable action strip so it never squeezes title
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(if (isCompactHeight) 6.dp else 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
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

                // Main Widescreen Content (flexes gracefully via weight(1f) so header & bottom
                // prayer strip ALWAYS retain their full natural height above the ticker banner)
                if (isUltraCompact) {
                    CompactSpotlightBar(
                        uiState = uiState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(if (isCompactHeight) 14.dp else 22.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Start Panel (Right side in RTL): Giant clock + Next prayer countdown spotlight
                        Surface(
                            modifier = Modifier
                                .weight(1.15f)
                                .fillMaxHeight(),
                            shape = RoundedCornerShape(if (isCompactHeight) 22.dp else 28.dp),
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
                                    .padding(
                                        horizontal = if (isCompactHeight) 18.dp else 28.dp,
                                        vertical = if (isCompactHeight) 12.dp else 20.dp
                                    ),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(R.string.label_current_time),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontSize = if (isCompactHeight) 13.sp else 16.sp
                                        ),
                                        color = MistSlate
                                    )
                                    Text(
                                        text = uiState.utcOffsetText,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontSize = if (isCompactHeight) 12.sp else 14.sp
                                        ),
                                        color = SanctuaryGold
                                    )
                                }

                                Text(
                                    text = uiState.currentTimeText,
                                    style = MaterialTheme.typography.displayLarge.copy(
                                        fontFamily = MaterialTheme.typography.displayMedium.fontFamily,
                                        fontSize = if (isCompactHeight) 36.sp else 56.sp,
                                        lineHeight = if (isCompactHeight) 42.sp else 64.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = IvoryMoonlight,
                                    maxLines = 1
                                )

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
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontSize = if (isCompactHeight) 12.sp else 15.sp
                                            ),
                                            color = OasisEmerald
                                        )
                                        Text(
                                            text = nextPrayer?.entry?.displayName.orEmpty(),
                                            style = MaterialTheme.typography.displayLarge.copy(
                                                fontFamily = AmiriFontFamily,
                                                fontSize = if (isCompactHeight) 28.sp else 42.sp,
                                                lineHeight = if (isCompactHeight) 32.sp else 48.sp
                                            ),
                                            color = if (nextPrayer?.entry?.type == PrayerType.SUNRISE) {
                                                DawnAmber
                                            } else {
                                                ChampagneFocus
                                            },
                                            maxLines = 1
                                        )
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = stringResource(R.string.label_time_remaining),
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontSize = if (isCompactHeight) 12.sp else 15.sp
                                            ),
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
                                                fontSize = if (isCompactHeight) 26.sp else 36.sp,
                                                lineHeight = if (isCompactHeight) 30.sp else 42.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = ChampagneFocus,
                                            maxLines = 1
                                        )
                                    }
                                }

                                LinearProgressIndicator(
                                    progress = { (nextPrayer?.progressFraction ?: 0f).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(if (isCompactHeight) 6.dp else 9.dp)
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
                                verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 8.dp else 12.dp)
                            ) {
                                if (showSolarArc) {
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
                                        arcHeight = if (isCompactHeight) 76.dp else 96.dp,
                                        modifier = Modifier.weight(1f)
                                    )
                                } else if (showCompactSunStrip) {
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(18.dp),
                                        color = SapphireCard.copy(alpha = 0.88f),
                                        border = BorderStroke(1.dp, SubtleGoldBorder)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(horizontalAlignment = Alignment.Start) {
                                                Text(
                                                    text = stringResource(R.string.prayer_sunrise),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = DawnAmber
                                                )
                                                Text(
                                                    text = ArabicFormatters.formatClock(
                                                        sunriseEntry.hour24,
                                                        sunriseEntry.minute,
                                                        prefs.use24HourFormat,
                                                        prefs.useArabicDigits
                                                    ),
                                                    style = MaterialTheme.typography.titleMedium.copy(
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = PrayerTimeGreen
                                                )
                                            }
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(
                                                    text = stringResource(R.string.label_sun_arc),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MistSlate
                                                )
                                                Text(
                                                    text = ArabicFormatters.formatDurationArabic(
                                                        schedule.dayLengthMinutes,
                                                        prefs.useArabicDigits
                                                    ),
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = ChampagneFocus
                                                )
                                            }
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text(
                                                    text = stringResource(R.string.prayer_maghrib),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = OasisEmerald
                                                )
                                                Text(
                                                    text = ArabicFormatters.formatClock(
                                                        maghribEntry.hour24,
                                                        maghribEntry.minute,
                                                        prefs.use24HourFormat,
                                                        prefs.useArabicDigits
                                                    ),
                                                    style = MaterialTheme.typography.titleMedium.copy(
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = PrayerTimeGreen
                                                )
                                            }
                                        }
                                    }
                                }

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
                                    ),
                                    modifier = if (!showSolarArc) Modifier.fillMaxWidth() else Modifier
                                )
                            }
                        }
                    }
                }

                // Bottom 6-column Prayer Strip (Full D-pad focusable, guaranteed visible above ticker!)
                if (schedule != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tv_prayer_strip"),
                        horizontalArrangement = Arrangement.spacedBy(if (isCompactHeight) 8.dp else 14.dp)
                    ) {
                        schedule.entries.forEach { entry ->
                            val isNextToday = uiState.dayOffset == 0 &&
                                nextPrayer != null &&
                                !nextPrayer.isTomorrow &&
                                nextPrayer.entry.type == entry.type
                            val isPassed = uiState.dayOffset == 0 && entry.timeMillis < uiState.nowMillis
                            val iqamaMinutes = prefs.iqamaOffsets.forPrayer(entry.type)

                            TvPrayerCard(
                                entry = entry,
                                formattedTime = ArabicFormatters.formatClock(
                                    entry.hour24,
                                    entry.minute,
                                    prefs.use24HourFormat,
                                    prefs.useArabicDigits
                                ),
                                iqamaMinutes = iqamaMinutes,
                                useArabicDigits = prefs.useArabicDigits,
                                isNext = isNextToday,
                                isPassed = isPassed,
                                isCompact = isCompactHeight,
                                isUltraCompact = isUltraCompact,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactSpotlightBar(
    uiState: MainUiState,
    modifier: Modifier = Modifier
) {
    val prefs = uiState.preferences
    val nextPrayer = uiState.nextPrayer
    val schedule = uiState.schedule
    val sunriseEntry = schedule?.entries?.firstOrNull { it.type == PrayerType.SUNRISE }
    val maghribEntry = schedule?.entries?.firstOrNull { it.type == PrayerType.MAGHRIB }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        border = BorderStroke(1.2.dp, SubtleGoldBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        listOf(
                            DeepEmerald.copy(alpha = 0.88f),
                            SapphireCard.copy(alpha = 0.88f),
                            MidnightNavy.copy(alpha = 0.92f)
                        )
                    )
                )
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        text = "${stringResource(R.string.label_current_time)} • ${uiState.utcOffsetText}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MistSlate,
                        maxLines = 1
                    )
                    Text(
                        text = uiState.currentTimeText,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = IvoryMoonlight,
                        maxLines = 1
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (nextPrayer?.entry?.type == PrayerType.SUNRISE) {
                            stringResource(R.string.label_next_event_sunrise)
                        } else {
                            stringResource(R.string.label_next_prayer)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = OasisEmerald,
                        maxLines = 1
                    )
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = nextPrayer?.entry?.displayName.orEmpty(),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = AmiriFontFamily,
                                fontSize = 24.sp
                            ),
                            color = if (nextPrayer?.entry?.type == PrayerType.SUNRISE) DawnAmber else ChampagneFocus,
                            maxLines = 1
                        )
                        Text(
                            text = nextPrayer?.let {
                                ArabicFormatters.formatCountdown(
                                    it.remainingMillis,
                                    prefs.useArabicDigits,
                                    prefs.showSeconds
                                )
                            }.orEmpty(),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = ChampagneFocus,
                            maxLines = 1
                        )
                    }
                }

                if (sunriseEntry != null && maghribEntry != null) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = stringResource(R.string.prayer_sunrise),
                                style = MaterialTheme.typography.labelSmall,
                                color = DawnAmber,
                                maxLines = 1
                            )
                            Text(
                                text = ArabicFormatters.formatClock(
                                    sunriseEntry.hour24,
                                    sunriseEntry.minute,
                                    prefs.use24HourFormat,
                                    prefs.useArabicDigits
                                ),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = PrayerTimeGreen,
                                maxLines = 1
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = stringResource(R.string.prayer_maghrib),
                                style = MaterialTheme.typography.labelSmall,
                                color = OasisEmerald,
                                maxLines = 1
                            )
                            Text(
                                text = ArabicFormatters.formatClock(
                                    maghribEntry.hour24,
                                    maghribEntry.minute,
                                    prefs.use24HourFormat,
                                    prefs.useArabicDigits
                                ),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = PrayerTimeGreen,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            LinearProgressIndicator(
                progress = { (nextPrayer?.progressFraction ?: 0f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(50)),
                color = if (nextPrayer?.entry?.type == PrayerType.SUNRISE) DawnAmber else SanctuaryGold,
                trackColor = IvoryMoonlight.copy(alpha = 0.14f),
                strokeCap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun TvPrayerCard(
    entry: PrayerEntry,
    formattedTime: String,
    iqamaMinutes: Int,
    useArabicDigits: Boolean,
    isNext: Boolean,
    isPassed: Boolean,
    isCompact: Boolean,
    isUltraCompact: Boolean,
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

    val timeColor = when {
        isNext -> PrayerTimeGreenBright
        isPassed -> PrayerTimeGreenMuted
        else -> PrayerTimeGreen
    }

    FocusableSanctuaryCard(
        onClick = {},
        shape = RoundedCornerShape(if (isCompact) 16.dp else 22.dp),
        backgroundBrush = bgBrush,
        defaultBorderColor = borderColor,
        focusedScale = if (isCompact) 1.03f else 1.05f,
        testTag = "tv_prayer_card_${entry.type.name.lowercase()}",
        modifier = modifier
    ) { isFocused ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = if (isCompact) 6.dp else 10.dp,
                    vertical = when {
                        isUltraCompact -> 6.dp
                        isCompact -> 10.dp
                        else -> 14.dp
                    }
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(
                when {
                    isUltraCompact -> 3.dp
                    isCompact -> 5.dp
                    else -> 7.dp
                }
            )
        ) {
            if (!isUltraCompact) {
                Box(
                    modifier = Modifier
                        .size(if (isCompact) 30.dp else 38.dp)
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
                        modifier = Modifier.size(if (isCompact) 17.dp else 20.dp)
                    )
                }
            }

            Text(
                text = entry.displayName,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = AmiriFontFamily,
                    fontSize = when {
                        isUltraCompact -> 16.sp
                        isCompact -> 19.sp
                        else -> 23.sp
                    },
                    lineHeight = when {
                        isUltraCompact -> 20.sp
                        isCompact -> 22.sp
                        else -> 28.sp
                    }
                ),
                color = when {
                    isNext || isFocused -> ChampagneFocus
                    isSunrise -> DawnAmber
                    isPassed -> MistSlate.copy(alpha = 0.68f)
                    else -> IvoryMoonlight
                },
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Keep HH:mm + +mm badge in LTR so "+5" never reverses visually to "5+" in Arabic RTL
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(if (isCompact) 4.dp else 6.dp)
                ) {
                    Text(
                        text = formattedTime,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = when {
                                isUltraCompact -> 16.sp
                                isCompact -> 19.sp
                                else -> 23.sp
                            },
                            lineHeight = when {
                                isUltraCompact -> 20.sp
                                isCompact -> 22.sp
                                else -> 28.sp
                            },
                            fontWeight = FontWeight.Bold
                        ),
                        color = timeColor,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                    if (iqamaMinutes > 0 && entry.type.isObligatory) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = IqamaBadgeBg,
                            border = BorderStroke(1.dp, IqamaBadgeBorder),
                            modifier = Modifier.testTag("tv_iqama_badge_${entry.type.name.lowercase()}")
                        ) {
                            Text(
                                text = "+${ArabicFormatters.localizeDigits(iqamaMinutes.toString(), useArabicDigits)}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = when {
                                        isUltraCompact -> 10.sp
                                        isCompact -> 11.sp
                                        else -> 13.sp
                                    },
                                    fontWeight = FontWeight.Bold
                                ),
                                color = PrayerTimeGreenBright,
                                maxLines = 1,
                                modifier = Modifier.padding(
                                    horizontal = if (isCompact) 4.dp else 6.dp,
                                    vertical = 1.dp
                                )
                            )
                        }
                    }
                }
            }

            if (!isUltraCompact) {
                when {
                    isNext -> Text(
                        text = stringResource(R.string.label_next_prayer),
                        style = MaterialTheme.typography.labelSmall,
                        color = OasisEmerald,
                        maxLines = 1
                    )
                    isPassed -> Text(
                        text = stringResource(R.string.label_passed),
                        style = MaterialTheme.typography.labelSmall,
                        color = QuietSlate,
                        maxLines = 1
                    )
                    else -> Spacer(modifier = Modifier.height(14.dp))
                }
            }
        }
    }
}
