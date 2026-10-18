package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SecurityDarkColorScheme = darkColorScheme(
    primary = CyberCyan,
    onPrimary = Color(0xFF00363F),
    primaryContainer = Color(0xFF004E5B),
    onPrimaryContainer = CyberCyanBright,

    secondary = ElectricBlue,
    onSecondary = Color(0xFF002B73),
    secondaryContainer = Color(0xFF003F9E),
    onSecondaryContainer = ElectricBlueLight,

    tertiary = WarningAmber,
    onTertiary = Color(0xFF452B00),
    tertiaryContainer = WarningAmberContainer,
    onTertiaryContainer = Color(0xFFFFDDB3),

    background = MidnightDark,
    onBackground = TextPrimary,

    surface = NavySurface,
    onSurface = TextPrimary,
    surfaceVariant = NavySurfaceVariant,
    onSurfaceVariant = TextSecondary,

    error = AlertRed,
    onError = Color.White,
    errorContainer = AlertRedContainer,
    onErrorContainer = Color(0xFFFFDAD6),

    outline = NavyBorder,
    outlineVariant = Color(0xFF1E293B)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SecurityDarkColorScheme,
        typography = Typography,
        content = content
    )
}
