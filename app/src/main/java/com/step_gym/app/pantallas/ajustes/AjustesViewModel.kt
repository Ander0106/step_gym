package com.step_gym.app.pantallas.ajustes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.step_gym.dominio.contrato.PreferenciasRepository
import com.step_gym.dominio.modelo.ColorApp
import com.step_gym.dominio.modelo.UnidadPeso
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class AjustesViewModel @Inject constructor(
    private val preferencias: PreferenciasRepository,
) : ViewModel() {

    /** Null mientras se lee el color guardado. */
    val color: StateFlow<ColorApp?> =
        preferencias.color.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** Null mientras se lee la unidad guardada. */
    val unidad: StateFlow<UnidadPeso?> =
        preferencias.unidad.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val bloquearFotos: StateFlow<Boolean> =
        preferencias.bloquearFotos.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    fun bloquearFotos(activo: Boolean) {
        viewModelScope.launch { preferencias.cambiarBloqueo(activo) }
    }

    fun elegir(color: ColorApp) {
        viewModelScope.launch { preferencias.cambiarColor(color) }
    }

    fun elegir(unidad: UnidadPeso) {
        viewModelScope.launch { preferencias.cambiarUnidad(unidad) }
    }
}
