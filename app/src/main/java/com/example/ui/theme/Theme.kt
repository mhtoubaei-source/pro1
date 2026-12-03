package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = DeepTeal,
    onPrimary = Color.White,
    primaryContainer = TealContainerLight,
    onPrimaryContainer = OnTealContainerLight,
    secondary = WarmAmber,
    onSecondary = Color.White,
    secondaryContainer = AmberContainerLight,
    onSecondaryContainer = OnAmberContainerLight,
    tertiary = RoyalCobalt,
    onTertiary = Color.White,
    tertiaryContainer = CobaltContainerLight,
    onTertiaryContainer = OnCobaltContainerLight,
    error = CrimsonCoral,
    onError = Color.White,
    errorContainer = CoralContainerLight,
    onErrorContainer = OnCoralContainerLight,
    background = AlabasterBg,
    onBackground = InkPrimary,
    surface = PureSurface,
    onSurface = InkPrimary,
    surfaceVariant = SoftSurfaceVariant,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLow = PureSurface,
    surfaceContainer = Color(0xFFF1EFE9),
    surfaceContainerHigh = SoftSurfaceVariant,
    outline = OutlineWarm,
    outlineVariant = Color(0xFFE5E2DA),
)

private val DarkColorScheme = darkColorScheme(
    primary = CyanBright,
    onPrimary = Color(0xFF003731),
    primaryContainer = TealDarkContainer,
    onPrimaryContainer = Color(0xFFB2F5EA),
    secondary = AmberBright,
    onSecondary = Color(0xFF3E2200),
    secondaryContainer = AmberDarkContainer,
    onSecondaryContainer = Color(0xFFFDE68A),
    tertiary = CobaltBright,
    onTertiary = Color(0xFF0B2447),
    tertiaryContainer = Color(0xFF1E3A8A),
    onTertiaryContainer = Color(0xFFDBEAFE),
    error = Color(0xFFFB7185),
    onError = Color(0xFF4C0519),
    errorContainer = Color(0xFF881337),
    onErrorContainer = Color(0xFFFFE4E6),
    background = ObsidianBg,
    onBackground = InkDarkPrimary,
    surface = DarkSurface,
    onSurface = InkDarkPrimary,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = InkDarkSecondary,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = Color(0xFF19242B),
    surfaceContainerHigh = DarkSurfaceElevated,
    outline = DarkOutline,
    outlineVariant = Color(0xFF233039),
)

val RahnegarShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun RahnegarTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = RahnegarTypography,
            shapes = RahnegarShapes,
            content = content,
        )
    }
}
