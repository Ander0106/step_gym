package com.step_gym.app.pantallas.hoy

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import com.step_gym.app.core.diseno.BotonIcono
import com.step_gym.app.core.diseno.BotonPrincipal
import com.step_gym.app.core.diseno.BotonSecundario
import com.step_gym.app.core.diseno.Iconos
import com.step_gym.app.core.diseno.PantallaConBarra
import com.step_gym.app.core.diseno.Parrafo
import com.step_gym.app.core.diseno.Tarjeta
import com.step_gym.app.core.diseno.Titulo
import com.step_gym.app.core.diseno.cristalTarjeta
import com.step_gym.app.core.diseno.figura.CuerpoZona
import com.step_gym.app.core.diseno.figura.FiguraEjercicio
import com.step_gym.app.core.diseno.fondoGrupo
import com.step_gym.app.core.textoFecha
import com.step_gym.app.core.textoSeries
import com.step_gym.app.pantallas.elegir.nombre
import com.step_gym.dominio.modelo.Grupo
import com.step_gym.dominio.modelo.Zona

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
                alQuitar = viewModel::quitar,
                alGuardar = viewModel::guardar,
                alRestaurar = viewModel::restaurar,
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
    alQuitar: (List<String>) -> Unit,
    alGuardar: () -> Unit,
    alRestaurar: () -> Unit,
) {
    var editando by rememberSaveable { mutableStateOf(false) }
    LazyColumn(
        Modifier.fillMaxSize().padding(top = margen.calculateTopPadding()),
        // El contenido pasa por detrás de la barra, pero lo último queda por encima.
        // Los grupos salen un poco hacia los costados, para no angostar los ejercicios.
        contentPadding = PaddingValues(
            start = 18.dp - MARGEN_GRUPO,
            top = 18.dp,
            end = 18.dp - MARGEN_GRUPO,
            bottom = 18.dp + margen.calculateBottomPadding(),
        ),
    ) {
        item {
            Column(Modifier.padding(horizontal = MARGEN_GRUPO), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Encabezado(estado)
                Semana(estado.semana)
                // Con letra grande el botón baja a la línea siguiente.
                FlowRow(
                    Modifier.fillMaxWidth(),
                    itemVerticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    estado.diasPlan?.let { dias ->
                        val cumplida = estado.diasHechos >= dias
                        Text(
                            if (cumplida) {
                                stringResource(R.string.hoy_semana_cumplida)
                            } else {
                                stringResource(R.string.hoy_dias_semana, estado.diasHechos, dias)
                            },
                            Modifier.weight(1f),
                            color = if (cumplida) {
                                MaterialTheme.colorScheme.tertiary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                    BotonSecundario(stringResource(R.string.hoy_agregar), alElegirMusculo)
                    BotonSecundario(
                        stringResource(if (editando) R.string.hoy_editar_listo else R.string.hoy_editar),
                        { editando = !editando },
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
        itemsIndexed(estado.paradas, key = { _, parada -> parada.ejercicio.id }) { i, parada ->
            val grupo = parada.ejercicio.grupo
            val primera = i == 0 || estado.paradas[i - 1].ejercicio.grupo != grupo
            val ultima = i == estado.paradas.lastIndex || estado.paradas[i + 1].ejercicio.grupo != grupo
            // Cada renglón pinta su parte del fondo, y juntos se ven como un solo bloque por músculo.
            Column(
                Modifier
                    .padding(top = if (primera) 14.dp else 0.dp)
                    .background(
                        fondoGrupo(MaterialTheme.colorScheme),
                        RoundedCornerShape(
                            topStart = if (primera) ESQUINA else 0.dp,
                            topEnd = if (primera) ESQUINA else 0.dp,
                            bottomStart = if (ultima) ESQUINA else 0.dp,
                            bottomEnd = if (ultima) ESQUINA else 0.dp,
                        ),
                    )
                    .padding(horizontal = MARGEN_GRUPO)
                    .padding(top = if (primera) 8.dp else 0.dp, bottom = if (ultima) 8.dp else 0.dp),
            ) {
                if (primera) {
                    val delGrupo = estado.paradas.drop(i).takeWhile { it.ejercicio.grupo == grupo }
                    val sobran = delGrupo.filterNot { it.fija }.map { it.ejercicio.id }
                    CabeceraGrupo(
                        nombre = stringResource(grupo.nombre),
                        zona = parada.ejercicio.zona,
                        cantidad = delGrupo.size,
                        // Siempre queda al menos un ejercicio.
                        alQuitar = { alQuitar(sobran) }
                            .takeIf { editando && sobran.size > 1 && sobran.size < estado.paradas.size },
                    )
                }
                ParadaCamino(
                    parada = parada,
                    alQuitar = { alQuitar(listOf(parada.ejercicio.id)) }
                        .takeIf { editando && !parada.fija && estado.paradas.size > 1 },
                    editando = editando,
                    actual = i == estado.actual && !editando,
                    subtitulo = if (estado.enCurso) {
                        stringResource(R.string.entreno_posicion, i + 1, estado.paradas.size)
                    } else {
                        stringResource(R.string.hoy_primer_ejercicio)
                    },
                    boton = stringResource(if (estado.enCurso) R.string.hoy_continuar else R.string.hoy_empezar),
                    primera = primera,
                    ultima = ultima,
                    alEmpezar = alEmpezar,
                    alVerEjercicio = { alVerEjercicio(parada.ejercicio.id) },
                )
            }
        }
        if (editando) {
            item {
                Box(Modifier.padding(MARGEN_GRUPO, 18.dp, MARGEN_GRUPO, 0.dp)) {
                    Guardado(estado, alGuardar, alRestaurar)
                }
            }
        }
    }
}

/** Los cambios valen solo por hoy, salvo que elija guardarlos. */
@Composable
private fun Guardado(estado: HoyEstado, alGuardar: () -> Unit, alRestaurar: () -> Unit) {
    if (estado.paraGuardar == null && !estado.guardada && !estado.paraRestaurar) return
    Tarjeta {
        if (estado.paraGuardar != null) {
            Parrafo(stringResource(R.string.hoy_guardar_texto, estado.paraGuardar))
            BotonPrincipal(stringResource(R.string.hoy_guardar), alGuardar, Modifier.padding(top = 10.dp))
        } else {
            Parrafo(stringResource(if (estado.guardada) R.string.hoy_guardada else R.string.hoy_solo_hoy))
        }
        if (estado.paraRestaurar) {
            BotonSecundario(
                stringResource(R.string.hoy_restaurar),
                alRestaurar,
                Modifier.fillMaxWidth().padding(top = 10.dp),
            )
        }
    }
}

@Composable
private fun CabeceraGrupo(nombre: String, zona: Zona, cantidad: Int, alQuitar: (() -> Unit)?) {
    val esquema = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().heightIn(min = 52.dp), verticalAlignment = Alignment.CenterVertically) {
        CuerpoZona(zona, Modifier.size(COLUMNA, 48.dp))
        Column(Modifier.weight(1f).padding(start = 16.dp)) {
            Text(
                nombre,
                Modifier.semantics { heading() },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                "$cantidad ${pluralStringResource(R.plurals.resumen_ejercicios, cantidad)}",
                color = esquema.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        if (alQuitar != null) {
            TextButton(alQuitar) { Text(stringResource(R.string.hoy_quitar_grupo)) }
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
            estado.grupos?.let { nombresDe(it) } ?: estado.rutina,
            Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

/** "Espalda, bíceps y pecho". */
@Composable
private fun nombresDe(grupos: List<Grupo>): String {
    val nombres = grupos.mapIndexed { i, grupo ->
        stringResource(grupo.nombre).let { if (i == 0) it else it.lowercase() }
    }
    if (nombres.size < 2) return nombres.joinToString()
    return stringResource(R.string.lista_y, nombres.dropLast(1).joinToString(), nombres.last())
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
    alQuitar: (() -> Unit)?,
    editando: Boolean,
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
        editando && parada.fija -> stringResource(R.string.hoy_fija)
        parada.completo -> stringResource(R.string.hoy_completado)
        parada.ultimaVez != null ->
            stringResource(R.string.hoy_ultima_vez, textoSeries(parada.ultimaVez.series, ejercicio.medicion))
        else -> stringResource(R.string.hoy_sin_registros)
    }
    Row(
        Modifier
            .fillMaxWidth()
            .drawBehind {
                // Línea que une los ejercicios del mismo músculo, de centro a centro.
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
                    .background(esquema.background)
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
            Tarjeta(Modifier.padding(start = 12.dp), margen = 12.dp) {
                Column(Modifier.fillMaxWidth().then(abrir)) {
                    Text(subtitulo, color = esquema.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                    Text(
                        ejercicio.nombre,
                        Modifier.semantics { heading() },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(estadoTexto, color = esquema.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                }
                BotonPrincipal(boton, alEmpezar, Modifier.padding(top = 8.dp), Iconos.Empezar, compacto = true)
            }
        } else {
            Column(
                Modifier
                    .padding(start = 12.dp)
                    .weight(1f)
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
            if (alQuitar != null) {
                BotonIcono(
                    Iconos.Menos,
                    stringResource(R.string.elegir_quitar, ejercicio.nombre),
                    esquema.onSurfaceVariant,
                    alQuitar,
                )
            }
        }
    }
}

private val COLUMNA = 80.dp
private val MARGEN_GRUPO = 8.dp
private val ESQUINA = 22.dp
