package com.equipo4.nsantiago.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

@Immutable
data class NSantiagoCustomColors(
    val tagCasa: Color,
    val tagDepartamento: Color,
    val tagTerreno: Color,
    val tagRentaBg: Color,
    val tagRentaText: Color,
    val tagVentaBg: Color,
    val tagVentaText: Color,
    val tagTuPublicacionBg: Color,
    val tagTuPublicacionText: Color,
    val whatsappBtnBg: Color,
    val whatsappBtnText: Color,
    val correoBtnBg: Color,
    val correoBtnText: Color,
    val searchBarBg: Color,
    val filterChipBg: Color,
    val filterChipSelectedBg: Color,
    val cardBorder: Color
)

val LightNSantiagoCustomColors = NSantiagoCustomColors(
    tagCasa = Color(0xFFE30B0C),
    tagDepartamento = Color(0xFF3136BD),
    tagTerreno = Color(0xFF94A945),
    tagRentaBg = Color(0xFFDAF8FB),
    tagRentaText = Color(0xFF0F7D8A),
    tagVentaBg = Color(0xFFE3F1F3),
    tagVentaText = Color(0xFF0F3B40),
    tagTuPublicacionBg = Color(0xFF0F7D8A),
    tagTuPublicacionText = Color.White,
    whatsappBtnBg = Color(0xFF25D366),
    whatsappBtnText = Color.White,
    correoBtnBg = Color(0xFF0F3B40),
    correoBtnText = Color.White,
    searchBarBg = Color.White,
    filterChipBg = Color.White,
    filterChipSelectedBg = Color(0xFFDAF8FB),
    cardBorder = Color(0xFFE4EDEE)
)

val DarkNSantiagoCustomColors = NSantiagoCustomColors(
    tagCasa = Color(0xFFFF5252),
    tagDepartamento = Color(0xFF63E0EE),
    tagTerreno = Color(0xFF8BC34A),
    tagRentaBg = Color(0xFF10535A),
    tagRentaText = Color(0xFF96EAF3),
    tagVentaBg = Color(0xFF1B5056),
    tagVentaText = Color(0xFF9FC4C8),
    tagTuPublicacionBg = Color(0xFF0F7D8A),
    tagTuPublicacionText = Color.White,
    whatsappBtnBg = Color(0xFF25D366),
    whatsappBtnText = Color.White,
    correoBtnBg = Color(0xFF1B5056),
    correoBtnText = Color.White,
    searchBarBg = Color(0xFF1B5056),
    filterChipBg = Color(0xFF1B5056),
    filterChipSelectedBg = Color(0xFF10535A),
    cardBorder = Color(0xFF2C6268)
)

val LocalNSantiagoCustomColors = staticCompositionLocalOf {
    LightNSantiagoCustomColors
}

val MaterialTheme.nsantiagoColors: NSantiagoCustomColors
    @Composable
    @ReadOnlyComposable
    get() = LocalNSantiagoCustomColors.current

private val DarkColorScheme = darkColorScheme(
    primary = NSantiagoOrange,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF10535A),
    onPrimaryContainer = Color(0xFFCDF5FA),
    secondary = Color(0xFF9FC4C8),
    onSecondary = NSantiagoNavyDeep,
    secondaryContainer = Color(0xFF1B5056),
    onSecondaryContainer = Color(0xFFE2EFF0),
    tertiary = Color(0xFF96EAF3),
    background = NSantiagoNavyDeep,
    onBackground = NSantiagoOnSurfaceDark,
    surface = NSantiagoNavy,
    onSurface = NSantiagoOnSurfaceDark,
    surfaceVariant = Color(0xFF1B5056),
    onSurfaceVariant = NSantiagoOnSurfaceVariantDark,
    outline = NSantiagoOutlineDark,
    outlineVariant = Color(0xFF2C6268),
    error = Color(0xFFEF5350)
)

private val LightColorScheme = lightColorScheme(
    primary = NSantiagoOrange,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDAF8FB),
    onPrimaryContainer = Color(0xFF0D6B75),
    secondary = NSantiagoNavy,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE3F1F3),
    onSecondaryContainer = NSantiagoNavy,
    tertiary = NSantiagoNavySoft,
    background = Color.White,
    onBackground = NSantiagoNavy,
    surface = Color.White,
    onSurface = NSantiagoNavy,
    surfaceVariant = Color(0xFFF4F9FA),
    onSurfaceVariant = Color(0xFF64868A),
    outline = Color(0xFFC9D9DB),
    outlineVariant = Color(0xFFE4EDEE),
    error = Color(0xFFC62828)
)

@Composable
fun NSantiagoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Apagado siempre según requerimiento
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val customColors = if (darkTheme) DarkNSantiagoCustomColors else LightNSantiagoCustomColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val insetsController = WindowCompat.getInsetsController(window, view)
                // Íconos claros de la barra de estado en modo oscuro, oscuros en modo claro
                insetsController.isAppearanceLightStatusBars = !darkTheme
                insetsController.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalNSantiagoCustomColors provides customColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
