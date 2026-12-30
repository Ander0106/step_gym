package com.step_gym.app.pantallas.resumen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.step_gym.app.R
import com.step_gym.app.core.LocalUnidad
import com.step_gym.app.core.diseno.Bloque
import com.step_gym.app.core.diseno.figura.FiguraEjercicio
import com.step_gym.app.core.diseno.letraGrande
import com.step_gym.app.core.textoPeso
import com.step_gym.app.core.textoSeries
import com.step_gym.app.pantallas.resumen.LineaResumen
import com.step_gym.app.pantallas.resumen.mejoro
import com.step_gym.app.pantallas.resumen.textoComparacion
import com.step_gym.dominio.reglas.Comparacion

/** Ejercicios hechos, un renglón cada uno. Lo usan el resumen y los días pasados de Hoy. */
@Composable
internal fun LineasHechas(titulo: String, lineas: List<LineaResumen>, detalle: String? = null) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Column {
            Text(
                titulo,
                Modifier.semantics { heading() },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            detalle?.let {
                Text(
                    it,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        Bloque {
            lineas.forEachIndexed { i, linea ->
                if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                LineaCompacta(linea)
            }
        }
    }
}

/** "7 ejercicios, 12 series y 38 min" */
@Composable
internal fun textoTotal(ejercicios: Int, series: Int, minutos: Long) = stringResource(
    R.string.hoy_dia_total,
    "$ejercicios ${pluralStringResource(R.plurals.resumen_ejercicios, ejercicios)}",
    textoCantidadSeries(series),
    minutos,
)

@Composable
internal fun textoCantidadSeries(series: Int) = "$series ${pluralStringResource(R.plurals.resumen_series, series)}"

/** El peso va a la derecha. Si cambió entre series, o con letra grande, todo va debajo del nombre. */
@Composable
private fun LineaCompacta(linea: LineaResumen) {
    val esquema = MaterialTheme.colorScheme
    val medicion = linea.ejercicio.medicion
    val completo = textoSeries(linea.series, medicion)
    val columna = columnaDe(linea).takeUnless { letraGrande() }
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .padding(vertical = 7.dp)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.size(42.dp).clip(CircleShape).background(esquema.background)) {
            FiguraEjercicio(linea.ejercicio.id, Modifier.fillMaxSize().padding(5.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(linea.ejercicio.nombre)
            textoComparacion(linea.comparacion, linea.ejercicio.esTiempo)?.let {
                Text(
                    it,
                    color = if (linea.comparacion.mejoro) esquema.tertiary else esquema.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            if (columna == null) {
                Text(completo, color = esquema.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            }
        }
        if (columna != null) {
            Column(
                Modifier.widthIn(max = 110.dp).clearAndSetSemantics { contentDescription = completo },
                horizontalAlignment = Alignment.End,
            ) {
                Text(columna.first, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.End)
                Text(
                    columna.second,
                    color = esquema.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.End,
                )
            }
        }
    }
}

/** "10 kg" y "8, 8", o "12, 12" y "repeticiones". Null si el peso cambió entre series. */
@Composable
private fun columnaDe(linea: LineaResumen): Pair<String, String>? {
    val unidad = LocalUnidad.current
    val valores = linea.series.joinToString { it.valor.toString() }
    val pesos = linea.series.map { it.peso?.en(unidad) }.distinct()
    val peso = linea.series.firstOrNull()?.peso
    return when {
        linea.ejercicio.esTiempo -> valores to stringResource(R.string.entreno_segundos)
        pesos.size > 1 -> null
        peso != null -> textoPeso(peso) to valores
        else -> valores to stringResource(R.string.entreno_repeticiones)
    }
}

/** Null si no hubo cambio: no hace falta decirlo en cada renglón. */
@Composable
private fun textoComparacion(c: Comparacion, esTiempo: Boolean): String? = when (c) {
    Comparacion.PrimeraVez, Comparacion.Igual -> null
    is Comparacion.CambioPeso ->
        stringResource(if (c.subio) R.string.resumen_subio else R.string.resumen_bajo, textoPeso(c.diferencia))
    is Comparacion.CambioValor -> pluralStringResource(
        when {
            esTiempo && c.subio -> R.plurals.resumen_mas_segundos
            esTiempo -> R.plurals.resumen_menos_segundos
            c.subio -> R.plurals.resumen_mas_repeticiones
            else -> R.plurals.resumen_menos_repeticiones
        },
        c.diferencia,
        c.diferencia,
    )
}
