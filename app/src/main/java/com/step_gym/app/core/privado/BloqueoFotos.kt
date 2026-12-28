package com.step_gym.app.core.privado

import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import android.hardware.biometrics.BiometricManager.Authenticators
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import android.view.WindowManager
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.LifecycleResumeEffect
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
 * Pide la huella o el rostro, con el PIN del teléfono como respaldo por si el sensor falla.
 * La app nunca ve ni guarda ninguno. Si el teléfono ya no tiene bloqueo, no hay nada que pedir y sigue.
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
    val guardia = remember(context) { context.getSystemService(KeyguardManager::class.java) }
    // Se vuelve a mirar al regresar, por si lo activó o lo quitó en los ajustes del teléfono.
    var seguro by remember { mutableStateOf(guardia.isDeviceSecure) }
    LifecycleResumeEffect(guardia) {
        seguro = guardia.isDeviceSecure
        onPauseOrDispose {}
    }
    return remember(context, titulo, texto, pedir) {
        fun conPantalla(alConfirmar: () -> Unit) {
            @Suppress("DEPRECATION")
            val pantalla = guardia.createConfirmDeviceCredentialIntent(titulo, texto)
            if (pantalla == null) {
                alConfirmar()
            } else {
                pendiente = alConfirmar
                pedir.launch(pantalla)
            }
        }
        Identidad(
            disponible = { seguro },
            confirmar = { alConfirmar ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && guardia.isDeviceSecure) {
                    pedirHuella(context, titulo, texto, alConfirmar) { conPantalla(alConfirmar) }
                } else {
                    conPantalla(alConfirmar)
                }
            },
        )
    }
}

/** Ventana de huella o rostro de Android. Si no se puede usar, llama a [alFallar]; si la persona cancela, no hace nada. */
@RequiresApi(Build.VERSION_CODES.R)
private fun pedirHuella(
    context: Context,
    titulo: String,
    texto: String,
    alConfirmar: () -> Unit,
    alFallar: () -> Unit,
) {
    val respuesta = object : BiometricPrompt.AuthenticationCallback() {
        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) = alConfirmar()

        override fun onAuthenticationError(errorCode: Int, errString: CharSequence?) {
            if (errorCode in SIN_SENSOR) alFallar()
        }
    }
    BiometricPrompt.Builder(context)
        .setTitle(titulo)
        .setSubtitle(texto)
        .setAllowedAuthenticators(Authenticators.BIOMETRIC_WEAK or Authenticators.DEVICE_CREDENTIAL)
        .build()
        .authenticate(CancellationSignal(), context.mainExecutor, respuesta)
}

private val SIN_SENSOR = setOf(
    BiometricPrompt.BIOMETRIC_ERROR_HW_UNAVAILABLE,
    BiometricPrompt.BIOMETRIC_ERROR_HW_NOT_PRESENT,
    BiometricPrompt.BIOMETRIC_ERROR_NO_BIOMETRICS,
    BiometricPrompt.BIOMETRIC_ERROR_UNABLE_TO_PROCESS,
)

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
