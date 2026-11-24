package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val MimoDzLightColorScheme = lightColorScheme(
    primary = RoyalBlue,
    onPrimary = Color.White,
    primaryContainer = RoyalBlueContainer,
    onPrimaryContainer = RoyalBlueDark,
    secondary = EmeraldGreen,
    onSecondary = Color.White,
    secondaryContainer = EmeraldGreenContainer,
    onSecondaryContainer = Color(0xFF065F46),
    tertiary = VerifiedGold,
    onTertiary = Color.White,
    tertiaryContainer = VerifiedGoldContainer,
    onTertiaryContainer = Color(0xFF92400E),
    background = SurfaceBackground,
    onBackground = SlateText,
    surface = CardWhite,
    onSurface = SlateText,
    surfaceVariant = InputBackground,
    onSurfaceVariant = MutedSlate,
    outline = DividerGray,
    error = DangerRed,
    onError = Color.White,
    errorContainer = DangerRedContainer,
    onErrorContainer = Color(0xFF991B1B)
)

private val MimoDzShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun MimoDzTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = MimoDzLightColorScheme,
            typography = MimoDzTypography,
            shapes = MimoDzShapes,
            content = content
        )
    }
}
