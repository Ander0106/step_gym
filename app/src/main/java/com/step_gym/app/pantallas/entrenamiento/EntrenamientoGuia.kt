package com.step_gym.app.pantallas.entrenamiento

import android.os.SystemClock
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.step_gym.app.R
import com.step_gym.app.core.diseno.BotonPrincipal
import com.step_gym.app.core.diseno.BotonSecundario
import com.step_gym.app.core.diseno.Iconos
import com.step_gym.app.core.diseno.Parrafo
import com.step_gym.app.core.nombre
import com.step_gym.app.core.textoPeso
import com.step_gym.app.core.textoSeries
import com.step_gym.app.pantallas.entrenamiento.EntrenamientoEstado.Entrenando
import com.step_gym.dominio.modelo.Ejercicio
import com.step_gym.dominio.reglas.Motivo
import kotlinx.coroutines.launch

/** Qué hacer hoy y por qué, lo de la última vez y su nota. */
@Composable
internal fun Guia(estado: Entrenando) {
    val suave = MaterialTheme.colorScheme.onSurfaceVariant
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(textoSugerencia(estado), textAlign = TextAlign.Center)
        estado.ultimaVez?.let {
            Text(
                stringResource(R.string.hoy_ultima_vez, textoSeries(it.series, estado.ejercicio.medicion)),
                color = suave,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
        }
        estado.nota?.let {
            Text(
                stringResource(R.string.nota_tuya, it),
                color = suave,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** Al completar el ejercicio. Las series ya están guardadas: cualquiera de las dos respuestas las conserva. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HojaOtraSerie(hechas: Int, alSumar: () -> Unit, alVolver: () -> Unit) {
    val hoja = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val alcance = rememberCoroutineScope()
    // Sube justo donde estaba "Serie lista": un segundo toque no debe responder por la persona.
    val abierta = remember { SystemClock.uptimeMillis() }
    fun responder(accion: () -> Unit) {
        if (SystemClock.uptimeMillis() - abierta < ESPERA_RESPUESTA) return
        alcance.launch { hoja.hide() }.invokeOnCompletion { accion() }
    }
    ModalBottomSheet(
        onDismissRequest = alVolver,
        sheetState = hoja,
        dragHandle = null,
        properties = ModalBottomSheetProperties(shouldDismissOnClickOutside = false),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 18.dp, top = 22.dp, end = 18.dp, bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(Iconos.Check, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
            Text(
                pluralStringResource(R.plurals.otra_serie_titulo, hechas, hechas),
                Modifier.padding(top = 4.dp).semantics { heading() },
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
            )
            Text(stringResource(R.string.otra_serie_texto), color = MaterialTheme.colorScheme.onSurfaceVariant)
            BotonPrincipal(
                stringResource(R.string.entreno_volver_lista),
                { responder(alVolver) },
                Modifier.padding(top = 20.dp, bottom = 4.dp),
            )
            TextButton({ responder(alSumar) }, Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text(stringResource(R.string.otra_serie_si))
            }
        }
    }
}

/** Lo que se usa poco. Terminar va aparte, para no tocarlo sin querer. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MenuEntrenamiento(
    estado: Entrenando,
    alAnotar: () -> Unit,
    alMover: (Int) -> Unit,
    alTerminar: () -> Unit,
    alCerrar: () -> Unit,
) {
    val hoja = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val alcance = rememberCoroutineScope()
    val opcion: @Composable (Int, Color, () -> Unit) -> Unit = { texto, color, accion ->
        Text(
            stringResource(texto),
            Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button) {
                    alcance.launch { hoja.hide() }.invokeOnCompletion {
                        alCerrar()
                        accion()
                    }
                }
                .heightIn(min = 52.dp)
                .padding(horizontal = 24.dp, vertical = 12.dp),
            color = color,
        )
    }
    // Se cierra tocando afuera, deslizando o con volver.
    ModalBottomSheet(onDismissRequest = alCerrar, sheetState = hoja, dragHandle = null) {
        val normal = MaterialTheme.colorScheme.onSurface
        Column(Modifier.verticalScroll(rememberScrollState()).padding(top = 16.dp, bottom = 12.dp)) {
            opcion(if (estado.nota == null) R.string.nota_escribir else R.string.nota_editar, normal, alAnotar)
            if (estado.siguiente != null) opcion(R.string.entreno_pasar, normal) { alMover(1) }
            if (estado.posicion > 1) opcion(R.string.entreno_anterior, normal) { alMover(-1) }
            HorizontalDivider(Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant)
            opcion(R.string.entreno_terminar_todo, MaterialTheme.colorScheme.error, alTerminar)
        }
    }
}

@Composable
private fun textoSugerencia(estado: Entrenando): String {
    val (valores, motivo) = estado.sugerencia
    val peso = valores.peso?.let { textoPeso(it) }.orEmpty()
    val series = estado.seriesObjetivo
    val meta = estado.valorObjetivo
    return when (motivo) {
        Motivo.PRIMERA_VEZ -> stringResource(
            if (estado.ejercicio.usaPeso) R.string.entreno_primera_vez else R.string.entreno_primera_vez_sin_peso,
        )
        Motivo.SUBIR -> stringResource(R.string.sugerencia_subir, peso)
        Motivo.SOBRAR -> stringResource(R.string.sugerencia_sobrar, peso)
        Motivo.CONFIRMAR -> stringResource(R.string.sugerencia_confirmar, peso, series, meta)
        Motivo.CONSOLIDAR -> stringResource(R.string.sugerencia_consolidar, peso)
        Motivo.COMPLETAR -> stringResource(R.string.sugerencia_completar, peso, meta, series)
        Motivo.ALIVIAR -> stringResource(R.string.sugerencia_aliviar, peso)
        Motivo.BAJAR -> stringResource(R.string.sugerencia_bajar, peso)
        Motivo.VOLVER -> if (valores.peso == null) {
            stringResource(R.string.sugerencia_volver_sin_peso, valores.valor)
        } else {
            stringResource(R.string.sugerencia_volver, peso)
        }
        Motivo.SUMAR -> stringResource(R.string.sugerencia_sumar)
        Motivo.MANTENER -> pluralStringResource(
            if (estado.ejercicio.esTiempo) {
                R.plurals.sugerencia_mantener_segundos
            } else {
                R.plurals.sugerencia_mantener_repeticiones
            },
            valores.valor,
            valores.valor,
            series,
        )
    }
}

@Composable
internal fun DialogoNota(nota: String?, alGuardar: (String) -> Unit, alCerrar: () -> Unit) {
    var texto by rememberSaveable { mutableStateOf(nota.orEmpty()) }
    AlertDialog(
        onDismissRequest = alCerrar,
        title = { Text(stringResource(R.string.nota_titulo)) },
        text = {
            OutlinedTextField(
                value = texto,
                onValueChange = { texto = it.take(LARGO_NOTA) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.nota_ejemplo)) },
                maxLines = 4,
            )
        },
        confirmButton = {
            TextButton({ alGuardar(texto) }) { Text(stringResource(R.string.guardar)) }
        },
        dismissButton = {
            TextButton(alCerrar) { Text(stringResource(R.string.cancelar)) }
        },
    )
}

@Composable
internal fun DialogoOpciones(opciones: List<Ejercicio>, alElegir: (String) -> Unit, alCerrar: () -> Unit) {
    AlertDialog(
        onDismissRequest = alCerrar,
        title = { Text(stringResource(R.string.opciones_titulo)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Parrafo(stringResource(R.string.opciones_texto))
                opciones.forEach {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        BotonSecundario(it.nombre, { alElegir(it.id) }, Modifier.fillMaxWidth().heightIn(min = 52.dp))
                        val musculos = it.musculos.map { m -> stringResource(m.nombre) }.joinToString(", ")
                        Text(
                            stringResource(R.string.ejercicio_trabaja, musculos),
                            Modifier.padding(horizontal = 8.dp),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(alCerrar) { Text(stringResource(R.string.cancelar)) }
        },
    )
}

private const val ESPERA_RESPUESTA = 600L
private const val LARGO_NOTA = 120
