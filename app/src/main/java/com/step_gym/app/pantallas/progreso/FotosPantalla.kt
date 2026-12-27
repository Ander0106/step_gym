package com.step_gym.app.pantallas.progreso

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.step_gym.app.R
import com.step_gym.app.core.diseno.Iconos
import com.step_gym.app.core.diseno.Parrafo
import com.step_gym.app.core.privado.FotoPrivada
import com.step_gym.app.core.privado.FotosBloqueadas
import com.step_gym.app.core.privado.rememberIdentidad
import com.step_gym.app.core.textoFecha
import com.step_gym.app.core.textoFechaCorta
import com.step_gym.dominio.modelo.MedicionCorporal
import java.time.LocalDate
import kotlinx.coroutines.flow.first

@Composable
fun FotosPantalla(alVolver: () -> Unit, viewModel: ProgresoViewModel = hiltViewModel()) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val identidad = rememberIdentidad()
    Scaffold(
        topBar = {
            IconButton(alVolver, Modifier.statusBarsPadding().padding(horizontal = 8.dp).size(48.dp)) {
                Icon(Iconos.Volver, contentDescription = stringResource(R.string.volver))
            }
        },
    ) { margen ->
        estado?.let { actual ->
            Column(
                Modifier.fillMaxSize().padding(margen).verticalScroll(rememberScrollState()).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    stringResource(R.string.progreso_fotos),
                    Modifier.semantics { heading() },
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                when {
                    actual.fotosBloqueadas -> FotosBloqueadas({ identidad.confirmar(viewModel::abrirFotos) })
                    actual.fotos.isEmpty() -> Parrafo(stringResource(R.string.progreso_sin_fotos))
                    else -> Comparar(actual.fotos, viewModel::borrarFoto)
                }
            }
        }
    }
}

/** Dos fotos lado a lado. Se toca un lado y después la foto que va ahí. */
@Composable
private fun Comparar(fotos: List<MedicionCorporal>, alBorrar: (LocalDate) -> Unit) {
    var izquierda by rememberSaveable { mutableStateOf<String?>(null) }
    var derecha by rememberSaveable { mutableStateOf<String?>(null) }
    var enDerecha by rememberSaveable { mutableStateOf(true) }
    var borrar by rememberSaveable { mutableStateOf(false) }
    val antes = fotos.find { it.fecha.toString() == izquierda } ?: fotos.first()
    val ahora = fotos.find { it.fecha.toString() == derecha } ?: fotos.last()
    val activa = if (enDerecha || fotos.size == 1) ahora else antes
    val borde = Modifier.border(2.dp, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.large)

    if (fotos.size == 1) {
        FotoConFecha(ahora)
        Parrafo(stringResource(R.string.fotos_una), color = MaterialTheme.colorScheme.onSurfaceVariant)
    } else {
        Parrafo(stringResource(R.string.fotos_ayuda), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(antes to false, ahora to true).forEach { (foto, lado) ->
                FotoConFecha(
                    foto,
                    Modifier
                        .weight(1f)
                        .clip(MaterialTheme.shapes.large)
                        .semantics { selected = enDerecha == lado }
                        .clickable { enDerecha = lado }
                        .then(if (enDerecha == lado) borde else Modifier),
                )
            }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(fotos.reversed(), key = { it.fecha.toString() }) { foto ->
                val fecha = foto.fecha.toString()
                FotoConFecha(
                    foto,
                    Modifier
                        .width(92.dp)
                        .clip(MaterialTheme.shapes.large)
                        .clickable { if (enDerecha) derecha = fecha else izquierda = fecha }
                        .then(if (foto == activa) borde else Modifier),
                    lado = 300,
                )
            }
        }
    }
    TextButton({ borrar = true }) {
        Text(
            stringResource(R.string.fotos_borrar, textoFechaCorta(activa.fecha)),
            color = MaterialTheme.colorScheme.error,
        )
    }
    if (borrar) {
        ConfirmarBorrado(
            titulo = stringResource(R.string.fotos_borrar_titulo),
            texto = stringResource(R.string.fotos_borrar_texto, textoFecha(activa.fecha)),
            alCancelar = { borrar = false },
            alBorrar = {
                alBorrar(activa.fecha)
                borrar = false
            },
        )
    }
}

@Composable
internal fun FotoConFecha(medicion: MedicionCorporal, modifier: Modifier = Modifier, lado: Int = 1_000) {
    val ruta = medicion.foto ?: return
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        FotoPrivada(
            ruta,
            stringResource(R.string.fotos_leida, textoFecha(medicion.fecha)),
            Modifier.fillMaxWidth().aspectRatio(3f / 4f).clip(MaterialTheme.shapes.large),
            lado,
        )
        Text(
            textoFechaCorta(medicion.fecha),
            Modifier.padding(4.dp).clearAndSetSemantics {},
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
internal fun ConfirmarBorrado(titulo: String, texto: String, alCancelar: () -> Unit, alBorrar: () -> Unit) {
    AlertDialog(
        onDismissRequest = alCancelar,
        title = { Text(titulo) },
        text = { Parrafo(texto) },
        confirmButton = {
            TextButton(alBorrar) {
                Text(stringResource(R.string.borrar), color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = { TextButton(alCancelar) { Text(stringResource(R.string.cancelar)) } },
    )
}
