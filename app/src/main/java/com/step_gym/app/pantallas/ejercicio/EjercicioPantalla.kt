package com.step_gym.app.pantallas.ejercicio

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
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
import com.step_gym.app.core.diseno.BotonSecundario
import com.step_gym.app.core.diseno.ColorAviso
import com.step_gym.app.core.diseno.Iconos
import com.step_gym.app.core.diseno.Tarjeta
import com.step_gym.app.core.diseno.Titulo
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
        estado?.let { Contenido(it, alVolver, alVerEjercicio) }
    }
}

@Composable
private fun Contenido(estado: EjercicioEstado, alVolver: () -> Unit, alVerEjercicio: (String) -> Unit) {
    val esquema = MaterialTheme.colorScheme
    val navegador = LocalUriHandler.current
    val ejercicio = estado.ejercicio
    val dibujo = stringResource(R.string.ejercicio_dibujo, ejercicio.nombre)
    Column(Modifier.verticalScroll(rememberScrollState()).navigationBarsPadding()) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp))
                .background(esquema.surfaceVariant)
                .statusBarsPadding()
                .padding(start = 8.dp, end = 8.dp, bottom = 16.dp),
        ) {
            IconButton(alVolver, Modifier.size(48.dp)) {
                Icon(Iconos.Volver, contentDescription = stringResource(R.string.volver))
            }
            FiguraEjercicio(
                ejercicio.id,
                Modifier.fillMaxWidth().height(200.dp).semantics { contentDescription = dibujo },
                animada = true,
            )
        }
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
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
            Seccion(stringResource(R.string.ejercicio_historial)) { Historial(ejercicio, estado.historial) }
            estado.nota?.let { Text(stringResource(R.string.nota_tuya, it)) }
            Seccion(stringResource(R.string.ejercicio_antes)) { Text(ejercicio.ajustes) }
            Seccion(stringResource(R.string.ejercicio_pasos)) {
                ejercicio.pasos.forEachIndexed { i, paso ->
                    Text(stringResource(R.string.ejercicio_paso, i + 1, paso))
                }
            }
            Tarjeta {
                Text(
                    stringResource(R.string.ejercicio_errores),
                    Modifier.padding(bottom = 6.dp).semantics { heading() },
                    color = ColorAviso,
                    style = MaterialTheme.typography.titleMedium,
                )
                ejercicio.errores.forEach { Text("• $it", Modifier.padding(top = 4.dp)) }
            }
            if (estado.alternativas.isNotEmpty()) {
                Seccion(stringResource(R.string.ejercicio_otra_opcion)) {
                    estado.alternativas.forEach {
                        BotonSecundario(it.nombre, { alVerEjercicio(it.id) }, Modifier.fillMaxWidth())
                    }
                }
            }
            Column {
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

/** Una barra por sesión con su mejor marca. La más reciente va en verde. */
@Composable
private fun Historial(ejercicio: Ejercicio, registros: List<Registro>) {
    val esquema = MaterialTheme.colorScheme
    if (registros.isEmpty()) {
        Text(stringResource(R.string.ejercicio_sin_historial), color = esquema.onSurfaceVariant)
        return
    }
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
    Text(
        stringResource(R.string.hoy_ultima_vez, textoSeries(registros.last().series, ejercicio.medicion)),
        color = esquema.onSurfaceVariant,
    )
}

@Composable
private fun Seccion(titulo: String, contenido: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Titulo(titulo)
        contenido()
    }
}
