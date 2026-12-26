package com.step_gym.app.pantallas.hoy

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.step_gym.dominio.contrato.CatalogoRepository
import com.step_gym.dominio.contrato.Reloj
import com.step_gym.dominio.contrato.SesionRepository
import com.step_gym.dominio.contrato.ultimaVez
import com.step_gym.dominio.modelo.Catalogo
import com.step_gym.dominio.modelo.Ejercicio
import com.step_gym.dominio.modelo.Registro
import com.step_gym.dominio.modelo.Rutina
import com.step_gym.dominio.modelo.Sesion
import com.step_gym.dominio.modelo.SesionTerminada
import com.step_gym.dominio.reglas.lunesDe
import com.step_gym.dominio.reglas.semanasSeguidas
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DiaSemana(val fecha: LocalDate, val entrenado: Boolean, val esHoy: Boolean)

data class Parada(val ejercicio: Ejercicio, val ultimaVez: Registro?, val completo: Boolean)

data class HoyEstado(
    val rutina: String,
    val semana: List<DiaSemana>,
    val semanasSeguidas: Int,
    val paradas: List<Parada>,
    /** Ejercicio que toca. Null si ya terminó el entrenamiento de hoy. */
    val actual: Int?,
    val enCurso: Boolean,
    /** Último entrenamiento terminado hoy, si no hay otro en curso. */
    val terminadaHoy: String?,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HoyViewModel @Inject constructor(
    private val sesiones: SesionRepository,
    private val catalogo: CatalogoRepository,
    private val reloj: Reloj,
) : ViewModel() {
    private var empezando = false

    /** Null mientras carga. */
    val estado: StateFlow<HoyEstado?> =
        combine(sesiones.enCurso, sesiones.terminadas, ::Pair)
            .mapLatest { (sesion, terminadas) -> armar(catalogo.catalogo(), sesion, terminadas) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun empezar(alEmpezar: () -> Unit) {
        if (empezando) return
        empezando = true
        viewModelScope.launch {
            try {
                sesiones.empezar(catalogo.catalogo().rutinaDeHoy())
                alEmpezar()
            } finally {
                empezando = false
            }
        }
    }

    private suspend fun armar(catalogo: Catalogo, sesion: Sesion?, terminadas: List<SesionTerminada>): HoyEstado {
        val hoy = reloj.hoy()
        val rutina = catalogo.rutinas.find { it.id == sesion?.rutinaId } ?: catalogo.rutinaDeHoy()
        val ids = sesion?.ejercicios?.map { it.ejercicioId } ?: rutina.ejercicios.map { it.ejercicioId }
        val fechas = terminadas.map { it.fecha }.toSet()
        val terminadaHoy = terminadas.firstOrNull { it.fecha == hoy }?.id?.takeIf { sesion == null }
        return HoyEstado(
            rutina = rutina.nombre,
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
        )
    }

    /** Por ahora hay una sola rutina. En la etapa 3 la decide el plan. */
    private fun Catalogo.rutinaDeHoy(): Rutina = rutinas.first()
}
