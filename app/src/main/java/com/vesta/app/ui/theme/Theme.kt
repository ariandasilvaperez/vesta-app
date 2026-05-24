package com.vesta.app.ui.theme

import android.graphics.Color as AndroidColor
import androidx.compose.ui.graphics.Color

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

val Primary = Color(0xFF0D59F2)
val PrimaryContrast = Color(0xFFFFFFFF)
val Background = Color(0xFF121212)
/** Elevated surfaces: neutral gray, slightly lighter than [Background] for subtle depth. */
val Card = Color(0xFF1C1C1C)
/** Primary text: neutral white (not the cool tint of slate-50 #F8FAFC). */
val TextPrimary = Color(0xFFFAFAFA)
/** Secondary text / hints / labels: neutral gray, same role as slate-400 without a blue cast. */
val TextSecondary = Color(0xFFA3A3A3)
/** Muted text on dark backgrounds (white with alpha). */
val TextMuted = Color(0x80FAFAFA)
val Border = Color(0x1AFFFFFF)
val Error = Color(0xFFEF4444)
val GlassBg = Color(0x14FFFFFF)
val GlassBorder = Color(0x1AFFFFFF)
/** Snackbar toast: mostly opaque so content stays readable over the UI. */
val SnackbarSurface = Color(0xF01C1C1C)
val SnackbarBorder = Color(0x40FFFFFF)
val Overlay = Color(0x99000000)
val White = Color(0xFFFFFFFF)
