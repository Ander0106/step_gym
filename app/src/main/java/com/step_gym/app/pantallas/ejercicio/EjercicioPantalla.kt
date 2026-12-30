package com.step_gym.app.pantallas.ejercicio

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.step_gym.app.R
import com.step_gym.app.core.LocalUnidad
import com.step_gym.app.core.diseno.Bloque
import com.step_gym.app.core.diseno.ColorAviso
import com.step_gym.app.core.diseno.FilaBloque
import com.step_gym.app.core.diseno.Iconos
import com.step_gym.app.core.diseno.figura.FiguraEjercicio
import com.step_gym.app.core.nombre
import com.step_gym.app.core.textoFechaCorta
import com.step_gym.app.core.textoPeso
import com.step_gym.app.core.textoSeries
import com.step_gym.dominio.modelo.Ejercicio
import com.step_gym.dominio.modelo.Peso
import com.step_gym.dominio.modelo.Registro

@Composable
fun EjercicioPantalla(
    alVolver: () -> Unit,
    alVerEjercicio: (id: String) -> Unit,
    viewModel: EjercicioViewModel = hiltViewModel(),
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        estado?.let { ContenidoEjercicio(it, alVolver, alVerEjercicio) }
    }
}

@Composable
internal fun ContenidoEjercicio(estado: EjercicioEstado, alVolver: () -> Unit, alVerEjercicio: (String) -> Unit) {
    val esquema = MaterialTheme.colorScheme
    val navegador = LocalUriHandler.current
    val ejercicio = estado.ejercicio
    val dibujo = stringResource(R.string.ejercicio_dibujo, ejercicio.nombre)
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        IconButton(alVolver, Modifier.padding(start = 8.dp).size(48.dp)) {
            Icon(Iconos.Volver, contentDescription = stringResource(R.string.volver))
        }
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            FiguraEjercicio(
                ejercicio.id,
                Modifier.fillMaxWidth().height(200.dp).semantics { contentDescription = dibujo },
                animada = true,
                musculo = ejercicio.musculos.first(),
            )
            Column {
                Text(
                    ejercicio.nombre,
                    Modifier.semantics { heading() },
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                val musculos = ejercicio.musculos.map { stringResource(it.nombre) }.joinToString(", ")
                Text(stringResource(R.string.ejercicio_trabaja, musculos), color = esquema.onSurfaceVariant)
            }
            Pasos(listOf(ejercicio.ajustes) + ejercicio.pasos)
            estado.nota?.let { Text(stringResource(R.string.nota_tuya, it)) }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    stringResource(R.string.ejercicio_errores),
                    Modifier.semantics { heading() },
                    color = ColorAviso,
                    style = MaterialTheme.typography.titleMedium,
                )
                ejercicio.errores.forEach { Text("• $it") }
            }
            Extras(estado, alVerEjercicio)
            Column(Modifier.padding(bottom = 18.dp)) {
                Text(stringResource(R.string.ejercicio_cuidado), fontWeight = FontWeight.Bold)
                ejercicio.fuentes.forEach { fuente ->
                    // Falla si el teléfono no tiene navegador.
                    TextButton({ runCatching { navegador.openUri(fuente) } }) {
                        Text(stringResource(R.string.ejercicio_fuente))
                    }
                }
                if (ejercicio.revisadoPor == null) {
                    Text(stringResource(R.string.ejercicio_sin_revisar), color = esquema.onSurfaceVariant)
                }
            }
        }
    }
}

/** El primero es cómo preparar la máquina o el lugar. */
@Composable
private fun Pasos(pasos: List<String>) {
    Bloque {
        pasos.forEachIndexed { i, paso ->
            if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                Modifier.fillMaxWidth().padding(vertical = 11.dp).semantics(mergeDescendants = true) {},
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    "${i + 1}",
                    Modifier.widthIn(min = 16.dp),
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
                Text(paso, Modifier.weight(1f))
            }
        }
    }
}

/** Lo que no hace falta frente a la máquina: cada fila se abre al tocarla. */
@Composable
private fun Extras(estado: EjercicioEstado, alVerEjercicio: (String) -> Unit) {
    val ultima = estado.historial.lastOrNull()
    val opciones = estado.alternativas
    if (ultima == null && opciones.isEmpty()) return
    Bloque {
        if (ultima != null) {
            FilaAbrible(
                stringResource(R.string.ejercicio_ultima_vez),
                textoSeries(ultima.series, estado.ejercicio.medicion),
            ) { Historial(estado.ejercicio, estado.historial) }
        }
        if (ultima != null && opciones.isNotEmpty()) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
        val titulo = stringResource(R.string.ejercicio_otra_opcion)
        if (opciones.size == 1) {
            FilaBloque(titulo, opciones.first().nombre, Modifier.clickable(role = Role.Button) { alVerEjercicio(opciones.first().id) })
        } else if (opciones.isNotEmpty()) {
            val cuantas = "${opciones.size} ${pluralStringResource(R.plurals.resumen_ejercicios, opciones.size)}"
            FilaAbrible(titulo, cuantas) {
                opciones.forEach { opcion ->
                    FilaBloque(opcion.nombre, null, Modifier.clickable(role = Role.Button) { alVerEjercicio(opcion.id) })
                }
            }
        }
    }
}

@Composable
private fun FilaAbrible(titulo: String, valor: String, contenido: @Composable ColumnScope.() -> Unit) {
    var abierta by rememberSaveable { mutableStateOf(false) }
    val accion = stringResource(if (abierta) R.string.ejercicio_ocultar else R.string.ejercicio_mostrar)
    val tocar = Modifier.clickable(onClickLabel = accion, role = Role.Button) { abierta = !abierta }
    FilaBloque(titulo, valor, tocar, giro = if (abierta) -90f else 90f)
    if (abierta) {
        Column(
            Modifier.fillMaxWidth().padding(bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = contenido,
        )
    }
}

/** Una barra por sesión con su mejor marca. La más reciente va en verde. */
@Composable
private fun Historial(ejercicio: Ejercicio, registros: List<Registro>) {
    val esquema = MaterialTheme.colorScheme
    val unidad = LocalUnidad.current
    val marcas = registros.map { r ->
        if (ejercicio.usaPeso) {
            r.series.maxOf { it.peso?.en(unidad)?.centesimas ?: 0 }
        } else {
            r.series.maxOf { it.valor }
        }
    }
    val mayor = marcas.max().coerceAtLeast(1)
    registros.zip(marcas).forEachIndexed { i, (registro, marca) ->
        Row(
            Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                textoFechaCorta(registro.fecha),
                Modifier.weight(0.24f),
                color = esquema.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
            Box(Modifier.weight(0.5f)) {
                Box(
                    Modifier
                        .fillMaxWidth((marca / mayor.toFloat()).coerceAtLeast(0.04f))
                        .height(14.dp)
                        .background(if (i == registros.lastIndex) esquema.tertiary else esquema.outline, CircleShape),
                )
            }
            Text(
                when {
                    ejercicio.usaPeso -> textoPeso(Peso(marca, unidad))
                    ejercicio.esTiempo -> stringResource(R.string.serie_segundos, marca)
                    else -> stringResource(R.string.serie_repeticiones, marca)
                },
                Modifier.weight(0.26f),
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.End,
            )
        }
    }
}
