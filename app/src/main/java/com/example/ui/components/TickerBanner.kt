package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.MarqueeSpacing
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.ChampagneFocus
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.IvoryMoonlight
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.OasisEmerald
import com.example.ui.theme.SanctuaryGold
import com.example.ui.theme.SapphireCard

/**
 * Continuous Arabic scrolling marquee / ticker banner designed for crisp legibility
 * on both Android smartphones and 10-foot Android TV displays.
 */
@Composable
fun TickerBanner(
    messageAr: String,
    isTvLayout: Boolean,
    isCompact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val cleanMessage = messageAr.replace("\n", "   •   ").trim()
    AnimatedVisibility(
        visible = cleanMessage.isNotBlank(),
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
        modifier = modifier
    ) {
        val barShape = if (isTvLayout) RoundedCornerShape(if (isCompact) 12.dp else 16.dp) else RoundedCornerShape(0.dp)
        val verticalPad = when {
            isTvLayout && isCompact -> 6.dp
            isTvLayout -> 11.dp
            else -> 9.dp
        }
        val horizontalPad = when {
            isTvLayout && isCompact -> 12.dp
            isTvLayout -> 18.dp
            else -> 12.dp
        }
        val textSize = when {
            isTvLayout && isCompact -> 15.sp
            isTvLayout -> 22.sp
            else -> 15.sp
        }
        val lineHeight = when {
            isTvLayout && isCompact -> 22.sp
            isTvLayout -> 30.sp
            else -> 22.sp
        }
        val iconSize = when {
            isTvLayout && isCompact -> 18.dp
            isTvLayout -> 24.dp
            else -> 18.dp
        }
        val iconBoxSize = when {
            isTvLayout && isCompact -> 28.dp
            isTvLayout -> 38.dp
            else -> 28.dp
        }
        val speed = when {
            isTvLayout && isCompact -> 48.dp
            isTvLayout -> 56.dp
            else -> 44.dp
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(barShape)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            DeepEmerald.copy(alpha = 0.96f),
                            SapphireCard.copy(alpha = 0.98f),
                            MidnightNavy.copy(alpha = 0.98f)
                        )
                    )
                )
                .testTag("ticker_banner")
        ) {
            HorizontalDivider(
                thickness = if (isTvLayout && !isCompact) 1.5.dp else 1.dp,
                color = SanctuaryGold.copy(alpha = 0.65f)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = horizontalPad, vertical = verticalPad),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (isTvLayout && !isCompact) 14.dp else 10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(iconBoxSize)
                        .clip(CircleShape)
                        .background(SanctuaryGold.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Campaign,
                        contentDescription = stringResource(R.string.cd_ticker_banner),
                        tint = ChampagneFocus,
                        modifier = Modifier.size(iconSize)
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(lineHeight.value.dp + 4.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    // Continuous smooth RTL marquee scrolling
                    Text(
                        text = cleanMessage,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = textSize,
                            lineHeight = lineHeight,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = IvoryMoonlight,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier
                            .fillMaxWidth()
                            .basicMarquee(
                                iterations = Int.MAX_VALUE,
                                repeatDelayMillis = 0,
                                initialDelayMillis = 400,
                                spacing = MarqueeSpacing(if (isTvLayout) 96.dp else 56.dp),
                                velocity = speed
                            )
                    )
                }

                Box(
                    modifier = Modifier
                        .size(if (isTvLayout) 10.dp else 7.dp)
                        .clip(CircleShape)
                        .background(OasisEmerald)
                )
            }
        }
    }
}
