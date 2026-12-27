package com.step_gym.app.pantallas.datos

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.step_gym.app.core.privado.BloqueoFotos
import com.step_gym.dominio.contrato.DatosPersonales
import com.step_gym.dominio.contrato.PreferenciasRepository
import com.step_gym.dominio.contrato.Reloj
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class EstadoDatos { LIBRE, TRABAJANDO, EXPORTADO, ERROR_EXPORTAR, ERROR_BORRAR }

@HiltViewModel
class DatosViewModel @Inject constructor(
    private val datos: DatosPersonales,
    preferencias: PreferenciasRepository,
    private val bloqueo: BloqueoFotos,
    private val reloj: Reloj,
    @param:ApplicationContext private val context: Context,
) : ViewModel() {
    private val _estado = MutableStateFlow(EstadoDatos.LIBRE)
    val estado: StateFlow<EstadoDatos> = _estado

    /** Si hay que confirmar la identidad antes de sacar las fotos de la app. */
    val fotosBloqueadas: StateFlow<Boolean> =
        combine(preferencias.bloquearFotos, bloqueo.abierto) { activo, abierto -> activo && !abierto }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)

    fun nombreArchivo() = "step_gym_${reloj.hoy()}.zip"

    /** [destino] lo eligió la persona en la pantalla de Android. */
    fun exportar(destino: Uri, conFotos: Boolean) = trabajar(EstadoDatos.ERROR_EXPORTAR) {
        try {
            withContext(Dispatchers.IO) {
                val salida = context.contentResolver.openOutputStream(destino, "wt")
                    ?: throw IOException("No se pudo abrir el archivo")
                datos.exportar(salida, conFotos)
            }
            _estado.value = EstadoDatos.EXPORTADO
        } catch (e: Exception) {
            // Un archivo a medias parecería una copia válida.
            withContext(NonCancellable + Dispatchers.IO) {
                runCatching { DocumentsContract.deleteDocument(context.contentResolver, destino) }
            }
            throw e
        }
    }

    fun borrarTodo(alBorrar: () -> Unit) = trabajar(EstadoDatos.ERROR_BORRAR) {
        datos.borrarTodo()
        bloqueo.cerrar()
        _estado.value = EstadoDatos.LIBRE
        alBorrar()
    }

    private fun trabajar(siFalla: EstadoDatos, accion: suspend () -> Unit) {
        if (_estado.value == EstadoDatos.TRABAJANDO) return
        _estado.value = EstadoDatos.TRABAJANDO
        viewModelScope.launch {
            try {
                accion()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _estado.value = siFalla
            }
        }
    }
}
