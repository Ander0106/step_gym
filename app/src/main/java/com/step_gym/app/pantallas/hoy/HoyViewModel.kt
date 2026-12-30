package com.step_gym.app.pantallas.hoy

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.step_gym.app.descanso.cuentaDescanso
import com.step_gym.app.pantallas.resumen.LineaResumen
import com.step_gym.app.pantallas.resumen.lineasDe
import com.step_gym.dominio.contrato.AvisoDescanso
import com.step_gym.dominio.contrato.CatalogoRepository
import com.step_gym.dominio.contrato.PreferenciasRepository
import com.step_gym.dominio.contrato.Reloj
import com.step_gym.dominio.contrato.SesionRepository
import com.step_gym.dominio.contrato.ultimaVez
import com.step_gym.dominio.modelo.Ejercicio
import com.step_gym.dominio.modelo.Grupo
import com.step_gym.dominio.modelo.PlanElegido
import com.step_gym.dominio.modelo.Registro
import com.step_gym.dominio.modelo.Rutina
import com.step_gym.dominio.modelo.SesionTerminada
import com.step_gym.dominio.modelo.ids
import com.step_gym.dominio.reglas.DIAS_DE_PAUSA
import com.step_gym.dominio.reglas.Descanso
import com.step_gym.dominio.reglas.RutinaDeHoy
import com.step_gym.dominio.reglas.SESIONES_DE_ESPERA
import com.step_gym.dominio.reglas.diasDePausa
import com.step_gym.dominio.reglas.listoParaSubir
import com.step_gym.dominio.reglas.lunesDe
import com.step_gym.dominio.reglas.semanasSeguidas
import com.step_gym.dominio.reglas.sigueSiendo
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DiaSemana(
    val fecha: LocalDate,
    val entrenado: Boolean,
    val esHoy: Boolean,
    val futuro: Boolean = false,
    val planificado: Boolean = false,
)

/** Solo se puede planificar el día siguiente. */
internal fun DiaSemana.sePuedeVer(hoy: LocalDate) = fecha <= hoy.plusDays(1)

data class EntrenamientoHecho(
    val id: String,
    val grupos: List<Grupo>,
    val lineas: List<LineaResumen>,
    val series: Int,
    val minutos: Long,
)

/** Lo que se hizo un día anterior. Vacío si no entrenó. */
data class DiaPasado(val fecha: LocalDate, val entrenamientos: List<EntrenamientoHecho>)

data class Parada(
    val ejercicio: Ejercicio,
    val ultimaVez: Registro?,
    val completo: Boolean,
    /** Tiene series anotadas: no se quita. */
    val fija: Boolean,
)

/** [grupos] solo si dicen mejor que [rutina] lo que se trabaja. */
data class Sigue(val rutina: String, val grupos: List<Grupo>?)

data class HoyEstado(
    /** Fecha de mañana si se está planificando ese día. Null si es hoy. */
    val manana: LocalDate?,
    val hoy: LocalDate,
    /** Todavía no eligió un plan: primero va la bienvenida. */
    val sinPlan: Boolean,
    val rutina: String,
    /** Lo que trabaja de verdad, si al editarla cambiaron los músculos. */
    val grupos: List<Grupo>?,
    /** Nombre de la rutina del plan que se puede reemplazar por esta. */
    val paraGuardar: String?,
    val paraRestaurar: Boolean,
    val guardada: Boolean,
    val diasHechos: Int,
    /** Null mientras no haya plan. */
    val diasPlan: Int?,
    /** De lunes a domingo, desde la semana del primer entrenamiento hasta la de mañana. */
    val semanas: List<List<DiaSemana>>,
    val semanasSeguidas: Int,
    val paradas: List<Parada>,
    /** Ejercicio que toca. Null si no falta ninguno o ya terminó el entrenamiento de hoy. */
    val actual: Int?,
    val enCurso: Boolean,
    /** Todas las series hechas: solo falta terminar. */
    val porTerminar: Boolean,
    /** Último entrenamiento terminado hoy, si no hay otro en curso. Entonces no hay [paradas]. */
    val terminadaHoy: String?,
    val hechoHoy: List<EntrenamientoHecho>,
    /** Lo que toca mañana, si ya terminó hoy. */
    val sigue: Sigue?,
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
    private val editor: EditorRutina,
    private val aviso: AvisoDescanso,
) : ViewModel() {
    private var ocupado = false
    private var siguiente: Rutina? = null

    /** El día que se está mirando. Null si es hoy. */
    private val elegida = MutableStateFlow<LocalDate?>(null)
    private var conservar = false

    /** Null mientras carga. */
    val estado: StateFlow<HoyEstado?> =
        combine(editor.dia, preferencias.proponerNivelDesde, elegida, ::Triple)
            .mapLatest { (dia, proponerDesde, elegida) ->
                val manana = dia.manana?.takeIf { elegida == reloj.hoy().plusDays(1) }
                if (manana != null) dia.armar(manana, elegida) else dia.armarHoy(proponerDesde)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** Segundos que faltan del descanso. Cero si no hay. */
    val descanso: StateFlow<Int> = sesiones.enCurso.map { it?.descansoHasta }.distinctUntilChanged()
        .flatMapLatest { hasta ->
            reloj.cuentaDescanso(reloj.transcurrido() + Descanso.restante(hasta, reloj.ahora()))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    /** El día anterior que se está mirando. Null si es hoy o mañana. */
    val pasado: StateFlow<DiaPasado?> = combine(elegida, sesiones.terminadas, ::Pair)
        .mapLatest { (fecha, terminadas) -> fecha?.takeIf { it < reloj.hoy() }?.let { hechoEl(it, terminadas) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun elegirDia(fecha: LocalDate) {
        elegida.value = fecha.takeIf { it != reloj.hoy() && it <= reloj.hoy().plusDays(1) }
    }

    fun planificarManana() = elegirDia(reloj.hoy().plusDays(1))

    /** Va a una pantalla que es parte de planificar: al volver sigue en ese día. */
    fun conservarDia() {
        conservar = estado.value?.manana != null
    }

    fun alSalir() {
        if (!conservar) volverAHoy()
        conservar = false
    }

    fun volverAHoy() {
        elegida.value = null
    }

    /** Empieza, o sigue en el ejercicio que toca. */
    fun empezar(alEmpezar: () -> Unit) = ocupar {
        // Lo de mañana se empieza mañana.
        val rutina = siguiente?.takeIf { it.ejercicios.isNotEmpty() } ?: return@ocupar
        sesiones.empezar(rutina)
        sesiones.enCurso.first()?.pendiente?.let { sesiones.irA(it) }
        alEmpezar()
    }

    /** Abre un ejercicio del entrenamiento en curso, para ver o corregir sus series. */
    fun abrir(ejercicioId: String, alAbrir: () -> Unit) = ocupar {
        val elegido = sesiones.enCurso.first()?.ejercicios?.find { it.ejercicioId == ejercicioId } ?: return@ocupar
        sesiones.irA(elegido.orden)
        alAbrir()
    }

    fun terminar(alTerminar: (sesionId: String) -> Unit) = ocupar {
        val id = sesiones.terminar() ?: return@ocupar
        aviso.cancelar()
        alTerminar(id)
    }

    /** Un segundo toque mientras se abre otra pantalla no hace nada. */
    private fun ocupar(accion: suspend () -> Unit) {
        if (ocupado) return
        ocupado = true
        viewModelScope.launch {
            try {
                accion()
            } finally {
                ocupado = false
            }
        }
    }

    private val viendoManana get() = estado.value?.manana != null

    fun quitar(ids: List<String>) {
        viewModelScope.launch { editor.cambiar(viendoManana) { it - ids.toSet() } }
    }

    fun ordenar(ids: List<String>) {
        viewModelScope.launch { editor.ordenar(ids, viendoManana) }
    }

    fun guardar() {
        viewModelScope.launch { editor.guardar(viendoManana) }
    }

    fun restaurar() {
        viewModelScope.launch { editor.restaurar(viendoManana) }
    }

    fun posponerNivel() {
        viewModelScope.launch {
            preferencias.posponerNivel(sesiones.terminadas.first().size + SESIONES_DE_ESPERA)
        }
    }

    /** Al menos la anterior y la actual, para que siempre se pueda deslizar. */
    private fun semanasHasta(hoy: LocalDate, fechas: Set<LocalDate>, planificada: Boolean): List<List<DiaSemana>> {
        val manana = hoy.plusDays(1)
        val actual = lunesDe(hoy)
        val primera = minOf(actual.minusWeeks(1), fechas.minOrNull()?.let(::lunesDe) ?: actual)
        return generateSequence(primera) { it.plusWeeks(1) }.takeWhile { it <= manana }.map { lunes ->
            (0L..6L).map(lunes::plusDays).map {
                DiaSemana(it, it in fechas, it == hoy, it > hoy, planificada && it == manana)
            }
        }.toList()
    }

    private suspend fun hechoEl(fecha: LocalDate, terminadas: List<SesionTerminada>): DiaPasado {
        val catalogo = catalogo.catalogo()
        val hechos = terminadas.filter { it.fecha == fecha }.reversed().mapNotNull { sesiones.sesion(it.id) }.map {
            val lineas = sesiones.lineasDe(it, catalogo)
            val grupos = lineas.map { linea -> linea.ejercicio.grupo }.distinct()
            EntrenamientoHecho(it.id, grupos, lineas, it.totalSeries, it.minutos)
        }
        return DiaPasado(fecha, hechos)
    }

    private suspend fun Dia.armarHoy(proponerDesde: Int): HoyEstado {
        val fecha = reloj.hoy()
        val terminada = terminadas.firstOrNull { it.fecha == fecha }?.id?.takeIf { sesion == null }
        siguiente = hoy.rutina.takeIf { terminada == null }
        val estado = armar(hoy, null).copy(
            actual = if (sesion != null) sesion.pendiente else 0,
            enCurso = sesion != null,
            porTerminar = sesion != null && sesion.pendiente == null,
            pausa = terminadas.maxOfOrNull { it.fecha }?.takeIf { sesion == null }
                ?.let { diasDePausa(it, emptyList(), fecha) }?.takeIf { it >= DIAS_DE_PAUSA },
            proponerNivel = sesion == null && plan?.nivel == PlanElegido.PRINCIPIANTE &&
                listoParaSubir(terminadas.map { it.fecha }, fecha, proponerDesde),
        )
        if (terminada == null) return estado
        // Lo que sigue se ve y se cambia en mañana.
        return estado.copy(
            paradas = emptyList(),
            actual = null,
            terminadaHoy = terminada,
            hechoHoy = hechoEl(fecha, terminadas).entrenamientos,
            sigue = manana?.let { armar(it, fecha.plusDays(1)) }?.let { Sigue(it.rutina, it.grupos) },
        )
    }

    /** Con [manana] es solo para planificar: no hay nada en curso ni para empezar. */
    private suspend fun Dia.armar(deHoy: RutinaDeHoy, manana: LocalDate?): HoyEstado {
        val catalogo = catalogo.catalogo()
        val sesion = sesion.takeIf { manana == null }
        val hoy = reloj.hoy()
        val rutina = deHoy.rutina
        if (manana != null) siguiente = null
        fun gruposDe(ids: List<String>) = ids.mapNotNull { catalogo.ejercicio(it)?.grupo }.distinct()
        val grupos = gruposDe(deHoy.ids)
        val original = catalogo.rutina(rutina.id) ?: rutina
        val mismoNombre = if (original.ejercicios.isEmpty()) {
            // "Día 1" no dice qué toca: se ven los músculos, salvo que todavía no haya ninguno.
            grupos.isEmpty()
        } else if (original.zona == null) {
            original.sigueSiendo(deHoy.ids, catalogo)
        } else {
            grupos.toSet() == gruposDe(original.ids).toSet()
        }
        val fechas = terminadas.map { it.fecha }.toSet()
        return HoyEstado(
            manana = manana,
            hoy = hoy,
            sinPlan = plan == null && sesion == null,
            rutina = rutina.nombre,
            grupos = grupos.takeUnless { mismoNombre },
            paraGuardar = deHoy.delPlan.nombre.takeIf { deHoy.sePuedeGuardar },
            paraRestaurar = sesion == null && deHoy.editada,
            guardada = sesion == null && deHoy.editada && rutina.id == deHoy.delPlan.id && !deHoy.sePuedeGuardar,
            diasHechos = fechas.count { lunesDe(it) == lunesDe(hoy) },
            diasPlan = plan?.dias,
            semanas = semanasHasta(hoy, fechas, mananaPlanificada),
            semanasSeguidas = semanasSeguidas(fechas, hoy),
            paradas = deHoy.ids.mapIndexedNotNull { i, id ->
                catalogo.ejercicio(id)?.let {
                    Parada(it, sesiones.ultimaVez(id), sesion?.ejercicios?.get(i)?.completo ?: false, id in deHoy.fijos)
                }
            },
            actual = null,
            enCurso = false,
            porTerminar = false,
            terminadaHoy = null,
            hechoHoy = emptyList(),
            sigue = null,
            pausa = null,
            proponerNivel = false,
        )
    }
}
