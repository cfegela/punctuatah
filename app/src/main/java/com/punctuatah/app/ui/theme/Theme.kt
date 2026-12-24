package com.punctuatah.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.punctuatah.app.engine.ErrorType
import com.punctuatah.app.engine.NewsCategory

object PunctuatahColors {
    // Minimalist dark-navy editorial palette (from spec: #000011 bg, #000022 cards)
    val Background = Color(0xFF000011)
    val CardSurface = Color(0xFF000022)
    val SurfaceElevated = Color(0xFF0B102B)
    val SurfaceMuted = Color(0xFF141C3E)
    val Hairline = Color(0xFF1E2952)
    val HairlineSubtle = Color(0xFF131B38)

    val TextPrimary = Color(0xFFF8FAFC)
    val TextBody = Color(0xFFE6ECF5)
    val TextSecondary = Color(0xFF94A3B8)
    val TextMuted = Color(0xFF64748B)

    // Brand blue matching the app icon (#1A73E8)
    val BrandBlue = Color(0xFF1A73E8)
    val AccentBlue = Color(0xFF60A5FA)
    val AccentBlueBg = Color(0xFF0E2347)

    // Semantic feedback
    val FixedGreen = Color(0xFF34D399)
    val FixedGreenBg = Color(0xFF073628)
    val FixedGreenBorder = Color(0xFF10634A)

    val SelectedAmber = Color(0xFFFBBF24)
    val SelectedAmberBg = Color(0xFF382708)
    val SelectedAmberBorder = Color(0xFF78510D)

    val ErrorRed = Color(0xFFF87171)
    val ErrorRedBg = Color(0xFF3B1219)
    val ErrorRedBorder = Color(0xFF7F1D2D)

    val BonusPurple = Color(0xFFC084FC)
    val BonusPurpleBg = Color(0xFF281242)
}

fun NewsCategory.badgeColors(): Pair<Color, Color> = when (this) {
    NewsCategory.WORLD -> Color(0xFF12284A) to Color(0xFF60A5FA)
    NewsCategory.SCIENCE -> Color(0xFF1D1B4B) to Color(0xFFA78BFA)
    NewsCategory.TECH -> Color(0xFF0C2E38) to Color(0xFF38BDF8)
    NewsCategory.BUSINESS -> Color(0xFF332609) to Color(0xFFFBBF24)
    NewsCategory.CLIMATE -> Color(0xFF073324) to Color(0xFF34D399)
    NewsCategory.HEALTH -> Color(0xFF3B1525) to Color(0xFFF472B6)
    NewsCategory.CULTURE -> Color(0xFF381E0E) to Color(0xFFFB923C)
}

fun ErrorType.badgeColors(): Pair<Color, Color> = when (this) {
    ErrorType.HOMOPHONE -> Color(0xFF1D1B4B) to Color(0xFFA78BFA)
    ErrorType.GRAMMAR -> Color(0xFF0E2647) to Color(0xFF60A5FA)
    ErrorType.PUNCTUATION -> Color(0xFF332509) to Color(0xFFFBBF24)
    ErrorType.SPELLING -> Color(0xFF381622) to Color(0xFFFB7185)
}

private val PunctuatahDarkScheme = darkColorScheme(
    primary = PunctuatahColors.AccentBlue,
    onPrimary = Color(0xFF00142E),
    secondary = PunctuatahColors.FixedGreen,
    onSecondary = Color(0xFF022C22),
    tertiary = PunctuatahColors.SelectedAmber,
    background = PunctuatahColors.Background,
    onBackground = PunctuatahColors.TextPrimary,
    surface = PunctuatahColors.CardSurface,
    onSurface = PunctuatahColors.TextPrimary,
    surfaceVariant = PunctuatahColors.SurfaceElevated,
    onSurfaceVariant = PunctuatahColors.TextSecondary,
    outline = PunctuatahColors.Hairline,
    error = PunctuatahColors.ErrorRed,
    onError = Color.White
)

@Composable
fun PunctuatahTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PunctuatahDarkScheme,
        content = content
    )
}
