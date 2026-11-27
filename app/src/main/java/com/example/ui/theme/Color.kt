package com.example.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * AETHER AMOLED Black Design Tokens:
 * Black is the room; white is precious. Most type is grey, and only what matters most is full white.
 */
object AetherInk {
    val Black = Color(0xFF000000)
    val Deep = Color(0xFF060606)
    val Charcoal = Color(0xFF0D0D0D)
    val Coal = Color(0xFF161616)
    val Graphite = Color(0xFF1F1F23)

    val White = Color(0xFFFFFFFF)
    val OffWhite = Color(0xFFEDEDEF)
    val Grey = Color(0xFF9A9A9A)
    val Dim = Color(0xFF5E5E5E)
    val Faint = Color(0xFF3A3A3A)
    val Track = Color(0xFF1C1C20)

    val Hairline = Color(0x1AFFFFFF) // 10% white
    val Edge = Color(0x33FFFFFF)     // 20% white rim light
    val GlassTint = Color(0xB3000000)

    /** AETHER's signature red signal + Brave/Sonu-Merger functional stream accents */
    val Signal = Color(0xFFFF3B30)
    val BraveFlame = Color(0xFFFB542B)
    val Amber = Color(0xFFE5A044)
    val Teal = Color(0xFF2DD4BF)
    val PrivatePurple = Color(0xFF9D8BFF)
}

// Compatibility aliases for existing imports
val BraveOrange = AetherInk.BraveFlame
val BravePurple = AetherInk.PrivatePurple
val BraveGreen = AetherInk.Teal
val BraveRed = AetherInk.Signal
