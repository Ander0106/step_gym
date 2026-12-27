package com.step_gym.app.core.diseno.figura

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import com.step_gym.dominio.modelo.Zona

private const val ANCHO = 120f
private const val ALTO = 246f
private const val TORSO = "M53 30h14v12H53zM34 47Q60 36 86 47L80 96Q78 114 81 134H39Q42 114 40 96Z"
private const val ESPALDA = "M42 54Q60 46 78 54L76 88Q68 108 60 112Q52 108 44 88Z"

/** Cuerpo con la [zona] pintada. Es decorativo: la zona siempre se dice también con texto. */
@Composable
fun CuerpoZona(zona: Zona, modifier: Modifier = Modifier) {
    val base = MaterialTheme.colorScheme.outline
    val activo = MaterialTheme.colorScheme.primary
    val torso = remember { PathParser().parsePathString(TORSO).toPath() }
    val espalda = remember { PathParser().parsePathString(ESPALDA).toPath() }
    Canvas(modifier) {
        val escala = minOf(size.width / ANCHO, size.height / ALTO)
        withTransform({
            translate((size.width - ANCHO * escala) / 2, (size.height - ALTO * escala) / 2)
            scale(escala, escala, Offset.Zero)
        }) {
            silueta(base, torso)
            musculos(zona, base, activo, espalda)
        }
    }
}

/** Guía para pararse siempre en el mismo lugar al tomar una foto. */
@Composable
fun Silueta(modifier: Modifier = Modifier) {
    val torso = remember { PathParser().parsePathString(TORSO).toPath() }
    // Una sola transparencia para toda la figura: si no, se oscurece donde se cruzan las partes.
    Canvas(modifier.graphicsLayer(alpha = 0.28f, compositingStrategy = CompositingStrategy.Offscreen)) {
        val escala = minOf(size.width / ANCHO, size.height / ALTO)
        withTransform({
            translate((size.width - ANCHO * escala) / 2, (size.height - ALTO * escala) / 2)
            scale(escala, escala, Offset.Zero)
        }) { silueta(Color.White, torso) }
    }
}

private fun DrawScope.silueta(base: Color, torso: Path) {
    drawCircle(base, 14f, Offset(60f, 21f))
    drawPath(torso, base)
    enLosDosLados { x ->
        linea(base, 15f, listOf(Offset(x(34f), 54f), Offset(x(26f), 90f), Offset(x(21f), 126f)))
        linea(base, 21f, listOf(Offset(x(50f), 134f), Offset(x(47f), 184f), Offset(x(47f), 232f)))
    }
}

private fun DrawScope.musculos(zona: Zona, base: Color, activo: Color, espalda: Path) {
    fun color(z: Zona) = if (z == zona) activo else Color.White.copy(alpha = 0.18f)
    fun ovalo(z: Zona, x: Float, y: Float, ancho: Float, alto: Float) =
        drawOval(color(z), Offset(x - ancho, y - alto), Size(ancho * 2, alto * 2))

    // La espalda se ve desde atrás: tapa el pecho y el abdomen.
    if (zona == Zona.ESPALDA) {
        drawPath(espalda, activo)
        drawLine(base, Offset(60f, 52f), Offset(60f, 126f), 3f)
    } else {
        listOf(78f, 91f, 104f).forEach { y ->
            listOf(51f, 61f).forEach { x ->
                drawRoundRect(color(Zona.ABDOMEN), Offset(x, y), Size(8f, 10f), CornerRadius(3f))
            }
        }
    }
    enLosDosLados { x ->
        if (zona != Zona.ESPALDA) ovalo(Zona.PECHO, x(50f), 62f, 10f, 8f)
        ovalo(Zona.HOMBROS, x(34f), 54f, 8f, 8f)
        ovalo(Zona.BRAZOS, x(28f), 82f, 6f, 12f)
        ovalo(Zona.PIERNAS, x(49f), 158f, 8f, 23f)
        ovalo(Zona.PIERNAS, x(47f), 206f, 6f, 14f)
    }
}

private inline fun enLosDosLados(dibujar: (x: (Float) -> Float) -> Unit) {
    dibujar { it }
    dibujar { ANCHO - it }
}

private fun DrawScope.linea(color: Color, grosor: Float, puntos: List<Offset>) =
    puntos.zipWithNext { a, b -> drawLine(color, a, b, grosor, StrokeCap.Round) }
