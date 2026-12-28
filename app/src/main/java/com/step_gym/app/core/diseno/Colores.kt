package com.step_gym.app.core.diseno

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import com.step_gym.dominio.modelo.ColorApp

/** Lo que cambia con el color elegido: el acento, el cristal de los botones y la ropa de los dibujos. */
private class Tono(
    val acento: Color,
    val sobreAcento: Color,
    val boton: List<Color>,
    val sobreBoton: Color,
    val ropa: Ropa,
)

/** Ropa de los dibujos. Combina con el color elegido sin perderse en el fondo ni en la piel. */
data class Ropa(val camiseta: Color, val short: Color)

private fun tonoDe(color: ColorApp, oscuro: Boolean): Tono = if (oscuro) {
    when (color) {
        ColorApp.AZUL -> Tono(
            Color(0xFFA9C9DE), Color(0xFF152029), listOf(Color(0xFFB4D3E6), Color(0xFF8FB6CF)), Color(0xFF12202B),
            Ropa(Color(0xFF9DBDD3), Color(0xFFDBE5EC)),
        )
        ColorApp.TERRACOTA -> Tono(
            Color(0xFFE3B09A), Color(0xFF2A1710), listOf(Color(0xFFEBC0AC), Color(0xFFD29C84)), Color(0xFF2A1710),
            Ropa(Color(0xFFF1E3DC), Color(0xFF8296A3)),
        )
        ColorApp.ARENA -> Tono(
            Color(0xFFE0D0B4), Color(0xFF262010), listOf(Color(0xFFE9DCC3), Color(0xFFCFBC96)), Color(0xFF262010),
            Ropa(Color(0xFFEDE3CF), Color(0xFF7F9A88)),
        )
    }
} else {
    when (color) {
        ColorApp.AZUL -> Tono(
            Color(0xFF4A677F), Color.White, listOf(Color(0xFFB9D5E7), Color(0xFF9CBFD6)), Color(0xFF182B39),
            Ropa(Color(0xFF8AA5BB), Color(0xFF4F6373)),
        )
        ColorApp.TERRACOTA -> Tono(
            Color(0xFF8D4E38), Color.White, listOf(Color(0xFFF1D0C1), Color(0xFFE1B29D)), Color(0xFF3B1D11),
            Ropa(Color(0xFFA65F47), Color(0xFF4F6373)),
        )
        ColorApp.ARENA -> Tono(
            Color(0xFF6B5B2C), Color.White, listOf(Color(0xFFEBE0C9), Color(0xFFD9C8A4)), Color(0xFF33290F),
            Ropa(Color(0xFF7C9484), Color(0xFF5A5240)),
        )
    }
}

internal fun ropaDe(color: ColorApp, oscuro: Boolean): Ropa = tonoDe(color, oscuro).ropa

/** `tertiary` es el verde de avance, igual con cualquier color. */
internal fun esquemaDe(color: ColorApp, oscuro: Boolean): ColorScheme {
    val tono = tonoDe(color, oscuro)
    return if (oscuro) oscuro(tono) else claro(tono)
}

private fun claro(tono: Tono): ColorScheme {
    val fondo = Color(0xFFE8EEF3)
    val tarjeta = Color(0xFFF5F8FA)
    val texto = Color(0xFF26303A)
    val suave = Color(0xFF546370)
    val hundido = Color(0xFFDAE4EB)
    return lightColorScheme(
        primary = tono.acento,
        onPrimary = tono.sobreAcento,
        primaryContainer = tono.boton.last(),
        onPrimaryContainer = tono.sobreBoton,
        secondary = tono.acento,
        onSecondary = tono.sobreAcento,
        secondaryContainer = hundido,
        onSecondaryContainer = texto,
        tertiary = Color(0xFF3F6B59),
        onTertiary = Color.White,
        background = fondo,
        onBackground = texto,
        surface = fondo,
        onSurface = texto,
        surfaceVariant = hundido,
        onSurfaceVariant = suave,
        surfaceContainerLowest = fondo,
        surfaceContainerLow = tarjeta,
        surfaceContainer = tarjeta,
        surfaceContainerHigh = tarjeta,
        surfaceContainerHighest = hundido,
        outline = Color(0xFF7B8E9E),
        outlineVariant = Color(0xFFC6D3DC),
        error = Color(0xFFA3423A),
        onError = Color.White,
    )
}

private fun oscuro(tono: Tono): ColorScheme {
    val fondo = Color(0xFF1B232B)
    val tarjeta = Color(0xFF2E363E)
    val texto = Color(0xFFEDF2F5)
    val suave = Color(0xFFA8B6C1)
    val hundido = Color(0xFF26313A)
    return darkColorScheme(
        primary = tono.acento,
        onPrimary = tono.sobreAcento,
        primaryContainer = tono.boton.last(),
        onPrimaryContainer = tono.sobreBoton,
        secondary = tono.acento,
        onSecondary = tono.sobreAcento,
        secondaryContainer = hundido,
        onSecondaryContainer = texto,
        tertiary = Color(0xFF9CC8B2),
        onTertiary = Color(0xFF12202B),
        background = fondo,
        onBackground = texto,
        surface = fondo,
        onSurface = texto,
        surfaceVariant = hundido,
        onSurfaceVariant = suave,
        surfaceContainerLowest = fondo,
        surfaceContainerLow = tarjeta,
        surfaceContainer = tarjeta,
        surfaceContainerHigh = tarjeta,
        surfaceContainerHighest = Color(0xFF3B4650),
        outline = Color(0xFF7A8E9E),
        outlineVariant = Color(0xFF3B4854),
        error = Color(0xFFE79A92),
        onError = Color(0xFF2B1210),
    )
}

/**
 * Tonos del cristal. El fondo de la app es de un solo color, así que las piezas llevan ya mezclado
 * lo que se vería a través: por eso son opacas y su sombra no se transparenta.
 */
internal class Cristal(
    val tarjeta: List<Color>,
    /** Piezas chicas que van encima de una tarjeta. */
    val pieza: List<Color>,
    val boton: List<Color>,
    val sobreBoton: Color,
    val brillo: List<Color>,
    val sombra: Color,
    /** La única pieza transparente de verdad: el contenido pasa por detrás. */
    val barra: Color,
    val aviso: Color,
)

internal fun cristalDe(color: ColorApp, oscuro: Boolean): Cristal {
    val tono = tonoDe(color, oscuro)
    return if (oscuro) {
        Cristal(
            tarjeta = listOf(Color(0xFF363E46), Color(0xFF272F37)),
            pieza = listOf(Color(0xFF4A535B), Color(0xFF3A434B)),
            boton = tono.boton,
            sobreBoton = tono.sobreBoton,
            brillo = listOf(Color(0x66FFFFFF), Color(0x1AFFFFFF), Color(0x2EFFFFFF)),
            sombra = Color.Black,
            barra = Color(0xFF33404B),
            aviso = Color(0xFFE0C584),
        )
    } else {
        Cristal(
            tarjeta = listOf(Color(0xFFFBFDFE), Color(0xFFF0F5F8)),
            pieza = listOf(Color.White, Color(0xFFF3F7F9)),
            boton = tono.boton,
            sobreBoton = tono.sobreBoton,
            brillo = listOf(Color.White, Color(0xF2FFFFFF), Color(0xFFBACBD7)),
            sombra = Color(0xFF2F4D66),
            barra = Color(0xFFF4F8FB),
            aviso = Color(0xFF76591C),
        )
    }
}

/** Fondo suave que junta los ejercicios de un mismo músculo. */
internal fun fondoGrupo(esquema: ColorScheme): Color =
    esquema.primary.copy(alpha = 0.08f).compositeOver(esquema.background)

val LocalRopa = staticCompositionLocalOf { ropaDe(ColorApp.INICIAL, oscuro = true) }
internal val LocalCristal = staticCompositionLocalOf { cristalDe(ColorApp.INICIAL, oscuro = true) }

/** Amarillo de aviso, igual con cualquier color. */
val ColorAviso: Color
    @Composable get() = LocalCristal.current.aviso
