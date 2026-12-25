package com.step_gym.app.core.diseno

import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color
import com.step_gym.dominio.modelo.ColorApp

private val Fondo = Color(0xFF1F1F21)
private val Tarjeta = Color(0xFF2B2B2E)
private val Linea = Color(0xFF3E3E42)
private val Texto = Color(0xFFF3F1EE)
private val TextoSuave = Color(0xFFB4B1AE)
private val Contorno = Color(0xFF85848A)
private val Avance = Color(0xFFA5C7A8)
private val Error = Color(0xFFEE7580)

val ColorApp.acento: Color
    get() = when (this) {
        ColorApp.TERRACOTA -> Color(0xFFDBA38B)
        ColorApp.AZUL -> Color(0xFFA3BDD6)
        ColorApp.ARENA -> Color(0xFFE0D0B4)
    }

/** Solo cambia el acento. `tertiary` es el verde de avance, igual con cualquier color. */
internal fun esquemaDe(color: ColorApp) = darkColorScheme(
    primary = color.acento,
    onPrimary = Fondo,
    primaryContainer = color.acento,
    onPrimaryContainer = Fondo,
    secondary = color.acento,
    onSecondary = Fondo,
    secondaryContainer = Linea,
    onSecondaryContainer = Texto,
    tertiary = Avance,
    onTertiary = Fondo,
    background = Fondo,
    onBackground = Texto,
    surface = Fondo,
    onSurface = Texto,
    surfaceVariant = Linea,
    onSurfaceVariant = TextoSuave,
    surfaceContainerLowest = Fondo,
    surfaceContainerLow = Tarjeta,
    surfaceContainer = Tarjeta,
    surfaceContainerHigh = Tarjeta,
    surfaceContainerHighest = Linea,
    outline = Contorno,
    outlineVariant = Linea,
    error = Error,
    onError = Fondo,
)
