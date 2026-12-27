package com.step_gym.app.core.diseno

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/** Una barra por valor, desde cero. La última es la más reciente. */
@Composable
fun GraficoBarras(valores: List<Int>, leido: String, modifier: Modifier = Modifier) {
    val esquema = MaterialTheme.colorScheme
    Canvas(modifier.semantics { contentDescription = leido }) {
        val mayor = valores.max().coerceAtLeast(1)
        val paso = size.width / valores.size
        val ancho = minOf(paso * 0.62f, 40.dp.toPx())
        valores.forEachIndexed { i, valor ->
            val alto = (size.height * valor / mayor).coerceAtLeast(4.dp.toPx())
            drawRoundRect(
                color = if (i == valores.lastIndex) esquema.tertiary else esquema.outline.copy(alpha = 0.55f),
                topLeft = Offset(paso * i + (paso - ancho) / 2, size.height - alto),
                size = Size(ancho, alto),
                cornerRadius = CornerRadius(6.dp.toPx()),
            )
        }
    }
}

/** Une los puntos [x] (días) e [y]. La escala va del menor al mayor, no desde cero. */
@Composable
fun GraficoLinea(puntos: List<Pair<Long, Int>>, leido: String, modifier: Modifier = Modifier) {
    val esquema = MaterialTheme.colorScheme
    Canvas(modifier.semantics { contentDescription = leido }) {
        val margen = 8.dp.toPx()
        val (desde, hasta) = puntos.first().first to puntos.last().first
        val menor = puntos.minOf { it.second }
        val mayor = puntos.maxOf { it.second }
        val lugares = puntos.map { (x, y) ->
            Offset(
                x = if (hasta == desde) size.width / 2
                else margen + (size.width - margen * 2) * (x - desde) / (hasta - desde),
                y = if (mayor == menor) size.height / 2
                else margen + (size.height - margen * 2) * (mayor - y) / (mayor - menor),
            )
        }
        val camino = Path().apply {
            lugares.forEachIndexed { i, p -> if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y) }
        }
        drawPath(
            camino,
            esquema.primary,
            style = Stroke(3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
        drawCircle(esquema.primary, 6.dp.toPx(), lugares.last())
    }
}
