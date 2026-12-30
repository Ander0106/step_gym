package com.step_gym.app.pantallas.hoy

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.step_gym.app.R
import com.step_gym.app.core.diseno.Bloque
import com.step_gym.app.core.diseno.Iconos
import com.step_gym.app.core.diseno.letraGrande
import com.step_gym.app.core.textoFecha
import com.step_gym.app.pantallas.elegir.nombresDe
import com.step_gym.app.pantallas.resumen.LineasHechas
import com.step_gym.app.pantallas.resumen.textoCantidadSeries
import com.step_gym.app.pantallas.resumen.textoTotal
import java.time.LocalDate
import kotlinx.coroutines.launch

/** Una página por semana, hasta la de mañana. Se desliza, o con TalkBack desde las acciones de cada día. [elegido] null es hoy. */
@Composable
internal fun Semanas(semanas: List<List<DiaSemana>>, elegido: LocalDate?, alElegir: (LocalDate) -> Unit) {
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
    HorizontalPager(paginas) { pagina ->
        val acciones = listOf(
            stringResource(R.string.hoy_semana_anterior) to pagina - 1,
            stringResource(R.string.hoy_semana_siguiente) to pagina + 1,
        ).filter { (_, otra) -> otra in semanas.indices }
            .map { (nombre, otra) -> CustomAccessibilityAction(nombre) { ir(otra); true } }
        Row(Modifier.fillMaxWidth()) {
            semanas[pagina].forEachIndexed { i, dia ->
                val seleccionado = if (elegido == null) dia.esHoy else dia.fecha == elegido
                Dia(
                    dia,
                    INICIALES[i],
                    seleccionado,
                    dia.sePuedeVer(hoy),
                    acciones,
                    { alElegir(dia.fecha) },
                    Modifier.weight(1f),
                )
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
    acciones: List<CustomAccessibilityAction>,
    alElegir: () -> Unit,
    modifier: Modifier,
) {
    val fecha = textoFecha(dia.fecha)
    val leido = when {
        dia.entrenado && dia.esHoy -> stringResource(R.string.hoy_dia_actual_entrenado, fecha)
        dia.entrenado -> stringResource(R.string.hoy_dia_entrenado, fecha)
        dia.esHoy -> stringResource(R.string.hoy_dia_actual, fecha)
        dia.planificado -> stringResource(R.string.hoy_dia_planificado, fecha)
        dia.futuro && disponible -> stringResource(R.string.hoy_dia_manana, fecha)
        else -> fecha
    }
    CaraDia(
        dia,
        inicial,
        elegido,
        disponible,
        modifier,
        Modifier
            .selectable(elegido, enabled = disponible, onClick = alElegir)
            .semantics {
                contentDescription = leido
                customActions = acciones
            },
    )
}

/** La palabra "Hoy" dice qué día es, y la pastilla, cuál se está mirando. Lo que falta va apagado. */
@Composable
internal fun CaraDia(
    dia: DiaSemana,
    inicial: String,
    elegido: Boolean,
    disponible: Boolean,
    modifier: Modifier = Modifier,
    toque: Modifier = Modifier,
) {
    val esquema = MaterialTheme.colorScheme
    val (fondo, texto) = when {
        dia.entrenado -> esquema.tertiary to esquema.onTertiary
        dia.esHoy -> esquema.primary to esquema.onPrimary
        elegido || !dia.futuro || dia.planificado -> Color.Transparent to esquema.onSurface
        // Mañana se puede tocar para planificarlo: se ve un poco más que los siguientes.
        disponible -> Color.Transparent to esquema.onSurfaceVariant
        else -> Color.Transparent to esquema.onSurfaceVariant.copy(alpha = 0.5f)
    }
    val firme = !dia.futuro || dia.planificado
    Box(
        modifier
            .clip(PASTILLA)
            .background(if (elegido) esquema.primary.copy(alpha = 0.16f) else Color.Transparent)
            .then(toque)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier.clearAndSetSemantics {},
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                if (dia.esHoy) stringResource(R.string.barra_hoy) else inicial,
                color = when {
                    // Sobre la pastilla, los demás tonos se leen poco en modo claro.
                    elegido -> esquema.onSurface
                    dia.esHoy -> esquema.primary
                    disponible -> esquema.onSurfaceVariant
                    else -> texto
                },
                // Con letra grande la palabra no entraría en el ancho de un día.
                fontSize = if (dia.esHoy && letraGrande()) with(LocalDensity.current) { 18.dp.toSp() } else TextUnit.Unspecified,
                fontWeight = if (dia.esHoy) FontWeight.Bold else null,
                maxLines = 1,
                style = MaterialTheme.typography.labelLarge,
            )
            Box(
                Modifier
                    .size(38.dp)
                    .background(fondo, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                if (dia.entrenado) {
                    Icon(Iconos.Check, contentDescription = null, Modifier.size(20.dp), tint = texto)
                } else {
                    Text(
                        dia.fecha.dayOfMonth.toString(),
                        color = texto,
                        fontWeight = if (firme) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
        if (dia.planificado) {
            Box(Modifier.align(Alignment.BottomCenter).size(6.dp).background(esquema.primary, CircleShape))
        }
    }
}

private val PASTILLA = RoundedCornerShape(18.dp)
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
