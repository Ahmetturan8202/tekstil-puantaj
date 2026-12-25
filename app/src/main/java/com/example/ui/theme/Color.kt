package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// -----------------------------------------------------------------------------
// "Nova" tasarım dili (2027) — Elektrik moru (marka), Limon (enerji vurgusu),
// Mercan (üçüncül), mürekkep-mor nötrler. Büyük yuvarlak hatlar, çizgisiz tonal yüzeyler.
// -----------------------------------------------------------------------------

// Marka: Elektrik moru
val VioletLight = Color(0xFF6A4BEF)
val VioletDark = Color(0xFF8467FF)
val VioletContainerLight = Color(0xFFE9E2FF)
val VioletOnContainerLight = Color(0xFF22005E)
val VioletContainerDark = Color(0xFF3B2690)
val VioletOnContainerDark = Color(0xFFEDE6FF)

// Enerji: Limon
val LimeLight = Color(0xFF4A6400)
val LimeDark = Color(0xFFD6F56B)
val LimeContainerLight = Color(0xFFDDF89C)
val LimeOnContainerLight = Color(0xFF162000)
val LimeContainerDark = Color(0xFF33430A)
val LimeOnContainerDark = Color(0xFFEAFFB8)

// Üçüncül: Mercan
val CoralLight = Color(0xFFB4235A)
val CoralDark = Color(0xFFFFA9C4)
val CoralContainerLight = Color(0xFFFFE0E9)
val CoralOnContainerLight = Color(0xFF3F0019)
val CoralContainerDark = Color(0xFF5E1532)
val CoralOnContainerDark = Color(0xFFFFE0E9)

// Bilgi: Gök mavisi
val SkyLight = Color(0xFF0062A8)
val SkyDark = Color(0xFF9CCBFF)
val SkyContainerLight = Color(0xFFDCEBFF)
val SkyOnContainerLight = Color(0xFF001D36)
val SkyContainerDark = Color(0xFF0E3A62)
val SkyOnContainerDark = Color(0xFFDCEBFF)

// Açık nötrler (lavanta tonlu)
val MistBackground = Color(0xFFEFEDF7)
val MistSurface = Color(0xFFFFFFFF)
val MistLowest = Color(0xFFFFFFFF)
val MistLow = Color(0xFFFBFAFE)
val MistContainer = Color(0xFFEEECF6)
val MistHigh = Color(0xFFE6E3F0)
val MistHighest = Color(0xFFDDD9EA)

// Koyu nötrler (mürekkep-mor)
val InkBackground = Color(0xFF0A0A12)
val InkSurface = Color(0xFF14141E)
val InkLowest = Color(0xFF07070D)
val InkLow = Color(0xFF111119)
val InkContainer = Color(0xFF1C1C28)
val InkHigh = Color(0xFF252533)
val InkHighest = Color(0xFF2F2F40)

// Metin & çizgi
val TextOnLight = Color(0xFF121124)
val TextOnLightSecondary = Color(0xFF4B4A60)
val TextOnLightMuted = Color(0xFF777590)
val LineLight = Color(0xFFD8D5E6)
val LineVariantLight = Color(0xFFE9E7F2)

val TextOnDark = Color(0xFFF1F0FA)
val TextOnDarkSecondary = Color(0xFFBDBBD2)
val TextOnDarkMuted = Color(0xFF8B89A3)
val LineDark = Color(0xFF34334A)
val LineVariantDark = Color(0xFF23222F)

// Eski isimlerle uyumluluk
val BackgroundDark = InkBackground
val SurfaceDark = InkSurface
val SurfaceCardDark = InkContainer
val CardBackgroundDark = InkContainer
val SurfaceCardBorderDark = LineDark
val TextPrimaryDark = TextOnDark
val TextSecondaryDark = TextOnDarkSecondary
val TextMutedDark = TextOnDarkMuted

@Immutable
data class AppExtendedColors(
    val isDark: Boolean,
    val primary: Color,
    val primaryDark: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    val tertiary: Color,
    val tertiaryContainer: Color,
    val onTertiaryContainer: Color,
    val background: Color,
    val surface: Color,
    val surfaceContainerLowest: Color,
    val surfaceContainerLow: Color,
    val surfaceContainer: Color,
    val surfaceContainerHigh: Color,
    val surfaceContainerHighest: Color,
    val outline: Color,
    val outlineVariant: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val accentPurpleBg: Color,
    val accentPurpleFg: Color,
    val accentPinkBg: Color,
    val accentPinkFg: Color,
    val accentAmber: Color,
    val accentOrange: Color,
    val statusPresentBg: Color,
    val statusPresentFg: Color,
    val statusPresentBorder: Color,
    val statusAbsentBg: Color,
    val statusAbsentFg: Color,
    val statusAbsentBorder: Color,
    val statusLateBg: Color,
    val statusLateFg: Color,
    val statusLateBorder: Color,
    val statusEarlyBg: Color,
    val statusEarlyFg: Color,
    val statusEarlyBorder: Color,
    val statusLeaveBg: Color,
    val statusLeaveFg: Color,
    val statusLeaveBorder: Color,
    val statusOvertimeBg: Color,
    val statusOvertimeFg: Color,
    val statusOvertimeBorder: Color,
    val goldBadgeBg: Color,
    val goldBadgeBorder: Color,
    val goldBadgeFg: Color,
    val bannerSurface: Color,
    val bannerOnSurface: Color,
    val bannerAccent: Color,
    val info: Color,
    val infoContainer: Color,
    val onInfoContainer: Color,
    val heroSurface: Color,
    val onHeroSurface: Color,
    val onHeroMuted: Color,
    // Nova: hero için ikinci gradyan durağı ve limon vurgu
    val heroSurfaceEnd: Color = heroSurface,
    val energy: Color = secondary,
    val onEnergy: Color = Color.Black
)

val LightAppExtendedColors = AppExtendedColors(
    isDark = false,
    primary = VioletLight,
    primaryDark = Color(0xFF4F2FD6),
    primaryContainer = VioletContainerLight,
    onPrimaryContainer = VioletOnContainerLight,
    secondary = LimeLight,
    secondaryContainer = LimeContainerLight,
    onSecondaryContainer = LimeOnContainerLight,
    tertiary = CoralLight,
    tertiaryContainer = CoralContainerLight,
    onTertiaryContainer = CoralOnContainerLight,
    background = MistBackground,
    surface = MistSurface,
    surfaceContainerLowest = MistLowest,
    surfaceContainerLow = MistContainer,
    surfaceContainer = MistContainer,
    surfaceContainerHigh = MistHigh,
    surfaceContainerHighest = MistHighest,
    outline = LineLight,
    outlineVariant = LineVariantLight,
    textPrimary = TextOnLight,
    textSecondary = TextOnLightSecondary,
    textMuted = TextOnLightMuted,
    accentPurpleBg = VioletContainerLight,
    accentPurpleFg = Color(0xFF4F2FD6),
    accentPinkBg = CoralContainerLight,
    accentPinkFg = CoralLight,
    accentAmber = Color(0xFF9A5B00),
    accentOrange = Color(0xFFC2410C),
    statusPresentBg = Color(0xFFD9F7E6),
    statusPresentFg = Color(0xFF006B3C),
    statusPresentBorder = Color(0xFF8FDDB3),
    statusAbsentBg = Color(0xFFFFE3E0),
    statusAbsentFg = Color(0xFFB3261E),
    statusAbsentBorder = Color(0xFFF6ADA6),
    statusLateBg = Color(0xFFFFEFD2),
    statusLateFg = Color(0xFF8A5100),
    statusLateBorder = Color(0xFFF2C77A),
    statusEarlyBg = VioletContainerLight,
    statusEarlyFg = Color(0xFF4F2FD6),
    statusEarlyBorder = Color(0xFFC9BBFF),
    statusLeaveBg = SkyContainerLight,
    statusLeaveFg = SkyLight,
    statusLeaveBorder = Color(0xFFA9CCF5),
    statusOvertimeBg = CoralContainerLight,
    statusOvertimeFg = CoralLight,
    statusOvertimeBorder = Color(0xFFF5B0C8),
    goldBadgeBg = LimeContainerLight,
    goldBadgeBorder = Color(0xFFB8DB5A),
    goldBadgeFg = LimeOnContainerLight,
    bannerSurface = Color(0xFF1B1446),
    bannerOnSurface = Color(0xFFF3F0FF),
    bannerAccent = LimeDark,
    info = SkyLight,
    infoContainer = SkyContainerLight,
    onInfoContainer = SkyOnContainerLight,
    heroSurface = Color(0xFF5B3BEA),
    onHeroSurface = Color(0xFFFFFFFF),
    onHeroMuted = Color(0xFFDCD3FF),
    heroSurfaceEnd = Color(0xFF8B5CF6),
    energy = LimeDark,
    onEnergy = Color(0xFF162000)
)

val DarkAppExtendedColors = AppExtendedColors(
    isDark = true,
    primary = VioletDark,
    primaryDark = Color(0xFF6C4EF5),
    primaryContainer = VioletContainerDark,
    onPrimaryContainer = VioletOnContainerDark,
    secondary = LimeDark,
    secondaryContainer = LimeContainerDark,
    onSecondaryContainer = LimeOnContainerDark,
    tertiary = CoralDark,
    tertiaryContainer = CoralContainerDark,
    onTertiaryContainer = CoralOnContainerDark,
    background = InkBackground,
    surface = InkSurface,
    surfaceContainerLowest = InkLowest,
    surfaceContainerLow = InkContainer,
    surfaceContainer = InkContainer,
    surfaceContainerHigh = InkHigh,
    surfaceContainerHighest = InkHighest,
    outline = LineDark,
    outlineVariant = LineVariantDark,
    textPrimary = TextOnDark,
    textSecondary = TextOnDarkSecondary,
    textMuted = TextOnDarkMuted,
    accentPurpleBg = VioletContainerDark,
    accentPurpleFg = Color(0xFFBBA6FF),
    accentPinkBg = CoralContainerDark,
    accentPinkFg = CoralDark,
    accentAmber = Color(0xFFFFC96B),
    accentOrange = Color(0xFFFFA77F),
    statusPresentBg = Color(0xFF0D3524),
    statusPresentFg = Color(0xFF7CEBB0),
    statusPresentBorder = Color(0xFF1C6B46),
    statusAbsentBg = Color(0xFF431613),
    statusAbsentFg = Color(0xFFFFAAA2),
    statusAbsentBorder = Color(0xFF85302A),
    statusLateBg = Color(0xFF3D2A06),
    statusLateFg = Color(0xFFFFCF7A),
    statusLateBorder = Color(0xFF7A5512),
    statusEarlyBg = VioletContainerDark,
    statusEarlyFg = Color(0xFFBBA6FF),
    statusEarlyBorder = Color(0xFF5B45B8),
    statusLeaveBg = SkyContainerDark,
    statusLeaveFg = SkyDark,
    statusLeaveBorder = Color(0xFF1E5A8F),
    statusOvertimeBg = CoralContainerDark,
    statusOvertimeFg = CoralDark,
    statusOvertimeBorder = Color(0xFF8E2A52),
    goldBadgeBg = LimeContainerDark,
    goldBadgeBorder = Color(0xFF6C8A1C),
    goldBadgeFg = LimeDark,
    bannerSurface = Color(0xFF1D1840),
    bannerOnSurface = Color(0xFFF3F0FF),
    bannerAccent = LimeDark,
    info = SkyDark,
    infoContainer = SkyContainerDark,
    onInfoContainer = SkyOnContainerDark,
    heroSurface = Color(0xFF4A2FD0),
    onHeroSurface = Color(0xFFFFFFFF),
    onHeroMuted = Color(0xFFD2C8FF),
    heroSurfaceEnd = Color(0xFF7C3AED),
    energy = LimeDark,
    onEnergy = Color(0xFF162000)
)
val LocalAppColors = staticCompositionLocalOf { LightAppExtendedColors }

// -----------------------------------------------------------------------------
// Temaya bağlı isimli erişimciler (mevcut ekranların tamamı bunları kullanır)
// -----------------------------------------------------------------------------
val PrimarySleek: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.primary
val PrimarySleekDark: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.primaryDark
val PrimaryContainerSleek: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.primaryContainer
val OnPrimaryContainerSleek: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.onPrimaryContainer
val BackgroundSleek: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.background
val SurfaceSleek: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.surface
val SurfaceVariantSleek: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.surfaceContainer
val OutlineSleek: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.outline
val OutlineVariantSleek: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.outlineVariant
val TextPrimarySleek: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.textPrimary
val TextSecondarySleek: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.textSecondary
val TextMutedSleek: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.textMuted
val AccentPurpleBg: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.accentPurpleBg
val AccentPurpleFg: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.accentPurpleFg
val AccentPinkBg: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.accentPinkBg
val AccentPinkFg: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.accentPinkFg
val AccentAmber: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.accentAmber
val AccentOrange: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.accentOrange
val PrimaryNavy: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.primary
val PrimaryNavyDark: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.primaryDark
val PrimaryTeal: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.tertiary
val PrimaryTealLight: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.tertiary
val BackgroundLight: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.background
val SurfaceLight: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.surface
val SurfaceCard: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.surface
val SurfaceCardBorder: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.outline
val TextPrimary: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.textPrimary
val TextSecondary: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.textSecondary
val TextMuted: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.textMuted
val StatusPresentBg: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.statusPresentBg
val StatusPresentFg: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.statusPresentFg
val StatusPresentBorder: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.statusPresentBorder
val StatusAbsentBg: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.statusAbsentBg
val StatusAbsentFg: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.statusAbsentFg
val StatusAbsentBorder: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.statusAbsentBorder
val StatusLateBg: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.statusLateBg
val StatusLateFg: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.statusLateFg
val StatusLateBorder: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.statusLateBorder
val StatusEarlyBg: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.statusEarlyBg
val StatusEarlyFg: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.statusEarlyFg
val StatusEarlyBorder: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.statusEarlyBorder
val StatusLeaveBg: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.statusLeaveBg
val StatusLeaveFg: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.statusLeaveFg
val StatusLeaveBorder: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.statusLeaveBorder
val StatusOvertimeBg: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.statusOvertimeBg
val StatusOvertimeFg: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.statusOvertimeFg
val StatusOvertimeBorder: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.statusOvertimeBorder
val GoldBadgeBg: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.goldBadgeBg
val GoldBadgeBorder: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.goldBadgeBorder
val GoldBadgeFg: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.goldBadgeFg
