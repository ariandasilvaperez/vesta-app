package com.vesta.app.ui.theme

import android.app.Activity
import android.graphics.Color as AndroidColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.graphics.ColorUtils
import androidx.core.view.WindowCompat

// Envuelve MaterialTheme con el color de marca del usuario y ajusta la status bar.

private fun defaultBrandArgbFallback(): Int = AndroidColor.parseColor("#FF0D59F2")

// Texto sobre el botón primario: blanco o oscuro según luminancia (accesibilidad básica).
private fun onPrimaryFor(brandPrimary: Color): Color {
    return if (ColorUtils.calculateLuminance(brandPrimary.toArgb()) > 0.5) Color(0xFF121212) else Color.White
}

private fun vestaDarkScheme(brandPrimary: Color) = darkColorScheme(
    primary = brandPrimary,
    onPrimary = onPrimaryFor(brandPrimary),
    background = Background,
    surface = Card,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onSurfaceVariant = TextSecondary,
    outline = Border,
    error = Error
)

@Composable
fun VestaTheme(
    brandArgb: Int = defaultBrandArgbFallback(),
    content: @Composable () -> Unit
) {
    val brandPrimary = colorFromArgb(brandArgb)
    val colorScheme = vestaDarkScheme(brandPrimary)
    val view = LocalView.current
    // SideEffect: pinta la barra de estado del mismo color que el fondo (modo oscuro fijo).
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = VestaTypography,
        content = content
    )
}
