package com.example.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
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
import com.example.ui.components.DateNavigatorBar
import com.example.ui.components.NightTelemetryGrid
import com.example.ui.components.SolarArcCard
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
import com.example.ui.theme.PrayerTimeGreen
import com.example.ui.theme.PrayerTimeGreenBright
import com.example.ui.theme.PrayerTimeGreenMuted
import com.example.ui.theme.QuietSlate
import com.example.ui.theme.SanctuaryEmerald
import com.example.ui.theme.SanctuaryGold
import com.example.ui.theme.SapphireCard
import com.example.ui.theme.SubtleGoldBorder
import com.example.ui.theme.SubtleLightBorder
import com.example.ui.theme.TwilightNavy

@Composable
fun MobileHomeScreen(
    uiState: MainUiState,
    onRefreshGps: () -> Unit,
    onOpenLocation: () -> Unit,
    onOpenSettings: () -> Unit,
    onPrevDay: () -> Unit,
    onNextDay: () -> Unit,
    onResetToday: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val prefs = uiState.preferences
    val schedule = uiState.schedule
    val nextPrayer = uiState.nextPrayer

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(MidnightNavy, TwilightNavy, MidnightNavy)
                )
            )
    ) {
        // Atmospheric celestial hero artwork fading smoothly into midnight navy
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(330.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_sky_hero),
                contentDescription = stringResource(R.string.cd_hero_sky),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(0.62f)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to MidnightNavy.copy(alpha = 0.45f),
                                0.55f to MidnightNavy.copy(alpha = 0.35f),
                                0.85f to MidnightNavy.copy(alpha = 0.86f),
                                1.0f to MidnightNavy
                            )
                        )
                    )
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 10.dp,
                bottom = contentPadding.calculateBottomPadding() + 20.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top bar with emblem, location pill, GPS refresh, and Settings
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        AppHeaderLogo(
                            height = 42.dp,
                            fallbackSize = 32.dp
                        )
                        Column {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 24.sp,
                                    lineHeight = 28.sp
                                ),
                                color = ChampagneFocus
                            )
                            Text(
                                text = stringResource(R.string.settings_engine_name),
                                style = MaterialTheme.typography.labelSmall,
                                color = MistSlate,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onRefreshGps,
                            modifier = Modifier.testTag("home_refresh_gps_button")
                        ) {
                            if (uiState.gpsStatus is GpsStatus.Locating) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = SanctuaryGold,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = if (prefs.location.source == LocationSource.GPS) {
                                        Icons.Rounded.MyLocation
                                    } else {
                                        Icons.Rounded.Refresh
                                    },
                                    contentDescription = stringResource(R.string.action_refresh_gps),
                                    tint = SanctuaryGold
                                )
                            }
                        }
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.testTag("home_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = stringResource(R.string.cd_settings_icon),
                                tint = IvoryMoonlight
                            )
                        }
                    }
                }
            }

            // Location pill chip
            item {
                Surface(
                    onClick = onOpenLocation,
                    shape = RoundedCornerShape(50),
                    color = SapphireCard.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, SubtleGoldBorder),
                    modifier = Modifier.testTag("home_location_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (prefs.location.source == LocationSource.GPS) {
                                Icons.Rounded.GpsFixed
                            } else {
                                Icons.Rounded.LocationOn
                            },
                            contentDescription = stringResource(R.string.cd_gps_icon),
                            tint = if (prefs.location.source == LocationSource.GPS) OasisEmerald else SanctuaryGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (prefs.location.country.isNotBlank()) {
                                "${prefs.location.name}، ${prefs.location.country}"
                            } else {
                                prefs.location.name
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = IvoryMoonlight,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = ArabicFormatters.formatCoordinates(
                                prefs.location.latitude,
                                prefs.location.longitude,
                                prefs.useArabicDigits
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MistSlate,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Hero Countdown & Live Clock card
            item {
                HeroCountdownCard(
                    currentTime = uiState.currentTimeText,
                    utcOffset = uiState.utcOffsetText,
                    nextPrayerName = nextPrayer?.entry?.displayName.orEmpty(),
                    nextPrayerIsSunrise = nextPrayer?.entry?.type == PrayerType.SUNRISE,
                    nextPrayerTime = nextPrayer?.let {
                        ArabicFormatters.formatClock(
                            it.entry.hour24,
                            it.entry.minute,
                            prefs.use24HourFormat,
                            prefs.useArabicDigits
                        )
                    }.orEmpty(),
                    countdownText = nextPrayer?.let {
                        ArabicFormatters.formatCountdown(
                            it.remainingMillis,
                            prefs.useArabicDigits,
                            prefs.showSeconds
                        )
                    }.orEmpty(),
                    progressFraction = nextPrayer?.progressFraction ?: 0f
                )
            }

            // Date Navigator
            item {
                DateNavigatorBar(
                    hijriDate = uiState.hijriDateText,
                    gregorianDate = uiState.gregorianDateText,
                    dayOffset = uiState.dayOffset,
                    onPrevDay = onPrevDay,
                    onNextDay = onNextDay,
                    onResetToday = onResetToday
                )
            }

            // Prayer schedule rows
            if (schedule != null) {
                items(schedule.entries, key = { it.type.name }) { entry ->
                    val isNextToday = uiState.dayOffset == 0 &&
                        nextPrayer != null &&
                        !nextPrayer.isTomorrow &&
                        nextPrayer.entry.type == entry.type
                    val isPassed = uiState.dayOffset == 0 && entry.timeMillis < uiState.nowMillis

                    MobilePrayerRow(
                        entry = entry,
                        formattedTime = ArabicFormatters.formatClock(
                            entry.hour24,
                            entry.minute,
                            prefs.use24HourFormat,
                            prefs.useArabicDigits
                        ),
                        isNext = isNextToday,
                        isPassed = isPassed
                    )
                }

                // Solar Horizon Arc celebrating Sunrise & Maghrib
                item {
                    val sunriseEntry = schedule.entries.first { it.type == PrayerType.SUNRISE }
                    val maghribEntry = schedule.entries.first { it.type == PrayerType.MAGHRIB }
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
                        isDaytime = uiState.isDaytime
                    )
                }

                // Midnight, Last Third, Day Length, Qibla Bearing
                item {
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
    }
}

@Composable
private fun HeroCountdownCard(
    currentTime: String,
    utcOffset: String,
    nextPrayerName: String,
    nextPrayerIsSunrise: Boolean,
    nextPrayerTime: String,
    countdownText: String,
    progressFraction: Float
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hero_countdown_card"),
        shape = RoundedCornerShape(28.dp),
        color = Color.Transparent,
        border = BorderStroke(1.2.dp, SubtleGoldBorder)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            DeepEmerald.copy(alpha = 0.90f),
                            SapphireCard.copy(alpha = 0.92f),
                            MidnightNavy.copy(alpha = 0.94f)
                        )
                    )
                )
                .padding(horizontal = 22.dp, vertical = 20.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (nextPrayerIsSunrise) {
                            stringResource(R.string.label_next_event_sunrise)
                        } else {
                            stringResource(R.string.label_next_prayer)
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = OasisEmerald
                    )
                    Text(
                        text = "$currentTime  •  $utcOffset",
                        style = MaterialTheme.typography.labelMedium,
                        color = MistSlate
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = nextPrayerName,
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontFamily = AmiriFontFamily,
                                fontSize = 44.sp,
                                lineHeight = 50.sp
                            ),
                            color = if (nextPrayerIsSunrise) DawnAmber else ChampagneFocus
                        )
                        Text(
                            text = nextPrayerTime,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = PrayerTimeGreenBright
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = stringResource(R.string.label_time_remaining),
                            style = MaterialTheme.typography.labelMedium,
                            color = MistSlate
                        )
                        Text(
                            text = countdownText,
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = IvoryMoonlight
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                LinearProgressIndicator(
                    progress = { progressFraction.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(50)),
                    color = if (nextPrayerIsSunrise) DawnAmber else SanctuaryGold,
                    trackColor = IvoryMoonlight.copy(alpha = 0.14f),
                    strokeCap = StrokeCap.Round
                )
            }
        }
    }
}

@Composable
private fun MobilePrayerRow(
    entry: PrayerEntry,
    formattedTime: String,
    isNext: Boolean,
    isPassed: Boolean
) {
    val isSunrise = entry.type == PrayerType.SUNRISE
    val accent = prayerAccentColor(entry.type)

    val bgBrush = when {
        isNext -> Brush.linearGradient(listOf(SanctuaryEmerald, DeepEmerald))
        isSunrise -> Brush.linearGradient(listOf(DawnAmber.copy(alpha = 0.14f), SapphireCard.copy(alpha = 0.92f)))
        else -> Brush.linearGradient(listOf(SapphireCard.copy(alpha = 0.86f), SapphireCard.copy(alpha = 0.86f)))
    }
    val borderColor = when {
        isNext -> EmeraldHighlightBorder
        isSunrise -> DawnAmber.copy(alpha = 0.42f)
        else -> SubtleLightBorder
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("prayer_row_${entry.type.name.lowercase()}"),
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        border = BorderStroke(if (isNext) 1.5.dp else 1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(bgBrush)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (isNext) SanctuaryGold.copy(alpha = 0.22f)
                            else accent.copy(alpha = 0.14f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = prayerIcon(entry.type),
                        contentDescription = null,
                        tint = if (isNext) ChampagneFocus else if (isPassed) QuietSlate else accent,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column {
                    Text(
                        text = entry.displayName,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = AmiriFontFamily,
                            fontSize = 22.sp
                        ),
                        color = when {
                            isNext -> ChampagneFocus
                            isSunrise -> DawnAmber
                            isPassed -> MistSlate.copy(alpha = 0.72f)
                            else -> IvoryMoonlight
                        }
                    )
                    if (isNext) {
                        Text(
                            text = if (isSunrise) stringResource(R.string.label_next_event_sunrise)
                            else stringResource(R.string.label_next_prayer),
                            style = MaterialTheme.typography.labelSmall,
                            color = OasisEmerald
                        )
                    } else if (isPassed) {
                        Text(
                            text = stringResource(R.string.label_passed),
                            style = MaterialTheme.typography.labelSmall,
                            color = QuietSlate
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isPassed && !isNext) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = QuietSlate.copy(alpha = 0.7f),
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = formattedTime,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = when {
                        isNext -> PrayerTimeGreenBright
                        isPassed -> PrayerTimeGreenMuted
                        else -> PrayerTimeGreen
                    }
                )
            }
        }
    }
}
