package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SweetHopColorScheme = lightColorScheme(
    primary = LavenderPrimary,
    onPrimary = FrostingWhite,
    primaryContainer = LavenderSoft,
    onPrimaryContainer = LavenderDeep,
    secondary = MintSecondary,
    onSecondary = FrostingWhite,
    secondaryContainer = MintSoft,
    onSecondaryContainer = MintDeep,
    tertiary = StrawberryTertiary,
    onTertiary = FrostingWhite,
    tertiaryContainer = StrawberrySoft,
    onTertiaryContainer = StrawberryDeep,
    background = BakeryCream,
    onBackground = CocoaInk,
    surface = BakeryVanillaCard,
    onSurface = CocoaInk,
    surfaceVariant = BakeryCreamWarm,
    onSurfaceVariant = CocoaSoft,
    outline = LavenderSoft
)

private val SweetHopShapes = Shapes(
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(32.dp),
    extraLarge = RoundedCornerShape(40.dp)
)

@Composable
fun SweetHopTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SweetHopColorScheme,
        typography = Typography,
        shapes = SweetHopShapes,
        content = content
    )
}
