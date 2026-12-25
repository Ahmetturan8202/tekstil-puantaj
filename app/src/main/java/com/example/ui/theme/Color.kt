package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// -----------------------------------------------------------------------------
// 2027 "Denim & İplik" Marka Paleti — Sabit Ham Değerler
// -----------------------------------------------------------------------------
val DenimIndigoLight = Color(0xFF3D4FD6)
val DenimIndigoDark = Color(0xFFB9C3FF)
val DenimContainerLight = Color(0xFFE0E3FF)
val DenimOnContainerLight = Color(0xFF0E1A6B)
val DenimContainerDark = Color(0xFF23329E)
val DenimOnContainerDark = Color(0xFFE0E3FF)

val ThreadCoralLight = Color(0xFFF2643D)
val ThreadCoralDark = Color(0xFFFFB59F)
val ThreadContainerLight = Color(0xFFFFE1D7)
val ThreadOnContainerLight = Color(0xFF4A1405)
val ThreadContainerDark = Color(0xFF6B2310)
val ThreadOnContainerDark = Color(0xFFFFE1D7)

val MintLight = Color(0xFF12A37A)
val MintDark = Color(0xFF6FDDB5)
val MintContainerLight = Color(0xFFD2F5E8)
val MintOnContainerLight = Color(0xFF043D2C)
val MintContainerDark = Color(0xFF0A4B38)
val MintOnContainerDark = Color(0xFFD2F5E8)

// Light Warm Neutral Surfaces
val WarmBackgroundLight = Color(0xFFF6F5F2)
val WarmSurfaceLight = Color(0xFFFFFFFF)
val WarmSurfaceLowestLight = Color(0xFFFFFFFF)
val WarmSurfaceLowLight = Color(0xFFF1EFEA)
val WarmSurfaceContainerLight = Color(0xFFECEAE4)
val WarmSurfaceHighLight = Color(0xFFE6E3DC)
val WarmSurfaceHighestLight = Color(0xFFDFDBD3)

// Dark Neutral Surfaces
val ObsidianBackgroundDark = Color(0xFF0E0F13)
val ObsidianSurfaceDark = Color(0xFF16171C)
val ObsidianSurfaceLowestDark = Color(0xFF0A0B0E)
val ObsidianSurfaceLowDark = Color(0xFF14151A)
val ObsidianSurfaceContainerDark = Color(0xFF1E2027)
val ObsidianSurfaceHighDark = Color(0xFF262833)
val ObsidianSurfaceHighestDark = Color(0xFF2F3240)

// Text & Outline
val OnSurfaceLight = Color(0xFF1B1C21)
val OnSurfaceVariantLight = Color(0xFF4A4C57)
val TextMutedLight = Color(0xFF626572)
val OutlineSoftLight = Color(0xFFC9C7C0)
val OutlineVariantSoftLight = Color(0xFFE2E0D9)

val OnSurfaceDark = Color(0xFFE6E6EC)
val OnSurfaceVariantDark = Color(0xFFC4C5D0)
val TextMutedDarkTone = Color(0xFF9B9DAA)
val OutlineSoftDark = Color(0xFF3A3C46)
val OutlineVariantSoftDark = Color(0xFF2B2D36)

// Legacy static dark constants preserved for any rare non-composable reference
val BackgroundDark = ObsidianBackgroundDark
val SurfaceDark = ObsidianSurfaceDark
val SurfaceCardDark = ObsidianSurfaceContainerDark
val CardBackgroundDark = ObsidianSurfaceContainerDark
val SurfaceCardBorderDark = OutlineSoftDark
val TextPrimaryDark = OnSurfaceDark
val TextSecondaryDark = OnSurfaceVariantDark
val TextMutedDark = TextMutedDarkTone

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
    // Accent Pills
    val accentPurpleBg: Color,
    val accentPurpleFg: Color,
    val accentPinkBg: Color,
    val accentPinkFg: Color,
    val accentAmber: Color,
    val accentOrange: Color,
    // Status Triples (WCAG AA)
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
    // Gold / Trial / Premium Badge
    val goldBadgeBg: Color,
    val goldBadgeBorder: Color,
    val goldBadgeFg: Color,
    // Semantic Banner Helpers
    val bannerSurface: Color,
    val bannerOnSurface: Color,
    val bannerAccent: Color
)

val LightAppExtendedColors = AppExtendedColors(
    isDark = false,
    primary = DenimIndigoLight,
    primaryDark = Color(0xFF0E1A6B),
    primaryContainer = DenimContainerLight,
    onPrimaryContainer = DenimOnContainerLight,
    secondary = ThreadCoralLight,
    secondaryContainer = ThreadContainerLight,
    onSecondaryContainer = ThreadOnContainerLight,
    tertiary = MintLight,
    tertiaryContainer = MintContainerLight,
    onTertiaryContainer = MintOnContainerLight,
    background = WarmBackgroundLight,
    surface = WarmSurfaceLight,
    surfaceContainerLowest = WarmSurfaceLowestLight,
    surfaceContainerLow = WarmSurfaceLowLight,
    surfaceContainer = WarmSurfaceContainerLight,
    surfaceContainerHigh = WarmSurfaceHighLight,
    surfaceContainerHighest = WarmSurfaceHighestLight,
    outline = OutlineSoftLight,
    outlineVariant = OutlineVariantSoftLight,
    textPrimary = OnSurfaceLight,
    textSecondary = OnSurfaceVariantLight,
    textMuted = TextMutedLight,
    accentPurpleBg = Color(0xFFEEE8FF),
    accentPurpleFg = Color(0xFF5B34B5),
    accentPinkBg = Color(0xFFFDE4EE),
    accentPinkFg = Color(0xFF9D1C57),
    accentAmber = Color(0xFFB46200),
    accentOrange = Color(0xFFD64B26),
    // Geldi = Nane
    statusPresentBg = Color(0xFFD8F5EA),
    statusPresentFg = Color(0xFF0A6C50),
    statusPresentBorder = Color(0xFF85D8BA),
    // Gelmedi = Kırmızı #D93A3A
    statusAbsentBg = Color(0xFFFCE4E4),
    statusAbsentFg = Color(0xFFB42323),
    statusAbsentBorder = Color(0xFFF3A8A8),
    // Geç = Amber
    statusLateBg = Color(0xFFFDF0D5),
    statusLateFg = Color(0xFF8F5100),
    statusLateBorder = Color(0xFFF2CA7B),
    // Erken = Mor
    statusEarlyBg = Color(0xFFEEE8FF),
    statusEarlyFg = Color(0xFF5B34B5),
    statusEarlyBorder = Color(0xFFC6B5F5),
    // İzin = Mavi
    statusLeaveBg = Color(0xFFE1EEFF),
    statusLeaveFg = Color(0xFF184FA8),
    statusLeaveBorder = Color(0xFF9EC3F8),
    // Mesai = Pembe
    statusOvertimeBg = Color(0xFFFDE4EE),
    statusOvertimeFg = Color(0xFF9D1C57),
    statusOvertimeBorder = Color(0xFFF3A6C7),
    // Gold
    goldBadgeBg = Color(0xFFFDF0D5),
    goldBadgeBorder = Color(0xFFE2A83B),
    goldBadgeFg = Color(0xFF7A4400),
    // Elevated Dark Banner (used for Admin / Audit shortcuts)
    bannerSurface = Color(0xFF1E2235),
    bannerOnSurface = Color(0xFFF2F3F9),
    bannerAccent = Color(0xFF9DB0FF)
)

val DarkAppExtendedColors = AppExtendedColors(
    isDark = true,
    primary = DenimIndigoDark,
    primaryDark = Color(0xFF8E9DFF),
    primaryContainer = DenimContainerDark,
    onPrimaryContainer = DenimOnContainerDark,
    secondary = ThreadCoralDark,
    secondaryContainer = ThreadContainerDark,
    onSecondaryContainer = ThreadOnContainerDark,
    tertiary = MintDark,
    tertiaryContainer = MintContainerDark,
    onTertiaryContainer = MintOnContainerDark,
    background = ObsidianBackgroundDark,
    surface = ObsidianSurfaceDark,
    surfaceContainerLowest = ObsidianSurfaceLowestDark,
    surfaceContainerLow = ObsidianSurfaceLowDark,
    surfaceContainer = ObsidianSurfaceContainerDark,
    surfaceContainerHigh = ObsidianSurfaceHighDark,
    surfaceContainerHighest = ObsidianSurfaceHighestDark,
    outline = OutlineSoftDark,
    outlineVariant = OutlineVariantSoftDark,
    textPrimary = OnSurfaceDark,
    textSecondary = OnSurfaceVariantDark,
    textMuted = TextMutedDarkTone,
    accentPurpleBg = Color(0xFF291E48),
    accentPurpleFg = Color(0xFFCCB8FF),
    accentPinkBg = Color(0xFF3E172A),
    accentPinkFg = Color(0xFFFFA9CF),
    accentAmber = Color(0xFFFFCA68),
    accentOrange = Color(0xFFFFA285),
    // Geldi = Nane (Dark)
    statusPresentBg = Color(0xFF10382C),
    statusPresentFg = Color(0xFF75E3BC),
    statusPresentBorder = Color(0xFF1F6E56),
    // Gelmedi = Kırmızı (Dark)
    statusAbsentBg = Color(0xFF3F1717),
    statusAbsentFg = Color(0xFFFFA4A4),
    statusAbsentBorder = Color(0xFF7A2B2B),
    // Geç = Amber (Dark)
    statusLateBg = Color(0xFF3B280A),
    statusLateFg = Color(0xFFFFD07B),
    statusLateBorder = Color(0xFF744E14),
    // Erken = Mor (Dark)
    statusEarlyBg = Color(0xFF291E48),
    statusEarlyFg = Color(0xFFCCB8FF),
    statusEarlyBorder = Color(0xFF533D91),
    // İzin = Mavi (Dark)
    statusLeaveBg = Color(0xFF152A4D),
    statusLeaveFg = Color(0xFF9EC6FF),
    statusLeaveBorder = Color(0xFF2B5396),
    // Mesai = Pembe (Dark)
    statusOvertimeBg = Color(0xFF3E172A),
    statusOvertimeFg = Color(0xFFFFA9CF),
    statusOvertimeBorder = Color(0xFF7C2E54),
    // Gold (Dark)
    goldBadgeBg = Color(0xFF3B280A),
    goldBadgeBorder = Color(0xFFB37D1E),
    goldBadgeFg = Color(0xFFFFD07B),
    // Elevated Dark Banner (Dark)
    bannerSurface = Color(0xFF262A3E),
    bannerOnSurface = Color(0xFFECEEF8),
    bannerAccent = Color(0xFFB9C3FF)
)

val LocalAppColors = staticCompositionLocalOf { LightAppExtendedColors }

// -----------------------------------------------------------------------------
// Temaya Bağlı Mevcut İsimli Sabitler (Otomatik Koyu Mod Desteği)
// -----------------------------------------------------------------------------
val PrimarySleek: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.primary

val PrimarySleekDark: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.primaryDark

val PrimaryContainerSleek: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.primaryContainer

val OnPrimaryContainerSleek: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.onPrimaryContainer

// Neutral Surfaces & Canvas
val BackgroundSleek: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.background

val SurfaceSleek: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.surface

val SurfaceVariantSleek: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.surfaceContainerLow

val OutlineSleek: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.outline

val OutlineVariantSleek: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.outlineVariant

// High-Contrast, Warm Legible Text Colors (no pure #000)
val TextPrimarySleek: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.textPrimary

val TextSecondarySleek: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.textSecondary

val TextMutedSleek: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.textMuted

// Sleek Accent Pills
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

// Backward compatible aliases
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

// Status Colors (WCAG AA for Light & Dark)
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

// Gold / Premium / Trial Badges
val GoldBadgeBg: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.goldBadgeBg

val GoldBadgeBorder: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.goldBadgeBorder

val GoldBadgeFg: Color
    @Composable @ReadOnlyComposable get() = LocalAppColors.current.goldBadgeFg
