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
    primary = VioletDark,
    onPrimary = Color(0xFF5E1130),
    primaryContainer = VioletContainerDark,
    onPrimaryContainer = VioletOnContainerDark,
    secondary = LimeDark,
    onSecondary = Color(0xFF2B1A00),
    secondaryContainer = LimeContainerDark,
    onSecondaryContainer = LimeOnContainerDark,
    tertiary = CoralDark,
    onTertiary = Color(0xFF00201E),
    tertiaryContainer = CoralContainerDark,
    onTertiaryContainer = CoralOnContainerDark,
    background = InkBackground,
    onBackground = TextOnDark,
    surface = InkSurface,
    onSurface = TextOnDark,
    surfaceVariant = InkContainer,
    onSurfaceVariant = TextOnDarkSecondary,
    surfaceContainerLowest = InkLowest,
    surfaceContainerLow = InkLow,
    surfaceContainer = InkContainer,
    surfaceContainerHigh = InkHigh,
    surfaceContainerHighest = InkHighest,
    outline = LineDark,
    outlineVariant = LineVariantDark,
    error = Color(0xFFFFAAA2),
    onError = Color(0xFF5C120B),
    errorContainer = Color(0xFF431613),
    onErrorContainer = Color(0xFFFFDAD5)
)

private val LightColorScheme = lightColorScheme(
    primary = VioletLight,
    onPrimary = Color.White,
    primaryContainer = VioletContainerLight,
    onPrimaryContainer = VioletOnContainerLight,
    secondary = LimeLight,
    onSecondary = Color.White,
    secondaryContainer = LimeContainerLight,
    onSecondaryContainer = LimeOnContainerLight,
    tertiary = CoralLight,
    onTertiary = Color.White,
    tertiaryContainer = CoralContainerLight,
    onTertiaryContainer = CoralOnContainerLight,
    background = MistBackground,
    onBackground = TextOnLight,
    surface = MistSurface,
    onSurface = TextOnLight,
    surfaceVariant = MistContainer,
    onSurfaceVariant = TextOnLightSecondary,
    surfaceContainerLowest = MistLowest,
    surfaceContainerLow = MistLow,
    surfaceContainer = MistContainer,
    surfaceContainerHigh = MistHigh,
    surfaceContainerHighest = MistHighest,
    outline = LineLight,
    outlineVariant = LineVariantLight,
    error = Color(0xFFB3261E),
    onError = Color.White,
    errorContainer = Color(0xFFFFE3E0),
    onErrorContainer = Color(0xFF410E0B)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val useDynamic = dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val baseColorScheme = when {
        useDynamic -> if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val base = if (darkTheme) DarkAppExtendedColors else LightAppExtendedColors
    val extendedColors = if (useDynamic) {
        base.copy(
            primary = baseColorScheme.primary,
            primaryContainer = baseColorScheme.primaryContainer,
            onPrimaryContainer = baseColorScheme.onPrimaryContainer,
            secondary = baseColorScheme.secondary,
            secondaryContainer = baseColorScheme.secondaryContainer,
            onSecondaryContainer = baseColorScheme.onSecondaryContainer,
            tertiary = baseColorScheme.primary,
            tertiaryContainer = baseColorScheme.primaryContainer,
            onTertiaryContainer = baseColorScheme.onPrimaryContainer,
            info = baseColorScheme.tertiary,
            infoContainer = baseColorScheme.tertiaryContainer,
            onInfoContainer = baseColorScheme.onTertiaryContainer
        )
    } else base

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
