package com.step_gym.app.pantallas.plan

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.step_gym.app.R
import com.step_gym.app.core.diseno.BotonPrincipal
import com.step_gym.app.core.diseno.BotonSecundario
import com.step_gym.app.core.diseno.FilaOpcion
import com.step_gym.app.core.diseno.Iconos
import com.step_gym.app.core.diseno.Opciones
import com.step_gym.app.core.diseno.Parrafo
import com.step_gym.app.core.diseno.Tarjeta
import com.step_gym.app.core.diseno.Titulo
import com.step_gym.app.core.diseno.figura.FiguraEjercicio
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
        PlanContenido(it, stringResource(R.string.guardar), alVolver, { viewModel.guardar(alVolver) }, alArmarDia, viewModel)
    }
}

@Composable
internal fun PlanContenido(
    estado: PlanEstado,
    boton: String,
    alVolver: () -> Unit,
    alConfirmar: () -> Unit,
    alArmarDia: (rutinaId: String) -> Unit,
    viewModel: PlanViewModel,
) {
    val suave = MaterialTheme.colorScheme.onSurfaceVariant
    val elegido = estado.elegido
    Scaffold(
        topBar = {
            IconButton(alVolver, Modifier.statusBarsPadding().padding(horizontal = 8.dp).size(48.dp)) {
                Icon(Iconos.Volver, contentDescription = stringResource(R.string.volver))
            }
        },
        bottomBar = {
            BotonPrincipal(
                boton,
                alConfirmar,
                Modifier.navigationBarsPadding().padding(horizontal = 18.dp, vertical = 10.dp),
            )
        },
    ) { margen ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(margen)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                stringResource(elegido.titulo),
                Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Parrafo(stringResource(elegido.objetivo.consejo), color = suave)
            Tarjeta {
                Titulo(stringResource(R.string.plan_nivel))
                // Uno debajo del otro: tres nombres no caben en una fila.
                Column(
                    Modifier.padding(vertical = 10.dp).selectableGroup(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(
                        PlanElegido.PRINCIPIANTE to R.string.nivel_principiante,
                        PlanElegido.EN_PROGRESO to R.string.nivel_progreso,
                        PlanElegido.INTERMEDIO to R.string.nivel_intermedio,
                    ).forEach { (nivel, nombre) ->
                        FilaOpcion(stringResource(nombre), nivel == elegido.nivel, { viewModel.elegirNivel(nivel) })
                    }
                }
                Parrafo(stringResource(elegido.textoNivel), color = suave)
            }
            Tarjeta {
                Titulo(stringResource(R.string.plan_modo))
                Opciones(
                    opciones = PlanElegido.modos(elegido.nivel).map { it to stringResource(it.nombre) },
                    elegida = elegido.modo,
                    alElegir = viewModel::elegir,
                    modifier = Modifier.padding(vertical = 10.dp),
                )
                Parrafo(stringResource(elegido.explicacion), color = suave)
            }
            Tarjeta {
                Titulo(stringResource(R.string.plan_dias))
                Opciones(
                    opciones = PlanElegido.dias(elegido.nivel).map { it to it.toString() },
                    elegida = elegido.dias,
                    alElegir = viewModel::elegir,
                    modifier = Modifier.padding(top = 10.dp),
                )
            }
            Titulo(stringResource(if (elegido.modo == ModoPlan.LIBRE) R.string.libre_tus_dias else R.string.plan_lo_que_viene))
            estado.dias.forEachIndexed { i, dia -> Dia(i + 1, dia, alArmarDia) }
            Parrafo(stringResource(R.string.plan_se_puede_cambiar), color = suave)
            Parrafo(stringResource(R.string.plan_sin_revisar), color = suave)
        }
    }
}

@Composable
private fun Dia(numero: Int, dia: DiaPlan, alArmar: (rutinaId: String) -> Unit) {
    val esquema = MaterialTheme.colorScheme
    Tarjeta {
        Row(
            Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(Modifier.size(74.dp, 56.dp).clip(MaterialTheme.shapes.medium).background(esquema.surfaceVariant)) {
                dia.ejercicioId?.let { FiguraEjercicio(it, Modifier.fillMaxSize().padding(4.dp)) }
            }
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.plan_dia, numero),
                    color = esquema.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    when {
                        dia.libre == null -> dia.rutina
                        dia.libre.grupos.isEmpty() -> stringResource(R.string.libre_vacio)
                        else -> nombresDe(dia.libre.grupos)
                    },
                    fontWeight = FontWeight.Bold,
                )
                if (dia.ejercicios > 0) {
                    Text(
                        stringResource(
                            R.string.unir,
                            "${dia.ejercicios} ${pluralStringResource(R.plurals.resumen_ejercicios, dia.ejercicios)}",
                            "${dia.series} ${pluralStringResource(R.plurals.resumen_series, dia.series)}",
                        ),
                        color = esquema.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
        if (dia.libre != null) {
            BotonSecundario(
                stringResource(if (dia.ejercicios == 0) R.string.libre_boton_armar else R.string.libre_boton_editar, dia.rutina),
                { alArmar(dia.libre.id) },
                Modifier.fillMaxWidth().padding(top = 10.dp),
            )
        }
    }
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

private val PlanElegido.explicacion: Int
    get() = when {
        modo == ModoPlan.CUERPO_COMPLETO && dias >= 4 -> R.string.plan_completo_muchos
        modo == ModoPlan.CUERPO_COMPLETO -> R.string.plan_completo_pocos
        modo == ModoPlan.LIBRE -> R.string.plan_libre_texto
        modo == ModoPlan.GRUPOS && dias == 6 -> R.string.plan_grupos_seis
        modo == ModoPlan.GRUPOS -> R.string.plan_grupos_pocos
        dias == 5 -> R.string.plan_musculo_cinco
        else -> R.string.plan_musculo_pocos
    }

private val Objetivo.consejo: Int
    get() = when (this) {
        Objetivo.PONERME_EN_FORMA -> R.string.consejo_forma
        Objetivo.GANAR_MUSCULO -> R.string.consejo_musculo
        Objetivo.BAJAR_DE_PESO -> R.string.consejo_peso
        Objetivo.SENTIRME_MEJOR -> R.string.consejo_mejor
    }
