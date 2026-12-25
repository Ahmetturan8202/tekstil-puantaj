package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

enum class ThemeMode(val label: String) {
    SYSTEM("Sistem"),
    LIGHT("Açık"),
    DARK("Koyu")
}

private val DarkColorScheme = darkColorScheme(
    primary = DenimIndigoDark,
    onPrimary = Color(0xFF10207A),
    primaryContainer = DenimContainerDark,
    onPrimaryContainer = DenimOnContainerDark,
    secondary = ThreadCoralDark,
    onSecondary = Color(0xFF5C1B08),
    secondaryContainer = ThreadContainerDark,
    onSecondaryContainer = ThreadOnContainerDark,
    tertiary = MintDark,
    onTertiary = Color(0xFF003828),
    tertiaryContainer = MintContainerDark,
    onTertiaryContainer = MintOnContainerDark,
    background = ObsidianBackgroundDark,
    onBackground = OnSurfaceDark,
    surface = ObsidianSurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = ObsidianSurfaceContainerDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    surfaceContainerLowest = ObsidianSurfaceLowestDark,
    surfaceContainerLow = ObsidianSurfaceLowDark,
    surfaceContainer = ObsidianSurfaceContainerDark,
    surfaceContainerHigh = ObsidianSurfaceHighDark,
    surfaceContainerHighest = ObsidianSurfaceHighestDark,
    outline = OutlineSoftDark,
    outlineVariant = OutlineVariantSoftDark,
    error = Color(0xFFFFA4A4),
    onError = Color(0xFF5F1414),
    errorContainer = Color(0xFF3F1717),
    onErrorContainer = Color(0xFFFFDAD6)
)

private val LightColorScheme = lightColorScheme(
    primary = DenimIndigoLight,
    onPrimary = Color.White,
    primaryContainer = DenimContainerLight,
    onPrimaryContainer = DenimOnContainerLight,
    secondary = ThreadCoralLight,
    onSecondary = Color.White,
    secondaryContainer = ThreadContainerLight,
    onSecondaryContainer = ThreadOnContainerLight,
    tertiary = MintLight,
    onTertiary = Color.White,
    tertiaryContainer = MintContainerLight,
    onTertiaryContainer = MintOnContainerLight,
    background = WarmBackgroundLight,
    onBackground = OnSurfaceLight,
    surface = WarmSurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = WarmSurfaceContainerLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    surfaceContainerLowest = WarmSurfaceLowestLight,
    surfaceContainerLow = WarmSurfaceLowLight,
    surfaceContainer = WarmSurfaceContainerLight,
    surfaceContainerHigh = WarmSurfaceHighLight,
    surfaceContainerHighest = WarmSurfaceHighestLight,
    outline = OutlineSoftLight,
    outlineVariant = OutlineVariantSoftLight,
    error = Color(0xFFD93A3A),
    onError = Color.White,
    errorContainer = Color(0xFFFCE4E4),
    onErrorContainer = Color(0xFF690005)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val baseColorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val extendedColors = if (darkTheme) {
        if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            DarkAppExtendedColors.copy(
                primary = baseColorScheme.primary,
                primaryContainer = baseColorScheme.primaryContainer,
                onPrimaryContainer = baseColorScheme.onPrimaryContainer,
                secondary = baseColorScheme.secondary,
                secondaryContainer = baseColorScheme.secondaryContainer,
                onSecondaryContainer = baseColorScheme.onSecondaryContainer,
                tertiary = baseColorScheme.tertiary,
                tertiaryContainer = baseColorScheme.tertiaryContainer,
                onTertiaryContainer = baseColorScheme.onTertiaryContainer
            )
        } else {
            DarkAppExtendedColors
        }
    } else {
        if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            LightAppExtendedColors.copy(
                primary = baseColorScheme.primary,
                primaryContainer = baseColorScheme.primaryContainer,
                onPrimaryContainer = baseColorScheme.onPrimaryContainer,
                secondary = baseColorScheme.secondary,
                secondaryContainer = baseColorScheme.secondaryContainer,
                onSecondaryContainer = baseColorScheme.onSecondaryContainer,
                tertiary = baseColorScheme.tertiary,
                tertiaryContainer = baseColorScheme.tertiaryContainer,
                onTertiaryContainer = baseColorScheme.onTertiaryContainer
            )
        } else {
            LightAppExtendedColors
        }
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !darkTheme
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalAppColors provides extendedColors) {
        MaterialTheme(
            colorScheme = baseColorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content
        )
    }
}
