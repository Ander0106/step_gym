package com.step_gym.app.pantallas.ajustes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.step_gym.dominio.contrato.AvisoRecordatorio
import com.step_gym.dominio.contrato.PreferenciasRepository
import com.step_gym.dominio.modelo.PlanElegido
import com.step_gym.dominio.modelo.Recordatorio
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class RecordatorioViewModel @Inject constructor(
    private val preferencias: PreferenciasRepository,
    private val aviso: AvisoRecordatorio,
) : ViewModel() {
    /** Null mientras carga. La primera vez propone días según el plan. */
    val recordatorio: StateFlow<Recordatorio?> =
        combine(preferencias.recordatorio, preferencias.plan) { guardado, plan ->
            guardado ?: Recordatorio.sugerido(plan?.dias ?: PlanElegido.DIAS_INICIAL)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun cambiar(recordatorio: Recordatorio) {
        viewModelScope.launch {
            preferencias.cambiarRecordatorio(recordatorio)
            aviso.programar(recordatorio)
        }
    }
}
