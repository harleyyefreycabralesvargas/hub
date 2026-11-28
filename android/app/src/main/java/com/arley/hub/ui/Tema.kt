package com.arley.hub.ui

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arley.hub.R

// Tema del ecosistema HC (misma base que HC Escáner) con el color de HC Hub.
private val Claro = lightColorScheme(
    primary = Color(0xFF1D4FD8), onPrimary = Color.White,
    primaryContainer = Color(0xFFD6DFF8), onPrimaryContainer = Color(0xFF0C2056),
    secondary = Color(0xFF0B6B7A), onSecondary = Color.White,
    secondaryContainer = Color(0xFFD3E4E7), onSecondaryContainer = Color(0xFF042B31),
    tertiary = Color(0xFFB45309), tertiaryContainer = Color(0xFFF2E0D3), onTertiaryContainer = Color(0xFF482104),
    background = Color(0xFFE1E7F2), onBackground = Color(0xFF0F1830),
    surface = Color(0xFFF3F5FA), onSurface = Color(0xFF0F1830),
    surfaceVariant = Color(0xFFCCD2DF), onSurfaceVariant = Color(0xFF4A5266),
    surfaceContainer = Color(0xFFF4F6FA), surfaceContainerHigh = Color(0xFFF9FAFC),
    surfaceContainerHighest = Color(0xFFFCFDFE), surfaceContainerLow = Color(0xFFEEF2F8),
    outline = Color(0xFF788091), outlineVariant = Color(0xFFBDC4D1),
)

private val Oscuro = darkColorScheme(
    primary = Color(0xFF93B4FF), onPrimary = Color(0xFF1A202E),
    primaryContainer = Color(0xFF283350), onPrimaryContainer = Color(0xFFE4ECFF),
    secondary = Color(0xFF5EEAD4), onSecondary = Color(0xFF112A26),
    secondaryContainer = Color(0xFF1C3F46), onSecondaryContainer = Color(0xFFD7FAF4),
    tertiary = Color(0xFFFBBF24), tertiaryContainer = Color(0xFF3F361F), onTertiaryContainer = Color(0xFFFEEFC8),
    background = Color(0xFF0A0F1E), onBackground = Color(0xFFE4E9F5),
    surface = Color(0xFF141927), onSurface = Color(0xFFE4E9F5),
    surfaceVariant = Color(0xFF202532), onSurfaceVariant = Color(0xFFA3A8B4),
    surfaceContainer = Color(0xFF191D2C), surfaceContainerHigh = Color(0xFF252937),
    surfaceContainerHighest = Color(0xFF2F3340), surfaceContainerLow = Color(0xFF151A28),
    outline = Color(0xFF6C717F), outlineVariant = Color(0xFF2D3240),
)

val LocalOscuro = staticCompositionLocalOf { true }

/** Colores de marca (iguales en claro y oscuro). */
object Marca {
    val Principal = Color(0xFF1D4FD8)
    val Profundo = Color(0xFF13338C)
    /** Botón principal: color plano (sin degradado), lo bastante oscuro para que el texto blanco se lea. */
    val boton = Color(0xFF1D4FD8)
    val degradado: Brush = SolidColor(boton)
}

// Tipografía propia de esta app (el nombre `Jakarta` se conserva por compatibilidad con el resto del código).
@OptIn(ExperimentalTextApi::class)
private fun propia(peso: Int) = Font(R.font.outfit, FontWeight(peso), variationSettings = FontVariation.Settings(FontVariation.weight(peso)))

val Jakarta = FontFamily(propia(400), propia(500), propia(600), propia(700), propia(800))

private fun estilo(tam: Int, linea: Int, peso: Int, espacio: Double = 0.0) =
    TextStyle(fontFamily = Jakarta, fontSize = tam.sp, lineHeight = linea.sp, fontWeight = FontWeight(peso), letterSpacing = espacio.sp)

private val Tipografia = Typography(
    displayLarge = estilo(48, 54, 800, -1.0),
    displayMedium = estilo(40, 46, 800, -0.8),
    displaySmall = estilo(34, 40, 800, -0.6),
    headlineLarge = estilo(30, 36, 800, -0.5),
    headlineMedium = estilo(26, 32, 800, -0.4),
    headlineSmall = estilo(22, 28, 700, -0.2),
    titleLarge = estilo(20, 26, 700, -0.2),
    titleMedium = estilo(16, 22, 700, -0.1),
    titleSmall = estilo(14, 20, 700),
    bodyLarge = estilo(16, 24, 500),
    bodyMedium = estilo(14, 21, 500),
    bodySmall = estilo(12, 17, 500),
    labelLarge = estilo(14, 20, 600, 0.1),
    labelMedium = estilo(12, 16, 600, 0.2),
    labelSmall = estilo(11, 15, 600, 0.2),
)

enum class TemaApp(val titulo: String) { SISTEMA("Sistema"), CLARO("Claro"), OSCURO("Oscuro") }

@Composable
fun HcTheme(tema: TemaApp = TemaApp.SISTEMA, content: @Composable () -> Unit) {
    val oscuro = when (tema) {
        TemaApp.OSCURO -> true
        TemaApp.CLARO -> false
        TemaApp.SISTEMA -> isSystemInDarkTheme()
    }
    CompositionLocalProvider(LocalOscuro provides oscuro) {
        MaterialTheme(
            colorScheme = if (oscuro) Oscuro else Claro,
            typography = Tipografia,
            shapes = Shapes(
                extraSmall = RoundedCornerShape(12.dp),
                small = RoundedCornerShape(16.dp),
                medium = RoundedCornerShape(20.dp),
                large = RoundedCornerShape(24.dp),
                extraLarge = RoundedCornerShape(30.dp),
            ),
            content = content,
        )
    }
}

object Hap {
    fun toque(v: View) { v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY) }
    fun tic(v: View) { v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK) }
    fun ok(v: View) {
        v.performHapticFeedback(if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) HapticFeedbackConstants.CONFIRM else HapticFeedbackConstants.VIRTUAL_KEY)
    }
}
