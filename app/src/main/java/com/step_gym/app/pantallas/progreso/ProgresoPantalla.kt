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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.step_gym.app.core.LocalUnidad
import com.step_gym.app.core.diseno.BotonPrincipal
import com.step_gym.app.core.diseno.BotonSecundario
import com.step_gym.app.core.diseno.GraficoBarras
import com.step_gym.app.core.diseno.GraficoLinea
import com.step_gym.app.core.diseno.Iconos
import com.step_gym.app.core.diseno.PantallaConBarra
import com.step_gym.app.core.diseno.Parrafo
import com.step_gym.app.core.diseno.Tarjeta
import com.step_gym.app.core.diseno.Titulo
import com.step_gym.app.core.privado.FotosBloqueadas
import com.step_gym.app.core.privado.rememberIdentidad
import com.step_gym.app.core.textoFecha
import com.step_gym.app.core.textoPeso
import com.step_gym.dominio.modelo.Ejercicio
import com.step_gym.dominio.modelo.MedicionCorporal
import com.step_gym.dominio.modelo.Peso
import com.step_gym.dominio.reglas.Punto
import com.step_gym.dominio.reglas.avances
import java.time.LocalDate
import kotlin.math.abs
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

@Composable
fun ProgresoPantalla(
    barra: @Composable () -> Unit,
    alMedir: () -> Unit,
    alVerFotos: () -> Unit,
    viewModel: ProgresoViewModel = hiltViewModel(),
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val identidad = rememberIdentidad()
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
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    stringResource(R.string.progreso_titulo),
                    Modifier.semantics { heading() },
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                BotonPrincipal(stringResource(R.string.progreso_medir), alMedir)
                SeccionFotos(actual, { identidad.confirmar(viewModel::abrirFotos) }, alVerFotos)
                SeccionFuerza(actual.avances)
                SeccionPeso(actual.pesos, viewModel::borrarPeso)
                SeccionConstancia(actual)
            }
        }
    }
}

@Composable
private fun Suave(texto: String, modifier: Modifier = Modifier) =
    Parrafo(texto, modifier, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)

@Composable
private fun SeccionFotos(estado: ProgresoEstado, alDesbloquear: () -> Unit, alVerFotos: () -> Unit) {
    Tarjeta {
        Titulo(stringResource(R.string.progreso_fotos))
        Suave(stringResource(R.string.progreso_fotos_privadas))
        when {
            estado.fotosBloqueadas -> FotosBloqueadas(alDesbloquear)
            estado.fotos.isEmpty() -> Parrafo(stringResource(R.string.progreso_sin_fotos), Modifier.padding(top = 8.dp))
            else -> {
                Row(Modifier.padding(vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(estado.fotos.first(), estado.fotos.last()).distinct().forEach {
                        FotoConFecha(it, Modifier.weight(1f))
                    }
                }
                BotonSecundario(stringResource(R.string.progreso_ver_fotos), alVerFotos, Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun SeccionFuerza(avances: List<AvanceEjercicio>) {
    var elegido by rememberSaveable { mutableStateOf<String?>(null) }
    var todos by rememberSaveable { mutableStateOf(false) }
    Tarjeta {
        Titulo(stringResource(R.string.progreso_fuerza))
        val actual = avances.find { it.ejercicio.id == elegido } ?: avances.firstOrNull()
        if (actual == null) {
            Parrafo(stringResource(R.string.progreso_sin_fuerza), Modifier.padding(top = 8.dp))
            return@Tarjeta
        }
        val resumen = textoAvance(actual)
        Text(actual.ejercicio.nombre, Modifier.padding(top = 8.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(resumen, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
        if (actual.puntos.size > 1) {
            GraficoBarras(
                actual.puntos.takeLast(BARRAS).map { it.peso?.centesimas ?: it.valor },
                resumen,
                Modifier.fillMaxWidth().padding(top = 10.dp).height(110.dp),
            )
        }
        val otros = avances.filter { it != actual }
        otros.take(if (todos) otros.size else POCOS).forEach { otro ->
            Column(
                Modifier
                    .fillMaxWidth()
                    .clickable { elegido = otro.ejercicio.id }
                    .heightIn(min = 48.dp)
                    .padding(vertical = 6.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(otro.ejercicio.nombre)
                Suave(textoAvance(otro))
            }
        }
        if (otros.size > POCOS && !todos) {
            TextButton({ todos = true }) { Text(stringResource(R.string.progreso_ver_todos)) }
        }
    }
}

@Composable
private fun textoAvance(avance: AvanceEjercicio): String {
    val primero = textoPunto(avance.puntos.first(), avance.ejercicio)
    if (avance.puntos.size == 1) return stringResource(R.string.progreso_primer_registro, primero)
    val ultimo = textoPunto(avance.puntos.last(), avance.ejercicio)
    return if (primero == ultimo) {
        stringResource(R.string.progreso_sigue_en, ultimo)
    } else {
        stringResource(R.string.progreso_de_a, primero, ultimo)
    }
}

@Composable
private fun textoPunto(punto: Punto, ejercicio: Ejercicio): String = punto.peso?.let { textoPeso(it) }
    ?: stringResource(if (ejercicio.esTiempo) R.string.serie_segundos else R.string.serie_repeticiones, punto.valor)

@Composable
private fun SeccionPeso(pesos: List<MedicionCorporal>, alBorrar: (LocalDate) -> Unit) {
    var lista by rememberSaveable { mutableStateOf(false) }
    var porBorrar by rememberSaveable { mutableStateOf<String?>(null) }
    val unidad = LocalUnidad.current
    val valores = pesos.mapNotNull { m -> m.peso?.let { m.fecha to it.en(unidad) } }
    Tarjeta {
        Titulo(stringResource(R.string.progreso_peso))
        if (valores.isEmpty()) {
            Parrafo(stringResource(R.string.progreso_sin_peso), Modifier.padding(top = 8.dp))
            return@Tarjeta
        }
        val (inicio, primero) = valores.first()
        val (dia, ultimo) = valores.last()
        Text(textoPeso(ultimo), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
        if (valores.size == 1) {
            Suave(textoFecha(dia))
        } else {
            // Se dice cuánto cambió, sin decir si es bueno o malo: eso depende de cada persona.
            val cambio = ultimo.centesimas - primero.centesimas
            val resumen = if (cambio == 0) {
                stringResource(R.string.progreso_peso_igual, textoFecha(inicio))
            } else {
                val signo = if (cambio > 0) "+" else "−"
                stringResource(R.string.progreso_peso_cambio, signo + textoPeso(Peso(abs(cambio), unidad)), textoFecha(inicio))
            }
            Suave(resumen)
            GraficoLinea(
                valores.map { (fecha, peso) -> fecha.toEpochDay() to peso.centesimas },
                resumen,
                Modifier.fillMaxWidth().padding(top = 10.dp).height(90.dp),
            )
        }
        TextButton({ lista = !lista }) {
            Text(stringResource(if (lista) R.string.progreso_ocultar else R.string.progreso_ver_registros))
        }
        if (lista) {
            valores.reversed().forEach { (fecha, peso) ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(textoFecha(fecha), Modifier.weight(1f))
                    Text(textoPeso(peso), fontWeight = FontWeight.Bold)
                    val leido = stringResource(R.string.progreso_borrar_peso, textoFecha(fecha))
                    IconButton({ porBorrar = fecha.toString() }) { Icon(Iconos.Cerrar, contentDescription = leido) }
                }
            }
        }
    }
    porBorrar?.let { fecha ->
        ConfirmarBorrado(
            titulo = stringResource(R.string.progreso_borrar_peso_titulo),
            texto = textoFecha(LocalDate.parse(fecha)),
            alCancelar = { porBorrar = null },
            alBorrar = {
                alBorrar(LocalDate.parse(fecha))
                porBorrar = null
            },
        )
    }
}

@Composable
private fun SeccionConstancia(estado: ProgresoEstado) {
    val esquema = MaterialTheme.colorScheme
    val hechos = estado.dias.count { it.entrenado }
    Tarjeta {
        Titulo(stringResource(R.string.progreso_constancia))
        Text(pluralStringResource(R.plurals.progreso_dias, hechos, hechos), Modifier.padding(top = 4.dp))
        if (estado.semanasSeguidas > 1) {
            Suave(stringResource(R.string.progreso_seguidas, estado.semanasSeguidas))
        }
        // El resumen de arriba ya lo dice: leer 28 círculos uno por uno no ayuda.
        Column(
            Modifier.padding(top = 10.dp).clearAndSetSemantics {},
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
private const val POCOS = 4
