package com.step_gym.app.core.diseno.figura

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import com.step_gym.app.core.diseno.LocalRopa
import com.step_gym.dominio.modelo.Grupo

/** Los trazos están en un cuadrado de 100. Los que son de un solo lado se repiten en espejo. */
private const val LADO = 100f

private val TRONCO = trazo(
    "M40 -2H60V12Q62 19 78 22Q97 26 99 50V102H83L81 60L77 102H23L19 60L17 102H1V50Q3 26 22 22Q38 19 40 12Z",
)
private val CINTURA = trazo("M12 -2H88Q80 30 83 60Q86 80 90 102H10Q14 80 17 60Q20 30 12 -2Z")
private val NUCA = trazo("M40 -2H60V6Q50 12 40 6Z")
private val PECTORAL = trazo("M48.5 33Q34 27 23 35Q18 49 26 59Q39 66 48.5 58Z")
private val VIENTRE = trazo("M48.5 66H34Q32 80 35 84H48.5Z")
private val DELTOIDES = trazo("M24 22Q3 25 2 50Q9 58 18 51Q18 37 30 27Z")
private val DORSAL = trazo("M48.5 32L31 25Q20 33 20 48Q25 74 48.5 90Z")
private val BICEPS = trazo("M10 62Q30 34 54 60Q50 72 30 73Q14 73 10 62Z")
private val TRICEPS = trazo("M4 74Q32 70 62 75Q64 89 48 92Q24 98 4 92Z")
private val MUSLO_AFUERA = trazo("M31 18Q17 26 20 48Q23 62 30 62Q34 40 31 18Z")
private val MUSLO_ADENTRO = trazo("M35 18Q49 28 46 50Q44 62 37 62Q34 40 35 18Z")
private val RODILLA = trazo("M24 72Q34 66 45 72Q46 80 35 82Q24 80 24 72Z")
private val SHORT_ARRIBA = trazo("M12 -2H88V20Q70 27 51 20H49Q30 27 12 20Z")
private val SHORT_ABAJO = trazo("M13 78Q50 88 87 78L92 102H8Z")

/** De cerca, la parte del cuerpo con el músculo pintado. Es decorativa: el nombre siempre va al lado. */
@Composable
fun FiguraMusculo(grupo: Grupo, modifier: Modifier = Modifier) {
    val ropa = LocalRopa.current.camiseta
    Canvas(modifier) {
        val escala = minOf(size.width, size.height) / LADO
        withTransform({
            translate((size.width - LADO * escala) / 2, (size.height - LADO * escala) / 2)
            scale(escala, escala, Offset.Zero)
        }) {
            when (grupo) {
                Grupo.PECHO -> {
                    drawPath(TRONCO, PIEL)
                    enEspejo(VIENTRE, RELIEVE)
                    enEspejo(PECTORAL, ACTIVO)
                }
                Grupo.HOMBROS -> {
                    drawPath(TRONCO, PIEL)
                    enEspejo(PECTORAL, RELIEVE)
                    enEspejo(DELTOIDES, ACTIVO)
                }
                Grupo.ESPALDA -> {
                    drawPath(TRONCO, PIEL)
                    enEspejo(DORSAL, ACTIVO)
                    drawPath(NUCA, CABELLO)
                }
                Grupo.ABDOMEN -> abdomen(ropa)
                Grupo.BICEPS -> {
                    brazoFlexionado()
                    drawPath(BICEPS, ACTIVO)
                }
                // Un poco más arriba: el músculo queda en el borde de abajo del brazo.
                Grupo.TRICEPS -> translate(top = -12f) {
                    brazoFlexionado()
                    drawPath(TRICEPS, ACTIVO)
                }
                Grupo.PIERNAS -> piernas(ropa)
            }
        }
    }
}

private fun DrawScope.abdomen(ropa: Color) {
    drawPath(CINTURA, PIEL)
    listOf(8f, 30f, 52f).forEach { y ->
        listOf(29f, 51.5f).forEach { x ->
            drawRoundRect(ACTIVO, Offset(x, y), Size(19.5f, 19f), CornerRadius(6f))
        }
    }
    drawPath(SHORT_ABAJO, ropa)
}

private fun DrawScope.brazoFlexionado() {
    linea(Offset(-6f, 76f), Offset(70f, 76f), 32f)
    linea(Offset(72f, 74f), Offset(62f, 28f), 21f)
    drawCircle(PIEL, 13f, Offset(60f, 20f))
}

private fun DrawScope.piernas(ropa: Color) {
    listOf(listOf(32f, 34f, 35f), listOf(68f, 66f, 65f)).forEach { (arriba, medio, abajo) ->
        linea(Offset(arriba, 10f), Offset(medio, 58f), 30f)
        linea(Offset(medio, 58f), Offset(abajo, 110f), 30f)
    }
    enEspejo(MUSLO_AFUERA, ACTIVO)
    enEspejo(MUSLO_ADENTRO, ACTIVO)
    enEspejo(RODILLA, RELIEVE)
    drawPath(SHORT_ARRIBA, ropa)
}

private fun DrawScope.linea(desde: Offset, hasta: Offset, grosor: Float) =
    drawLine(PIEL, desde, hasta, grosor, StrokeCap.Round)

private fun DrawScope.enEspejo(trazo: Path, color: Color) {
    drawPath(trazo, color)
    scale(-1f, 1f, Offset(LADO / 2, 0f)) { drawPath(trazo, color) }
}

/** Un tono en el que el naranja se distingue bien. */
private val PIEL = PIELES[1]
private val CABELLO = CABELLOS[1]
private val RELIEVE = lerp(PIEL, Color.Black, 0.18f)
