package com.step_gym.app.pantallas.hoy

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.step_gym.app.R
import com.step_gym.app.core.diseno.BotonPrincipal
import com.step_gym.app.core.diseno.BotonSecundario
import com.step_gym.app.core.diseno.FilaEnlace
import com.step_gym.app.core.diseno.Iconos
import com.step_gym.app.core.diseno.PantallaConBarra
import com.step_gym.app.core.diseno.Parrafo
import com.step_gym.app.core.diseno.Tarjeta
import com.step_gym.app.core.diseno.Titulo
import com.step_gym.app.core.diseno.cristalTarjeta
import com.step_gym.app.core.diseno.figura.FiguraEjercicio
import com.step_gym.app.core.textoFecha
import com.step_gym.app.core.textoSeries

@Composable
fun HoyPantalla(
    barra: @Composable () -> Unit,
    alEntrenar: () -> Unit,
    alVerResumen: (sesionId: String) -> Unit,
    alVerEjercicio: (id: String) -> Unit,
    alElegirMusculo: () -> Unit,
    alSubirNivel: () -> Unit,
    alFaltarPlan: () -> Unit,
    viewModel: HoyViewModel = hiltViewModel(),
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val faltarPlan by rememberUpdatedState(alFaltarPlan)
    LaunchedEffect(estado?.sinPlan) {
        if (estado?.sinPlan == true) faltarPlan()
    }
    PantallaConBarra(barra) { margen ->
        estado?.takeUnless { it.sinPlan }?.let {
            Contenido(
                estado = it,
                margen = margen,
                alEmpezar = { viewModel.empezar(alEntrenar) },
                alVerResumen = alVerResumen,
                alVerEjercicio = alVerEjercicio,
                alElegirMusculo = alElegirMusculo,
                alSubirNivel = alSubirNivel,
                alPosponerNivel = viewModel::posponerNivel,
            )
        }
    }
}

@Composable
private fun Contenido(
    estado: HoyEstado,
    margen: PaddingValues,
    alEmpezar: () -> Unit,
    alVerResumen: (String) -> Unit,
    alVerEjercicio: (String) -> Unit,
    alElegirMusculo: () -> Unit,
    alSubirNivel: () -> Unit,
    alPosponerNivel: () -> Unit,
) {
    LazyColumn(
        Modifier.fillMaxSize().padding(top = margen.calculateTopPadding()),
        // El contenido pasa por detrás de la barra, pero lo último queda por encima.
        contentPadding = PaddingValues(18.dp, 18.dp, 18.dp, 18.dp + margen.calculateBottomPadding()),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Encabezado(estado)
                Semana(estado.semana)
                estado.diasPlan?.let { dias ->
                    val cumplida = estado.diasHechos >= dias
                    Text(
                        if (cumplida) {
                            stringResource(R.string.hoy_semana_cumplida)
                        } else {
                            stringResource(R.string.hoy_dias_semana, estado.diasHechos, dias)
                        },
                        color = if (cumplida) {
                            MaterialTheme.colorScheme.tertiary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                estado.pausa?.let {
                    Tarjeta {
                        Titulo(stringResource(R.string.hoy_vuelta))
                        Parrafo(stringResource(R.string.hoy_vuelta_texto, it), Modifier.padding(top = 4.dp))
                    }
                }
                if (estado.proponerNivel) {
                    Tarjeta {
                        Titulo(stringResource(R.string.subir_titulo))
                        Parrafo(stringResource(R.string.subir_texto), Modifier.padding(top = 4.dp))
                        BotonPrincipal(
                            stringResource(R.string.subir_ver),
                            alSubirNivel,
                            Modifier.padding(vertical = 10.dp),
                        )
                        BotonSecundario(
                            stringResource(R.string.subir_ahora_no),
                            alPosponerNivel,
                            Modifier.fillMaxWidth(),
                        )
                    }
                }
                estado.terminadaHoy?.let { id ->
                    Tarjeta {
                        Titulo(stringResource(R.string.hoy_hecho))
                        BotonPrincipal(
                            stringResource(R.string.hoy_ver_resumen),
                            { alVerResumen(id) },
                            Modifier.padding(vertical = 10.dp),
                        )
                        BotonSecundario(stringResource(R.string.hoy_otra_vez), alEmpezar, Modifier.fillMaxWidth())
                    }
                }
            }
        }
        item { Box(Modifier.size(18.dp)) }
        itemsIndexed(estado.paradas, key = { i, _ -> i }) { i, parada ->
            ParadaCamino(
                parada = parada,
                actual = i == estado.actual,
                subtitulo = if (estado.enCurso) {
                    stringResource(R.string.entreno_posicion, i + 1, estado.paradas.size)
                } else {
                    stringResource(R.string.hoy_primer_ejercicio)
                },
                boton = stringResource(if (estado.enCurso) R.string.hoy_continuar else R.string.hoy_empezar),
                primera = i == 0,
                ultima = i == estado.paradas.lastIndex,
                alEmpezar = alEmpezar,
                alVerEjercicio = { alVerEjercicio(parada.ejercicio.id) },
            )
        }
        item {
            Column(Modifier.padding(top = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (!estado.enCurso) FilaEnlace(stringResource(R.string.hoy_elegir), alElegirMusculo)
            }
        }
    }
}

@Composable
private fun Encabezado(estado: HoyEstado) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(if (estado.terminadaHoy == null) R.string.hoy_saludo else R.string.hoy_proxima),
                Modifier.weight(1f),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (estado.semanasSeguidas > 0) {
                Row(
                    Modifier.cristalTarjeta(CircleShape).padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Iconos.Racha, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                    Text(
                        pluralStringResource(R.plurals.hoy_racha, estado.semanasSeguidas, estado.semanasSeguidas),
                        Modifier.padding(start = 6.dp),
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
        Text(
            estado.rutina,
            Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun Semana(dias: List<DiaSemana>) {
    val esquema = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        dias.forEach { dia ->
            val fecha = textoFecha(dia.fecha)
            val leido = when {
                dia.entrenado -> stringResource(R.string.hoy_dia_entrenado, fecha)
                dia.esHoy -> stringResource(R.string.hoy_dia_actual, fecha)
                else -> fecha
            }
            val (fondo, texto) = when {
                dia.entrenado -> esquema.tertiary to esquema.onTertiary
                dia.esHoy -> esquema.primary to esquema.onPrimary
                else -> Color.Transparent to esquema.onSurface
            }
            Column(
                Modifier.clearAndSetSemantics { contentDescription = leido },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    INICIALES[dia.fecha.dayOfWeek.value - 1],
                    style = MaterialTheme.typography.labelLarge,
                )
                Box(Modifier.size(38.dp).background(fondo, CircleShape), contentAlignment = Alignment.Center) {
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
}

private val INICIALES = listOf("L", "M", "M", "J", "V", "S", "D")

@Composable
private fun ParadaCamino(
    parada: Parada,
    actual: Boolean,
    subtitulo: String,
    boton: String,
    primera: Boolean,
    ultima: Boolean,
    alEmpezar: () -> Unit,
    alVerEjercicio: () -> Unit,
) {
    val esquema = MaterialTheme.colorScheme
    val ejercicio = parada.ejercicio
    val estadoTexto = when {
        parada.completo -> stringResource(R.string.hoy_completado)
        parada.ultimaVez != null ->
            stringResource(R.string.hoy_ultima_vez, textoSeries(parada.ultimaVez.series, ejercicio.medicion))
        else -> stringResource(R.string.hoy_sin_registros)
    }
    Row(
        Modifier
            .fillMaxWidth()
            .drawBehind {
                // Línea que une los ejercicios, de centro a centro.
                val x = COLUMNA.toPx() / 2
                val medio = size.height / 2
                drawLine(
                    color = esquema.outlineVariant,
                    start = Offset(x, if (primera) medio else 0f),
                    end = Offset(x, if (ultima) medio else size.height),
                    strokeWidth = 1.5.dp.toPx(),
                )
            }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val borde = when {
            actual -> esquema.primary
            parada.completo -> esquema.tertiary
            else -> Color.Transparent
        }
        Box(Modifier.width(COLUMNA), contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .size(if (actual) 78.dp else 62.dp)
                    .clip(CircleShape)
                    .background(esquema.surfaceVariant)
                    .border(2.dp, borde, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                FiguraEjercicio(ejercicio.id, Modifier.fillMaxSize().padding(8.dp))
            }
        }
        val abrir = Modifier.clickable(
            onClickLabel = stringResource(R.string.hoy_ver_como),
            onClick = alVerEjercicio,
        )
        if (actual) {
            Tarjeta(Modifier.padding(start = 12.dp)) {
                Column(Modifier.fillMaxWidth().then(abrir)) {
                    Text(subtitulo, color = esquema.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                    Titulo(ejercicio.nombre)
                    Text(estadoTexto, color = esquema.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                }
                BotonPrincipal(boton, alEmpezar, Modifier.padding(top = 10.dp), Iconos.Empezar)
            }
        } else {
            Column(
                Modifier
                    .padding(start = 12.dp)
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .then(abrir)
                    .heightIn(min = 56.dp)
                    .padding(4.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(ejercicio.nombre, fontWeight = FontWeight.SemiBold)
                Text(
                    estadoTexto,
                    color = if (parada.completo) esquema.tertiary else esquema.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

private val COLUMNA = 80.dp
