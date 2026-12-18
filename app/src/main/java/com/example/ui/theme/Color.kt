package com.example.ui.theme

import androidx.compose.ui.graphics.Color

enum class AppTheme(
  val id: String,
  val displayName: String,
  val subtitle: String,
  val isPlusOnly: Boolean,
  val isDark: Boolean,
) {
  MORNING_LINEN(
    id = "morning_linen",
    displayName = "Morning Linen",
    subtitle = "Warm parchment, terracotta & sage",
    isPlusOnly = false,
    isDark = false,
  ),
  GOLDEN_HOUR(
    id = "golden_hour",
    displayName = "Golden Hour",
    subtitle = "Sun-drenched honey & deep espresso",
    isPlusOnly = true,
    isDark = false,
  ),
  BOTANICAL_DUSK(
    id = "botanical_dusk",
    displayName = "Botanical Dusk",
    subtitle = "Eucalyptus mist & deep forest sage",
    isPlusOnly = true,
    isDark = false,
  ),
  MIDNIGHT_INDIGO(
    id = "midnight_indigo",
    displayName = "Midnight Indigo",
    subtitle = "Starlit sanctuary & warm moonlight gold",
    isPlusOnly = true,
    isDark = true,
  );

  companion object {
    fun fromId(id: String?): AppTheme = entries.firstOrNull { it.id == id } ?: MORNING_LINEN
  }
}

// 1. Morning Linen (Free)
val LinenBg = Color(0xFFFAF7F2)
val LinenSurface = Color(0xFFFFFCF8)
val LinenSurfaceVariant = Color(0xFFF1E9DE)
val LinenPrimary = Color(0xFFC15B3E)
val LinenOnPrimary = Color(0xFFFFFFFF)
val LinenPrimaryContainer = Color(0xFFFCE2D8)
val LinenOnPrimaryContainer = Color(0xFF5D2111)
val LinenSecondary = Color(0xFF3E6351)
val LinenOnSecondary = Color(0xFFFFFFFF)
val LinenSecondaryContainer = Color(0xFFDCEBE2)
val LinenOnSecondaryContainer = Color(0xFF1A3629)
val LinenTertiary = Color(0xFFD4923B)
val LinenText = Color(0xFF231F1D)
val LinenTextMuted = Color(0xFF695F58)
val LinenOutline = Color(0xFFDCD1C4)

// 2. Golden Hour (Plus)
val GoldenBg = Color(0xFFFFF8EE)
val GoldenSurface = Color(0xFFFFFBF4)
val GoldenSurfaceVariant = Color(0xFFF8E8CE)
val GoldenPrimary = Color(0xFFB96809)
val GoldenOnPrimary = Color(0xFFFFFFFF)
val GoldenPrimaryContainer = Color(0xFFFFE1B3)
val GoldenOnPrimaryContainer = Color(0xFF472300)
val GoldenSecondary = Color(0xFF8E4B3B)
val GoldenOnSecondary = Color(0xFFFFFFFF)
val GoldenSecondaryContainer = Color(0xFFFADBD3)
val GoldenOnSecondaryContainer = Color(0xFF451910)
val GoldenTertiary = Color(0xFF5B7553)
val GoldenText = Color(0xFF2A1E13)
val GoldenTextMuted = Color(0xFF715C49)
val GoldenOutline = Color(0xFFE5CFAF)

// 3. Botanical Dusk (Plus)
val BotanicalBg = Color(0xFFF2F6F1)
val BotanicalSurface = Color(0xFFFAFDF9)
val BotanicalSurfaceVariant = Color(0xFFE2ECE0)
val BotanicalPrimary = Color(0xFF2F6449)
val BotanicalOnPrimary = Color(0xFFFFFFFF)
val BotanicalPrimaryContainer = Color(0xFFCDE5D6)
val BotanicalOnPrimaryContainer = Color(0xFF0E3421)
val BotanicalSecondary = Color(0xFF5F6F52)
val BotanicalOnSecondary = Color(0xFFFFFFFF)
val BotanicalSecondaryContainer = Color(0xFFE1E8D8)
val BotanicalOnSecondaryContainer = Color(0xFF26311D)
val BotanicalTertiary = Color(0xFFB47850)
val BotanicalText = Color(0xFF18241C)
val BotanicalTextMuted = Color(0xFF526658)
val BotanicalOutline = Color(0xFFC6D6C5)

// 4. Midnight Indigo (Plus - Dark Sanctuary)
val MidnightBg = Color(0xFF111624)
val MidnightSurface = Color(0xFF192033)
val MidnightSurfaceVariant = Color(0xFF242D45)
val MidnightPrimary = Color(0xFFE8B968)
val MidnightOnPrimary = Color(0xFF2B1C02)
val MidnightPrimaryContainer = Color(0xFF4E3B16)
val MidnightOnPrimaryContainer = Color(0xFFFFE3B0)
val MidnightSecondary = Color(0xFF8FBFA6)
val MidnightOnSecondary = Color(0xFF0C2A1C)
val MidnightSecondaryContainer = Color(0xFF224234)
val MidnightOnSecondaryContainer = Color(0xFFC6E9D7)
val MidnightTertiary = Color(0xFFE29B87)
val MidnightText = Color(0xFFF4EFE6)
val MidnightTextMuted = Color(0xFFA7B0C6)
val MidnightOutline = Color(0xFF333F5D)
