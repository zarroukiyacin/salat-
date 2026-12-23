package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.MarqueeSpacing
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.AlMawaqitTheme
import com.example.ui.theme.MosqueCardBottom
import com.example.ui.theme.MosqueCardTop
import com.example.ui.theme.MosqueDarkGreenText
import com.example.ui.theme.MosqueEmeraldCenter
import com.example.ui.theme.MosqueEmeraldEdge
import com.example.ui.theme.MosqueEmeraldMid
import com.example.ui.theme.MosqueGold
import com.example.ui.theme.MosqueGoldBright
import com.example.ui.theme.MosqueOffWhite
import com.example.ui.theme.MosqueRed
import com.example.ui.theme.ReemKufiFontFamily
import com.example.ui.theme.TajawalFontFamily

/**
 * Sample prayer item for the pure-design Android TV Mosque display (no calculation logic).
 */
data class MosquePrayerSample(
    val id: String,
    val nameAr: String,
    val timeText: String,
    val iqamaMinutes: Int,
    val isNext: Boolean = false
)

/**
 * Pure display state for the Android TV Mosque prayer screen.
 */
data class MosqueScreenSampleState(
    val hijriDateAr: String,
    val gregorianDateAr: String,
    val currentTimeHm: String,
    val currentSeconds: String,
    val sunriseTime: String,
    val jummahTime: String,
    val centerStatusLabel: String,
    val centerCountdown: String,
    val isIqamaPhase: Boolean = false,
    val isFriday: Boolean = false,
    val prayers: List<MosquePrayerSample>
)

/**
 * Predefined example datasets illustrating all requested display states:
 * 1. Normal state (next prayer highlighted)
 * 2. Between Adhan and Iqama (center announces Iqama countdown)
 * 3. Friday (الظهر replaced by الجمعة)
 */
object MosqueSampleData {

    val normalNextPrayer = MosqueScreenSampleState(
        hijriDateAr = "الأربعاء 13 رجب 1448",
        gregorianDateAr = "23 ديسمبر 2026",
        currentTimeHm = "12:34",
        currentSeconds = "52",
        sunriseTime = "07:24",
        jummahTime = "12:28",
        centerStatusLabel = "أذان العصر بعد",
        centerCountdown = "03:03:08",
        isIqamaPhase = false,
        isFriday = false,
        prayers = listOf(
            MosquePrayerSample(id = "fajr", nameAr = "الفجر", timeText = "05:52", iqamaMinutes = 20),
            MosquePrayerSample(id = "dhuhr", nameAr = "الظهر", timeText = "12:28", iqamaMinutes = 15),
            MosquePrayerSample(id = "asr", nameAr = "العصر", timeText = "15:38", iqamaMinutes = 10, isNext = true),
            MosquePrayerSample(id = "maghrib", nameAr = "المغرب", timeText = "17:14", iqamaMinutes = 5),
            MosquePrayerSample(id = "isha", nameAr = "العشاء", timeText = "18:45", iqamaMinutes = 15)
        )
    )

    val betweenAdhanAndIqama = MosqueScreenSampleState(
        hijriDateAr = "الأربعاء 13 رجب 1448",
        gregorianDateAr = "23 ديسمبر 2026",
        currentTimeHm = "12:36",
        currentSeconds = "18",
        sunriseTime = "07:24",
        jummahTime = "12:28",
        centerStatusLabel = "إقامة الظهر بعد",
        centerCountdown = "06:42",
        isIqamaPhase = true,
        isFriday = false,
        prayers = listOf(
            MosquePrayerSample(id = "fajr", nameAr = "الفجر", timeText = "05:52", iqamaMinutes = 20),
            MosquePrayerSample(id = "dhuhr", nameAr = "الظهر", timeText = "12:28", iqamaMinutes = 15, isNext = true),
            MosquePrayerSample(id = "asr", nameAr = "العصر", timeText = "15:38", iqamaMinutes = 10),
            MosquePrayerSample(id = "maghrib", nameAr = "المغرب", timeText = "17:14", iqamaMinutes = 5),
            MosquePrayerSample(id = "isha", nameAr = "العشاء", timeText = "18:45", iqamaMinutes = 15)
        )
    )

    val fridayState = MosqueScreenSampleState(
        hijriDateAr = "الجمعة 15 رجب 1448",
        gregorianDateAr = "25 ديسمبر 2026",
        currentTimeHm = "11:42",
        currentSeconds = "09",
        sunriseTime = "07:25",
        jummahTime = "12:29",
        centerStatusLabel = "أذان الجمعة بعد",
        centerCountdown = "00:46:51",
        isIqamaPhase = false,
        isFriday = true,
        prayers = listOf(
            MosquePrayerSample(id = "fajr", nameAr = "الفجر", timeText = "05:53", iqamaMinutes = 20),
            MosquePrayerSample(id = "dhuhr", nameAr = "الجمعة", timeText = "12:29", iqamaMinutes = 15, isNext = true),
            MosquePrayerSample(id = "asr", nameAr = "العصر", timeText = "15:39", iqamaMinutes = 10),
            MosquePrayerSample(id = "maghrib", nameAr = "المغرب", timeText = "17:15", iqamaMinutes = 5),
            MosquePrayerSample(id = "isha", nameAr = "العشاء", timeText = "18:46", iqamaMinutes = 15)
        )
    )
}

/**
 * Pure-design 16:9 Android TV Mosque prayer timetable inspired by Tunisian mosque architecture.
 * - Base reference: 960 x 540 dp (1920 x 1080 px), scales proportionally for 720p and 4K.
 * - Zero buttons, menus, selectors, icons, glass effects, neon glows, or drop shadows.
 * - Full-bleed radial emerald background, off-white header with crimson bottom rule,
 *   3-column monumental clock zone, 5 mihrab-arch cards, and full-width empty gold bottom bar.
 */
@Composable
fun TvMosqueDesignScreen(
    state: MosqueScreenSampleState = MosqueSampleData.normalNextPrayer,
    tickerMessageAr: String = "",
    modifier: Modifier = Modifier
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        BoxWithConstraints(
            modifier = modifier
                .fillMaxSize()
                .testTag("tv_mosque_design_screen")
        ) {
            val fullWidth = maxWidth
            val fullHeight = maxHeight
            // Scale factor relative to 960 x 540 dp base (1920 x 1080 px at xhdpi)
            val s = remember(fullWidth, fullHeight) {
                minOf(fullWidth.value / 960f, fullHeight.value / 540f).coerceAtLeast(0.42f)
            }
            val safeHorizontal = fullWidth * 0.05f
            val headerHeight = (50f * s).dp
            val redStripeHeight = (4f * s).dp
            val bottomBannerHeight = (46f * s).dp
            val cardsHeight = (206f * s).dp
            val cardSpacing = (14f * s).dp
            val verticalGap = (12f * s).dp

            // Full-bleed default Zitouna Mosque interior background photo
            Image(
                painter = painterResource(id = R.drawable.img_mosque_bg),
                contentDescription = stringResource(R.string.cd_hero_sky),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Balanced translucent emerald radial overlay keeping the mosque architecture
            // clearly visible while preserving 10-meter contrast for clock & countdown text
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colorStops = arrayOf(
                                0.0f to MosqueEmeraldCenter.copy(alpha = 0.56f),
                                0.56f to MosqueEmeraldMid.copy(alpha = 0.68f),
                                1.0f to MosqueEmeraldEdge.copy(alpha = 0.84f)
                            ),
                            center = Offset(
                                x = constraints.maxWidth * 0.5f,
                                y = constraints.maxHeight * 0.42f
                            ),
                            radius = maxOf(constraints.maxWidth, constraints.maxHeight) * 0.78f
                        )
                    )
            )

            Column(modifier = Modifier.fillMaxSize()) {
                // 1. Off-white header bar with crimson Tunisian bottom accent line (no mosque name)
                MosqueHeaderBar(
                    hijriDateAr = state.hijriDateAr,
                    gregorianDateAr = state.gregorianDateAr,
                    height = headerHeight,
                    redStripeHeight = redStripeHeight,
                    horizontalPadding = safeHorizontal,
                    scale = s
                )

                // Middle + Mihrab Cards contained strictly within the 5% safe horizontal margin
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(
                            start = safeHorizontal,
                            end = safeHorizontal,
                            top = verticalGap,
                            bottom = (16f * s).dp
                        ),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // 2. Central 3-column zone: الشروق (right) | Clock + Countdown (center) | الجمعة (left)
                    MosqueCenterZone(
                        state = state,
                        scale = s,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )

                    Spacer(modifier = Modifier.height((8f * s).dp))

                    // 3. Five equal Tunisian mihrab-arch prayer cards
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(cardsHeight)
                            .testTag("mosque_prayer_cards_row"),
                        horizontalArrangement = Arrangement.spacedBy(cardSpacing),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        state.prayers.forEach { prayer ->
                            val displayName = if (prayer.id == "dhuhr" && state.isFriday) {
                                "الجمعة"
                            } else {
                                prayer.nameAr
                            }
                            MihrabPrayerCard(
                                nameAr = displayName,
                                timeText = prayer.timeText,
                                iqamaMinutes = prayer.iqamaMinutes,
                                isNext = prayer.isNext,
                                scale = s,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("mosque_card_${prayer.id}")
                            )
                        }
                    }
                }

                // 4. Full-width bottom gold banner displaying message_ar as a continuous RTL marquee
                val cleanTicker = remember(tickerMessageAr) {
                    tickerMessageAr.replace("\n", "   •   ").trim()
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(bottomBannerHeight)
                        .background(MosqueGold)
                        .testTag("mosque_reserved_gold_banner"),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (cleanTicker.isNotBlank()) {
                        Text(
                            text = cleanTicker,
                            style = TextStyle(
                                fontFamily = TajawalFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = (23f * s).sp,
                                lineHeight = (28f * s).sp,
                                color = MosqueDarkGreenText,
                                fontFeatureSettings = "tnum",
                                platformStyle = PlatformTextStyle(includeFontPadding = false)
                            ),
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier
                                .fillMaxWidth()
                                .basicMarquee(
                                    iterations = Int.MAX_VALUE,
                                    repeatDelayMillis = 0,
                                    initialDelayMillis = 400,
                                    spacing = MarqueeSpacing((96f * s).dp),
                                    velocity = (56f * s).dp
                                )
                                .testTag("mosque_ticker_text")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MosqueHeaderBar(
    hijriDateAr: String,
    gregorianDateAr: String,
    height: Dp,
    redStripeHeight: Dp,
    horizontalPadding: Dp,
    scale: Float
) {
    val dateStyle = TextStyle(
        fontFamily = TajawalFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = (21f * scale).sp,
        lineHeight = (25f * scale).sp,
        color = MosqueDarkGreenText,
        fontFeatureSettings = "tnum",
        platformStyle = PlatformTextStyle(includeFontPadding = false)
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .background(MosqueOffWhite)
                .padding(horizontal = horizontalPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Start (Right side in RTL): Hijri date
            Text(
                text = hijriDateAr,
                style = dateStyle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("mosque_hijri_date")
            )

            // End (Left side in RTL): Gregorian date
            Text(
                text = gregorianDateAr,
                style = dateStyle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("mosque_gregorian_date")
            )
        }

        // Tunisian crimson accent line along the bottom of the header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(redStripeHeight)
                .background(MosqueRed)
        )
    }
}

@Composable
private fun MosqueCenterZone(
    state: MosqueScreenSampleState,
    scale: Float,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Right column (Start in RTL): الشروق, frameless
        SideEventColumn(
            label = "الشروق",
            timeText = state.sunriseTime,
            scale = scale,
            modifier = Modifier
                .weight(0.23f)
                .testTag("mosque_sunrise_block")
        )

        // Center column: Monumental clock + gold seconds + Next Adhan / Iqama countdown
        Column(
            modifier = Modifier
                .weight(0.54f)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Keep HH:mm + :ss in LTR so seconds always appear accurately to the right of minutes
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = state.currentTimeHm,
                        style = TextStyle(
                            fontFamily = TajawalFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = (96f * scale).sp,
                            lineHeight = (96f * scale).sp,
                            color = MosqueOffWhite,
                            fontFeatureSettings = "tnum",
                            letterSpacing = (-1f * scale).sp,
                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                        ),
                        maxLines = 1,
                        modifier = Modifier
                            .alignByBaseline()
                            .testTag("mosque_main_clock")
                    )
                    Spacer(modifier = Modifier.width((4f * scale).dp))
                    Text(
                        text = ":${state.currentSeconds}",
                        style = TextStyle(
                            fontFamily = TajawalFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = (42f * scale).sp,
                            lineHeight = (44f * scale).sp,
                            color = MosqueGold,
                            fontFeatureSettings = "tnum",
                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                        ),
                        maxLines = 1,
                        modifier = Modifier
                            .alignByBaseline()
                            .testTag("mosque_clock_seconds")
                    )
                }
            }

            Spacer(modifier = Modifier.height((8f * scale).dp))

            // Next Adhan / Iqama announcement with gold countdown
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.testTag("mosque_countdown_row")
            ) {
                Text(
                    text = state.centerStatusLabel,
                    style = TextStyle(
                        fontFamily = ReemKufiFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = (23f * scale).sp,
                        lineHeight = (28f * scale).sp,
                        color = MosqueOffWhite,
                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                    ),
                    maxLines = 1
                )
                Spacer(modifier = Modifier.width((12f * scale).dp))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = state.centerCountdown,
                        style = TextStyle(
                            fontFamily = TajawalFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = (30f * scale).sp,
                            lineHeight = (32f * scale).sp,
                            color = MosqueGoldBright,
                            fontFeatureSettings = "tnum",
                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                        ),
                        maxLines = 1
                    )
                }
            }

            // Subtle architectural crimson underline only during the Adhan-to-Iqama interval
            if (state.isIqamaPhase) {
                Spacer(modifier = Modifier.height((5f * scale).dp))
                Box(
                    modifier = Modifier
                        .width((168f * scale).dp)
                        .height((3f * scale).dp)
                        .background(MosqueRed)
                )
            }
        }

        // Left column (End in RTL): الجمعة, frameless
        SideEventColumn(
            label = "الجمعة",
            timeText = state.jummahTime,
            scale = scale,
            modifier = Modifier
                .weight(0.23f)
                .testTag("mosque_jummah_block")
        )
    }
}

@Composable
private fun SideEventColumn(
    label: String,
    timeText: String,
    scale: Float,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontFamily = ReemKufiFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = (24f * scale).sp,
                lineHeight = (30f * scale).sp,
                color = MosqueOffWhite,
                platformStyle = PlatformTextStyle(includeFontPadding = false)
            ),
            textAlign = TextAlign.Center,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height((6f * scale).dp))
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(
                text = timeText,
                style = TextStyle(
                    fontFamily = TajawalFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = (40f * scale).sp,
                    lineHeight = (44f * scale).sp,
                    color = MosqueGoldBright,
                    fontFeatureSettings = "tnum",
                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                ),
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

/**
 * Prayer card shaped as a classic Tunisian mosque mihrab arch (vertical walls, rounded shoulders,
 * and refined pointed apex). Drawn directly via Canvas with zero shadows, blur, or decorative icons.
 */
@Composable
private fun MihrabPrayerCard(
    nameAr: String,
    timeText: String,
    iqamaMinutes: Int,
    isNext: Boolean,
    scale: Float,
    modifier: Modifier = Modifier
) {
    val primaryTextColor = if (isNext) MosqueDarkGreenText else MosqueOffWhite
    val iqamaTextColor = if (isNext) MosqueDarkGreenText else MosqueGoldBright
    val dividerColor = if (isNext) MosqueDarkGreenText.copy(alpha = 0.22f) else MosqueGold.copy(alpha = 0.42f)

    Box(
        modifier = modifier,
        contentAlignment = Alignment.BottomCenter
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val outerStrokePx = (if (isNext) 4.2f else 2.2f) * scale * density
            val inset = outerStrokePx / 2f

            val archPath = buildTunisianMihrabPath(
                left = inset,
                top = inset,
                right = size.width - inset,
                bottom = size.height - inset,
                cornerRadius = 5f * scale * density
            )

            // Surface fill
            if (isNext) {
                drawPath(path = archPath, color = MosqueOffWhite)
            } else {
                drawPath(
                    path = archPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(MosqueCardTop, MosqueCardBottom)
                    )
                )
            }

            // Whisper-thin recessed architectural inner arch hairline on non-active cards
            if (!isNext) {
                val innerInset = inset + (6.5f * scale * density)
                val innerPath = buildTunisianMihrabPath(
                    left = innerInset,
                    top = innerInset + (1.5f * scale * density),
                    right = size.width - innerInset,
                    bottom = size.height - innerInset,
                    cornerRadius = 3f * scale * density
                )
                drawPath(
                    path = innerPath,
                    color = MosqueGold.copy(alpha = 0.28f),
                    style = Stroke(
                        width = 1f * scale * density,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }

            // Crisp outer arch contour (thick Tunisian red for next prayer, antique gold otherwise)
            drawPath(
                path = archPath,
                color = if (isNext) MosqueRed else MosqueGold,
                style = Stroke(
                    width = outerStrokePx,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
        }

        // Typography chamber positioned cleanly below the arch crown
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = (44f * scale).dp,
                    bottom = (16f * scale).dp,
                    start = (10f * scale).dp,
                    end = (10f * scale).dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = nameAr,
                style = TextStyle(
                    fontFamily = ReemKufiFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = (27f * scale).sp,
                    lineHeight = (31f * scale).sp,
                    color = primaryTextColor,
                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                ),
                textAlign = TextAlign.Center,
                maxLines = 1
            )

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = timeText,
                    style = TextStyle(
                        fontFamily = TajawalFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = (42f * scale).sp,
                        lineHeight = (44f * scale).sp,
                        color = primaryTextColor,
                        fontFeatureSettings = "tnum",
                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                    ),
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy((6f * scale).dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.62f)
                        .height((1.2f * scale).dp)
                        .background(dividerColor)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy((6f * scale).dp)
                ) {
                    Text(
                        text = "الإقامة",
                        style = TextStyle(
                            fontFamily = TajawalFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = (15f * scale).sp,
                            lineHeight = (18f * scale).sp,
                            color = primaryTextColor.copy(alpha = if (isNext) 0.85f else 0.80f),
                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                        ),
                        maxLines = 1
                    )
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = "+$iqamaMinutes",
                            style = TextStyle(
                                fontFamily = TajawalFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = (18f * scale).sp,
                                lineHeight = (20f * scale).sp,
                                color = iqamaTextColor,
                                fontFeatureSettings = "tnum",
                                platformStyle = PlatformTextStyle(includeFontPadding = false)
                            ),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

/**
 * Constructs a balanced Tunisian pointed-horseshoe mihrab arch path.
 * Straight vertical lower chamber occupies the bottom ~66%, while the upper ~34%
 * rises gracefully to a subtle architectural apex.
 */
private fun buildTunisianMihrabPath(
    left: Float,
    top: Float,
    right: Float,
    bottom: Float,
    cornerRadius: Float
): Path {
    val width = right - left
    val height = bottom - top
    val centerX = (left + right) / 2f
    val shoulderY = top + height * 0.34f
    val cr = cornerRadius.coerceAtMost(width * 0.08f)

    return Path().apply {
        // Start at bottom-left after corner rounding
        moveTo(left + cr, bottom)
        // Bottom flat edge
        lineTo(right - cr, bottom)
        quadraticTo(right, bottom, right, bottom - cr)
        // Right straight wall up to arch shoulder
        lineTo(right, shoulderY)
        // Right curve rising into a dignified Tunisian pointed arch apex
        cubicTo(
            right, top + height * 0.14f,
            centerX + width * 0.20f, top + height * 0.085f,
            centerX, top
        )
        // Left curve descending symmetrically to left shoulder
        cubicTo(
            centerX - width * 0.20f, top + height * 0.085f,
            left, top + height * 0.14f,
            left, shoulderY
        )
        // Left straight wall down to bottom-left corner
        lineTo(left, bottom - cr)
        quadraticTo(left, bottom, left + cr, bottom)
        close()
    }
}

@Preview(
    name = "Mosque TV - Normal (1080p)",
    widthDp = 960,
    heightDp = 540,
    showBackground = true
)
@Composable
private fun TvMosqueDesignNormalPreview() {
    AlMawaqitTheme {
        TvMosqueDesignScreen(state = MosqueSampleData.normalNextPrayer)
    }
}

@Preview(
    name = "Mosque TV - Between Adhan & Iqama",
    widthDp = 960,
    heightDp = 540,
    showBackground = true
)
@Composable
private fun TvMosqueDesignIqamaPreview() {
    AlMawaqitTheme {
        TvMosqueDesignScreen(state = MosqueSampleData.betweenAdhanAndIqama)
    }
}

@Preview(
    name = "Mosque TV - Friday",
    widthDp = 960,
    heightDp = 540,
    showBackground = true
)
@Composable
private fun TvMosqueDesignFridayPreview() {
    AlMawaqitTheme {
        TvMosqueDesignScreen(state = MosqueSampleData.fridayState)
    }
}

@Preview(
    name = "Mosque TV - 720p Scale",
    widthDp = 1280,
    heightDp = 720,
    showBackground = true
)
@Composable
private fun TvMosqueDesign720pPreview() {
    AlMawaqitTheme {
        TvMosqueDesignScreen(state = MosqueSampleData.normalNextPrayer)
    }
}
