package com.step_gym.app.core.diseno.figura

import android.provider.Settings
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.step_gym.app.core.diseno.LocalRopa
import com.step_gym.dominio.modelo.Musculo

private val LIENZO = Rect(46f, -2f, 252f, 184f)
private val LIENZO_CELEBRACION = Rect(70f, 0f, 230f, 192f)
internal val PIELES = listOf(Color(0xFFC98A62), Color(0xFF8D5A3C), Color(0xFFE6B08C))
internal val CABELLOS = listOf(Color(0xFF2A1A14), Color(0xFF1B1210), Color(0xFF5B3320))

/** El esfuerzo dura uno y la vuelta dos, como piden los pasos: "vuelve despacio". */
private const val ESFUERZO = 1_000
private const val VUELTA = 2_000
private const val PAUSA = 400
private val SUAVE = CubicBezierEasing(0.4f, 0f, 0.4f, 1f)

/**
 * Persona haciendo el ejercicio. Con [animada] recorre el movimiento completo; si no, queda en su pose principal.
 * [musculo] se pinta sobre el cuerpo. Es decorativo: el músculo siempre se dice también con texto.
 */
@Composable
fun FiguraEjercicio(
    ejercicioId: String,
    modifier: Modifier = Modifier,
    animada: Boolean = false,
    musculo: Musculo? = null,
) {
    val dibujo = DIBUJOS[ejercicioId] ?: return
    val colores = colores(DIBUJOS.keys.indexOf(ejercicioId))
    val equipo = remember(dibujo) { PathParser().parsePathString(dibujo.equipo).toPath() }
    val avance = if (animada && dibujo.poses.size > 1 && movimientoPermitido()) {
        key(ejercicioId) { recorrido(dibujo.bajaPrimero) }
    } else {
        null
    }
    Canvas(modifier) {
        // Se lee al dibujar: así cada cuadro no vuelve a componer la pantalla.
        val t = avance?.value ?: dibujo.principal.toFloat()
        val detalle = size.minDimension > 90.dp.toPx()
        enLienzo(LIENZO) {
            drawPath(equipo, colores.maquina, style = Stroke(8f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            atleta(dibujo, t, colores, musculo, detalle)
        }
    }
}

@Composable
fun FiguraCelebrando(modifier: Modifier = Modifier) {
    val colores = colores(0)
    Canvas(modifier) {
        enLienzo(LIENZO_CELEBRACION) { atleta(CELEBRACION, 0f, colores, musculo = null, detalle = true) }
    }
}

@Composable
private fun recorrido(bajaPrimero: Boolean): State<Float> {
    val ida = if (bajaPrimero) VUELTA else ESFUERZO
    val total = ESFUERZO + VUELTA + 2 * PAUSA
    return rememberInfiniteTransition(label = "ejercicio").animateFloat(
        initialValue = 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = total
                0f at 0 using SUAVE
                1f at ida using LinearEasing
                1f at ida + PAUSA using SUAVE
                0f at total - PAUSA using LinearEasing
            },
        ),
        label = "recorrido",
    )
}

@Composable
private fun colores(indice: Int): Colores {
    val i = indice.coerceAtLeast(0) % PIELES.size
    val esquema = MaterialTheme.colorScheme
    return Colores(PIELES[i], CABELLOS[i], LocalRopa.current, esquema.onSurface, esquema.outline)
}

/** Respeta "Quitar animaciones" de los ajustes de accesibilidad. */
@Composable
private fun movimientoPermitido(): Boolean {
    val contexto = LocalContext.current
    return remember {
        Settings.Global.getFloat(contexto.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f
    }
}

private fun DrawScope.enLienzo(lienzo: Rect, dibujar: DrawScope.() -> Unit) {
    val escala = minOf(size.width / lienzo.width, size.height / lienzo.height)
    val x = (size.width - lienzo.width * escala) / 2 - lienzo.left * escala
    val y = (size.height - lienzo.height * escala) / 2 - lienzo.top * escala
    translate(x, y) { scale(escala, Offset.Zero) { dibujar() } }
}
