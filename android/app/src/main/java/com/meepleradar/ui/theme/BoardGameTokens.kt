package com.meepleradar.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

@Immutable
data class BoardGameColors(
    val isDark: Boolean,
    val goldAccent: Color,
    val goldContainer: Color,
    val cardGradientTop: Color,
    val cardGradientBottom: Color,
    val cardBorderSubtle: Color,
    val cardTopSheen: Color,
    val heroGlowPrimary: Color,
    val heroGlowGold: Color,
    val priceDropContainer: Color,
    val priceDropContent: Color,
    val ownedExpansionBorder: Color,
    val ownedExpansionContainer: Color,
    val ownedExpansionContent: Color,
    val favoriteExpansionBorder: Color,
    val favoriteExpansionContainer: Color,
    val favoriteExpansionContent: Color,
    val favoriteBorder: Color,
    val favoriteContainer: Color,
    val favoriteContent: Color,
    val topBarInsetFieldBg: Color,
    val topBarPillBg: Color,
    val expansionBadgeContainer: Color,
    val expansionBadgeContent: Color,
    val reprintContainer: Color,
    val reprintContent: Color,
    val backInStockContainer: Color,
    val backInStockContent: Color,
    val unknownAvailability: Color,
    val shimmerBase: Color,
    val shimmerHighlight: Color,
) {
    fun dialogBorderBrush(primaryColor: Color, errorColor: Color? = null): Brush =
        if (errorColor != null) {
            Brush.linearGradient(
                listOf(
                    errorColor.copy(alpha = 0.75f),
                    errorColor.copy(alpha = 0.35f),
                    errorColor.copy(alpha = 0.75f),
                ),
            )
        } else {
            Brush.linearGradient(
                listOf(
                    goldAccent.copy(alpha = if (isDark) 0.85f else 0.75f),
                    primaryColor.copy(alpha = if (isDark) 0.90f else 0.70f),
                    goldAccent.copy(alpha = if (isDark) 0.75f else 0.65f),
                ),
            )
        }
}

fun boardGameColors(isDark: Boolean): BoardGameColors = if (isDark) {
    BoardGameColors(
        isDark = true,
        goldAccent = BggGoldDarkText,
        goldContainer = BggGoldDarkBackground,
        cardGradientTop = Color(0xFF233148),
        cardGradientBottom = Color(0xFF1A2437),
        cardBorderSubtle = Color(0x6B64748B),
        cardTopSheen = Color(0x14FFFFFF),
        heroGlowPrimary = Violet80.copy(alpha = 0.18f),
        heroGlowGold = BggGoldDarkText.copy(alpha = 0.15f),
        priceDropContainer = Color(0xFF14532D),
        priceDropContent = Color(0xFF86EFAC),
        ownedExpansionBorder = Orange80,
        ownedExpansionContainer = Color(0xFF431407),
        ownedExpansionContent = Color(0xFFFED7AA),
        favoriteExpansionBorder = Color(0xFF38BDF8),
        favoriteExpansionContainer = Color(0xFF0C4A6E),
        favoriteExpansionContent = Color(0xFFBAE6FD),
        favoriteBorder = Color(0xFFFB7185),
        favoriteContainer = Color(0xFF4C0519),
        favoriteContent = Color(0xFFFECDD3),
        topBarInsetFieldBg = Color(0xFF131C2E),
        topBarPillBg = Color(0xFF28364E),
        expansionBadgeContainer = Color(0xFFEA580C),
        expansionBadgeContent = Color(0xFFFFF7ED),
        reprintContainer = ReprintRedDarkBackground,
        reprintContent = ReprintRedDark,
        backInStockContainer = Color(0xFF1E3A8A),
        backInStockContent = Color(0xFF93C5FD),
        unknownAvailability = Color(0xFF38BDF8),
        shimmerBase = Color(0xFF1E293B),
        shimmerHighlight = Color(0xFF334155),
    )
} else {
    BoardGameColors(
        isDark = false,
        goldAccent = BggGoldText,
        goldContainer = BggGoldBackground,
        cardGradientTop = Color(0xFFFFFFFF),
        cardGradientBottom = Color(0xFFF8FAFC),
        cardBorderSubtle = Color(0xFFE2E8F0),
        cardTopSheen = Color(0x99FFFFFF),
        heroGlowPrimary = Violet40.copy(alpha = 0.10f),
        heroGlowGold = BggGoldText.copy(alpha = 0.10f),
        priceDropContainer = Color(0xFFDCFCE7),
        priceDropContent = Color(0xFF15803D),
        ownedExpansionBorder = Orange40,
        ownedExpansionContainer = Color(0xFFFFEDD5),
        ownedExpansionContent = Color(0xFF9A3412),
        favoriteExpansionBorder = Color(0xFF0284C7),
        favoriteExpansionContainer = Color(0xFFE0F2FE),
        favoriteExpansionContent = Color(0xFF075985),
        favoriteBorder = Color(0xFFE11D48),
        favoriteContainer = Color(0xFFFFE4E6),
        favoriteContent = Color(0xFF9F1239),
        topBarInsetFieldBg = Color(0xFFF1F5F9),
        topBarPillBg = Color(0xFFFFFFFF),
        expansionBadgeContainer = Color(0xFFEA580C),
        expansionBadgeContent = Color.White,
        reprintContainer = ReprintRedBackground,
        reprintContent = ReprintRed,
        backInStockContainer = Color(0xFFDBEAFE),
        backInStockContent = Color(0xFF1D4ED8),
        unknownAvailability = Color(0xFF0284C7),
        shimmerBase = Color(0xFFE2E8F0),
        shimmerHighlight = Color(0xFFF1F5F9),
    )
}

@Suppress("unused")
fun ColorScheme.isDarkSurface(): Boolean = surface.luminance() < 0.5f

val LocalBoardGameColors = staticCompositionLocalOf { boardGameColors(isDark = true) }

@Suppress("UnusedReceiverParameter")
val MaterialTheme.boardGameColors: BoardGameColors
    @Composable
    @ReadOnlyComposable
    get() = LocalBoardGameColors.current
