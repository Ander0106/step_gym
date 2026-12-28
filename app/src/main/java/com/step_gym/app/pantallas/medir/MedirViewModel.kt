package com.step_gym.app.pantallas.medir

import android.database.SQLException
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.step_gym.dominio.contrato.MedicionRepository
import com.step_gym.dominio.contrato.PreferenciasRepository
import com.step_gym.dominio.contrato.Reloj
import com.step_gym.dominio.modelo.MedicionCorporal
import com.step_gym.dominio.modelo.Peso
import com.step_gym.dominio.modelo.UnidadPeso
import com.step_gym.dominio.reglas.pesoCorporalPosible
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ErrorMedir { VACIO, PESO, GUARDAR }

data class MedirEstado(
    val peso: String,
    /** Último peso de otro día, como referencia. */
    val anterior: MedicionCorporal?,
    val fotoNueva: ByteArray?,
    val error: ErrorMedir?,
)

@HiltViewModel
class MedirViewModel @Inject constructor(
    private val mediciones: MedicionRepository,
    private val preferencias: PreferenciasRepository,
    private val reloj: Reloj,
    private val guardado: SavedStateHandle,
) : ViewModel() {
    /** Null mientras no se toque el número. */
    private val escrito = guardado.getStateFlow<String?>(PESO, null)
    private val foto = MutableStateFlow<ByteArray?>(null)
    private val error = MutableStateFlow<ErrorMedir?>(null)
    private var guardando = false

    /** Null mientras carga. */
    val estado: StateFlow<MedirEstado?> =
        combine(mediciones.mediciones, preferencias.unidad, escrito, foto, error) { medidas, unidad, escrito, foto, error ->
            // Si ya se pesó hoy, parte de ese peso: así una foto nueva también lo lleva.
            val hoy = medidas.find { it.fecha == reloj.hoy() && it.peso != null }
            MedirEstado(
                peso = escrito ?: hoy?.peso?.en(unidad)?.texto().orEmpty(),
                anterior = medidas.firstOrNull { it.fecha != reloj.hoy() && it.peso != null },
                fotoNueva = foto,
                error = error,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun escribir(texto: String) {
        error.value = null
        guardado[PESO] = texto
    }

    /** De a 0,1 kg o 0,2 lb. Si está vacío, parte del último peso. */
    fun mover(pasos: Int) {
        val actual = estado.value ?: return
        viewModelScope.launch {
            val unidad = preferencias.unidad.first()
            val desde = Peso.leer(actual.peso, unidad) ?: actual.anterior?.peso?.en(unidad) ?: return@launch
            val paso = if (unidad == UnidadPeso.LB) 20 else 10
            escribir(Peso((desde.centesimas + pasos * paso).coerceAtLeast(0), unidad).texto())
        }
    }

    fun ponerFoto(jpeg: ByteArray?) {
        error.value = null
        foto.value = jpeg
    }

    fun guardar(alGuardar: () -> Unit) {
        if (guardando) return
        guardando = true
        viewModelScope.launch {
            try {
                val texto = estado.value?.peso.orEmpty().trim()
                val peso = Peso.leer(texto, preferencias.unidad.first())
                when {
                    texto.isNotEmpty() && (peso == null || !pesoCorporalPosible(peso)) -> error.value = ErrorMedir.PESO
                    // El peso que ya estaba, sin nada nuevo, no se guarda otra vez.
                    foto.value == null && (peso == null || escrito.value == null) ->
                        error.value = ErrorMedir.VACIO
                    else -> {
                        mediciones.guardar(peso, foto.value)
                        alGuardar()
                    }
                }
            } catch (_: IOException) {
                // Por ejemplo, sin espacio en el teléfono. Lo escrito y la foto siguen en pantalla.
                error.value = ErrorMedir.GUARDAR
            } catch (_: SQLException) {
                error.value = ErrorMedir.GUARDAR
            } finally {
                guardando = false
            }
        }
    }

    private companion object {
        const val PESO = "peso"
    }
}
