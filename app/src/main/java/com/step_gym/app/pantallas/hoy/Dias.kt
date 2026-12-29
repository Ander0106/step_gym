package com.step_gym.app.pantallas.hoy

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.step_gym.app.R
import com.step_gym.app.core.diseno.BotonIcono
import com.step_gym.app.core.diseno.Iconos
import com.step_gym.app.core.diseno.Tarjeta
import com.step_gym.app.core.diseno.Titulo
import com.step_gym.app.core.textoFecha
import com.step_gym.app.core.textoFechaCorta
import com.step_gym.app.pantallas.elegir.nombresDe
import com.step_gym.app.pantallas.resumen.LineaHecha
import java.time.LocalDate
import kotlinx.coroutines.launch

/** Una página por semana, hasta la de mañana. Se desliza, o se mueve con las flechas. [elegido] null es hoy. */
@Composable
internal fun Semanas(semanas: List<List<DiaSemana>>, elegido: LocalDate?, alElegir: (LocalDate) -> Unit) {
    val ultima = semanas.lastIndex
    val actual = semanas.indexOfFirst { semana -> semana.any { it.esHoy } }.coerceAtLeast(0)
    val hoy = semanas[actual].first { it.esHoy }.fecha
    val paginas = rememberPagerState(actual) { semanas.size }
    val alcance = rememberCoroutineScope()
    // Siempre se ve la semana del día elegido. Mañana puede ser de la siguiente.
    LaunchedEffect(elegido, actual) {
        val pagina = semanas.indexOfFirst { semana -> semana.any { it.fecha == (elegido ?: hoy) } }
        if (pagina >= 0) paginas.animateScrollToPage(pagina)
    }
    fun ir(pagina: Int) {
        alcance.launch { paginas.animateScrollToPage(pagina) }
    }
    Column {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            val color = MaterialTheme.colorScheme.onSurfaceVariant
            val pagina = paginas.targetPage.coerceIn(0, ultima)
            if (pagina > 0) {
                BotonIcono(Iconos.Anterior, stringResource(R.string.hoy_semana_anterior), color) { ir(pagina - 1) }
            } else {
                Spacer(Modifier.size(48.dp))
            }
            Text(
                if (pagina == actual) {
                    stringResource(R.string.hoy_esta_semana)
                } else {
                    val dias = semanas[pagina]
                    stringResource(
                        R.string.hoy_semana_de,
                        textoFechaCorta(dias.first().fecha),
                        textoFechaCorta(dias.last().fecha),
                    )
                },
                Modifier.weight(1f),
                color = color,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium,
            )
            if (pagina < ultima) {
                BotonIcono(Iconos.Siguiente, stringResource(R.string.hoy_semana_siguiente), color) { ir(pagina + 1) }
            } else {
                Spacer(Modifier.size(48.dp))
            }
        }
        HorizontalPager(paginas) { pagina ->
            Row(Modifier.fillMaxWidth()) {
                semanas[pagina].forEachIndexed { i, dia ->
                    val seleccionado = if (elegido == null) dia.esHoy else dia.fecha == elegido
                    Dia(dia, INICIALES[i], seleccionado, dia.sePuedeVer(hoy), { alElegir(dia.fecha) }, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun Dia(
    dia: DiaSemana,
    inicial: String,
    elegido: Boolean,
    disponible: Boolean,
    alElegir: () -> Unit,
    modifier: Modifier,
) {
    val esquema = MaterialTheme.colorScheme
    val fecha = textoFecha(dia.fecha)
    val leido = when {
        dia.entrenado -> stringResource(R.string.hoy_dia_entrenado, fecha)
        dia.esHoy -> stringResource(R.string.hoy_dia_actual, fecha)
        dia.futuro && disponible -> stringResource(R.string.hoy_dia_manana, fecha)
        else -> fecha
    }
    val (fondo, texto) = when {
        dia.entrenado -> esquema.tertiary to esquema.onTertiary
        dia.esHoy -> esquema.primary to esquema.onPrimary
        !disponible -> Color.Transparent to esquema.onSurfaceVariant
        else -> Color.Transparent to esquema.onSurface
    }
    Box(
        modifier
            .clip(MaterialTheme.shapes.medium)
            .selectable(elegido, enabled = disponible, onClick = alElegir)
            .semantics { contentDescription = leido }
            .padding(vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier.clearAndSetSemantics {},
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(inicial, style = MaterialTheme.typography.labelLarge)
            Box(
                Modifier
                    .size(46.dp)
                    .border(2.dp, if (elegido) esquema.onSurface else Color.Transparent, CircleShape)
                    .padding(4.dp)
                    .background(fondo, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                if (dia.entrenado) {
                    Icon(Iconos.Check, contentDescription = null, Modifier.size(20.dp), tint = texto)
                } else {
                    Text(
                        dia.fecha.dayOfMonth.toString(),
                        color = texto,
                        maxLines = 1,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

private val INICIALES = listOf("L", "M", "M", "J", "V", "S", "D")

/** Lo que se hizo en un entrenamiento terminado. */
@Composable
internal fun Hecho(entrenamiento: EntrenamientoHecho) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        val ejercicios = entrenamiento.lineas.size
        Column {
            Titulo(nombresDe(entrenamiento.grupos))
            Text(
                stringResource(
                    R.string.hoy_dia_total,
                    "$ejercicios ${pluralStringResource(R.plurals.resumen_ejercicios, ejercicios)}",
                    "${entrenamiento.series} ${pluralStringResource(R.plurals.resumen_series, entrenamiento.series)}",
                    entrenamiento.minutos,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        entrenamiento.lineas.forEach { LineaHecha(it) }
    }
}

@Composable
internal fun DiaSinEntrenar() {
    Tarjeta { Text(stringResource(R.string.hoy_dia_vacio)) }
}
