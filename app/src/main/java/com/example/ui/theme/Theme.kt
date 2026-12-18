package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.data.ThemeMode

@Immutable
data class LovelyColors(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val card: Color,
    val cardElevated: Color,
    val cardSecondary: Color,
    val textPrimary: Color,
    val textMuted: Color,
    val accent: Color,
    val accentSoft: Color,
    val border: Color,
    val borderAccent: Color,
    val ambientGlow: Color,
    val navBarBg: Color,
    val errorText: Color,
    val replyGradientStart: Color = ReplyGradientStart,
    val replyGradientEnd: Color = ReplyGradientEnd,
    val askStart: Color = AskButtonStart,
    val askEnd: Color = AskButtonEnd,
    val logoStart: Color = LogoGradientStart,
    val logoEnd: Color = LogoGradientEnd,
    val onlineDot: Color = OnlineGreen,
    val onlineText: Color = OnlineGreenText
)

private val DarkLovelyColors = LovelyColors(
    isDark = true,
    background = DarkBackground,
    surface = DarkSurface,
    card = DarkCard,
    cardElevated = DarkCardElevated,
    cardSecondary = DarkCardSecondary,
    textPrimary = DarkTextPrimary,
    textMuted = DarkTextMuted,
    accent = DarkAccent,
    accentSoft = DarkAccentSoft,
    border = DarkBorder,
    borderAccent = DarkBorderAccent,
    ambientGlow = AmbientGlowDark,
    navBarBg = Color(0xEB0C0B18),
    errorText = SoftErrorDark
)

private val LightLovelyColors = LovelyColors(
    isDark = false,
    background = LightBackground,
    surface = LightSurface,
    card = LightCard,
    cardElevated = LightCardElevated,
    cardSecondary = LightCardSecondary,
    textPrimary = LightTextPrimary,
    textMuted = LightTextMuted,
    accent = LightAccent,
    accentSoft = LightAccentSoft,
    border = LightBorder,
    borderAccent = LightBorderAccent,
    ambientGlow = AmbientGlowLight,
    navBarBg = Color(0xEEF4F1FC),
    errorText = SoftErrorLight,
    onlineText = Color(0xFF15803D)
)

val LocalLovelyColors = staticCompositionLocalOf { DarkLovelyColors }

private val LovelyDarkColorScheme = darkColorScheme(
    primary = DarkAccent,
    onPrimary = Color.White,
    primaryContainer = DarkCardSecondary,
    onPrimaryContainer = DarkAccentSoft,
    secondary = DarkAccentSoft,
    onSecondary = DarkBackground,
    secondaryContainer = DarkCardElevated,
    onSecondaryContainer = DarkTextPrimary,
    tertiary = Color(0xFFB06BE8),
    onTertiary = Color.White,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkCard,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkCardSecondary,
    onSurfaceVariant = DarkTextMuted,
    outline = DarkBorder,
    outlineVariant = DarkBorderAccent,
    error = SoftErrorDark,
    onError = Color(0xFF3E0A0A)
)

private val LovelyLightColorScheme = lightColorScheme(
    primary = LightAccent,
    onPrimary = Color.White,
    primaryContainer = LightCardSecondary,
    onPrimaryContainer = LightAccentSoft,
    secondary = LightAccentSoft,
    onSecondary = Color.White,
    secondaryContainer = LightCardElevated,
    onSecondaryContainer = LightTextPrimary,
    tertiary = Color(0xFF9C54DB),
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightCard,
    onSurface = LightTextPrimary,
    surfaceVariant = LightCardSecondary,
    onSurfaceVariant = LightTextMuted,
    outline = LightBorder,
    outlineVariant = LightBorderAccent,
    error = SoftErrorLight,
    onError = Color.White
)

private val LovelyShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

object LovelyTheme {
    val colors: LovelyColors
        @Composable get() = LocalLovelyColors.current
}

@Composable
fun LovelyAnswerTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.AUTO -> isSystemInDarkTheme()
    }
    val lovelyColors = if (isDark) DarkLovelyColors else LightLovelyColors
    val colorScheme = if (isDark) LovelyDarkColorScheme else LovelyLightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !isDark
                controller.isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    CompositionLocalProvider(LocalLovelyColors provides lovelyColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = LovelyTypography,
            shapes = LovelyShapes,
            content = content
        )
    }
}
