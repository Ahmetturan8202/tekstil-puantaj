package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// -----------------------------------------------------------------------------
// "Kadife" tasarım dili (2027) — terzi atölyesinden ilham: Bordo (marka), Altın (enerji),
// Petrol (üçüncül), Çivit (bilgi). Açık temada fildişi tonları, koyu temada
// mürdüm-kömür. Başlıklar tırnaklı (serif), kartlarda ince "dikiş" çizgisi.
// Eski kodla uyum için değişken adları korunmuştur (Violet = Bordo, Lime = Altın,
// Coral = Petrol, Sky = Çivit, Mist = Fildişi, Ink = Mürdüm-kömür).
// -----------------------------------------------------------------------------

// Marka: Bordo
val VioletLight = Color(0xFF7B1E3A)
val VioletDark = Color(0xFFFFB1C4)
val VioletContainerLight = Color(0xFFFFD9E1)
val VioletOnContainerLight = Color(0xFF3F0017)
val VioletContainerDark = Color(0xFF5C1029)
val VioletOnContainerDark = Color(0xFFFFD9E1)

// Enerji: Altın
val LimeLight = Color(0xFF8A6100)
val LimeDark = Color(0xFFE9B949)
val LimeContainerLight = Color(0xFFFFE08F)
val LimeOnContainerLight = Color(0xFF261A00)
val LimeContainerDark = Color(0xFF4D3800)
val LimeOnContainerDark = Color(0xFFFFE08F)

// Üçüncül: Petrol
val CoralLight = Color(0xFF1E6B66)
val CoralDark = Color(0xFF7FD6CC)
val CoralContainerLight = Color(0xFFBFEDE7)
val CoralOnContainerLight = Color(0xFF00201E)
val CoralContainerDark = Color(0xFF0D4A46)
val CoralOnContainerDark = Color(0xFFBFEDE7)

// Bilgi: Çivit
val SkyLight = Color(0xFF34519B)
val SkyDark = Color(0xFFB2C5FF)
val SkyContainerLight = Color(0xFFDCE2FF)
val SkyOnContainerLight = Color(0xFF001550)
val SkyContainerDark = Color(0xFF1E3570)
val SkyOnContainerDark = Color(0xFFDCE2FF)

// Açık nötrler (fildişi)
val MistBackground = Color(0xFFF7F2EC)
val MistSurface = Color(0xFFFFFCF8)
val MistLowest = Color(0xFFFFFFFF)
val MistLow = Color(0xFFFBF6F1)
val MistContainer = Color(0xFFF1E9E1)
val MistHigh = Color(0xFFE9DED3)
val MistHighest = Color(0xFFDED0C3)

// Koyu nötrler (mürdüm-kömür)
val InkBackground = Color(0xFF120D0F)
val InkSurface = Color(0xFF1A1416)
val InkLowest = Color(0xFF0B0809)
val InkLow = Color(0xFF161012)
val InkContainer = Color(0xFF221A1D)
val InkHigh = Color(0xFF2C2326)
val InkHighest = Color(0xFF372C30)

// Metin & çizgi
val TextOnLight = Color(0xFF201A1B)
val TextOnLightSecondary = Color(0xFF574F50)
val TextOnLightMuted = Color(0xFF85797B)
val LineLight = Color(0xFFDCCFC2)
val LineVariantLight = Color(0xFFECE3D9)

val TextOnDark = Color(0xFFF3ECEE)
val TextOnDarkSecondary = Color(0xFFCDBFC3)
val TextOnDarkMuted = Color(0xFF998A8F)
val LineDark = Color(0xFF3E3236)
val LineVariantDark = Color(0xFF2A2124)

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
    primaryDark = Color(0xFF5E1430),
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
    surfaceContainerLow = MistSurface,
    surfaceContainer = MistSurface,
    surfaceContainerHigh = MistContainer,
    surfaceContainerHighest = MistHigh,
    outline = LineLight,
    outlineVariant = LineVariantLight,
    textPrimary = TextOnLight,
    textSecondary = TextOnLightSecondary,
    textMuted = TextOnLightMuted,
    accentPurpleBg = VioletContainerLight,
    accentPurpleFg = Color(0xFF5E1430),
    accentPinkBg = CoralContainerLight,
    accentPinkFg = CoralLight,
    accentAmber = Color(0xFF8A6100),
    accentOrange = Color(0xFFB4441A),
    statusPresentBg = Color(0xFFD6F0E2),
    statusPresentFg = Color(0xFF0E6B3F),
    statusPresentBorder = Color(0xFF94D2B0),
    statusAbsentBg = Color(0xFFFBE0DA),
    statusAbsentFg = Color(0xFFAE2A1B),
    statusAbsentBorder = Color(0xFFEDAA9F),
    statusLateBg = Color(0xFFFCEBC8),
    statusLateFg = Color(0xFF855000),
    statusLateBorder = Color(0xFFEAC476),
    statusEarlyBg = Color(0xFFE7E0F5),
    statusEarlyFg = Color(0xFF5B3E96),
    statusEarlyBorder = Color(0xFFC8B8EA),
    statusLeaveBg = SkyContainerLight,
    statusLeaveFg = SkyLight,
    statusLeaveBorder = Color(0xFFAFC0EE),
    statusOvertimeBg = CoralContainerLight,
    statusOvertimeFg = CoralLight,
    statusOvertimeBorder = Color(0xFF8FD3CA),
    goldBadgeBg = LimeContainerLight,
    goldBadgeBorder = Color(0xFFE3C060),
    goldBadgeFg = LimeOnContainerLight,
    bannerSurface = Color(0xFF3D0F20),
    bannerOnSurface = Color(0xFFF1F7F4),
    bannerAccent = LimeDark,
    info = SkyLight,
    infoContainer = SkyContainerLight,
    onInfoContainer = SkyOnContainerLight,
    heroSurface = Color(0xFF5E1430),
    onHeroSurface = Color(0xFFFFFFFF),
    onHeroMuted = Color(0xFFF3CFD9),
    heroSurfaceEnd = Color(0xFF9A2B4C),
    energy = LimeDark,
    onEnergy = Color(0xFF261A00),
    stitch = Color(0xFFD8C6B8)
)

val DarkAppExtendedColors = AppExtendedColors(
    isDark = true,
    primary = VioletDark,
    primaryDark = Color(0xFFE58AA2),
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
    accentPurpleFg = Color(0xFFFFC2D1),
    accentPinkBg = CoralContainerDark,
    accentPinkFg = CoralDark,
    accentAmber = Color(0xFFF4C46B),
    accentOrange = Color(0xFFFFA684),
    statusPresentBg = Color(0xFF0E3324),
    statusPresentFg = Color(0xFF86E2B2),
    statusPresentBorder = Color(0xFF1E6A47),
    statusAbsentBg = Color(0xFF431812),
    statusAbsentFg = Color(0xFFFFADA0),
    statusAbsentBorder = Color(0xFF853226),
    statusLateBg = Color(0xFF3D2B05),
    statusLateFg = Color(0xFFF7CB72),
    statusLateBorder = Color(0xFF7A5612),
    statusEarlyBg = Color(0xFF2E2347),
    statusEarlyFg = Color(0xFFCDBBF5),
    statusEarlyBorder = Color(0xFF5A478F),
    statusLeaveBg = SkyContainerDark,
    statusLeaveFg = SkyDark,
    statusLeaveBorder = Color(0xFF34519B),
    statusOvertimeBg = CoralContainerDark,
    statusOvertimeFg = CoralDark,
    statusOvertimeBorder = Color(0xFF1E6B66),
    goldBadgeBg = LimeContainerDark,
    goldBadgeBorder = Color(0xFF8A6A12),
    goldBadgeFg = LimeDark,
    bannerSurface = Color(0xFF3A0E1E),
    bannerOnSurface = Color(0xFFF1F7F4),
    bannerAccent = LimeDark,
    info = SkyDark,
    infoContainer = SkyContainerDark,
    onInfoContainer = SkyOnContainerDark,
    heroSurface = Color(0xFF4A1027),
    onHeroSurface = Color(0xFFFFFFFF),
    onHeroMuted = Color(0xFFF0C7D2),
    heroSurfaceEnd = Color(0xFF7D2240),
    energy = LimeDark,
    onEnergy = Color(0xFF261A00),
    stitch = Color(0xFF45363B)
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
