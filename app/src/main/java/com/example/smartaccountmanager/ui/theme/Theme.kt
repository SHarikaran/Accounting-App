package com.example.smartaccountmanager.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// ── Dark Colour Scheme: Black & Orange ────────────────────────────────────────
private val DarkColorScheme = darkColorScheme(
    primary              = OrangePrimary,
    onPrimary            = OnBlackPrimary,
    primaryContainer     = BlackContainer,
    onPrimaryContainer   = OrangeLight,

    secondary            = AmberAccent,
    onSecondary          = Color(0xFF1C1200),
    secondaryContainer   = OrangeDark,
    onSecondaryContainer = AmberGlow,

    tertiary             = Indigo300,
    onTertiary           = Color(0xFF1E1B4B),

    background           = BlackBg,
    onBackground         = OnBlackSurface,
    surface              = BlackSurface,
    onSurface            = OnBlackSurface,
    surfaceVariant       = BlackSurfaceVar,
    onSurfaceVariant     = Color(0xFFB5A49D), // Warm gray for variant text
    outline              = Color(0xFF5A493D), // Warm brown outline

    error                = ExpenseRed,
    onError              = Color.White
)

// ── Light Colour Scheme: Warm Cream & Deep Orange ─────────────────────────────
private val LightColorScheme = lightColorScheme(
    primary              = DeepOrange,
    onPrimary            = Color.White,
    primaryContainer     = WarmSurfaceVar,
    onPrimaryContainer   = BurntSienna,

    secondary            = AmberAccent,
    onSecondary          = Color.White,
    secondaryContainer   = Color(0xFFFFEDD5),
    onSecondaryContainer = DeepOrange,

    tertiary             = Indigo500,
    onTertiary           = Color.White,

    background           = WarmCream,
    onBackground         = WarmOnBg,
    surface              = WarmSurface,
    onSurface            = WarmOnSurface,
    surfaceVariant       = WarmSurfaceVar,
    onSurfaceVariant     = Color(0xFF6B543D), // Brownish gray
    outline              = Color(0xFFC4B5A7), // Light warm gray

    error                = ExpenseRed,
    onError              = Color.White
)

@Composable
fun SmartAccountManagerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            // Edge-to-edge: transparent status bar so gradient header can bleed through
            window.statusBarColor = android.graphics.Color.TRANSPARENT
            WindowCompat.setDecorFitsSystemWindows(window, false)
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography  = Typography,
        content     = content
    )
}
