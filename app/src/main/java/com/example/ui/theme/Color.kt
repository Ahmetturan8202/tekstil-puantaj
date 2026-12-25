package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// -----------------------------------------------------------------------------
// "Atölye" tasarım dili — Petrol yeşili (marka), Safran (vurgu), kağıt/grafit nötrler.
// Sakin, yüksek okunurluklu, veri yoğun ekranlar için kurgulanmış palet.
// -----------------------------------------------------------------------------

// Marka: Petrol
val PetrolLight = Color(0xFF0B6E66)
val PetrolDark = Color(0xFF72D5C9)
val PetrolContainerLight = Color(0xFFD3EEEA)
val PetrolOnContainerLight = Color(0xFF00302C)
val PetrolContainerDark = Color(0xFF12504A)
val PetrolOnContainerDark = Color(0xFFD3EEEA)

// Vurgu: Safran
val SaffronLight = Color(0xFFB86400)
val SaffronDark = Color(0xFFFFBC66)
val SaffronContainerLight = Color(0xFFFFE8CC)
val SaffronOnContainerLight = Color(0xFF3D2200)
val SaffronContainerDark = Color(0xFF573300)
val SaffronOnContainerDark = Color(0xFFFFE8CC)

// Bilgi: Lacivert
val NavyLight = Color(0xFF3A55C4)
val NavyDark = Color(0xFFB6C4FF)
val NavyContainerLight = Color(0xFFE0E6FF)
val NavyOnContainerLight = Color(0xFF0B1A5C)
val NavyContainerDark = Color(0xFF26387F)
val NavyOnContainerDark = Color(0xFFE0E6FF)

// Kağıt nötrler (açık)
val PaperBackground = Color(0xFFF4F3EF)
val PaperSurface = Color(0xFFFFFFFF)
val PaperLowest = Color(0xFFFFFFFF)
val PaperLow = Color(0xFFFAF9F6)
val PaperContainer = Color(0xFFEEECE7)
val PaperHigh = Color(0xFFE7E5DF)
val PaperHighest = Color(0xFFDEDBD4)

// Grafit nötrler (koyu)
val GraphiteBackground = Color(0xFF0E1012)
val GraphiteSurface = Color(0xFF15181B)
val GraphiteLowest = Color(0xFF0A0C0E)
val GraphiteLow = Color(0xFF131619)
val GraphiteContainer = Color(0xFF1B1F23)
val GraphiteHigh = Color(0xFF23282D)
val GraphiteHighest = Color(0xFF2C3238)

// Metin & çizgi
val InkLight = Color(0xFF15181C)
val InkSecondaryLight = Color(0xFF4A4F57)
val InkMutedLight = Color(0xFF6E737B)
val HairlineLight = Color(0xFFD8D5CE)
val HairlineVariantLight = Color(0xFFE8E5DF)

val InkDark = Color(0xFFECEEF0)
val InkSecondaryDark = Color(0xFFB8BDC4)
val InkMutedDark = Color(0xFF8A9098)
val HairlineDark = Color(0xFF353B41)
val HairlineVariantDark = Color(0xFF262B30)

// Eski isimlerle uyumluluk (bileşen dışı nadir kullanımlar için)
val BackgroundDark = GraphiteBackground
val SurfaceDark = GraphiteSurface
val SurfaceCardDark = GraphiteContainer
val CardBackgroundDark = GraphiteContainer
val SurfaceCardBorderDark = HairlineDark
val TextPrimaryDark = InkDark
val TextSecondaryDark = InkSecondaryDark
val TextMutedDark = InkMutedDark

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
    // Yeni: bilgi tonu (lacivert) ve hero yüzeyi
    val info: Color,
    val infoContainer: Color,
    val onInfoContainer: Color,
    val heroSurface: Color,
    val onHeroSurface: Color,
    val onHeroMuted: Color
)

val LightAppExtendedColors = AppExtendedColors(
    isDark = false,
    primary = PetrolLight,
    primaryDark = Color(0xFF054E48),
    primaryContainer = PetrolContainerLight,
    onPrimaryContainer = PetrolOnContainerLight,
    secondary = SaffronLight,
    secondaryContainer = SaffronContainerLight,
    onSecondaryContainer = SaffronOnContainerLight,
    tertiary = PetrolLight,
    tertiaryContainer = PetrolContainerLight,
    onTertiaryContainer = PetrolOnContainerLight,
    background = PaperBackground,
    surface = PaperSurface,
    surfaceContainerLowest = PaperLowest,
    surfaceContainerLow = PaperSurface,
    surfaceContainer = PaperContainer,
    surfaceContainerHigh = PaperHigh,
    surfaceContainerHighest = PaperHighest,
    outline = HairlineLight,
    outlineVariant = HairlineVariantLight,
    textPrimary = InkLight,
    textSecondary = InkSecondaryLight,
    textMuted = InkMutedLight,
    accentPurpleBg = Color(0xFFEDE7FB),
    accentPurpleFg = Color(0xFF5A3AA8),
    accentPinkBg = Color(0xFFFBE6EE),
    accentPinkFg = Color(0xFF962456),
    accentAmber = Color(0xFFA85C00),
    accentOrange = Color(0xFFC4501F),
    statusPresentBg = Color(0xFFDDF3EC),
    statusPresentFg = Color(0xFF086149),
    statusPresentBorder = Color(0xFF9AD9C3),
    statusAbsentBg = Color(0xFFFBE7E5),
    statusAbsentFg = Color(0xFFAE2A1F),
    statusAbsentBorder = Color(0xFFF0B1AA),
    statusLateBg = Color(0xFFFCF0DA),
    statusLateFg = Color(0xFF8A4E00),
    statusLateBorder = Color(0xFFEDC98A),
    statusEarlyBg = Color(0xFFEDE7FB),
    statusEarlyFg = Color(0xFF5A3AA8),
    statusEarlyBorder = Color(0xFFCCBDF2),
    statusLeaveBg = Color(0xFFE3EAFE),
    statusLeaveFg = Color(0xFF2B48A8),
    statusLeaveBorder = Color(0xFFB1C2F5),
    statusOvertimeBg = Color(0xFFFBE6EE),
    statusOvertimeFg = Color(0xFF962456),
    statusOvertimeBorder = Color(0xFFEFB3CB),
    goldBadgeBg = Color(0xFFFFF0D9),
    goldBadgeBorder = Color(0xFFE5B46A),
    goldBadgeFg = Color(0xFF7A4300),
    bannerSurface = Color(0xFF15302D),
    bannerOnSurface = Color(0xFFEFF6F4),
    bannerAccent = Color(0xFF8FE0D5),
    info = NavyLight,
    infoContainer = NavyContainerLight,
    onInfoContainer = NavyOnContainerLight,
    heroSurface = Color(0xFF0C3B37),
    onHeroSurface = Color(0xFFF1FAF8),
    onHeroMuted = Color(0xFFA7CFC9)
)

val DarkAppExtendedColors = AppExtendedColors(
    isDark = true,
    primary = PetrolDark,
    primaryDark = Color(0xFF4FBDB0),
    primaryContainer = PetrolContainerDark,
    onPrimaryContainer = PetrolOnContainerDark,
    secondary = SaffronDark,
    secondaryContainer = SaffronContainerDark,
    onSecondaryContainer = SaffronOnContainerDark,
    tertiary = PetrolDark,
    tertiaryContainer = PetrolContainerDark,
    onTertiaryContainer = PetrolOnContainerDark,
    background = GraphiteBackground,
    surface = GraphiteSurface,
    surfaceContainerLowest = GraphiteLowest,
    surfaceContainerLow = GraphiteSurface,
    surfaceContainer = GraphiteContainer,
    surfaceContainerHigh = GraphiteHigh,
    surfaceContainerHighest = GraphiteHighest,
    outline = HairlineDark,
    outlineVariant = HairlineVariantDark,
    textPrimary = InkDark,
    textSecondary = InkSecondaryDark,
    textMuted = InkMutedDark,
    accentPurpleBg = Color(0xFF2A2045),
    accentPurpleFg = Color(0xFFCDBBFF),
    accentPinkBg = Color(0xFF3C1A2A),
    accentPinkFg = Color(0xFFFFADCF),
    accentAmber = Color(0xFFFFC56E),
    accentOrange = Color(0xFFFFA37F),
    statusPresentBg = Color(0xFF0F3A2F),
    statusPresentFg = Color(0xFF7FE0C0),
    statusPresentBorder = Color(0xFF1E6B55),
    statusAbsentBg = Color(0xFF3D1916),
    statusAbsentFg = Color(0xFFFFA89E),
    statusAbsentBorder = Color(0xFF7A2E27),
    statusLateBg = Color(0xFF3A2909),
    statusLateFg = Color(0xFFFFD083),
    statusLateBorder = Color(0xFF725015),
    statusEarlyBg = Color(0xFF2A2045),
    statusEarlyFg = Color(0xFFCDBBFF),
    statusEarlyBorder = Color(0xFF52418C),
    statusLeaveBg = Color(0xFF18284F),
    statusLeaveFg = Color(0xFFA9C0FF),
    statusLeaveBorder = Color(0xFF2E4C94),
    statusOvertimeBg = Color(0xFF3C1A2A),
    statusOvertimeFg = Color(0xFFFFADCF),
    statusOvertimeBorder = Color(0xFF7A3255),
    goldBadgeBg = Color(0xFF3A2909),
    goldBadgeBorder = Color(0xFFA8771F),
    goldBadgeFg = Color(0xFFFFD083),
    bannerSurface = Color(0xFF1B2E2C),
    bannerOnSurface = Color(0xFFE9F3F1),
    bannerAccent = Color(0xFF8FE0D5),
    info = NavyDark,
    infoContainer = NavyContainerDark,
    onInfoContainer = NavyOnContainerDark,
    heroSurface = Color(0xFF12403B),
    onHeroSurface = Color(0xFFEFF8F6),
    onHeroMuted = Color(0xFF9CC7C1)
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
