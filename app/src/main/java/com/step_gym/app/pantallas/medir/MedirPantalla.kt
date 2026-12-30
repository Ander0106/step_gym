package com.step_gym.app.pantallas.medir

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.step_gym.app.R
import com.step_gym.app.core.LocalUnidad
import com.step_gym.app.core.diseno.Bloque
import com.step_gym.app.core.diseno.BotonPrincipal
import com.step_gym.app.core.diseno.Cabecera
import com.step_gym.app.core.diseno.CampoNumero
import com.step_gym.app.core.diseno.FilaBloque
import com.step_gym.app.core.diseno.Iconos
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
        topBar = { Cabecera(stringResource(R.string.medir_titulo), alVolver, Iconos.Cerrar) },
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
                .padding(horizontal = 18.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                CampoNumero(
                    etiqueta = stringResource(
                        if (LocalUnidad.current == UnidadPeso.LB) R.string.medir_libras else R.string.medir_kilos,
                    ),
                    texto = estado.peso,
                    alEscribir = viewModel::escribir,
                    alMover = viewModel::mover,
                    teclado = KeyboardType.Decimal,
                    pista = stringResource(R.string.medir_pista),
                    activo = estado.peso.isNotEmpty() || estado.anterior != null,
                )
                val anterior = estado.anterior
                val nota = when {
                    anterior != null ->
                        stringResource(R.string.medir_anterior, textoPeso(anterior.peso!!), textoFecha(anterior.fecha))
                    estado.peso.isEmpty() -> stringResource(R.string.medir_toca)
                    else -> null
                }
                nota?.let {
                    Text(
                        it,
                        Modifier.fillMaxWidth(),
                        color = suave,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            SeccionFoto(estado, alAbrirCamara) { viewModel.ponerFoto(null) }
            estado.error?.let {
                Text(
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
    val abrir = {
        val permiso = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
        if (permiso == PackageManager.PERMISSION_GRANTED) alAbrirCamara() else pedir.launch(Manifest.permission.CAMERA)
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        estado.fotoNueva?.let {
            FotoPrivada(
                it,
                stringResource(R.string.medir_foto_nueva),
                Modifier.fillMaxWidth().aspectRatio(3f / 4f).clip(MaterialTheme.shapes.large),
            )
        }
        Bloque {
            FilaBloque(
                stringResource(if (estado.fotoNueva == null) R.string.medir_agregar else R.string.medir_repetir),
                null,
                Modifier.clickable(role = Role.Button, onClick = abrir),
                detalle = stringResource(R.string.medir_foto_privada),
                inicio = { Icon(Iconos.Camara, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            )
            if (estado.fotoNueva != null) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                FilaBloque(
                    stringResource(R.string.medir_quitar),
                    null,
                    Modifier.clickable(role = Role.Button, onClick = alQuitar),
                    giro = null,
                )
            }
        }
        if (negado) {
            Text(stringResource(R.string.medir_sin_permiso))
            TextButton({
                val ajustes = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                context.startActivity(ajustes.setData(Uri.fromParts("package", context.packageName, null)))
            }) { Text(stringResource(R.string.medir_abrir_ajustes)) }
        }
    }
}
