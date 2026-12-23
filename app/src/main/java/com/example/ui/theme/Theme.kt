package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val PortalLightColorScheme = lightColorScheme(
    primary = RoyalIndigo,
    onPrimary = Color.White,
    primaryContainer = RoyalIndigoSoft,
    onPrimaryContainer = RoyalIndigoDark,
    secondary = EmeraldVerified,
    onSecondary = Color.White,
    secondaryContainer = EmeraldSoft,
    onSecondaryContainer = EmeraldDark,
    tertiary = AmberExam,
    onTertiary = Color.White,
    tertiaryContainer = AmberSoft,
    onTertiaryContainer = Color(0xFF78350F),
    background = CanvasLight,
    onBackground = InkPrimary,
    surface = SurfaceWhite,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceSubtle,
    onSurfaceVariant = InkSecondary,
    outline = OutlineLight,
    outlineVariant = Color(0xFFE7ECF5),
    error = CrimsonFake,
    onError = Color.White,
    errorContainer = CrimsonSoft,
    onErrorContainer = CrimsonDark,
)

private val PortalDarkColorScheme = darkColorScheme(
    primary = RoyalIndigoLight,
    onPrimary = Color(0xFF0A1652),
    primaryContainer = RoyalIndigoContainerDark,
    onPrimaryContainer = RoyalIndigoSoft,
    secondary = EmeraldLight,
    onSecondary = Color(0xFF003733),
    secondaryContainer = Color(0xFF0B4641),
    onSecondaryContainer = EmeraldSoft,
    tertiary = AmberLight,
    onTertiary = Color(0xFF451A03),
    tertiaryContainer = Color(0xFF5C2D0C),
    onTertiaryContainer = AmberSoft,
    background = CanvasDark,
    onBackground = InkLightPrimary,
    surface = SurfaceDark,
    onSurface = InkLightPrimary,
    surfaceVariant = SurfaceDarkElevated,
    onSurfaceVariant = InkLightSecondary,
    outline = OutlineDark,
    outlineVariant = Color(0xFF1F2A44),
    error = Color(0xFFFCA5A5),
    onError = Color(0xFF5C0A0A),
    errorContainer = Color(0xFF5C1515),
    onErrorContainer = CrimsonSoft,
)

val PortalShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun StudentPortalTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) PortalDarkColorScheme else PortalLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = PortalTypography,
        shapes = PortalShapes,
        content = content,
    )
}
