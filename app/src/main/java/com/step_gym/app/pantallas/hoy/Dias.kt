package com.step_gym.app.pantallas.hoy

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.step_gym.app.R
import com.step_gym.app.core.diseno.Bloque
import com.step_gym.app.core.diseno.BotonIcono
import com.step_gym.app.core.diseno.Iconos
import com.step_gym.app.core.diseno.letraGrande
import com.step_gym.app.core.textoFecha
import com.step_gym.app.core.textoFechaCorta
import com.step_gym.app.pantallas.elegir.nombresDe
import com.step_gym.app.pantallas.resumen.LineasHechas
import com.step_gym.app.pantallas.resumen.textoCantidadSeries
import com.step_gym.app.pantallas.resumen.textoTotal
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
internal fun Hecho(entrenamiento: EntrenamientoHecho, titulo: String, conTotal: Boolean) {
    val lineas = entrenamiento.lineas
    val total = if (conTotal) textoTotal(lineas.size, entrenamiento.series, entrenamiento.minutos) else null
    LineasHechas(titulo, lineas, total)
}

/** Lo que se puede hacer cuando hoy ya está completo. */
@Composable
internal fun OpcionesAlTerminar(
    entrenamiento: EntrenamientoHecho,
    sigue: Sigue?,
    alVerResumen: () -> Unit,
    alPlanificar: () -> Unit,
) {
    val esquema = MaterialTheme.colorScheme
    Bloque {
        FilaAccion(
            Iconos.Check,
            esquema.tertiary,
            stringResource(R.string.hoy_series_en, textoCantidadSeries(entrenamiento.series), entrenamiento.minutos),
            stringResource(R.string.hoy_resumen),
            alVerResumen,
        )
        if (sigue != null) {
            HorizontalDivider(color = esquema.outlineVariant)
            val toca = sigue.grupos?.let { nombresDe(it) } ?: sigue.rutina
            FilaAccion(
                Iconos.Lapiz,
                esquema.primary,
                stringResource(R.string.hoy_manana_sigue, toca.replaceFirstChar { it.lowercase() }),
                stringResource(R.string.hoy_planificar),
                alPlanificar,
            )
        }
    }
}

@Composable
private fun FilaAccion(icono: ImageVector, tinte: Color, texto: String, accion: String, alTocar: () -> Unit) {
    val suave = MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = alTocar)
            .heightIn(min = 52.dp)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(icono, contentDescription = null, Modifier.size(20.dp), tint = tinte)
        // Con letra grande la acción va debajo.
        if (letraGrande()) {
            Column(Modifier.weight(1f)) {
                Text(texto)
                Text(accion, color = suave)
            }
        } else {
            Text(texto, Modifier.weight(1f))
            Text(accion, color = suave, style = MaterialTheme.typography.bodyMedium)
        }
        Icon(Iconos.Siguiente, contentDescription = null, Modifier.size(18.dp), tint = suave)
    }
}
