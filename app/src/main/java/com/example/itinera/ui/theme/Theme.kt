package com.example.itinera.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColors = lightColorScheme(
    primary = MutedPlum,
    secondary = RoyalBlue,
    tertiary = GoldAccent,
    background = Ivory,
    surface = GlassSurface,
    surfaceVariant = RoseSmoke,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = OffBlack,
    onBackground = OffBlack,
    onSurface = OffBlack
)

private val DarkColors = darkColorScheme(
    primary = GoldAccent,
    secondary = SeaGlass,
    tertiary = RoseSmoke,
    background = Color(0xFF1D1A22),
    surface = Color(0xFF2B2430),
    surfaceVariant = MutedPlum,
    onPrimary = OffBlack,
    onSecondary = OffBlack,
    onTertiary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White
)

fun appGradient(themeKey: String?): Brush {
    return when (themeKey?.lowercase()) {
        "beach", "goa", "kerala", "pondicherry" -> Brush.linearGradient(
            listOf(SoftIvory, SeaGlass.copy(alpha = 0.75f), RoseSmoke.copy(alpha = 0.42f))
        )
        "mountain", "kashmir", "manipur", "leh", "shillong" -> Brush.linearGradient(
            listOf(SoftIvory, MistBlue.copy(alpha = 0.82f), MauveMist.copy(alpha = 0.38f))
        )
        "city", "mumbai", "kochi" -> Brush.linearGradient(
            listOf(SoftIvory, RoseSmoke.copy(alpha = 0.56f), GoldAccent.copy(alpha = 0.28f))
        )
        else -> Brush.linearGradient(
            listOf(SoftIvory, Color(0xFFF1E7E2), RoseSmoke.copy(alpha = 0.36f))
        )
    }
}

private fun themedScheme(themeKey: String?, darkTheme: Boolean): ColorScheme {
    val base = if (darkTheme) DarkColors else LightColors
    return when (themeKey?.lowercase()) {
        "beach", "goa", "kerala", "pondicherry" -> base.copy(
            primary = MutedPlum,
            secondary = DeepTeal,
            tertiary = GoldAccent,
            background = if (darkTheme) Color(0xFF1F1C22) else Color(0xFFF7F2EE),
            surface = if (darkTheme) Color(0xFF2B2430) else Color(0xEAFBF8F4)
        )
        "mountain", "kashmir", "manipur", "leh", "shillong" -> base.copy(
            primary = RoyalBlue,
            secondary = MutedPlum,
            tertiary = GoldAccent,
            background = if (darkTheme) Color(0xFF1D1B24) else Color(0xFFF5F1EF),
            surface = if (darkTheme) Color(0xFF2C2634) else Color(0xEAFBF8F3)
        )
        "city", "mumbai", "kochi" -> base.copy(
            primary = Burgundy,
            secondary = RoyalBlue,
            tertiary = GoldAccent,
            background = if (darkTheme) Color(0xFF211B22) else Color(0xFFF6F0EC),
            surface = if (darkTheme) Color(0xFF312733) else Color(0xEAFBF7F2)
        )
        else -> base
    }
}

@Composable
fun ItineraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    destinationTheme: String? = null,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        else -> themedScheme(destinationTheme, darkTheme)
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Color.Transparent.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
