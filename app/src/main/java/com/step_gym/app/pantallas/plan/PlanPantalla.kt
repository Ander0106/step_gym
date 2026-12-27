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
import com.step_gym.app.core.diseno.Iconos
import com.step_gym.app.core.diseno.Opciones
import com.step_gym.app.core.diseno.Parrafo
import com.step_gym.app.core.diseno.Tarjeta
import com.step_gym.app.core.diseno.Titulo
import com.step_gym.app.core.diseno.figura.FiguraEjercicio
import com.step_gym.dominio.modelo.ModoPlan
import com.step_gym.dominio.modelo.Objetivo
import com.step_gym.dominio.modelo.PlanElegido

@Composable
fun PlanPantalla(alVolver: () -> Unit, viewModel: PlanViewModel = hiltViewModel()) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    estado?.let {
        PlanContenido(it, stringResource(R.string.guardar), alVolver, { viewModel.guardar(alVolver) }, viewModel)
    }
}

@Composable
internal fun PlanContenido(
    estado: PlanEstado,
    boton: String,
    alVolver: () -> Unit,
    alConfirmar: () -> Unit,
    viewModel: PlanViewModel,
) {
    val suave = MaterialTheme.colorScheme.onSurfaceVariant
    val elegido = estado.elegido
    val principiante = elegido.nivel == PlanElegido.PRINCIPIANTE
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
                stringResource(if (principiante) R.string.plan_titulo else R.string.plan_titulo_progreso),
                Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Parrafo(stringResource(elegido.objetivo.consejo), color = suave)
            Tarjeta {
                Titulo(stringResource(R.string.plan_nivel))
                Opciones(
                    opciones = listOf(
                        PlanElegido.PRINCIPIANTE to stringResource(R.string.nivel_principiante),
                        PlanElegido.EN_PROGRESO to stringResource(R.string.nivel_progreso),
                    ),
                    elegida = elegido.nivel,
                    alElegir = viewModel::elegirNivel,
                    modifier = Modifier.padding(vertical = 10.dp),
                )
                Parrafo(
                    stringResource(if (principiante) R.string.nivel_principiante_texto else R.string.nivel_progreso_texto),
                    color = suave,
                )
            }
            Tarjeta {
                Titulo(stringResource(R.string.plan_modo))
                Opciones(
                    opciones = listOf(
                        ModoPlan.CUERPO_COMPLETO to stringResource(R.string.plan_completo),
                        ModoPlan.POR_MUSCULO to stringResource(R.string.plan_por_musculo),
                    ),
                    elegida = elegido.modo,
                    alElegir = viewModel::elegir,
                    modifier = Modifier.padding(vertical = 10.dp),
                )
                Parrafo(stringResource(elegido.explicacion), color = suave)
            }
            Tarjeta {
                Titulo(stringResource(R.string.plan_dias))
                Opciones(
                    opciones = PlanElegido.DIAS.map { it to it.toString() },
                    elegida = elegido.dias,
                    alElegir = viewModel::elegir,
                    modifier = Modifier.padding(top = 10.dp),
                )
            }
            Titulo(stringResource(R.string.plan_lo_que_viene))
            estado.dias.forEachIndexed { i, dia -> Dia(i + 1, dia) }
            Parrafo(stringResource(R.string.plan_se_puede_cambiar), color = suave)
            Parrafo(stringResource(R.string.plan_sin_revisar), color = suave)
        }
    }
}

@Composable
private fun Dia(numero: Int, dia: DiaPlan) {
    val esquema = MaterialTheme.colorScheme
    Tarjeta {
        Row(
            Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(Modifier.size(74.dp, 56.dp).clip(MaterialTheme.shapes.medium).background(esquema.surfaceVariant)) {
                FiguraEjercicio(dia.ejercicioId, Modifier.fillMaxSize().padding(4.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.plan_dia, numero),
                    color = esquema.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(dia.rutina, fontWeight = FontWeight.Bold)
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
}

private val PlanElegido.explicacion: Int
    get() = when {
        modo == ModoPlan.CUERPO_COMPLETO && dias >= 4 -> R.string.plan_completo_muchos
        modo == ModoPlan.CUERPO_COMPLETO -> R.string.plan_completo_pocos
        dias == PlanElegido.DIAS.last -> R.string.plan_musculo_cinco
        else -> R.string.plan_musculo_pocos
    }

private val Objetivo.consejo: Int
    get() = when (this) {
        Objetivo.PONERME_EN_FORMA -> R.string.consejo_forma
        Objetivo.GANAR_MUSCULO -> R.string.consejo_musculo
        Objetivo.BAJAR_DE_PESO -> R.string.consejo_peso
        Objetivo.SENTIRME_MEJOR -> R.string.consejo_mejor
    }
