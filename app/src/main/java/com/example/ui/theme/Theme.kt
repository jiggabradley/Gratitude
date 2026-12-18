package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class GratitudePaletteExtras(
  val warmGlow: Color,
  val cardGradientStart: Color,
  val cardGradientEnd: Color,
  val plusAccent: Color,
  val onPlusAccent: Color,
  val isDark: Boolean,
)

val LocalGratitudeExtras =
  staticCompositionLocalOf {
    GratitudePaletteExtras(
      warmGlow = LinenPrimaryContainer,
      cardGradientStart = LinenSurface,
      cardGradientEnd = LinenSurfaceVariant,
      plusAccent = LinenTertiary,
      onPlusAccent = Color.White,
      isDark = false,
    )
  }

private val MorningLinenScheme =
  lightColorScheme(
    primary = LinenPrimary,
    onPrimary = LinenOnPrimary,
    primaryContainer = LinenPrimaryContainer,
    onPrimaryContainer = LinenOnPrimaryContainer,
    secondary = LinenSecondary,
    onSecondary = LinenOnSecondary,
    secondaryContainer = LinenSecondaryContainer,
    onSecondaryContainer = LinenOnSecondaryContainer,
    tertiary = LinenTertiary,
    onTertiary = Color.White,
    background = LinenBg,
    onBackground = LinenText,
    surface = LinenSurface,
    onSurface = LinenText,
    surfaceVariant = LinenSurfaceVariant,
    onSurfaceVariant = LinenTextMuted,
    outline = LinenOutline,
    outlineVariant = LinenOutline.copy(alpha = 0.55f),
    error = Color(0xFFB3261E),
    onError = Color.White,
  )

private val GoldenHourScheme =
  lightColorScheme(
    primary = GoldenPrimary,
    onPrimary = GoldenOnPrimary,
    primaryContainer = GoldenPrimaryContainer,
    onPrimaryContainer = GoldenOnPrimaryContainer,
    secondary = GoldenSecondary,
    onSecondary = GoldenOnSecondary,
    secondaryContainer = GoldenSecondaryContainer,
    onSecondaryContainer = GoldenOnSecondaryContainer,
    tertiary = GoldenTertiary,
    onTertiary = Color.White,
    background = GoldenBg,
    onBackground = GoldenText,
    surface = GoldenSurface,
    onSurface = GoldenText,
    surfaceVariant = GoldenSurfaceVariant,
    onSurfaceVariant = GoldenTextMuted,
    outline = GoldenOutline,
    outlineVariant = GoldenOutline.copy(alpha = 0.55f),
    error = Color(0xFFB3261E),
    onError = Color.White,
  )

private val BotanicalDuskScheme =
  lightColorScheme(
    primary = BotanicalPrimary,
    onPrimary = BotanicalOnPrimary,
    primaryContainer = BotanicalPrimaryContainer,
    onPrimaryContainer = BotanicalOnPrimaryContainer,
    secondary = BotanicalSecondary,
    onSecondary = BotanicalOnSecondary,
    secondaryContainer = BotanicalSecondaryContainer,
    onSecondaryContainer = BotanicalOnSecondaryContainer,
    tertiary = BotanicalTertiary,
    onTertiary = Color.White,
    background = BotanicalBg,
    onBackground = BotanicalText,
    surface = BotanicalSurface,
    onSurface = BotanicalText,
    surfaceVariant = BotanicalSurfaceVariant,
    onSurfaceVariant = BotanicalTextMuted,
    outline = BotanicalOutline,
    outlineVariant = BotanicalOutline.copy(alpha = 0.55f),
    error = Color(0xFFB3261E),
    onError = Color.White,
  )

private val MidnightIndigoScheme =
  darkColorScheme(
    primary = MidnightPrimary,
    onPrimary = MidnightOnPrimary,
    primaryContainer = MidnightPrimaryContainer,
    onPrimaryContainer = MidnightOnPrimaryContainer,
    secondary = MidnightSecondary,
    onSecondary = MidnightOnSecondary,
    secondaryContainer = MidnightSecondaryContainer,
    onSecondaryContainer = MidnightOnSecondaryContainer,
    tertiary = MidnightTertiary,
    onTertiary = Color(0xFF34140D),
    background = MidnightBg,
    onBackground = MidnightText,
    surface = MidnightSurface,
    onSurface = MidnightText,
    surfaceVariant = MidnightSurfaceVariant,
    onSurfaceVariant = MidnightTextMuted,
    outline = MidnightOutline,
    outlineVariant = MidnightOutline.copy(alpha = 0.6f),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
  )

fun colorSchemeForTheme(theme: AppTheme): ColorScheme =
  when (theme) {
    AppTheme.MORNING_LINEN -> MorningLinenScheme
    AppTheme.GOLDEN_HOUR -> GoldenHourScheme
    AppTheme.BOTANICAL_DUSK -> BotanicalDuskScheme
    AppTheme.MIDNIGHT_INDIGO -> MidnightIndigoScheme
  }

private fun extrasForTheme(theme: AppTheme): GratitudePaletteExtras =
  when (theme) {
    AppTheme.MORNING_LINEN ->
      GratitudePaletteExtras(
        warmGlow = Color(0xFFF6DFD4),
        cardGradientStart = Color(0xFFFFFCF8),
        cardGradientEnd = Color(0xFFF6EFE6),
        plusAccent = Color(0xFFD4923B),
        onPlusAccent = Color.White,
        isDark = false,
      )
    AppTheme.GOLDEN_HOUR ->
      GratitudePaletteExtras(
        warmGlow = Color(0xFFFFE5B8),
        cardGradientStart = Color(0xFFFFFBF4),
        cardGradientEnd = Color(0xFFFCECD2),
        plusAccent = Color(0xFFB96809),
        onPlusAccent = Color.White,
        isDark = false,
      )
    AppTheme.BOTANICAL_DUSK ->
      GratitudePaletteExtras(
        warmGlow = Color(0xFFD5E9DA),
        cardGradientStart = Color(0xFFFAFDF9),
        cardGradientEnd = Color(0xFFE7F0E5),
        plusAccent = Color(0xFF2F6449),
        onPlusAccent = Color.White,
        isDark = false,
      )
    AppTheme.MIDNIGHT_INDIGO ->
      GratitudePaletteExtras(
        warmGlow = Color(0xFF332D4C),
        cardGradientStart = Color(0xFF192033),
        cardGradientEnd = Color(0xFF222B43),
        plusAccent = Color(0xFFE8B968),
        onPlusAccent = Color(0xFF2B1C02),
        isDark = true,
      )
  }

val GratitudeShapes =
  Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
  )

@Composable
fun GratitudeTheme(
  appTheme: AppTheme = AppTheme.MORNING_LINEN,
  content: @Composable () -> Unit,
) {
  val colorScheme = colorSchemeForTheme(appTheme)
  val extras = extrasForTheme(appTheme)
  CompositionLocalProvider(LocalGratitudeExtras provides extras) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      shapes = GratitudeShapes,
      content = content,
    )
  }
}
