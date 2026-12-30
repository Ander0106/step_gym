package com.step_gym.app.pantallas.datos

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.step_gym.app.R
import com.step_gym.app.core.diseno.Bloque
import com.step_gym.app.core.diseno.Cabecera
import com.step_gym.app.core.diseno.ColorAviso
import com.step_gym.app.core.diseno.FilaBloque
import com.step_gym.app.core.diseno.FilaInterruptor
import com.step_gym.app.core.privado.rememberIdentidad
import kotlinx.coroutines.launch

@Composable
fun DatosPantalla(alVolver: () -> Unit, alBorrarTodo: () -> Unit, viewModel: DatosViewModel = hiltViewModel()) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val bloqueadas by viewModel.fotosBloqueadas.collectAsStateWithLifecycle()
    val identidad = rememberIdentidad()
    val trabajando = estado == EstadoDatos.TRABAJANDO
    val suave = MaterialTheme.colorScheme.onSurfaceVariant
    var conFotos by rememberSaveable { mutableStateOf(false) }
    var confirmar by rememberSaveable { mutableStateOf(false) }
    val guardarEn = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) {
        if (it != null) viewModel.exportar(it, conFotos)
    }
    // Salir a la mitad dejaría el archivo incompleto.
    BackHandler(enabled = trabajando) {}
    Scaffold(
        topBar = { Cabecera(stringResource(R.string.datos_titulo), alVolver, activo = !trabajando) },
    ) { margen ->
        Column(
            Modifier.fillMaxSize().padding(margen).verticalScroll(rememberScrollState()).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(stringResource(R.string.datos_donde), color = suave)
            Subtitulo(stringResource(R.string.datos_exportar))
            Bloque {
                FilaInterruptor(stringResource(R.string.datos_con_fotos), conFotos, { conFotos = it })
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                val elegirLugar = { guardarEn.launch(viewModel.nombreArchivo()) }
                FilaBloque(
                    stringResource(if (trabajando) R.string.datos_trabajando else R.string.datos_exportar_boton),
                    null,
                    Modifier.clickable(enabled = !trabajando, role = Role.Button) {
                        if (conFotos && bloqueadas) identidad.confirmar(elegirLugar) else elegirLugar()
                    },
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            if (conFotos) Text(stringResource(R.string.datos_aviso_fotos), color = ColorAviso)
            Text(stringResource(R.string.datos_exportar_texto), color = suave, style = MaterialTheme.typography.bodyMedium)
            val aviso = when (estado) {
                EstadoDatos.EXPORTADO -> R.string.datos_exportado
                EstadoDatos.ERROR_EXPORTAR -> R.string.datos_error_exportar
                EstadoDatos.ERROR_BORRAR -> R.string.datos_error_borrar
                else -> null
            }
            aviso?.let {
                Text(
                    stringResource(it),
                    Modifier.semantics { liveRegion = LiveRegionMode.Assertive },
                    color = if (estado == EstadoDatos.EXPORTADO) {
                        MaterialTheme.colorScheme.tertiary
                    } else {
                        MaterialTheme.colorScheme.error
                    },
                )
            }
            Subtitulo(stringResource(R.string.datos_borrar), Modifier.padding(top = 14.dp))
            Bloque {
                FilaBloque(
                    stringResource(R.string.datos_borrar_boton),
                    null,
                    Modifier.clickable(enabled = !trabajando, role = Role.Button) { confirmar = true },
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
    if (confirmar) {
        AlertDialog(
            onDismissRequest = { confirmar = false },
            title = { Text(stringResource(R.string.datos_confirmar)) },
            text = { Text(stringResource(R.string.datos_confirmar_texto)) },
            confirmButton = {
                TextButton({
                    confirmar = false
                    viewModel.borrarTodo(alBorrarTodo)
                }) { Text(stringResource(R.string.datos_confirmar_boton), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton({ confirmar = false }) { Text(stringResource(R.string.cancelar)) } },
        )
    }
}

@Composable
private fun Subtitulo(texto: String, modifier: Modifier = Modifier) = Text(
    texto,
    modifier.semantics { heading() },
    fontWeight = FontWeight.SemiBold,
    style = MaterialTheme.typography.titleMedium,
)
