package com.example.calculadora.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

data class CalcPalette(
    val background: Color,
    val surface: Color,
    val card: Color,
    val accent: Color,
    val accentDark: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val divider: Color,
    val keyDark: Color,
    val error: Color,
    val icon: Color,
    val menuBackground: Color,
    val pillBackground: Color,
    val onAccent: Color,
)

private fun palette(dark: Boolean, accent: Color): CalcPalette {
    val onAccent = if (accent.luminance() > 0.55f) Color(0xFF1A1A1A) else Color.White
    return if (dark) {
        CalcPalette(
            background = Color(0xFF000000),
            surface = Color(0xFF141414),
            card = Color(0xFF242326),
            accent = accent,
            accentDark = accent.copy(alpha = 0.85f),
            textPrimary = Color(0xFFF7F7F7),
            textSecondary = Color(0xFF9C9C9C),
            textMuted = Color(0xFF6E6E6E),
            divider = Color(0xFF2B2B2B),
            keyDark = Color(0xFF131313),
            error = Color(0xFFFF6B6B),
            icon = Color(0xFFD4D4D4),
            menuBackground = Color(0xFF1E1E1E),
            pillBackground = Color(0xFF1E1E1E),
            onAccent = onAccent,
        )
    } else {
        CalcPalette(
            background = Color(0xFFF6F6F6),
            surface = Color(0xFFFFFFFF),
            card = Color(0xFFFFFFFF),
            accent = accent,
            accentDark = accent.copy(alpha = 0.85f),
            textPrimary = Color(0xFF1A1A1A),
            textSecondary = Color(0xFF5E5E5E),
            textMuted = Color(0xFF7A7A7A),
            divider = Color(0xFFD8D8D8),
            keyDark = Color(0xFFECECEC),
            error = Color(0xFFD93A3A),
            icon = Color(0xFF5C5C5C),
            menuBackground = Color(0xFFFFFFFF),
            pillBackground = Color(0xFFEAEAEA),
            onAccent = onAccent,
        )
    }
}

val LocalCalcPalette = staticCompositionLocalOf { palette(dark = true, accent = Color(0xFF4C8DFF)) }

object CalcColors {
    val Background @Composable get() = LocalCalcPalette.current.background
    val Surface @Composable get() = LocalCalcPalette.current.surface
    val Card @Composable get() = LocalCalcPalette.current.card
    val Accent @Composable get() = LocalCalcPalette.current.accent
    val AccentDark @Composable get() = LocalCalcPalette.current.accentDark
    val TextPrimary @Composable get() = LocalCalcPalette.current.textPrimary
    val TextSecondary @Composable get() = LocalCalcPalette.current.textSecondary
    val TextMuted @Composable get() = LocalCalcPalette.current.textMuted
    val Divider @Composable get() = LocalCalcPalette.current.divider
    val KeyDark @Composable get() = LocalCalcPalette.current.keyDark
    val Error @Composable get() = LocalCalcPalette.current.error
    val Icon @Composable get() = LocalCalcPalette.current.icon
    val MenuBackground @Composable get() = LocalCalcPalette.current.menuBackground
    val PillBackground @Composable get() = LocalCalcPalette.current.pillBackground
    val OnAccent @Composable get() = LocalCalcPalette.current.onAccent
}

@Composable
fun CalculadoraTheme(
    accent: Color = Color(0xFF4C8DFF),
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val p = palette(darkTheme, accent)
    val scheme = if (darkTheme) {
        darkColorScheme(
            primary = p.accent,
            onPrimary = p.onAccent,
            background = p.background,
            onBackground = p.textPrimary,
            surface = p.surface,
            onSurface = p.textPrimary,
            surfaceVariant = p.card,
            onSurfaceVariant = p.textSecondary,
            outline = p.divider,
            error = p.error
        )
    } else {
        lightColorScheme(
            primary = p.accent,
            onPrimary = p.onAccent,
            background = p.background,
            onBackground = p.textPrimary,
            surface = p.surface,
            onSurface = p.textPrimary,
            surfaceVariant = p.card,
            onSurfaceVariant = p.textSecondary,
            outline = p.divider,
            error = p.error
        )
    }
    CompositionLocalProvider(LocalCalcPalette provides p) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
