package com.step_gym.app.pantallas.plan

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.step_gym.app.R
import com.step_gym.app.core.diseno.Bloque
import com.step_gym.app.core.diseno.BotonPrincipal
import com.step_gym.app.core.diseno.Cabecera
import com.step_gym.app.core.diseno.FilaBloque
import com.step_gym.app.core.diseno.Segmentos
import com.step_gym.app.core.diseno.figura.FiguraMusculo
import com.step_gym.app.pantallas.elegir.nombresDe
import com.step_gym.dominio.modelo.ModoPlan
import com.step_gym.dominio.modelo.Objetivo
import com.step_gym.dominio.modelo.PlanElegido

@Composable
fun PlanPantalla(
    alVolver: () -> Unit,
    alArmarDia: (rutinaId: String) -> Unit,
    viewModel: PlanViewModel = hiltViewModel(),
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    estado?.let {
        PlanContenido(
            estado = it,
            boton = if (it.cambio) stringResource(R.string.plan_guardar) else null,
            alConfirmar = { viewModel.guardar(alVolver) },
            alArmarDia = alArmarDia,
            viewModel = viewModel,
            cabecera = { Cabecera(stringResource(R.string.hoy_mi_plan), alVolver) },
        )
    }
}

/** Lo comparten "Mi plan" y el último paso de la bienvenida. [boton] null: no hay nada que confirmar. */
@Composable
internal fun PlanContenido(
    estado: PlanEstado,
    boton: String?,
    alConfirmar: () -> Unit,
    alArmarDia: (rutinaId: String) -> Unit,
    viewModel: PlanViewModel,
    cabecera: @Composable () -> Unit,
    bienvenida: Boolean = false,
) {
    val suave = MaterialTheme.colorScheme.onSurfaceVariant
    val elegido = estado.elegido
    Scaffold(
        topBar = cabecera,
        bottomBar = {
            if (boton != null) {
                BotonPrincipal(
                    boton,
                    alConfirmar,
                    Modifier.navigationBarsPadding().padding(horizontal = 18.dp, vertical = 10.dp),
                )
            }
        },
    ) { margen ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(margen)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            if (bienvenida) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        stringResource(elegido.titulo),
                        Modifier.semantics { heading() },
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(stringResource(elegido.objetivo.consejo), color = suave)
                }
            }
            Seccion(stringResource(R.string.plan_nivel)) {
                Segmentos(
                    listOf(
                        PlanElegido.PRINCIPIANTE to stringResource(R.string.nivel_principiante),
                        PlanElegido.EN_PROGRESO to stringResource(R.string.nivel_progreso),
                        PlanElegido.INTERMEDIO to stringResource(R.string.nivel_intermedio),
                    ),
                    elegido.nivel,
                    viewModel::elegirNivel,
                )
                Text(stringResource(elegido.textoNivel), color = suave, style = MaterialTheme.typography.bodyMedium)
            }
            Seccion(stringResource(R.string.plan_modo)) {
                Segmentos(
                    PlanElegido.modos(elegido.nivel).map { it to stringResource(it.nombre) },
                    elegido.modo,
                    viewModel::elegir,
                )
            }
            Seccion(stringResource(R.string.plan_dias)) {
                Segmentos(PlanElegido.dias(elegido.nivel).map { it to it.toString() }, elegido.dias, viewModel::elegir)
            }
            val libre = elegido.modo == ModoPlan.LIBRE
            Seccion(stringResource(if (libre) R.string.libre_tus_dias else R.string.plan_lo_que_viene)) {
                Bloque {
                    estado.dias.forEachIndexed { i, dia ->
                        if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Dia(dia, alArmarDia)
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                val letra = MaterialTheme.typography.bodyMedium
                if (bienvenida) Text(stringResource(R.string.plan_se_puede_cambiar), color = suave, style = letra)
                Text(stringResource(R.string.plan_sin_revisar), color = suave, style = letra)
            }
        }
    }
}

@Composable
private fun Seccion(titulo: String, contenido: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            titulo,
            Modifier.semantics { heading() },
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.titleMedium,
        )
        contenido()
    }
}

/** Los días libres se tocan para armarlos. */
@Composable
private fun Dia(dia: DiaPlan, alArmar: (rutinaId: String) -> Unit) {
    val cantidad = "${dia.ejercicios} ${pluralStringResource(R.plurals.resumen_ejercicios, dia.ejercicios)}"
    val dibujo: @Composable () -> Unit = {
        val hueco = Modifier.size(44.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant)
        val grupo = dia.grupos.firstOrNull()
        if (grupo == null) Box(hueco) else FiguraMusculo(grupo, hueco)
    }
    if (dia.libre == null) {
        FilaBloque(dia.rutina, valor = null, detalle = cantidad, giro = null, inicio = dibujo)
        return
    }
    val vacio = dia.ejercicios == 0
    FilaBloque(
        dia.rutina,
        stringResource(if (vacio) R.string.libre_boton_armar else R.string.libre_boton_editar),
        Modifier.clickable(role = Role.Button) { alArmar(dia.libre) },
        detalle = if (vacio) {
            stringResource(R.string.libre_vacio)
        } else {
            stringResource(R.string.unir, nombresDe(dia.grupos), cantidad)
        },
        inicio = dibujo,
    )
}

private val PlanElegido.titulo: Int
    get() = when (nivel) {
        PlanElegido.INTERMEDIO -> R.string.plan_titulo_intermedio
        PlanElegido.EN_PROGRESO -> R.string.plan_titulo_progreso
        else -> R.string.plan_titulo
    }

private val PlanElegido.textoNivel: Int
    get() = when (nivel) {
        PlanElegido.INTERMEDIO -> R.string.nivel_intermedio_texto
        PlanElegido.EN_PROGRESO -> R.string.nivel_progreso_texto
        else -> R.string.nivel_principiante_texto
    }

private val ModoPlan.nombre: Int
    get() = when (this) {
        ModoPlan.CUERPO_COMPLETO -> R.string.plan_completo
        ModoPlan.POR_MUSCULO -> R.string.plan_por_musculo
        ModoPlan.GRUPOS -> R.string.plan_grupos
        ModoPlan.LIBRE -> R.string.plan_libre
    }

private val Objetivo.consejo: Int
    get() = when (this) {
        Objetivo.PONERME_EN_FORMA -> R.string.consejo_forma
        Objetivo.GANAR_MUSCULO -> R.string.consejo_musculo
        Objetivo.BAJAR_DE_PESO -> R.string.consejo_peso
        Objetivo.SENTIRME_MEJOR -> R.string.consejo_mejor
    }
