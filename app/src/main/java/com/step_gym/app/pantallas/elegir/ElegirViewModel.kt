package com.step_gym.app.pantallas.elegir

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.step_gym.dominio.contrato.CatalogoRepository
import com.step_gym.dominio.contrato.PreferenciasRepository
import com.step_gym.dominio.contrato.Reloj
import com.step_gym.dominio.contrato.SesionRepository
import com.step_gym.dominio.modelo.Zona
import com.step_gym.dominio.reglas.inicioDelDescanso
import com.step_gym.dominio.reglas.proximasRutinas
import com.step_gym.dominio.reglas.zonasRecientes
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class EjercicioElegido(val nombre: String, val series: Int)

data class ElegirEstado(
    val zona: Zona,
    /** La entrenó hoy o ayer. */
    val reciente: Boolean,
    /** Es la que tocaba, así que el plan avanza. */
    val cuentaParaElPlan: Boolean,
    val ejercicios: List<EjercicioElegido>,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ElegirViewModel @Inject constructor(
    private val sesiones: SesionRepository,
    private val catalogo: CatalogoRepository,
    preferencias: PreferenciasRepository,
    private val reloj: Reloj,
    private val guardado: SavedStateHandle,
) : ViewModel() {
    private val elegida = guardado.getStateFlow<String?>(ZONA, null)
    private var empezando = false

    /** Null mientras carga. Empieza en la primera zona descansada. */
    val estado: StateFlow<ElegirEstado?> = combine(elegida, sesiones.terminadas, preferencias.plan, ::Triple)
        .mapLatest { (elegida, terminadas, plan) ->
            val catalogo = catalogo.catalogo()
            val hoy = reloj.hoy()
            val ultimas = terminadas.filter { it.fecha >= inicioDelDescanso(hoy) }.mapNotNull { sesiones.sesion(it.id) }
            val recientes = zonasRecientes(catalogo, ultimas, hoy)
            val zona = elegida?.let(Zona::valueOf)
                ?: Zona.entries.firstOrNull { it !in recientes }
                ?: Zona.entries.first()
            val toca = plan?.let { proximasRutinas(catalogo, it, terminadas.map { t -> t.rutinaId }).first().zona }
            ElegirEstado(
                zona = zona,
                reciente = zona in recientes,
                cuentaParaElPlan = zona == toca,
                ejercicios = catalogo.rutinaDe(zona).ejercicios.mapNotNull { e ->
                    catalogo.ejercicio(e.ejercicioId)?.let { EjercicioElegido(it.nombre, e.series) }
                },
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun elegir(zona: Zona) {
        guardado[ZONA] = zona.name
    }

    fun empezar(alEmpezar: () -> Unit) {
        val zona = estado.value?.zona ?: return
        if (empezando) return
        empezando = true
        viewModelScope.launch {
            try {
                sesiones.empezar(catalogo.catalogo().rutinaDe(zona))
                alEmpezar()
            } finally {
                empezando = false
            }
        }
    }

    private companion object {
        const val ZONA = "zona"
    }
}
