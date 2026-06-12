package com.vesta.app.ui.theme

import android.graphics.Color as AndroidColor
import androidx.compose.ui.graphics.Color

// Paleta fija de la app (tema oscuro). El primary real lo elige el usuario en Ajustes (brandArgb).

object BrandColorPresets {
    val argbs: IntArray = intArrayOf(
        AndroidColor.parseColor("#FF0D59F2"),
        AndroidColor.parseColor("#FF22C55E"),
        AndroidColor.parseColor("#FFA855F7"),
        AndroidColor.parseColor("#FFF97316"),
        AndroidColor.parseColor("#FFEF4444"),
        AndroidColor.parseColor("#FF14B8A6"),
        AndroidColor.parseColor("#FFF472B6"),
        AndroidColor.parseColor("#FFEAB308")
    )
}

fun colorFromArgb(argb: Int): Color = Color(
    red = AndroidColor.red(argb) / 255f,
    green = AndroidColor.green(argb) / 255f,
    blue = AndroidColor.blue(argb) / 255f,
    alpha = AndroidColor.alpha(argb) / 255f
)

// Azul por defecto si aún no hay preferencia guardada.
val Primary = Color(0xFF0D59F2)
val PrimaryContrast = Color(0xFFFFFFFF)
val Background = Color(0xFF121212)
// Gris neutro para tarjetas; un poco más claro que el fondo para separar capas.
val Card = Color(0xFF1C1C1C)
// Textos sin tinte azulado (evitamos slate que se ve frío en OLED).
val TextPrimary = Color(0xFFFAFAFA)
val TextSecondary = Color(0xFFA3A3A3)
val TextMuted = Color(0x80FAFAFA)
val Border = Color(0x1AFFFFFF)
val Error = Color(0xFFEF4444)
val GlassBg = Color(0x14FFFFFF)
val GlassBorder = Color(0x1AFFFFFF)
// Casi opaco para que el mensaje se lea encima de cualquier pantalla.
val SnackbarSurface = Color(0xF01C1C1C)
val SnackbarBorder = Color(0x40FFFFFF)
val Overlay = Color(0x99000000)
val White = Color(0xFFFFFFFF)
