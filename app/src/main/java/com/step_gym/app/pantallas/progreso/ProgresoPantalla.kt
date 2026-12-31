package com.step_gym.app.pantallas.progreso

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.step_gym.app.R
import com.step_gym.app.core.diseno.Bloque
import com.step_gym.app.core.diseno.FilaBloque
import com.step_gym.app.core.diseno.GraficoBarras
import com.step_gym.app.core.diseno.Iconos
import com.step_gym.app.core.diseno.PantallaConBarra
import com.step_gym.app.core.diseno.figura.FiguraEjercicio
import com.step_gym.app.core.diseno.letraGrande
import com.step_gym.app.core.privado.rememberIdentidad
import com.step_gym.app.core.textoPeso
import com.step_gym.dominio.modelo.Ejercicio
import com.step_gym.dominio.modelo.Objetivo
import com.step_gym.dominio.reglas.Punto
import com.step_gym.dominio.reglas.avances
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private enum class Parte { CONSTANCIA, FUERZA, CUERPO }

@Composable
fun ProgresoPantalla(
    barra: @Composable () -> Unit,
    alMedir: () -> Unit,
    viewModel: ProgresoViewModel = hiltViewModel(),
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val identidad = rememberIdentidad()
    // Sin PIN ni huella en el teléfono no hay nada que pedir: se muestran, y la tarjeta lo avisa.
    val sinBloqueo = estado?.fotosBloqueadas == true && !identidad.disponible()
    LaunchedEffect(sinBloqueo) {
        if (sinBloqueo) viewModel.abrirFotos()
    }
    PantallaConBarra(barra) { margen ->
        estado?.let { actual ->
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(top = margen.calculateTopPadding())
                    .verticalScroll(rememberScrollState())
                    // El contenido pasa por detrás de la barra, pero lo último queda por encima.
                    .padding(bottom = margen.calculateBottomPadding())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                Text(
                    stringResource(R.string.progreso_titulo),
                    Modifier.semantics { heading() },
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                SeccionObjetivo(actual.objetivo, actual.avanceObjetivo, viewModel::elegir, alMedir)
                // Primero lo que importa para su objetivo.
                val orden = when (actual.objetivo) {
                    Objetivo.PONERME_EN_FORMA -> listOf(Parte.CONSTANCIA, Parte.FUERZA, Parte.CUERPO)
                    Objetivo.GANAR_MUSCULO -> listOf(Parte.FUERZA, Parte.CONSTANCIA, Parte.CUERPO)
                    Objetivo.BAJAR_DE_PESO -> listOf(Parte.CUERPO, Parte.CONSTANCIA, Parte.FUERZA)
                }
                orden.forEach { parte ->
                    key(parte) {
                        when (parte) {
                            Parte.CONSTANCIA -> SeccionConstancia(actual)
                            Parte.FUERZA -> SeccionFuerza(actual.avances)
                            Parte.CUERPO -> SeccionCuerpo(
                                actual,
                                { identidad.confirmar(viewModel::abrirFotos) },
                                viewModel::ocultarFotos.takeIf { identidad.disponible() },
                                alMedir,
                                viewModel::borrarPeso,
                                viewModel::borrarFoto,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun Suave(texto: String, modifier: Modifier = Modifier) =
    Text(
        texto,
        modifier,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodyMedium,
    )

@Composable
internal fun Encabezado(texto: String, modifier: Modifier = Modifier) = Text(
    texto,
    modifier.semantics { heading() },
    fontWeight = FontWeight.SemiBold,
    style = MaterialTheme.typography.titleMedium,
)

/** Un renglón por ejercicio con su marca de ahora. Al tocar uno que ya se repitió, se abre su gráfico. */
@Composable
internal fun SeccionFuerza(avances: List<AvanceEjercicio>) {
    var abierto by rememberSaveable { mutableStateOf<String?>(null) }
    var todos by rememberSaveable { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Encabezado(stringResource(R.string.progreso_fuerza))
        if (avances.isEmpty()) {
            Suave(stringResource(R.string.progreso_sin_fuerza))
            return@Column
        }
        Bloque {
            avances.take(if (todos) avances.size else POCOS).forEachIndexed { i, avance ->
                if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                val id = avance.ejercicio.id
                Avance(avance, abierto == id) { abierto = if (abierto == id) null else id }
            }
            if (avances.size > POCOS) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                FilaBloque(
                    stringResource(if (todos) R.string.progreso_ver_menos else R.string.progreso_ver_todos),
                    null,
                    Modifier.clickable(role = Role.Button) { todos = !todos },
                    giro = if (todos) -90f else 90f,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun Avance(avance: AvanceEjercicio, abierto: Boolean, alTocar: () -> Unit) {
    val ejercicio = avance.ejercicio
    val seRepitio = avance.puntos.size > 1
    val primero = textoPunto(avance.puntos.first(), ejercicio)
    val ultimo = textoPunto(avance.puntos.last(), ejercicio)
    val cambio = if (primero == ultimo) null else stringResource(R.string.progreso_de_a, primero, ultimo)
    val accion = stringResource(if (abierto) R.string.ejercicio_ocultar else R.string.ejercicio_mostrar)
    FilaBloque(
        ejercicio.nombre,
        ultimo,
        if (seRepitio) Modifier.clickable(onClickLabel = accion, role = Role.Button, onClick = alTocar) else Modifier,
        detalle = cambio,
        giro = if (!seRepitio) null else if (abierto) -90f else 90f,
        destacado = true,
        inicio = {
            Box(Modifier.size(42.dp).clip(CircleShape).background(MaterialTheme.colorScheme.background)) {
                FiguraEjercicio(ejercicio.id, Modifier.fillMaxSize().padding(5.dp))
            }
        },
    )
    if (abierto && seRepitio) {
        GraficoBarras(
            avance.puntos.takeLast(BARRAS).map { it.peso?.centesimas ?: it.valor },
            cambio ?: stringResource(R.string.progreso_sigue_en, ultimo),
            Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 14.dp).height(110.dp),
        )
    }
}

@Composable
private fun textoPunto(punto: Punto, ejercicio: Ejercicio): String = punto.peso?.let { textoPeso(it) }
    ?: stringResource(if (ejercicio.esTiempo) R.string.serie_segundos else R.string.serie_repeticiones, punto.valor)

@Composable
private fun SeccionConstancia(estado: ProgresoEstado) {
    val esquema = MaterialTheme.colorScheme
    val hechos = estado.dias.count { it.entrenado }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        val titulo = stringResource(R.string.progreso_constancia)
        val dias = pluralStringResource(R.plurals.progreso_dias, hechos, hechos)
        // Con letra grande no entran uno al lado del otro.
        if (letraGrande()) {
            Encabezado(titulo)
            Suave(dias)
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Encabezado(titulo, Modifier.weight(1f))
                Suave(dias)
            }
        }
        if (estado.semanasSeguidas > 1) {
            Text(stringResource(R.string.progreso_seguidas, estado.semanasSeguidas), color = esquema.tertiary)
        }
        // El resumen de arriba ya lo dice: leer 28 círculos uno por uno no ayuda.
        Column(
            Modifier.padding(top = 4.dp).clearAndSetSemantics {},
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            estado.dias.chunked(7).forEach { semana ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    semana.forEach { dia ->
                        Box(
                            Modifier
                                .size(30.dp)
                                .background(if (dia.entrenado) esquema.tertiary else esquema.surfaceVariant, CircleShape)
                                .then(if (dia.esHoy) Modifier.border(2.dp, esquema.primary, CircleShape) else Modifier),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (dia.entrenado) {
                                Icon(Iconos.Check, null, Modifier.size(16.dp), tint = esquema.onTertiary)
                            }
                        }
                    }
                }
            }
        }
    }
}

private const val BARRAS = 8
private const val POCOS = 3
