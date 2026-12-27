package com.step_gym.app.pantallas.hoy

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.step_gym.dominio.contrato.CatalogoRepository
import com.step_gym.dominio.contrato.PreferenciasRepository
import com.step_gym.dominio.contrato.Reloj
import com.step_gym.dominio.contrato.SesionRepository
import com.step_gym.dominio.contrato.ultimaVez
import com.step_gym.dominio.modelo.Catalogo
import com.step_gym.dominio.modelo.Ejercicio
import com.step_gym.dominio.modelo.PlanElegido
import com.step_gym.dominio.modelo.Registro
import com.step_gym.dominio.modelo.Rutina
import com.step_gym.dominio.modelo.Sesion
import com.step_gym.dominio.modelo.SesionTerminada
import com.step_gym.dominio.reglas.DIAS_DE_PAUSA
import com.step_gym.dominio.reglas.SESIONES_DE_ESPERA
import com.step_gym.dominio.reglas.diasDePausa
import com.step_gym.dominio.reglas.listoParaSubir
import com.step_gym.dominio.reglas.lunesDe
import com.step_gym.dominio.reglas.proximasRutinas
import com.step_gym.dominio.reglas.semanasSeguidas
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DiaSemana(val fecha: LocalDate, val entrenado: Boolean, val esHoy: Boolean)

data class Parada(val ejercicio: Ejercicio, val ultimaVez: Registro?, val completo: Boolean)

data class HoyEstado(
    /** Todavía no eligió un plan: primero va la bienvenida. */
    val sinPlan: Boolean,
    val rutina: String,
    val diasHechos: Int,
    /** Null mientras no haya plan. */
    val diasPlan: Int?,
    val semana: List<DiaSemana>,
    val semanasSeguidas: Int,
    val paradas: List<Parada>,
    /** Ejercicio que toca. Null si ya terminó el entrenamiento de hoy. */
    val actual: Int?,
    val enCurso: Boolean,
    /** Último entrenamiento terminado hoy, si no hay otro en curso. */
    val terminadaHoy: String?,
    /** Días sin entrenar, si alcanzan para bajar el peso. */
    val pausa: Int?,
    val proponerNivel: Boolean,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HoyViewModel @Inject constructor(
    private val sesiones: SesionRepository,
    private val catalogo: CatalogoRepository,
    private val preferencias: PreferenciasRepository,
    private val reloj: Reloj,
) : ViewModel() {
    private var empezando = false
    private var siguiente: Rutina? = null

    /** Null mientras carga. */
    val estado: StateFlow<HoyEstado?> =
        combine(
            sesiones.enCurso,
            sesiones.terminadas,
            preferencias.plan,
            preferencias.proponerNivelDesde,
            ::Datos,
        )
            .mapLatest { armar(catalogo.catalogo(), it) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun empezar(alEmpezar: () -> Unit) {
        val rutina = siguiente ?: return
        if (empezando) return
        empezando = true
        viewModelScope.launch {
            try {
                sesiones.empezar(rutina)
                alEmpezar()
            } finally {
                empezando = false
            }
        }
    }

    fun posponerNivel() {
        viewModelScope.launch {
            preferencias.posponerNivel(sesiones.terminadas.first().size + SESIONES_DE_ESPERA)
        }
    }

    private suspend fun armar(catalogo: Catalogo, datos: Datos): HoyEstado {
        val (sesion, terminadas, plan, proponerDesde) = datos
        val hoy = reloj.hoy()
        val proxima = plan?.let { proximasRutinas(catalogo, it, terminadas.map(SesionTerminada::rutinaId)).first() }
        val rutina = sesion?.let { catalogo.rutina(it.rutinaId) } ?: proxima ?: catalogo.rutinas.first()
        siguiente = rutina
        val ids = sesion?.ejercicios?.map { it.ejercicioId } ?: rutina.ejercicios.map { it.ejercicioId }
        val fechas = terminadas.map { it.fecha }.toSet()
        val terminadaHoy = terminadas.firstOrNull { it.fecha == hoy }?.id?.takeIf { sesion == null }
        return HoyEstado(
            sinPlan = plan == null && sesion == null,
            rutina = rutina.nombre,
            diasHechos = fechas.count { lunesDe(it) == lunesDe(hoy) },
            diasPlan = plan?.dias,
            semana = (0L..6L).map { lunesDe(hoy).plusDays(it) }.map { DiaSemana(it, it in fechas, it == hoy) },
            semanasSeguidas = semanasSeguidas(fechas, hoy),
            paradas = ids.mapIndexedNotNull { i, id ->
                catalogo.ejercicio(id)?.let {
                    Parada(it, sesiones.ultimaVez(id), sesion?.ejercicios?.get(i)?.completo ?: false)
                }
            },
            actual = if (terminadaHoy != null) null else sesion?.ordenActual ?: 0,
            enCurso = sesion != null,
            terminadaHoy = terminadaHoy,
            pausa = fechas.maxOrNull()?.takeIf { sesion == null }
                ?.let { diasDePausa(it, emptyList(), hoy) }?.takeIf { it >= DIAS_DE_PAUSA },
            proponerNivel = sesion == null && plan?.nivel == PlanElegido.PRINCIPIANTE &&
                listoParaSubir(terminadas.map { it.fecha }, hoy, proponerDesde),
        )
    }

    private data class Datos(
        val sesion: Sesion?,
        val terminadas: List<SesionTerminada>,
        val plan: PlanElegido?,
        val proponerDesde: Int,
    )
}
