package com.step_gym.app.pantallas.ejercicio

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.step_gym.dominio.contrato.CatalogoRepository
import com.step_gym.dominio.contrato.NotaRepository
import com.step_gym.dominio.contrato.SesionRepository
import com.step_gym.dominio.modelo.Ejercicio
import com.step_gym.dominio.modelo.Registro
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class EjercicioEstado(
    val ejercicio: Ejercicio,
    /** Del más antiguo al más reciente. */
    val historial: List<Registro>,
    val nota: String?,
    val alternativas: List<Ejercicio>,
)

@HiltViewModel
class EjercicioViewModel @Inject constructor(
    sesiones: SesionRepository,
    catalogo: CatalogoRepository,
    notas: NotaRepository,
    guardado: SavedStateHandle,
) : ViewModel() {
    private val _estado = MutableStateFlow<EjercicioEstado?>(null)

    /** Null mientras carga. */
    val estado: StateFlow<EjercicioEstado?> = _estado.asStateFlow()

    init {
        val id = checkNotNull(guardado.get<String>(ID))
        viewModelScope.launch {
            val todos = catalogo.catalogo()
            _estado.value = todos.ejercicio(id)?.let {
                EjercicioEstado(
                    ejercicio = it,
                    historial = sesiones.historial(id, SESIONES_VISIBLES).reversed(),
                    nota = notas.notas.first()[id],
                    alternativas = it.alternativas.mapNotNull(todos::ejercicio),
                )
            }
        }
    }

    companion object {
        const val ID = "ejercicioId"
        private const val SESIONES_VISIBLES = 6
    }
}
