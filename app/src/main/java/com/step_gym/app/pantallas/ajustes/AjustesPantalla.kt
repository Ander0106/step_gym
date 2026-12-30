package com.step_gym.app.pantallas.ajustes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.step_gym.app.R
import com.step_gym.app.core.LocalUnidad
import com.step_gym.app.core.diseno.Bloque
import com.step_gym.app.core.diseno.ColorAviso
import com.step_gym.app.core.diseno.FilaBloque
import com.step_gym.app.core.diseno.FilaInterruptor
import com.step_gym.app.core.diseno.HojaOpciones
import com.step_gym.app.core.diseno.PantallaConBarra
import com.step_gym.app.core.privado.rememberIdentidad
import com.step_gym.app.pantallas.ajustes.AjustesViewModel
import com.step_gym.dominio.modelo.ModoApp
import com.step_gym.dominio.modelo.PlanElegido
import com.step_gym.dominio.modelo.UnidadPeso
import com.step_gym.dominio.reglas.Descanso

@Composable
fun AjustesPantalla(
    barra: @Composable () -> Unit,
    alAbrirPlan: () -> Unit,
    alAbrirColor: () -> Unit,
    alAbrirRecordatorio: () -> Unit,
    alAbrirDatos: () -> Unit,
    viewModel: AjustesViewModel = hiltViewModel(),
) {
    val bloquear by viewModel.bloquearFotos.collectAsStateWithLifecycle()
    val descanso by viewModel.descanso.collectAsStateWithLifecycle()
    val modo by viewModel.modo.collectAsStateWithLifecycle()
    val identidad = rememberIdentidad()
    var intento by rememberSaveable { mutableStateOf(false) }
    // Activado pero sin PIN ni huella en el teléfono no protege nada: se avisa.
    val sinBloqueo = (bloquear || intento) && !identidad.disponible()
    val plan by viewModel.plan.collectAsStateWithLifecycle()
    val recordatorio by viewModel.recordatorio.collectAsStateWithLifecycle()
    val color by viewModel.color.collectAsStateWithLifecycle()
    var abierta by rememberSaveable { mutableStateOf<Ajuste?>(null) }
    val modos = listOf(
        ModoApp.CLARO to stringResource(R.string.modo_claro),
        ModoApp.OSCURO to stringResource(R.string.modo_oscuro),
        ModoApp.SISTEMA to stringResource(R.string.modo_sistema),
    )
    val unidades = listOf(
        UnidadPeso.KG to stringResource(R.string.unidad_kilos),
        UnidadPeso.LB to stringResource(R.string.unidad_libras),
    )
    val descansos = Descanso.OPCIONES.map { it to stringResource(R.string.ajustes_descanso_segundos, it) }
    val unidad = LocalUnidad.current
    PantallaConBarra(barra) { margen ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(top = margen.calculateTopPadding())
                .verticalScroll(rememberScrollState())
                // El contenido pasa por detrás de la barra, pero lo último queda por encima.
                .padding(bottom = margen.calculateBottomPadding())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                stringResource(R.string.hoy_ajustes),
                Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Grupo(stringResource(R.string.ajustes_entrenamiento)) {
                val nivel = when (plan?.nivel) {
                    null -> null
                    PlanElegido.INTERMEDIO -> R.string.nivel_intermedio
                    PlanElegido.EN_PROGRESO -> R.string.nivel_progreso
                    else -> R.string.nivel_principiante
                }
                val valorPlan = nivel?.let { stringResource(R.string.ajustes_plan, stringResource(it), plan?.dias ?: 0) }
                Fila(stringResource(R.string.hoy_mi_plan), valorPlan, alAbrirPlan)
                Raya()
                Fila(stringResource(R.string.ajustes_descanso), descansos.valorDe(descanso)) { abierta = Ajuste.DESCANSO }
                Raya()
                Fila(stringResource(R.string.unidad_de_peso), unidades.valorDe(unidad)) { abierta = Ajuste.UNIDAD }
                Raya()
                val hora = recordatorio?.takeIf { it.activo }?.let { horaVisible(it.hora) }
                Fila(
                    stringResource(R.string.recordatorio_titulo),
                    hora ?: stringResource(R.string.ajustes_no),
                    alAbrirRecordatorio,
                )
            }
            Grupo(stringResource(R.string.ajustes_apariencia)) {
                Fila(stringResource(R.string.modo_titulo), modos.valorDe(modo)) { abierta = Ajuste.MODO }
                Raya()
                Fila(stringResource(R.string.color_de_la_app), color?.let { stringResource(it.nombre) }, alAbrirColor)
            }
            Grupo(stringResource(R.string.ajustes_privacidad)) {
                FilaInterruptor(
                    stringResource(R.string.ajustes_bloquear),
                    bloquear,
                    { activar ->
                        intento = activar
                        // Quitar el bloqueo también pide confirmar: si no, no protegería nada.
                        if (!activar || identidad.disponible()) identidad.confirmar { viewModel.bloquearFotos(activar) }
                    },
                )
                if (sinBloqueo) {
                    Text(
                        stringResource(R.string.ajustes_sin_bloqueo),
                        Modifier.padding(bottom = 12.dp).semantics { liveRegion = LiveRegionMode.Polite },
                        color = ColorAviso,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                Raya()
                Fila(stringResource(R.string.datos_titulo), null, alAbrirDatos)
            }
        }
    }
    val cerrar = { abierta = null }
    when (abierta) {
        null -> Unit
        Ajuste.DESCANSO -> HojaOpciones(
            stringResource(R.string.ajustes_descanso),
            stringResource(R.string.ajustes_descanso_texto),
            descansos,
            descanso,
            viewModel::elegirDescanso,
            cerrar,
        )
        Ajuste.UNIDAD ->
            HojaOpciones(stringResource(R.string.unidad_de_peso), null, unidades, unidad, viewModel::elegir, cerrar)
        Ajuste.MODO -> HojaOpciones(
            stringResource(R.string.modo_titulo),
            stringResource(R.string.modo_texto),
            modos,
            modo,
            viewModel::elegir,
            cerrar,
        )
    }
}

/** Los que se eligen en una hoja, sin salir de Ajustes. */
private enum class Ajuste { DESCANSO, UNIDAD, MODO }

@Composable
private fun Grupo(titulo: String, contenido: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            titulo,
            Modifier.padding(start = 2.dp).semantics { heading() },
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.bodyMedium,
        )
        Bloque(contenido)
    }
}

@Composable
private fun Fila(titulo: String, valor: String?, alTocar: () -> Unit) =
    FilaBloque(titulo, valor, Modifier.clickable(role = Role.Button, onClick = alTocar))

@Composable
private fun Raya() = HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

private fun <T> List<Pair<T, String>>.valorDe(elegida: T?) = find { it.first == elegida }?.second
