package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = DarkTealPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = ClinicalTealDark,
    onPrimaryContainer = SoftMintContainer,
    secondary = MintGlow,
    onSecondary = DarkOnPrimary,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = DarkTextPrimary,
    background = DarkBg,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    error = CriticalRed,
    onError = PureWhite,
    outline = DarkTextSecondary.copy(alpha = 0.35f)
)

private val LightColorScheme = lightColorScheme(
    primary = ClinicalTeal,
    onPrimary = PureWhite,
    primaryContainer = SoftMintContainer,
    onPrimaryContainer = OnSoftMint,
    secondary = SafeEmerald,
    onSecondary = PureWhite,
    secondaryContainer = SafeEmeraldBg,
    onSecondaryContainer = DeepSlate,
    background = IceSurface,
    onBackground = DeepSlate,
    surface = PureWhite,
    onSurface = DeepSlate,
    surfaceVariant = SoftMintContainer.copy(alpha = 0.55f),
    onSurfaceVariant = MutedSlate,
    error = CriticalRed,
    onError = PureWhite,
    outline = OutlineTeal
)

@Composable
fun SmartHospitalTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
