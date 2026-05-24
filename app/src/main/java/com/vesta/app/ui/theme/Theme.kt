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
/** Elevated surfaces: gris neutro, un poco más claro que Background para leve relieve sin contraste fuerte. */
val Card = Color(0xFF1C1C1C)
/** Texto principal: blanco neutro (sin el frío azulado de slate-50 #F8FAFC). */
val TextPrimary = Color(0xFFFAFAFA)
/** Secundarios / hints / labels: gris neutro, misma función que el antiguo slate-400 sin tinte azul. */
val TextSecondary = Color(0xFFA3A3A3)
/** Texto atenuado sobre fondos oscuros (blanco con alpha). */
val TextMuted = Color(0x80FAFAFA)
val Border = Color(0x1AFFFFFF)
val Error = Color(0xFFEF4444)
val GlassBg = Color(0x14FFFFFF)
val GlassBorder = Color(0x1AFFFFFF)
val Overlay = Color(0x99000000)
val White = Color(0xFFFFFFFF)
