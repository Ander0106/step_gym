package com.step_gym.app.core.diseno.figura

import android.provider.Settings
import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalContext
import com.step_gym.app.core.diseno.LocalRopa
import com.step_gym.app.core.diseno.Ropa
import kotlinx.coroutines.delay

private val LIENZO = Rect(35f, -2f, 297f, 190f)
private val LIENZO_CELEBRACION = Rect(70f, 0f, 230f, 192f)
private val PIELES = listOf(Color(0xFFC98A62), Color(0xFF8D5A3C), Color(0xFFE6B08C))
private val CABELLOS = listOf(Color(0xFF2A1A14), Color(0xFF1B1210), Color(0xFF5B3320))
private val CABELLO: Path = PathParser().parsePathString("M10 -9A14 14 0 1 0 -9 10Q-7 -3 10 -9Z").toPath()

private val BOCA_ABAJO = setOf("plancha", "curl_femoral_acostado", "perro_pajaro", "flexiones_rodillas")
private val ACOSTADAS = BOCA_ABAJO + setOf(
    "bicho_muerto", "press_mancuernas_suelo", "puente_gluteos", "encogimiento_abdominal", "plancha_lateral",
)

/** Se sostienen: no hay movimiento que mostrar. */
private val QUIETAS = setOf("plancha", "plancha_lateral")

private class Colores(val piel: Color, val cabello: Color, val ropa: Ropa, val claro: Color, val maquina: Color)

/** Persona haciendo el ejercicio. Con [animada], alterna el inicio y el final del movimiento. */
@Composable
fun FiguraEjercicio(ejercicioId: String, modifier: Modifier = Modifier, animada: Boolean = false) {
    val dibujo = DIBUJOS[ejercicioId] ?: return
    val colores = colores(DIBUJOS.keys.indexOf(ejercicioId))
    val equipo = remember(dibujo) { PathParser().parsePathString(dibujo.equipo).toPath() }
    val acostada = ejercicioId in ACOSTADAS
    val bocaAbajo = ejercicioId in BOCA_ABAJO
    val alterna = animada && ejercicioId !in QUIETAS && movimientoPermitido()
    var activa by remember(ejercicioId) { mutableStateOf(0) }
    if (alterna) {
        LaunchedEffect(ejercicioId) {
            while (true) {
                delay(1_300)
                activa = 1 - activa
            }
        }
    }
    Canvas(modifier) {
        enLienzo(LIENZO) {
            drawPath(equipo, colores.maquina, style = Stroke(8f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            if (alterna) {
                tenue { persona(dibujo.poses[1 - activa], colores, acostada, bocaAbajo) }
                persona(dibujo.poses[activa], colores, acostada, bocaAbajo)
            } else {
                persona(dibujo.poses[dibujo.principal], colores, acostada, bocaAbajo)
            }
        }
    }
}

@Composable
fun FiguraCelebrando(modifier: Modifier = Modifier) {
    val colores = colores(0)
    Canvas(modifier) {
        enLienzo(LIENZO_CELEBRACION) { persona(CELEBRACION, colores, acostada = false, bocaAbajo = false) }
    }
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

private fun DrawScope.tenue(dibujar: DrawScope.() -> Unit) {
    val lienzo = drawContext.canvas
    lienzo.saveLayer(LIENZO.inflate(20f), Paint().apply { alpha = 0.16f })
    dibujar()
    lienzo.restore()
}

private fun DrawScope.persona(pose: Pose, c: Colores, acostada: Boolean, bocaAbajo: Boolean) {
    pose.otraPierna?.let { pierna(it, c, bocaAbajo) }
    pose.otroBrazo?.let { brazo(it, c) }
    val cabeza = pose.cabeza
    linea(listOf(pose.torso[1], cabeza), 9f, c.piel)
    val puntaCabello = cabeza + Offset(-17f, if (acostada) 6f else 13f)
    linea(listOf(cabeza + Offset(-9f, -6f), cabeza + Offset(-18f, 3f), puntaCabello), 7f, c.cabello)
    pierna(pose.pierna, c, bocaAbajo)
    linea(pose.torso, 21f, c.ropa.camiseta)
    pose.accesorio?.let { accesorio(it, c.claro) }
    brazo(pose.brazo, c)
    drawCircle(c.piel, 13f, cabeza)
    translate(cabeza.x, cabeza.y) { drawPath(CABELLO, c.cabello) }
}

private fun DrawScope.pierna(p: List<Offset>, c: Colores, bocaAbajo: Boolean) {
    val (cadera, rodilla, tobillo) = p
    val punta = p.getOrNull(3) ?: run {
        val espinilla = tobillo - rodilla
        val sentido = if (bocaAbajo) -15f else 15f
        tobillo + Offset(espinilla.y, -espinilla.x) / espinilla.getDistance() * sentido
    }
    linea(listOf(cadera, rodilla, tobillo), 13f, c.piel)
    linea(listOf(cadera, entre(cadera, rodilla, 0.72f)), 18f, c.ropa.short)
    linea(listOf(tobillo, punta), 11f, c.claro)
}

private fun DrawScope.brazo(p: List<Offset>, c: Colores) {
    linea(p, 9f, c.piel)
    linea(listOf(p[0], entre(p[0], p[1], 0.55f)), 12f, c.ropa.camiseta)
}

private fun DrawScope.accesorio(a: Accesorio, color: Color) {
    when (a) {
        is Plataforma -> drawLine(color, Offset(a.x, 58f), Offset(a.x, 142f), 9f)
        is Rodillo -> drawCircle(color, 9f, Offset(a.x, a.y))
        is Cable -> {
            drawLine(color, Offset(a.poleaX, a.poleaY), Offset(a.x, a.y), 2.5f)
            drawCircle(color, 7f, Offset(a.x, a.y))
        }
        is Mancuerna -> {
            val centro = Offset(a.x, a.y)
            val largo = if (a.vertical) Offset(0f, 1f) else Offset(1f, 0f)
            val ancho = Offset(largo.y, largo.x)
            drawLine(color, centro - largo * 13f, centro + largo * 13f, 5f)
            listOf(-12f, 12f).forEach {
                drawLine(color, centro + largo * it - ancho * 8f, centro + largo * it + ancho * 8f, 8f)
            }
        }
        is Varios -> a.partes.forEach { accesorio(it, color) }
    }
}

private fun DrawScope.linea(p: List<Offset>, ancho: Float, color: Color) {
    val camino = Path().apply {
        moveTo(p[0].x, p[0].y)
        p.drop(1).forEach { lineTo(it.x, it.y) }
    }
    drawPath(camino, color, style = Stroke(ancho, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun entre(a: Offset, b: Offset, parte: Float) = a + (b - a) * parte
