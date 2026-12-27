package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// -----------------------------------------------------------------------------
// "Sade" tasarım dili (2027): Apple sistem uygulamalarından ilham.
// Açık gri zemin + beyaz kartlar, tek sakin vurgu (sistem mavisi), süssüz yüzeyler.
// Durum renkleri iOS sistem yeşil/kırmızı/turuncu tonlarından türetilmiştir.
// Eski kodla uyum için değişken adları korunmuştur (Violet = Mavi vurgu,
// Lime = Turuncu uyarı, Coral = Turkuaz, Sky = İndigo, Mist = Açık gri, Ink = Siyah).
// -----------------------------------------------------------------------------

// Vurgu: Sistem mavisi
val VioletLight = Color(0xFF007AFF)
val VioletDark = Color(0xFF0A84FF)
val VioletContainerLight = Color(0xFFE6F0FF)
val VioletOnContainerLight = Color(0xFF00408A)
val VioletContainerDark = Color(0xFF0B2A4D)
val VioletOnContainerDark = Color(0xFFD6E7FF)

// Uyarı: Sistem turuncusu (yalnızca durum bildirmek için)
val LimeLight = Color(0xFFC25E00)
val LimeDark = Color(0xFFFF9F0A)
val LimeContainerLight = Color(0xFFFFF1E0)
val LimeOnContainerLight = Color(0xFF5C2D00)
val LimeContainerDark = Color(0xFF3D2600)
val LimeOnContainerDark = Color(0xFFFFE2BF)

// Üçüncül: Turkuaz
val CoralLight = Color(0xFF0A7E8C)
val CoralDark = Color(0xFF64D2FF)
val CoralContainerLight = Color(0xFFE0F5F7)
val CoralOnContainerLight = Color(0xFF00363D)
val CoralContainerDark = Color(0xFF07343B)
val CoralOnContainerDark = Color(0xFFCDF3F9)

// Bilgi: İndigo
val SkyLight = Color(0xFF5856D6)
val SkyDark = Color(0xFF7D7AFF)
val SkyContainerLight = Color(0xFFEDEDFC)
val SkyOnContainerLight = Color(0xFF26246B)
val SkyContainerDark = Color(0xFF24234F)
val SkyOnContainerDark = Color(0xFFE2E1FF)

// Açık nötrler (iOS gruplu arka plan)
val MistBackground = Color(0xFFF2F2F7)
val MistSurface = Color(0xFFFFFFFF)
val MistLowest = Color(0xFFFFFFFF)
val MistLow = Color(0xFFFAFAFC)
val MistContainer = Color(0xFFEDEDF2)
val MistHigh = Color(0xFFE5E5EA)
val MistHighest = Color(0xFFD8D8DE)

// Koyu nötrler (iOS koyu mod)
val InkBackground = Color(0xFF000000)
val InkSurface = Color(0xFF1C1C1E)
val InkLowest = Color(0xFF000000)
val InkLow = Color(0xFF111113)
val InkContainer = Color(0xFF1C1C1E)
val InkHigh = Color(0xFF2C2C2E)
val InkHighest = Color(0xFF3A3A3C)

// Metin & çizgi
val TextOnLight = Color(0xFF1C1C1E)
val TextOnLightSecondary = Color(0xFF636366)
val TextOnLightMuted = Color(0xFF8E8E93)
val LineLight = Color(0xFFC6C6C8)
val LineVariantLight = Color(0xFFE5E5EA)

val TextOnDark = Color(0xFFF5F5F7)
val TextOnDarkSecondary = Color(0xFFAEAEB2)
val TextOnDarkMuted = Color(0xFF8E8E93)
val LineDark = Color(0xFF48484A)
val LineVariantDark = Color(0xFF2C2C2E)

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
    // Hero için ikinci gradyan durağı ve safran vurgu
    val heroSurfaceEnd: Color = heroSurface,
    val energy: Color = secondary,
    val onEnergy: Color = Color.Black,
    // Kadife: kartlardaki dikiş çizgisi rengi
    val stitch: Color = outline
)

val LightAppExtendedColors = AppExtendedColors(
    isDark = false,
    primary = VioletLight,
    primaryDark = Color(0xFF0062CC),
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
    surfaceContainerLow = MistLow,
    surfaceContainer = MistSurface,
    surfaceContainerHigh = MistContainer,
    surfaceContainerHighest = MistHigh,
    outline = LineLight,
    outlineVariant = LineVariantLight,
    textPrimary = TextOnLight,
    textSecondary = TextOnLightSecondary,
    textMuted = TextOnLightMuted,
    accentPurpleBg = SkyContainerLight,
    accentPurpleFg = SkyLight,
    accentPinkBg = Color(0xFFFFE8EE),
    accentPinkFg = Color(0xFFD6245A),
    accentAmber = Color(0xFFFF9500),
    accentOrange = Color(0xFFE8590C),
    statusPresentBg = Color(0xFFE3F7E8),
    statusPresentFg = Color(0xFF1E8E3E),
    statusPresentBorder = Color(0xFFA8E2B8),
    statusAbsentBg = Color(0xFFFFE9E7),
    statusAbsentFg = Color(0xFFD70015),
    statusAbsentBorder = Color(0xFFFFB4AC),
    statusLateBg = Color(0xFFFFF1E0),
    statusLateFg = Color(0xFFC25E00),
    statusLateBorder = Color(0xFFFFCF94),
    statusEarlyBg = SkyContainerLight,
    statusEarlyFg = SkyLight,
    statusEarlyBorder = Color(0xFFC9C8F5),
    statusLeaveBg = VioletContainerLight,
    statusLeaveFg = Color(0xFF0062CC),
    statusLeaveBorder = Color(0xFFB3D4FF),
    statusOvertimeBg = CoralContainerLight,
    statusOvertimeFg = CoralLight,
    statusOvertimeBorder = Color(0xFFA6E0E6),
    goldBadgeBg = Color(0xFFFFF4D6),
    goldBadgeBorder = Color(0xFFFFD66B),
    goldBadgeFg = Color(0xFF7A5200),
    bannerSurface = Color(0xFF1C1C1E),
    bannerOnSurface = Color(0xFFFFFFFF),
    bannerAccent = Color(0xFF0A84FF),
    info = SkyLight,
    infoContainer = SkyContainerLight,
    onInfoContainer = SkyOnContainerLight,
    heroSurface = Color(0xFF0A84FF),
    onHeroSurface = Color(0xFFFFFFFF),
    onHeroMuted = Color(0xFFDCEBFF),
    heroSurfaceEnd = Color(0xFF0066E6),
    energy = Color(0xFFFFFFFF),
    onEnergy = Color(0xFF0062CC),
    stitch = LineVariantLight
)

val DarkAppExtendedColors = AppExtendedColors(
    isDark = true,
    primary = VioletDark,
    primaryDark = Color(0xFF409CFF),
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
    surfaceContainerLow = InkLow,
    surfaceContainer = InkContainer,
    surfaceContainerHigh = InkHigh,
    surfaceContainerHighest = InkHighest,
    outline = LineDark,
    outlineVariant = LineVariantDark,
    textPrimary = TextOnDark,
    textSecondary = TextOnDarkSecondary,
    textMuted = TextOnDarkMuted,
    accentPurpleBg = SkyContainerDark,
    accentPurpleFg = SkyDark,
    accentPinkBg = Color(0xFF4A1426),
    accentPinkFg = Color(0xFFFF6482),
    accentAmber = Color(0xFFFFB340),
    accentOrange = Color(0xFFFF9F0A),
    statusPresentBg = Color(0xFF0F3319),
    statusPresentFg = Color(0xFF30D158),
    statusPresentBorder = Color(0xFF1C6B32),
    statusAbsentBg = Color(0xFF45100E),
    statusAbsentFg = Color(0xFFFF6961),
    statusAbsentBorder = Color(0xFF8A2420),
    statusLateBg = LimeContainerDark,
    statusLateFg = LimeDark,
    statusLateBorder = Color(0xFF7A4D00),
    statusEarlyBg = SkyContainerDark,
    statusEarlyFg = SkyDark,
    statusEarlyBorder = Color(0xFF3E3C8F),
    statusLeaveBg = VioletContainerDark,
    statusLeaveFg = Color(0xFF64B0FF),
    statusLeaveBorder = Color(0xFF1A4C85),
    statusOvertimeBg = CoralContainerDark,
    statusOvertimeFg = CoralDark,
    statusOvertimeBorder = Color(0xFF0E5E6B),
    goldBadgeBg = Color(0xFF3D2E00),
    goldBadgeBorder = Color(0xFF7A5C00),
    goldBadgeFg = Color(0xFFFFD60A),
    bannerSurface = Color(0xFF1C1C1E),
    bannerOnSurface = Color(0xFFFFFFFF),
    bannerAccent = Color(0xFF0A84FF),
    info = SkyDark,
    infoContainer = SkyContainerDark,
    onInfoContainer = SkyOnContainerDark,
    heroSurface = Color(0xFF0A6CDB),
    onHeroSurface = Color(0xFFFFFFFF),
    onHeroMuted = Color(0xFFCFE3FF),
    heroSurfaceEnd = Color(0xFF0750A8),
    energy = Color(0xFFFFFFFF),
    onEnergy = Color(0xFF0062CC),
    stitch = LineVariantDark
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
