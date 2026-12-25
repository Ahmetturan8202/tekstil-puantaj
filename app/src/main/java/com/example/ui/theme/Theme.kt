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
    primary = PetrolDark,
    onPrimary = Color(0xFF00332E),
    primaryContainer = PetrolContainerDark,
    onPrimaryContainer = PetrolOnContainerDark,
    secondary = SaffronDark,
    onSecondary = Color(0xFF3D2200),
    secondaryContainer = SaffronContainerDark,
    onSecondaryContainer = SaffronOnContainerDark,
    tertiary = NavyDark,
    onTertiary = Color(0xFF0B1A5C),
    tertiaryContainer = NavyContainerDark,
    onTertiaryContainer = NavyOnContainerDark,
    background = GraphiteBackground,
    onBackground = InkDark,
    surface = GraphiteSurface,
    onSurface = InkDark,
    surfaceVariant = GraphiteContainer,
    onSurfaceVariant = InkSecondaryDark,
    surfaceContainerLowest = GraphiteLowest,
    surfaceContainerLow = GraphiteLow,
    surfaceContainer = GraphiteContainer,
    surfaceContainerHigh = GraphiteHigh,
    surfaceContainerHighest = GraphiteHighest,
    outline = HairlineDark,
    outlineVariant = HairlineVariantDark,
    error = Color(0xFFFFA89E),
    onError = Color(0xFF5C120B),
    errorContainer = Color(0xFF3D1916),
    onErrorContainer = Color(0xFFFFDAD5)
)

private val LightColorScheme = lightColorScheme(
    primary = PetrolLight,
    onPrimary = Color.White,
    primaryContainer = PetrolContainerLight,
    onPrimaryContainer = PetrolOnContainerLight,
    secondary = SaffronLight,
    onSecondary = Color.White,
    secondaryContainer = SaffronContainerLight,
    onSecondaryContainer = SaffronOnContainerLight,
    tertiary = NavyLight,
    onTertiary = Color.White,
    tertiaryContainer = NavyContainerLight,
    onTertiaryContainer = NavyOnContainerLight,
    background = PaperBackground,
    onBackground = InkLight,
    surface = PaperSurface,
    onSurface = InkLight,
    surfaceVariant = PaperContainer,
    onSurfaceVariant = InkSecondaryLight,
    surfaceContainerLowest = PaperLowest,
    surfaceContainerLow = PaperLow,
    surfaceContainer = PaperContainer,
    surfaceContainerHigh = PaperHigh,
    surfaceContainerHighest = PaperHighest,
    outline = HairlineLight,
    outlineVariant = HairlineVariantLight,
    error = Color(0xFFBA2F23),
    onError = Color.White,
    errorContainer = Color(0xFFFBE7E5),
    onErrorContainer = Color(0xFF5C120B)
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
