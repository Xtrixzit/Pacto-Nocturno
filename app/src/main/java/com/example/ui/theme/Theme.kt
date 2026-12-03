package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val ChullaVidaDarkColorScheme = darkColorScheme(
    primary = CrimsonPrimary,
    onPrimary = Color.White,
    primaryContainer = RoseContainerDark,
    onPrimaryContainer = PearlText,
    secondary = RoseGlow,
    onSecondary = InkBlack,
    secondaryContainer = VelvetWineElevated,
    onSecondaryContainer = PearlText,
    tertiary = QuitoGold,
    onTertiary = InkBlack,
    tertiaryContainer = QuitoGoldDarkContainer,
    onTertiaryContainer = PearlText,
    background = NightObsidian,
    onBackground = PearlText,
    surface = VelvetBurgundy,
    onSurface = PearlText,
    surfaceVariant = VelvetWineSurface,
    onSurfaceVariant = DustyRoseText,
    surfaceContainerLow = VelvetBurgundy,
    surfaceContainer = VelvetWineSurface,
    surfaceContainerHigh = VelvetWineElevated,
    outline = VelvetBorder
)

val ChullaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun ChullaVidaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ChullaVidaDarkColorScheme,
        typography = ChullaTypography,
        shapes = ChullaShapes,
        content = content
    )
}
