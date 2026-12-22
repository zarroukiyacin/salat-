package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val AlMawaqitColorScheme = darkColorScheme(
    primary = SanctuaryGold,
    onPrimary = MidnightNavy,
    primaryContainer = DeepEmerald,
    onPrimaryContainer = ChampagneFocus,
    secondary = OasisEmerald,
    onSecondary = MidnightNavy,
    secondaryContainer = SanctuaryEmerald,
    onSecondaryContainer = IvoryMoonlight,
    tertiary = DawnAmber,
    onTertiary = MidnightNavy,
    background = MidnightNavy,
    onBackground = IvoryMoonlight,
    surface = TwilightNavy,
    onSurface = IvoryMoonlight,
    surfaceVariant = SapphireCard,
    onSurfaceVariant = MistSlate,
    outline = SubtleGoldBorder,
    outlineVariant = SubtleLightBorder,
    error = ErrorCoral,
    onError = MidnightNavy
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun AlMawaqitTheme(
    content: @Composable () -> Unit
) {
    // Always enforce Arabic RTL direction regardless of device OS locale
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = AlMawaqitColorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
