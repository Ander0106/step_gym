package com.step_gym.app.pantallas.medir

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.step_gym.app.R
import com.step_gym.app.core.LocalUnidad
import com.step_gym.app.core.diseno.BotonPrincipal
import com.step_gym.app.core.diseno.BotonSecundario
import com.step_gym.app.core.diseno.CampoNumero
import com.step_gym.app.core.diseno.ColorAviso
import com.step_gym.app.core.diseno.Iconos
import com.step_gym.app.core.diseno.Parrafo
import com.step_gym.app.core.diseno.Tarjeta
import com.step_gym.app.core.diseno.Titulo
import com.step_gym.app.core.privado.FotoPrivada
import com.step_gym.app.core.textoFecha
import com.step_gym.app.core.textoPeso
import com.step_gym.dominio.modelo.UnidadPeso
import kotlinx.coroutines.launch

@Composable
fun MedirPantalla(alVolver: () -> Unit, viewModel: MedirViewModel = hiltViewModel()) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    var camara by rememberSaveable { mutableStateOf(false) }
    val actual = estado ?: return
    if (camara) {
        CamaraPantalla(
            alTomar = {
                viewModel.ponerFoto(it)
                camara = false
            },
            alCerrar = { camara = false },
        )
    } else {
        Contenido(actual, viewModel, alVolver) { camara = true }
    }
}

@Composable
private fun Contenido(estado: MedirEstado, viewModel: MedirViewModel, alVolver: () -> Unit, alAbrirCamara: () -> Unit) {
    val suave = MaterialTheme.colorScheme.onSurfaceVariant
    Scaffold(
        topBar = {
            IconButton(alVolver, Modifier.statusBarsPadding().padding(horizontal = 8.dp).size(48.dp)) {
                Icon(Iconos.Cerrar, contentDescription = stringResource(R.string.volver))
            }
        },
        bottomBar = {
            BotonPrincipal(
                stringResource(R.string.guardar),
                { viewModel.guardar(alVolver) },
                Modifier.navigationBarsPadding().padding(horizontal = 18.dp, vertical = 10.dp),
            )
        },
    ) { margen ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(margen)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                stringResource(R.string.medir_titulo),
                Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Tarjeta {
                CampoNumero(
                    etiqueta = stringResource(
                        if (LocalUnidad.current == UnidadPeso.LB) R.string.medir_libras else R.string.medir_kilos,
                    ),
                    texto = estado.peso,
                    alEscribir = viewModel::escribir,
                    alMover = viewModel::mover,
                    teclado = KeyboardType.Decimal,
                    modifier = Modifier.fillMaxWidth(),
                )
                estado.anterior?.let { anterior ->
                    Text(
                        stringResource(R.string.medir_anterior, textoPeso(anterior.peso!!), textoFecha(anterior.fecha)),
                        Modifier.padding(top = 10.dp),
                        color = suave,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
            SeccionFoto(estado, alAbrirCamara) { viewModel.ponerFoto(null) }
            estado.error?.let {
                Parrafo(
                    stringResource(
                        when (it) {
                            ErrorMedir.VACIO -> R.string.medir_error_vacio
                            ErrorMedir.PESO -> R.string.medir_error_peso
                            ErrorMedir.GUARDAR -> R.string.medir_error_guardar
                        },
                    ),
                    Modifier.semantics { liveRegion = LiveRegionMode.Assertive },
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

@Composable
private fun SeccionFoto(estado: MedirEstado, alAbrirCamara: () -> Unit, alQuitar: () -> Unit) {
    val context = LocalContext.current
    var negado by rememberSaveable { mutableStateOf(false) }
    val pedir = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { permitido ->
        negado = !permitido
        if (permitido) alAbrirCamara()
    }
    Tarjeta {
        Titulo(stringResource(R.string.medir_foto))
        Parrafo(
            stringResource(R.string.medir_foto_privada),
            Modifier.padding(vertical = 6.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        estado.fotoNueva?.let {
            FotoPrivada(
                it,
                stringResource(R.string.medir_foto_nueva),
                Modifier.fillMaxWidth().aspectRatio(3f / 4f).clip(MaterialTheme.shapes.large),
            )
            TextButton(alQuitar) { Text(stringResource(R.string.medir_quitar)) }
        }
        if (estado.hayFotoHoy) {
            Parrafo(stringResource(R.string.medir_reemplaza), Modifier.padding(bottom = 6.dp), color = ColorAviso)
        }
        BotonSecundario(
            stringResource(if (estado.fotoNueva == null) R.string.medir_tomar else R.string.medir_repetir),
            {
                val permiso = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
                if (permiso == PackageManager.PERMISSION_GRANTED) alAbrirCamara() else pedir.launch(Manifest.permission.CAMERA)
            },
            Modifier.fillMaxWidth(),
        )
        if (negado) {
            Parrafo(stringResource(R.string.medir_sin_permiso), Modifier.padding(top = 10.dp))
            TextButton({
                val ajustes = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                context.startActivity(ajustes.setData(Uri.fromParts("package", context.packageName, null)))
            }) { Text(stringResource(R.string.medir_abrir_ajustes)) }
        }
    }
}
