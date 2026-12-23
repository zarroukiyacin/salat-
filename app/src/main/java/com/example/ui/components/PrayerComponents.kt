package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.model.PrayerType
import com.example.ui.theme.ChampagneFocus
import com.example.ui.theme.DawnAmber
import com.example.ui.theme.IvoryMoonlight
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MistSlate
import com.example.ui.theme.OasisEmerald
import com.example.ui.theme.PrayerTimeGreen
import com.example.ui.theme.QuietSlate
import com.example.ui.theme.SanctuaryGold
import com.example.ui.theme.SapphireCard
import com.example.ui.theme.SubtleGoldBorder
import com.example.ui.theme.SubtleLightBorder
import com.example.ui.theme.SunsetRose
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun prayerIcon(type: PrayerType): ImageVector = when (type) {
    PrayerType.FAJR -> Icons.Rounded.WbTwilight
    PrayerType.SUNRISE -> Icons.Rounded.WbSunny
    PrayerType.DHUHR -> Icons.Rounded.LightMode
    PrayerType.ASR -> Icons.Rounded.WbSunny
    PrayerType.MAGHRIB -> Icons.Rounded.WbTwilight
    PrayerType.ISHA -> Icons.Rounded.NightsStay
}

fun prayerAccentColor(type: PrayerType): Color = when (type) {
    PrayerType.FAJR -> OasisEmerald
    PrayerType.SUNRISE -> DawnAmber
    PrayerType.DHUHR -> SanctuaryGold
    PrayerType.ASR -> DawnAmber
    PrayerType.MAGHRIB -> SunsetRose
    PrayerType.ISHA -> MistSlate
}

/**
 * Interactive card/pill container with smooth TV D-pad focus scaling and glowing Champagne Gold border.
 */
@Composable
fun FocusableSanctuaryCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(20.dp),
    backgroundBrush: Brush = Brush.linearGradient(listOf(SapphireCard, SapphireCard)),
    defaultBorderColor: Color = SubtleLightBorder,
    focusedScale: Float = 1.035f,
    testTag: String? = null,
    content: @Composable (isFocused: Boolean) -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) focusedScale else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "focus_scale"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isFocused) ChampagneFocus else defaultBorderColor,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "focus_border"
    )
    val borderWidth = if (isFocused) 2.5.dp else 1.dp

    val taggedModifier = if (testTag != null) modifier.testTag(testTag) else modifier

    Box(
        modifier = taggedModifier
            .scale(scale)
            .clip(shape)
            .background(backgroundBrush, shape)
            .border(BorderStroke(borderWidth, borderColor), shape)
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = androidx.compose.material3.ripple(color = SanctuaryGold),
                role = Role.Button,
                onClick = onClick
            )
    ) {
        content(isFocused)
    }
}

/**
 * Subtle decorative 8-point Islamic geometric star drawn via Canvas.
 */
@Composable
fun GeometricStarEmblem(
    modifier: Modifier = Modifier,
    tint: Color = SanctuaryGold.copy(alpha = 0.25f)
) {
    Canvas(modifier = modifier) {
        val side = size.minDimension * 0.64f
        val topLeft = Offset((size.width - side) / 2f, (size.height - side) / 2f)
        val stroke = Stroke(width = size.minDimension * 0.04f)
        drawRect(color = tint, topLeft = topLeft, size = Size(side, side), style = stroke)
        rotate(degrees = 45f, pivot = center) {
            drawRect(color = tint, topLeft = topLeft, size = Size(side, side), style = stroke)
        }
        drawCircle(
            color = tint.copy(alpha = tint.alpha * 0.7f),
            radius = size.minDimension * 0.14f,
            center = center,
            style = stroke
        )
    }
}

const val HEADER_LOGO_URL =
    "https://www.affaires-religieuses.tn/storage/app/public/settings/January2021/x7559MWzXXXa1RYQr2A3.png"

/**
 * Displays the user-supplied logo at the top of the app using Coil with caching,
 * framed in a refined ivory-and-gold badge for crisp contrast on midnight navy,
 * and falling back gracefully to [GeometricStarEmblem] when offline.
 */
@Composable
fun AppHeaderLogo(
    modifier: Modifier = Modifier,
    height: Dp = 42.dp,
    maxWidth: Dp = 148.dp,
    fallbackSize: Dp = 32.dp
) {
    val context = LocalContext.current
    val request = remember(context) {
        ImageRequest.Builder(context)
            .data(HEADER_LOGO_URL)
            .crossfade(true)
            .build()
    }
    val logoDescription = stringResource(R.string.cd_header_logo)

    SubcomposeAsyncImage(
        model = request,
        contentDescription = logoDescription,
        contentScale = ContentScale.Fit,
        modifier = modifier
            .height(height)
            .widthIn(max = maxWidth)
            .testTag("app_header_logo"),
        loading = {
            GeometricStarEmblem(
                modifier = Modifier.size(fallbackSize),
                tint = SanctuaryGold.copy(alpha = 0.7f)
            )
        },
        error = {
            GeometricStarEmblem(
                modifier = Modifier.size(fallbackSize),
                tint = SanctuaryGold
            )
        },
        success = { painterState ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = IvoryMoonlight.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, SubtleGoldBorder)
            ) {
                androidx.compose.foundation.Image(
                    painter = painterState.painter,
                    contentDescription = logoDescription,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .height(height)
                        .widthIn(max = maxWidth)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    )
}

/**
 * Bespoke Canvas solar horizon arc celebrating Sunrise (الشروق), Maghrib (المغرب),
 * and the sun's live elevation progression across the sky.
 */
@Composable
fun SolarArcCard(
    sunriseLabel: String,
    maghribLabel: String,
    dayLengthLabel: String,
    sunProgress: Float,
    isDaytime: Boolean,
    modifier: Modifier = Modifier,
    arcHeight: Dp = 96.dp
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = SapphireCard.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, SubtleGoldBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WbSunny,
                        contentDescription = null,
                        tint = DawnAmber,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.label_sun_arc),
                        style = MaterialTheme.typography.titleMedium,
                        color = IvoryMoonlight
                    )
                }
                Text(
                    text = "${stringResource(R.string.label_day_length)}: $dayLengthLabel",
                    style = MaterialTheme.typography.labelMedium,
                    color = SanctuaryGold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(arcHeight)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val hPad = 24.dp.toPx()
                    val baseY = size.height - 14.dp.toPx()
                    val arcWidth = (size.width - hPad * 2f).coerceAtLeast(10f)
                    val radiusX = arcWidth / 2f
                    val radiusY = (baseY - 16.dp.toPx()).coerceAtLeast(10f)
                    val centerX = size.width / 2f

                    // Horizon line
                    drawLine(
                        color = QuietSlate.copy(alpha = 0.45f),
                        start = Offset(hPad - 10.dp.toPx(), baseY),
                        end = Offset(size.width - hPad + 10.dp.toPx(), baseY),
                        strokeWidth = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                    )

                    // Full dashed daytime arc
                    val arcTopLeft = Offset(centerX - radiusX, baseY - radiusY)
                    val arcSize = Size(radiusX * 2f, radiusY * 2f)
                    drawArc(
                        color = QuietSlate.copy(alpha = 0.35f),
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = arcTopLeft,
                        size = arcSize,
                        style = Stroke(
                            width = 2.5.dp.toPx(),
                            cap = StrokeCap.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f))
                        )
                    )

                    // Traversed luminous amber-gold arc
                    val clamped = sunProgress.coerceIn(0f, 1f)
                    if (clamped > 0f) {
                        drawArc(
                            brush = Brush.horizontalGradient(
                                listOf(DawnAmber, SanctuaryGold, SunsetRose)
                            ),
                            startAngle = 180f,
                            sweepAngle = 180f * clamped,
                            useCenter = false,
                            topLeft = arcTopLeft,
                            size = arcSize,
                            style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }

                    // Horizon endpoints (Sunrise left, Maghrib right visually on solar arc)
                    drawCircle(color = DawnAmber, radius = 4.5.dp.toPx(), center = Offset(hPad, baseY))
                    drawCircle(color = SunsetRose, radius = 4.5.dp.toPx(), center = Offset(size.width - hPad, baseY))

                    // Sun or Night indicator dot
                    val angleRad = PI - (clamped * PI)
                    val sunX = centerX + radiusX * cos(angleRad).toFloat()
                    val sunY = baseY - radiusY * sin(angleRad).toFloat()

                    if (isDaytime) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(ChampagneFocus.copy(alpha = 0.7f), Color.Transparent),
                                center = Offset(sunX, sunY),
                                radius = 18.dp.toPx()
                            ),
                            radius = 18.dp.toPx(),
                            center = Offset(sunX, sunY)
                        )
                        drawCircle(color = ChampagneFocus, radius = 7.dp.toPx(), center = Offset(sunX, sunY))
                        drawCircle(color = DawnAmber, radius = 4.dp.toPx(), center = Offset(sunX, sunY))
                    } else {
                        drawCircle(color = OasisEmerald.copy(alpha = 0.35f), radius = 9.dp.toPx(), center = Offset(sunX, sunY))
                        drawCircle(color = OasisEmerald, radius = 4.dp.toPx(), center = Offset(sunX, sunY))
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        text = stringResource(R.string.prayer_maghrib),
                        style = MaterialTheme.typography.labelSmall,
                        color = SunsetRose
                    )
                    Text(
                        text = maghribLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = PrayerTimeGreen
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = stringResource(R.string.prayer_sunrise),
                        style = MaterialTheme.typography.labelSmall,
                        color = DawnAmber
                    )
                    Text(
                        text = sunriseLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = PrayerTimeGreen
                    )
                }
            }
        }
    }
}

/**
 * Compact night & Qibla telemetry grid (midnight, last third, day length, Qibla bearing).
 */
@Composable
fun TelemetryTile(
    icon: ImageVector,
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = SapphireCard.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, SubtleLightBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MistSlate,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = IvoryMoonlight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun NightTelemetryGrid(
    midnightText: String,
    lastThirdText: String,
    dayLengthText: String,
    qiblaText: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TelemetryTile(
                icon = Icons.Rounded.Bedtime,
                label = stringResource(R.string.label_midnight),
                value = midnightText,
                accent = MistSlate,
                modifier = Modifier.weight(1f)
            )
            TelemetryTile(
                icon = Icons.Rounded.NightsStay,
                label = stringResource(R.string.label_last_third),
                value = lastThirdText,
                accent = OasisEmerald,
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TelemetryTile(
                icon = Icons.Rounded.WbSunny,
                label = stringResource(R.string.label_day_length),
                value = dayLengthText,
                accent = DawnAmber,
                modifier = Modifier.weight(1f)
            )
            TelemetryTile(
                icon = Icons.Rounded.Explore,
                label = stringResource(R.string.label_qibla),
                value = qiblaText,
                accent = SanctuaryGold,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun DateNavigatorBar(
    hijriDate: String,
    gregorianDate: String,
    dayOffset: Int,
    onPrevDay: () -> Unit,
    onNextDay: () -> Unit,
    onResetToday: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = SapphireCard.copy(alpha = 0.78f),
        border = BorderStroke(1.dp, SubtleLightBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onPrevDay,
                modifier = Modifier.testTag("prev_day_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDescription = stringResource(R.string.action_prev_day),
                    tint = SanctuaryGold
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable(enabled = dayOffset != 0, onClick = onResetToday)
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = hijriDate,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = SanctuaryGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = gregorianDate,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MistSlate,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (dayOffset != 0) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(SanctuaryGold.copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 1.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Today,
                                    contentDescription = stringResource(R.string.action_today),
                                    tint = ChampagneFocus,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = stringResource(R.string.action_today),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ChampagneFocus
                                )
                            }
                        }
                    }
                }
            }

            IconButton(
                onClick = onNextDay,
                modifier = Modifier.testTag("next_day_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = stringResource(R.string.action_next_day),
                    tint = SanctuaryGold
                )
            }
        }
    }
}

@Composable
fun TvActionPill(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    testTag: String? = null
) {
    val bgBrush = if (highlighted) {
        Brush.linearGradient(listOf(SanctuaryGold.copy(alpha = 0.24f), OasisEmerald.copy(alpha = 0.16f)))
    } else {
        Brush.linearGradient(listOf(SapphireCard.copy(alpha = 0.9f), MidnightNavy.copy(alpha = 0.9f)))
    }
    FocusableSanctuaryCard(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        backgroundBrush = bgBrush,
        defaultBorderColor = if (highlighted) SanctuaryGold.copy(alpha = 0.55f) else SubtleLightBorder,
        focusedScale = 1.06f,
        testTag = testTag,
        modifier = modifier
    ) { isFocused ->
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isFocused || highlighted) ChampagneFocus else SanctuaryGold,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (isFocused) ChampagneFocus else IvoryMoonlight,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}
