package com.step_gym.app.pantallas.entrenamiento

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.step_gym.app.R
import com.step_gym.app.core.diseno.BotonSecundario
import com.step_gym.app.core.diseno.Opciones
import com.step_gym.app.core.diseno.Parrafo
import com.step_gym.app.core.diseno.Tarjeta
import com.step_gym.app.core.diseno.Titulo
import com.step_gym.app.core.nombre
import com.step_gym.app.core.textoFecha
import com.step_gym.app.core.textoPeso
import com.step_gym.app.core.textoSeries
import com.step_gym.app.pantallas.entrenamiento.EntrenamientoEstado.Entrenando
import com.step_gym.dominio.modelo.Ejercicio
import com.step_gym.dominio.modelo.Esfuerzo
import com.step_gym.dominio.reglas.Motivo

/** Lo que hizo la última vez, qué hacer hoy y por qué. */
@Composable
internal fun Guia(estado: Entrenando) {
    val suave = MaterialTheme.colorScheme.onSurfaceVariant
    val ejercicio = estado.ejercicio
    val motivo = estado.sugerencia.motivo
    Tarjeta {
        estado.ultimaVez?.let {
            Text(
                stringResource(R.string.entreno_ultima_vez, textoFecha(it.fecha)),
                color = suave,
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                textoSeries(it.series, ejercicio.medicion),
                Modifier.padding(bottom = 6.dp),
                style = MaterialTheme.typography.titleMedium,
            )
        }
        Parrafo(textoSugerencia(estado))
        // Estos dos textos ya dicen el objetivo.
        if (motivo != Motivo.CONFIRMAR && motivo != Motivo.COMPLETAR) {
            Parrafo(
                stringResource(
                    if (ejercicio.esTiempo) {
                        R.string.entreno_objetivo_segundos
                    } else {
                        R.string.entreno_objetivo_repeticiones
                    },
                    estado.valorObjetivo,
                ),
                color = suave,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        estado.nota?.let {
            Parrafo(stringResource(R.string.nota_tuya, it), Modifier.padding(top = 6.dp))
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
        Motivo.CONFIRMAR -> stringResource(R.string.sugerencia_confirmar, peso, series, meta)
        Motivo.CONSOLIDAR -> stringResource(R.string.sugerencia_consolidar, peso)
        Motivo.COMPLETAR -> stringResource(R.string.sugerencia_completar, peso, meta, series)
        Motivo.ALIVIAR -> stringResource(R.string.sugerencia_aliviar, peso)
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

/** Opcional. Sirve para no sugerir más peso a quien terminó sin nada de margen. */
@Composable
internal fun PreguntaEsfuerzo(estado: Entrenando, alElegir: (Esfuerzo) -> Unit) {
    val esTiempo = estado.ejercicio.esTiempo
    Tarjeta {
        Titulo(stringResource(if (esTiempo) R.string.esfuerzo_segundos else R.string.esfuerzo_repeticiones))
        Opciones(
            opciones = Esfuerzo.entries.map {
                it to stringResource(
                    when (it) {
                        Esfuerzo.LIMITE -> if (esTiempo) R.string.esfuerzo_ninguno else R.string.esfuerzo_ninguna
                        Esfuerzo.POCO_MARGEN -> if (esTiempo) R.string.esfuerzo_unos_5 else R.string.esfuerzo_1_o_2
                        Esfuerzo.CON_MARGEN -> if (esTiempo) R.string.esfuerzo_10_o_mas else R.string.esfuerzo_3_o_mas
                    },
                )
            },
            elegida = estado.esfuerzo,
            alElegir = alElegir,
            modifier = Modifier.padding(top = 10.dp),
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

private const val LARGO_NOTA = 120
