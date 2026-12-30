package com.step_gym.app.pantallas.plan

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.step_gym.dominio.contrato.CatalogoRepository
import com.step_gym.dominio.contrato.PreferenciasRepository
import com.step_gym.dominio.contrato.SesionRepository
import com.step_gym.dominio.modelo.Catalogo
import com.step_gym.dominio.modelo.Grupo
import com.step_gym.dominio.modelo.ModoPlan
import com.step_gym.dominio.modelo.Objetivo
import com.step_gym.dominio.modelo.PlanElegido
import com.step_gym.dominio.modelo.Rutina
import com.step_gym.dominio.modelo.ids
import com.step_gym.dominio.reglas.SESIONES_DE_ESPERA
import com.step_gym.dominio.reglas.con
import com.step_gym.dominio.reglas.proximasRutinas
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

/** El dibujo del primero de los [grupos] representa al día. */
data class DiaPlan(
    val rutina: String,
    val grupos: List<Grupo>,
    val ejercicios: Int,
    /** Id de la rutina, solo si la arma la persona. */
    val libre: String? = null,
)

/** [cambio]: lo elegido no es lo que está guardado. */
data class PlanEstado(val elegido: PlanElegido, val dias: List<DiaPlan>, val cambio: Boolean)

/** Lo comparten la bienvenida y "Mi plan". Nada se guarda hasta confirmar, salvo los días libres que arma. */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class PlanViewModel @Inject constructor(
    private val preferencias: PreferenciasRepository,
    private val catalogo: CatalogoRepository,
    private val sesiones: SesionRepository,
    private val guardado: SavedStateHandle,
) : ViewModel() {
    private val objetivo = guardado.getStateFlow<String?>(OBJETIVO, null)
    private val modo = guardado.getStateFlow<String?>(MODO, null)
    private val dias = guardado.getStateFlow<Int?>(DIAS, null)

    /** Puede venir en la ruta cuando Hoy propone subir. */
    private val nivel = guardado.getStateFlow<String?>(NIVEL, null)
    private var guardando = false

    private val elegido = combine(preferencias.plan, objetivo, modo, dias, nivel) { plan, objetivo, modo, dias, nivel ->
        PlanElegido(
            objetivo = objetivo?.let(Objetivo::valueOf) ?: plan?.objetivo ?: Objetivo.PONERME_EN_FORMA,
            modo = modo?.let(ModoPlan::valueOf) ?: plan?.modo ?: ModoPlan.CUERPO_COMPLETO,
            dias = dias ?: plan?.dias ?: PlanElegido.DIAS_INICIAL,
            nivel = nivel?.toIntOrNull()?.takeIf { it in PlanElegido.NIVELES } ?: plan?.nivel ?: PlanElegido.PRINCIPIANTE,
        ).valido()
    }

    /** Null mientras carga. */
    val estado: StateFlow<PlanEstado?> = combine(
        combine(elegido, preferencias.plan, ::Pair),
        sesiones.terminadas,
        preferencias.propias,
        ::Triple,
    )
        .mapLatest { (planes, terminadas, propias) ->
            val (elegido, anterior) = planes
            val catalogo = catalogo.catalogo()
            val dias = if (elegido.modo == ModoPlan.LIBRE) {
                // Siempre en el mismo orden, para armarlos.
                catalogo.plan(elegido.modo, elegido.nivel).rutinas.take(elegido.dias).mapNotNull(catalogo::rutina).map {
                    it.con(propias[it.id].orEmpty(), catalogo).aDia(catalogo, libre = it.id)
                }
            } else {
                proximasRutinas(catalogo, elegido, terminadas.map { it.rutinaId }).map { it.aDia(catalogo) }
            }
            PlanEstado(elegido, dias, cambio = elegido != anterior)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private fun Rutina.aDia(catalogo: Catalogo, libre: String? = null) =
        DiaPlan(nombre, ids.mapNotNull { catalogo.ejercicio(it)?.grupo }.distinct(), ejercicios.size, libre)

    fun elegir(objetivo: Objetivo) {
        guardado[OBJETIVO] = objetivo.name
    }

    fun elegir(modo: ModoPlan) {
        guardado[MODO] = modo.name
    }

    fun elegir(dias: Int) {
        guardado[DIAS] = dias
    }

    fun elegirNivel(nivel: Int) {
        guardado[NIVEL] = nivel.toString()
    }

    fun guardar(alGuardar: () -> Unit) {
        val plan = estado.value?.elegido ?: return
        if (guardando) return
        guardando = true
        viewModelScope.launch {
            try {
                val anterior = preferencias.plan.first()
                preferencias.elegirPlan(plan)
                // Si bajó de nivel, no se le propone subir enseguida.
                if (anterior != null && plan.nivel < anterior.nivel) {
                    preferencias.posponerNivel(sesiones.terminadas.first().size + SESIONES_DE_ESPERA)
                }
                alGuardar()
            } finally {
                guardando = false
            }
        }
    }

    companion object {
        const val NIVEL = "nivel"
        private const val OBJETIVO = "objetivo"
        private const val MODO = "modo"
        private const val DIAS = "dias"
    }
}
