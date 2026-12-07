package com.thandapanda.auralis.ui

import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext

val Ink = Color(0xFF08090D)
val Panel = Color(0xFF12151D)
val PanelElevated = Color(0xFF1A1E29)
private val DefaultAccent = Color(0xFFB6F36A)
val Accent: Color get() = PaletteState.accent
val AccentSoft: Color get() = PaletteState.accent.copy(alpha = .72f)
val Muted = Color(0xFF9299A9)
val TextPrimary = Color(0xFFF5F6F8)
private val DefaultBorder = Color(0x28FFFFFF)
val Border: Color get() = if (PaletteState.showBorders) DefaultBorder else Color.Transparent
val GlassAlpha: Float get() = PaletteState.glassAlpha
val ReducedMotion: Boolean get() = PaletteState.reducedMotion

private object PaletteState {
    var accent by mutableStateOf(DefaultAccent)
    var glassAlpha by mutableStateOf(.72f)
    var reducedMotion by mutableStateOf(false)
    var showBorders by mutableStateOf(true)
}


private val BaseTypography = Typography()
private val AuralisTypography = BaseTypography.copy(
    displayLarge = BaseTypography.displayLarge.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, letterSpacing = (-1.6).sp),
    displayMedium = BaseTypography.displayMedium.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, letterSpacing = (-1.2).sp),
    displaySmall = BaseTypography.displaySmall.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, letterSpacing = (-.8).sp),
    headlineLarge = BaseTypography.headlineLarge.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, letterSpacing = (-.8).sp),
    headlineMedium = BaseTypography.headlineMedium.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, letterSpacing = (-.5).sp),
    titleLarge = BaseTypography.titleLarge.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, letterSpacing = (-.2).sp),
    titleMedium = BaseTypography.titleMedium.copy(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold),
    bodyLarge = BaseTypography.bodyLarge.copy(fontFamily = FontFamily.SansSerif, lineHeight = 25.sp),
    bodyMedium = BaseTypography.bodyMedium.copy(fontFamily = FontFamily.SansSerif, lineHeight = 22.sp)
)

private val AccentPalette = listOf(
    Color(0xFFB6F36A),
    Color(0xFF8BE9DE),
    Color(0xFFB8A4FF),
    Color(0xFFFFB86B),
    Color(0xFFFF86AA)
)

@Composable
fun AuralisTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val preferences = remember(context) { context.getSharedPreferences("auralis_appearance", Context.MODE_PRIVATE) }
    var selected by remember { mutableStateOf(preferences.getInt("accent_index", 0).coerceIn(0, AccentPalette.lastIndex)) }
    var glass by remember { mutableStateOf(preferences.getInt("glass_intensity", 72).coerceIn(30, 100) / 100f) }
    var reduced by remember { mutableStateOf(preferences.getBoolean("reduced_motion", false)) }
    var borders by remember { mutableStateOf(preferences.getBoolean("glass_borders", true)) }

    DisposableEffect(preferences) {
        val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { prefs, key ->
            when (key) {
                "accent_index" -> selected = prefs.getInt("accent_index", 0).coerceIn(0, AccentPalette.lastIndex)
                "glass_intensity" -> glass = prefs.getInt("glass_intensity", 72).coerceIn(30, 100) / 100f
                "reduced_motion" -> reduced = prefs.getBoolean("reduced_motion", false)
                "glass_borders" -> borders = prefs.getBoolean("glass_borders", true)
            }
        }
        preferences.registerOnSharedPreferenceChangeListener(listener)
        onDispose { preferences.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    PaletteState.accent = AccentPalette[selected]
    PaletteState.glassAlpha = glass
    PaletteState.reducedMotion = reduced
    PaletteState.showBorders = borders

    val scheme = darkColorScheme(
        primary = AccentPalette[selected],
        onPrimary = Ink,
        secondary = Color(0xFF8BD8D1),
        background = Ink,
        onBackground = TextPrimary,
        surface = Panel,
        onSurface = TextPrimary,
        surfaceVariant = PanelElevated,
        onSurfaceVariant = Muted
    )
    MaterialTheme(colorScheme = scheme, typography = AuralisTypography, content = content)
}
