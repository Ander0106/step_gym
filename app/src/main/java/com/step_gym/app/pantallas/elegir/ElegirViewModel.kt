package com.step_gym.app.pantallas.elegir

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.step_gym.app.pantallas.hoy.EditorRutina
import com.step_gym.dominio.contrato.CatalogoRepository
import com.step_gym.dominio.contrato.PreferenciasRepository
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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Dónde está un ejercicio respecto de la rutina de hoy. */
enum class Lugar { LIBRE, ELEGIDO, EN_LA_RUTINA, MAS_ADELANTE }

/** Si lo hizo en estos días, conviene descansar. */
enum class Reciente { HOY, AYER }

data class EjercicioZona(val ejercicio: Ejercicio, val lugar: Lugar, val reciente: Reciente?)

data class ElegirEstado(
    /** Nombre del día libre que está armando. Null si suma a la rutina de hoy o de mañana. */
    val dia: String?,
    val zona: Zona,
    /** La entrenó hoy o ayer. */
    val reciente: Boolean,
    /** Las que ya trabaja la rutina a la que suma. */
    val zonasDeHoy: Set<Zona>,
    /** Por músculo principal, en el orden de [Musculo]. */
    val ejercicios: Map<Musculo, List<EjercicioZona>>,
    /** Lo que va a sumar, de cualquier zona. */
    val elegidos: Map<Grupo, List<Ejercicio>>,
    /** Lo suma a la rutina de mañana y no a la de hoy. */
    val paraManana: Boolean,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ElegirViewModel @Inject constructor(
    private val sesiones: SesionRepository,
    private val catalogo: CatalogoRepository,
    private val editor: EditorRutina,
    private val preferencias: PreferenciasRepository,
    private val reloj: Reloj,
    private val guardado: SavedStateHandle,
) : ViewModel() {
    private val zonaElegida = guardado.getStateFlow<String?>(ZONA, null)
    private val elegidos = guardado.getStateFlow(ELEGIDOS, arrayListOf<String>())
    private val diaId: String? = guardado[DIA]
    private val manana = guardado.get<String>(MANANA) != null
    private var agregando = false

    /** Null mientras carga. Empieza en la primera zona descansada que no esté en la rutina. */
    val estado: StateFlow<ElegirEstado?> =
        combine(zonaElegida, elegidos, editor.dia, ::Triple).mapLatest { (zonaElegida, elegidos, dia) ->
            val catalogo = catalogo.catalogo()
            val hoy = reloj.hoy()
            // El descanso solo importa para lo que se hace hoy o mañana.
            val desde = inicioDelDescanso(if (manana) hoy.plusDays(1) else hoy)
            val ultimas = dia.terminadas.filter { diaId == null && it.fecha >= desde }
                .mapNotNull { sesiones.sesion(it.id) }
            val recientes = zonasRecientes(catalogo, ultimas, hoy)
            // De la más reciente a la más antigua: vale la última vez que lo hizo.
            val hechos = ultimas.asReversed().flatMap { sesion ->
                sesion.ejercicios.filter { it.series.isNotEmpty() }
                    .map { it.ejercicioId to if (sesion.fecha == hoy) Reciente.HOY else Reciente.AYER }
            }.toMap()
            val enLaRutina = when {
                diaId != null -> emptyList()
                manana -> dia.manana?.ids.orEmpty()
                else -> dia.hoy.ids
            }
            val zonasDeHoy = (if (diaId == null) enLaRutina else elegidos).mapNotNull { catalogo.ejercicio(it)?.zona }.toSet()
            val zona = zonaElegida?.let(Zona::valueOf)
                ?: Zona.entries.firstOrNull { it !in recientes && it !in zonasDeHoy }
                ?: Zona.entries.first()
            val nivel = if (diaId != null) PlanElegido.INTERMEDIO else dia.plan?.nivel ?: PlanElegido.PRINCIPIANTE
            ElegirEstado(
                dia = diaId?.let(catalogo::rutina)?.nombre,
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
                    .sortedWith(compareBy({ it.ejercicio.musculos.first() }, { it.ejercicio.equipo }, { it.lugar == Lugar.MAS_ADELANTE }))
                    .groupBy { it.ejercicio.musculos.first() },
                elegidos = elegidos.filter { it !in enLaRutina }.mapNotNull(catalogo::ejercicio).groupBy { it.grupo },
                paraManana = manana,
            )
        }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    init {
        // Al armar un día, parte de lo que ya tenía.
        if (diaId != null && guardado.get<Boolean>(CARGADO) != true) {
            viewModelScope.launch {
                guardado[ELEGIDOS] = ArrayList(preferencias.propias.first()[diaId].orEmpty())
                guardado[CARGADO] = true
            }
        }
    }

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
                if (diaId == null) editor.cambiar(manana) { it + nuevos } else preferencias.guardarRutina(diaId, nuevos)
                alAgregar()
            } finally {
                agregando = false
            }
        }
    }

    companion object {
        /** Id de la rutina libre que se arma. */
        const val DIA = "dia"

        /** Presente si suma a la rutina de mañana. */
        const val MANANA = "manana"
        private const val CARGADO = "cargado"
        private const val ZONA = "zona"
        private const val ELEGIDOS = "elegidos"
    }
}
