package com.step_gym.app.pantallas.datos

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.step_gym.app.R
import com.step_gym.app.core.diseno.BotonPrincipal
import com.step_gym.app.core.diseno.ColorAviso
import com.step_gym.app.core.diseno.FilaInterruptor
import com.step_gym.app.core.diseno.Iconos
import com.step_gym.app.core.diseno.Parrafo
import com.step_gym.app.core.diseno.Tarjeta
import com.step_gym.app.core.diseno.Titulo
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
        topBar = {
            IconButton(
                alVolver,
                Modifier.statusBarsPadding().padding(horizontal = 8.dp).size(48.dp),
                enabled = !trabajando,
            ) { Icon(Iconos.Volver, contentDescription = stringResource(R.string.volver)) }
        },
    ) { margen ->
        Column(
            Modifier.fillMaxSize().padding(margen).verticalScroll(rememberScrollState()).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                stringResource(R.string.datos_titulo),
                Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Parrafo(stringResource(R.string.datos_donde), color = suave)
            Tarjeta {
                Titulo(stringResource(R.string.datos_exportar))
                Parrafo(stringResource(R.string.datos_exportar_texto), Modifier.padding(top = 6.dp), color = suave)
                FilaInterruptor(stringResource(R.string.datos_con_fotos), conFotos, { conFotos = it })
                if (conFotos) {
                    Parrafo(stringResource(R.string.datos_aviso_fotos), Modifier.padding(bottom = 10.dp), color = ColorAviso)
                }
                val elegirLugar = { guardarEn.launch(viewModel.nombreArchivo()) }
                BotonPrincipal(
                    stringResource(if (trabajando) R.string.datos_trabajando else R.string.datos_exportar_boton),
                    {
                        when {
                            trabajando -> Unit
                            conFotos && bloqueadas -> identidad.confirmar(elegirLugar)
                            else -> elegirLugar()
                        }
                    },
                )
            }
            val aviso = when (estado) {
                EstadoDatos.EXPORTADO -> R.string.datos_exportado
                EstadoDatos.ERROR_EXPORTAR -> R.string.datos_error_exportar
                EstadoDatos.ERROR_BORRAR -> R.string.datos_error_borrar
                else -> null
            }
            aviso?.let {
                Parrafo(
                    stringResource(it),
                    Modifier.semantics { liveRegion = LiveRegionMode.Assertive },
                    color = if (estado == EstadoDatos.EXPORTADO) {
                        MaterialTheme.colorScheme.tertiary
                    } else {
                        MaterialTheme.colorScheme.error
                    },
                )
            }
            Tarjeta {
                Titulo(stringResource(R.string.datos_borrar))
                Parrafo(stringResource(R.string.datos_borrar_texto), Modifier.padding(vertical = 6.dp), color = suave)
                TextButton({ confirmar = true }, enabled = !trabajando) {
                    Text(stringResource(R.string.datos_borrar_boton), color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
    if (confirmar) {
        AlertDialog(
            onDismissRequest = { confirmar = false },
            title = { Text(stringResource(R.string.datos_confirmar)) },
            text = { Parrafo(stringResource(R.string.datos_confirmar_texto)) },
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
