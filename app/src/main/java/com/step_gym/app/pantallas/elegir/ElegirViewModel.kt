package com.step_gym.app.pantallas.elegir

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.step_gym.app.pantallas.hoy.EditorRutina
import com.step_gym.dominio.contrato.CatalogoRepository
import com.step_gym.dominio.contrato.Reloj
import com.step_gym.dominio.contrato.SesionRepository
import com.step_gym.dominio.modelo.Ejercicio
import com.step_gym.dominio.modelo.Grupo
import com.step_gym.dominio.modelo.Musculo
import com.step_gym.dominio.modelo.PlanElegido
import com.step_gym.dominio.modelo.Zona
import com.step_gym.dominio.reglas.inicioDelDescanso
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

/** Dónde está un ejercicio respecto de la rutina de hoy. */
enum class Lugar { LIBRE, ELEGIDO, EN_LA_RUTINA, MAS_ADELANTE }

/** Si lo hizo en estos días, conviene descansar. */
enum class Reciente { HOY, AYER }

data class EjercicioZona(val ejercicio: Ejercicio, val lugar: Lugar, val reciente: Reciente?)

data class ElegirEstado(
    val zona: Zona,
    /** La entrenó hoy o ayer. */
    val reciente: Boolean,
    /** Las que ya trabaja la rutina de hoy. */
    val zonasDeHoy: Set<Zona>,
    /** Por músculo principal, en el orden de [Musculo]. */
    val ejercicios: Map<Musculo, List<EjercicioZona>>,
    /** Lo que va a sumar, de cualquier zona. */
    val elegidos: Map<Grupo, List<Ejercicio>>,
    /** Ya terminó hoy: lo que sume es para la próxima. */
    val paraLaProxima: Boolean,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ElegirViewModel @Inject constructor(
    private val sesiones: SesionRepository,
    private val catalogo: CatalogoRepository,
    private val editor: EditorRutina,
    private val reloj: Reloj,
    private val guardado: SavedStateHandle,
) : ViewModel() {
    private val zonaElegida = guardado.getStateFlow<String?>(ZONA, null)
    private val elegidos = guardado.getStateFlow(ELEGIDOS, arrayListOf<String>())
    private var agregando = false

    /** Null mientras carga. Empieza en la primera zona descansada que no esté en la rutina. */
    val estado: StateFlow<ElegirEstado?> =
        combine(zonaElegida, elegidos, editor.dia, ::Triple).mapLatest { (zonaElegida, elegidos, dia) ->
            val catalogo = catalogo.catalogo()
            val hoy = reloj.hoy()
            val ultimas = dia.terminadas.filter { it.fecha >= inicioDelDescanso(hoy) }
                .mapNotNull { sesiones.sesion(it.id) }
            val recientes = zonasRecientes(catalogo, ultimas, hoy)
            // De la más reciente a la más antigua: vale la última vez que lo hizo.
            val hechos = ultimas.asReversed().flatMap { sesion ->
                sesion.ejercicios.filter { it.series.isNotEmpty() }
                    .map { it.ejercicioId to if (sesion.fecha == hoy) Reciente.HOY else Reciente.AYER }
            }.toMap()
            val enLaRutina = dia.hoy.ids
            val zonasDeHoy = enLaRutina.mapNotNull { catalogo.ejercicio(it)?.zona }.toSet()
            val zona = zonaElegida?.let(Zona::valueOf)
                ?: Zona.entries.firstOrNull { it !in recientes && it !in zonasDeHoy }
                ?: Zona.entries.first()
            val nivel = dia.plan?.nivel ?: PlanElegido.PRINCIPIANTE
            ElegirEstado(
                zona = zona,
                reciente = zona in recientes,
                zonasDeHoy = zonasDeHoy,
                ejercicios = catalogo.ejercicios.filter { it.zona == zona }.map {
                    val lugar = when {
                        it.id in enLaRutina -> Lugar.EN_LA_RUTINA
                        it.id in elegidos -> Lugar.ELEGIDO
                        it.nivelMinimo > nivel -> Lugar.MAS_ADELANTE
                        else -> Lugar.LIBRE
                    }
                    EjercicioZona(it, lugar, hechos[it.id])
                }
                    .sortedWith(compareBy({ it.ejercicio.musculos.first() }, { it.lugar == Lugar.MAS_ADELANTE }))
                    .groupBy { it.ejercicio.musculos.first() },
                elegidos = elegidos.filter { it !in enLaRutina }.mapNotNull(catalogo::ejercicio).groupBy { it.grupo },
                paraLaProxima = dia.sesion == null && dia.terminadas.any { it.fecha == hoy },
            )
        }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun verZona(zona: Zona) {
        guardado[ZONA] = zona.name
    }

    /** Lo suma a lo elegido, o lo saca si ya estaba. */
    fun elegir(id: String) {
        // Fija el músculo que se está viendo, aunque sea el del comienzo.
        estado.value?.let { guardado[ZONA] = it.zona.name }
        val antes = elegidos.value
        guardado[ELEGIDOS] = ArrayList(if (id in antes) antes - id else antes + id)
    }

    fun agregar(alAgregar: () -> Unit) {
        val nuevos = elegidos.value.toList()
        if (agregando || nuevos.isEmpty()) return
        agregando = true
        viewModelScope.launch {
            try {
                editor.cambiar { it + nuevos }
                alAgregar()
            } finally {
                agregando = false
            }
        }
    }

    private companion object {
        const val ZONA = "zona"
        const val ELEGIDOS = "elegidos"
    }
}
