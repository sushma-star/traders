package com.example.traders.ui.theme

import androidx.compose.ui.graphics.Color

val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)

/**
 * App-wide colour palette (emerald "Khata" cashbook theme).
 * Screens must use these values instead of declaring colours inline.
 */
object AppColors {
    // Brand
    val Primary = Color(0xFF047857)
    val PrimaryDark = Color(0xFF064E3B)
    val PrimaryLight = Color(0xFFD1FAE5)
    val PrimarySoft = Color(0xFFECFDF5)

    // Surfaces
    val Background = Color(0xFFF3F7F5)
    val Surface = Color(0xFFFFFFFF)
    val SurfaceMuted = Color(0xFFF8FAFC)
    val Border = Color(0xFFE2E8F0)
    val InputBorder = Color(0xFFD1D5DB)

    // Text
    val TextPrimary = Color(0xFF0F172A)
    val TextSecondary = Color(0xFF64748B)
    val TextHint = Color(0xFF9CA3AF)
    val OnPrimary = Color(0xFFFFFFFF)

    // Status
    val Danger = Color(0xFFDC2626)
    val DangerLight = Color(0xFFFEE2E2)
    val DangerSoft = Color(0xFFFEF2F2)
    val Success = Color(0xFF059669)
    val SuccessLight = Color(0xFFDCFCE7)
    val Warning = Color(0xFFD97706)
    val WarningLight = Color(0xFFFEF3C7)
    val Upi = Color(0xFF6D28D9)
    val UpiLight = Color(0xFFF5F3FF)
    val Bank = Color(0xFF1D4ED8)
    val BankLight = Color(0xFFEFF6FF)
    val Advance = Color(0xFF0284C7)
    val Orange = Color(0xFFEA580C)
    val OrangeLight = Color(0xFFFFEDD5)
    val Tag = Color(0xFFE2E8F0)
    val TagText = Color(0xFF334155)

    // Shop avatar palette (same order as the web portal)
    val AvatarPalette = listOf(
        Color(0xFF4F46E5),
        Color(0xFF0284C7),
        Color(0xFF059669),
        Color(0xFFD97706),
        Color(0xFF7C3AED),
        Color(0xFFDB2777),
        Color(0xFF2563EB),
        Color(0xFFE11D48)
    )
}
