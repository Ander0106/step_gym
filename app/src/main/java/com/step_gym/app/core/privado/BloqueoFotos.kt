package com.step_gym.app.core.privado

import android.app.Activity
import android.app.KeyguardManager
import android.os.Build
import android.view.WindowManager
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.step_gym.app.R
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Si ya se confirmó la identidad. Se olvida al salir de la app: no se guarda en ningún lado. */
@Singleton
class BloqueoFotos @Inject constructor() {
    private val _abierto = MutableStateFlow(false)
    val abierto: StateFlow<Boolean> = _abierto

    fun abrir() {
        _abierto.value = true
    }

    fun cerrar() {
        _abierto.value = false
    }
}

class Identidad(
    /** Si el teléfono tiene PIN, patrón, huella o rostro. */
    val disponible: () -> Boolean,
    /** Pide el bloqueo del teléfono y sigue solo si es correcto. */
    val confirmar: (alConfirmar: () -> Unit) -> Unit,
)

/**
 * Usa la pantalla de bloqueo del propio teléfono, que existe en todas las versiones que admite la app.
 * La app nunca ve ni guarda el PIN. Si el teléfono ya no tiene bloqueo, no hay nada que pedir y sigue.
 */
@Composable
fun rememberIdentidad(): Identidad {
    val context = LocalContext.current
    val titulo = stringResource(R.string.bloqueo_titulo)
    val texto = stringResource(R.string.bloqueo_texto)
    var pendiente by remember { mutableStateOf<(() -> Unit)?>(null) }
    val pedir = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (it.resultCode == Activity.RESULT_OK) pendiente?.invoke()
        pendiente = null
    }
    return remember(context, titulo, texto, pedir) {
        val guardia = context.getSystemService(KeyguardManager::class.java)
        Identidad(
            disponible = { guardia.isDeviceSecure },
            confirmar = { alConfirmar ->
                @Suppress("DEPRECATION")
                val pantalla = guardia.createConfirmDeviceCredentialIntent(titulo, texto)
                if (pantalla == null) {
                    alConfirmar()
                } else {
                    pendiente = alConfirmar
                    pedir.launch(pantalla)
                }
            },
        )
    }
}

/** Mientras [activo], la vista de apps recientes no muestra el contenido. */
@Composable
fun OcultarEnRecientes(activo: Boolean) {
    val activity = LocalActivity.current ?: return
    LaunchedEffect(activity, activo) {
        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> activity.setRecentsScreenshotEnabled(!activo)
            // Antes de Android 13 la única forma también impide las capturas de pantalla.
            activo -> activity.window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
            else -> activity.window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }
}
