package com.step_gym.app.pantallas.progreso

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.step_gym.app.core.privado.BloqueoFotos
import com.step_gym.app.pantallas.hoy.DiaSemana
import com.step_gym.dominio.contrato.CatalogoRepository
import com.step_gym.dominio.contrato.MedicionRepository
import com.step_gym.dominio.contrato.PreferenciasRepository
import com.step_gym.dominio.contrato.Reloj
import com.step_gym.dominio.contrato.SesionRepository
import com.step_gym.dominio.modelo.Ejercicio
import com.step_gym.dominio.modelo.MedicionCorporal
import com.step_gym.dominio.modelo.Objetivo
import com.step_gym.dominio.modelo.PlanElegido
import com.step_gym.dominio.reglas.AvanceObjetivo
import com.step_gym.dominio.reglas.Punto
import com.step_gym.dominio.reglas.avanceHacia
import com.step_gym.dominio.reglas.avances
import com.step_gym.dominio.reglas.lunesDe
import com.step_gym.dominio.reglas.semanasSeguidas
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AvanceEjercicio(val ejercicio: Ejercicio, val puntos: List<Punto>)

data class ProgresoEstado(
    val objetivo: Objetivo,
    val avanceObjetivo: AvanceObjetivo,
    /** Primero los ejercicios que más días se hicieron. */
    val avances: List<AvanceEjercicio>,
    /** De la más antigua a la más reciente. */
    val pesos: List<MedicionCorporal>,
    /** Vacías si están bloqueadas: la pantalla no recibe ninguna ruta. */
    val fotos: List<MedicionCorporal>,
    val fotosBloqueadas: Boolean,
    /** Están a la vista porque se confirmó la identidad: se pueden volver a ocultar. */
    val sePuedenOcultar: Boolean,
    /** Últimas cuatro semanas, de lunes a domingo. */
    val dias: List<DiaSemana>,
    val semanasSeguidas: Int,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ProgresoViewModel @Inject constructor(
    sesiones: SesionRepository,
    private val mediciones: MedicionRepository,
    private val catalogo: CatalogoRepository,
    private val preferencias: PreferenciasRepository,
    private val bloqueo: BloqueoFotos,
    private val reloj: Reloj,
) : ViewModel() {
    private val proteccion = combine(preferencias.bloquearFotos, bloqueo.abierto, ::Pair)

    private val avances = combine(sesiones.marcas, preferencias.unidad, ::avances).mapLatest { avances ->
        val catalogo = catalogo.catalogo()
        avances.mapNotNull { a -> catalogo.ejercicio(a.ejercicioId)?.let { AvanceEjercicio(it, a.puntos) } }
    }

    private val meta = combine(preferencias.objetivo, preferencias.plan, preferencias.unidad, ::Triple)

    /** Null mientras carga. */
    val estado: StateFlow<ProgresoEstado?> =
        combine(
            avances,
            mediciones.mediciones,
            sesiones.terminadas,
            proteccion,
            meta,
        ) { avances, medidas, terminadas, proteccion, (objetivo, plan, unidad) ->
            val (activa, abierta) = proteccion
            val bloqueadas = activa && !abierta
            val hoy = reloj.hoy()
            val fechas = terminadas.map { it.fecha }.toSet()
            val inicio = lunesDe(hoy).minusWeeks(SEMANAS - 1)
            val conFoto = medidas.filter { it.foto != null }.reversed()
            ProgresoEstado(
                objetivo = objetivo,
                avanceObjetivo = avanceHacia(
                    objetivo,
                    fechas,
                    plan?.dias ?: PlanElegido.DIAS_INICIAL,
                    avances.map { it.puntos },
                    medidas.mapNotNull { m -> m.peso?.let { m.fecha to it.en(unidad) } },
                    hoy,
                ),
                avances = avances,
                pesos = medidas.filter { it.peso != null }.map { if (bloqueadas) it.copy(foto = null) else it }.reversed(),
                fotos = if (bloqueadas) emptyList() else conFoto,
                fotosBloqueadas = bloqueadas && conFoto.isNotEmpty(),
                sePuedenOcultar = activa && abierta && conFoto.isNotEmpty(),
                dias = (0 until SEMANAS * 7).map(inicio::plusDays).map { DiaSemana(it, it in fechas, it == hoy) },
                semanasSeguidas = semanasSeguidas(fechas, hoy),
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun elegir(objetivo: Objetivo) {
        viewModelScope.launch { preferencias.cambiarObjetivo(objetivo) }
    }

    fun abrirFotos() = bloqueo.abrir()

    fun ocultarFotos() = bloqueo.cerrar()

    fun borrarPeso(id: String) {
        viewModelScope.launch { mediciones.borrarPeso(id) }
    }

    fun borrarFoto(id: String) {
        viewModelScope.launch { mediciones.borrarFoto(id) }
    }

    private companion object {
        const val SEMANAS = 4L
    }
}
