package com.step_gym.app.pantallas.hoy

import com.step_gym.dominio.contrato.CatalogoRepository
import com.step_gym.dominio.contrato.PreferenciasRepository
import com.step_gym.dominio.contrato.Reloj
import com.step_gym.dominio.contrato.SesionRepository
import com.step_gym.dominio.modelo.EdicionRutina
import com.step_gym.dominio.modelo.PlanElegido
import com.step_gym.dominio.modelo.RutinaPlanificada
import com.step_gym.dominio.modelo.Sesion
import com.step_gym.dominio.modelo.SesionTerminada
import com.step_gym.dominio.modelo.ids
import com.step_gym.dominio.reglas.RutinaDeHoy
import com.step_gym.dominio.reglas.con
import com.step_gym.dominio.reglas.ordenada
import com.step_gym.dominio.reglas.rutinaDeHoy
import com.step_gym.dominio.reglas.rutinaDeManana
import com.step_gym.dominio.reglas.vigenteEl
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class Dia(
    val hoy: RutinaDeHoy,
    val sesion: Sesion?,
    val terminadas: List<SesionTerminada>,
    val plan: PlanElegido?,
    /** Null si no hay plan. */
    val manana: RutinaDeHoy?,
    /** La persona cambió lo de mañana, y no volvió a dejar la original. */
    val mananaPlanificada: Boolean,
    /** La que había dejado armada para hoy, o para un día en que no entrenó. */
    val planificada: RutinaPlanificada?,
)

/** Lee y cambia la rutina de hoy, esté o no empezado el entrenamiento, y la de mañana. */
class EditorRutina @Inject constructor(
    private val sesiones: SesionRepository,
    private val catalogo: CatalogoRepository,
    private val preferencias: PreferenciasRepository,
    private val reloj: Reloj,
) {
    /** De a un cambio por vez: dos toques seguidos no se pisan. */
    private val turno = Mutex()

    val dia: Flow<Dia> = combine(
        sesiones.enCurso,
        sesiones.terminadas,
        preferencias.plan,
        combine(preferencias.edicion, preferencias.propias, ::Pair),
        preferencias.planificadas,
    ) { sesion, terminadas, plan, (edicion, propias), planificadas ->
        val catalogo = catalogo.catalogo()
        val fecha = reloj.hoy()
        val hechas = terminadas.map { it.rutinaId }
        val planificada = planificadas.vigenteEl(fecha, terminadas.map { it.fecha })
            // Un entrenamiento que quedó abierto de antes no es el que planificó.
            ?.takeIf { sesion == null || sesion.fecha >= it.fecha }
        val hoy = rutinaDeHoy(catalogo, plan, hechas, sesion, edicion, propias, planificada)
        val deManana = planificadas.find { otra -> otra.fecha == fecha.plusDays(1) }
        val manana = plan?.let {
            val entrenoHoy = sesion == null && terminadas.any { hecha -> hecha.fecha == fecha }
            rutinaDeManana(catalogo, it, hechas, hoy, entrenoHoy, edicion, propias, deManana)
        }
        val cambiada = deManana != null && manana != null &&
            deManana.rutinaId == manana.delPlan.id && deManana.ejercicios != manana.delPlan.ids
        Dia(hoy, sesion, terminadas, plan, manana, cambiada, planificada)
    }

    /** No quita los que tienen series ni deja la rutina vacía. */
    suspend fun cambiar(manana: Boolean = false, cambio: (List<String>) -> List<String>) = turno.withLock {
        val dia = dia.first()
        val rutina = dia.rutina(manana) ?: return@withLock
        val nuevos = cambio(rutina.ids).distinct()
        val ids = rutina.fijos.filter { it !in nuevos } + nuevos
        if (ids.isEmpty()) return@withLock
        val sesion = dia.sesion
        if (manana || sesion == null) {
            anotar(dia, manana, ids)
        } else {
            // Un entrenamiento de otro plan no pasa a ser el día libre que toca.
            val base = if (rutina.esLibre && sesion.rutinaId != rutina.delPlan.id) rutina.rutina else rutina.delPlan
            sesiones.ajustar(base.con(ids, catalogo.catalogo()))
        }
    }

    /** Los mismos ejercicios en otro orden. Vale por ese día, como los demás cambios. */
    suspend fun ordenar(ids: List<String>, manana: Boolean = false) = turno.withLock {
        val dia = dia.first()
        val ordenada = dia.rutina(manana)?.rutina?.ordenada(ids) ?: return@withLock
        if (manana || dia.sesion == null) anotar(dia, manana, ids) else sesiones.ajustar(ordenada)
    }

    private fun Dia.rutina(manana: Boolean) = if (manana) this.manana else hoy

    /** Vale por ese día. Si la arma la persona, así queda siempre. */
    private suspend fun anotar(dia: Dia, manana: Boolean, ids: List<String>) {
        val delPlan = checkNotNull(dia.rutina(manana)).delPlan
        val libre = delPlan.ejercicios.isEmpty()
        if (libre) preferencias.guardarRutina(delPlan.id, ids)
        when {
            manana -> preferencias.planificar(RutinaPlanificada(reloj.hoy().plusDays(1), delPlan.id, ids))
            libre -> Unit
            dia.planificada?.rutinaId == delPlan.id -> preferencias.planificar(dia.planificada.copy(ejercicios = ids))
            else -> preferencias.editarRutina(EdicionRutina(delPlan.id, dia.terminadas.size, ids))
        }
    }

    /** Desde ahora ese día del plan es así. */
    suspend fun guardar(manana: Boolean = false) = turno.withLock {
        val rutina = dia.first().rutina(manana) ?: return@withLock
        if (rutina.sePuedeGuardar) preferencias.guardarRutina(rutina.delPlan.id, rutina.ids)
    }

    /** Vuelve a la original del plan. */
    suspend fun restaurar(manana: Boolean = false) = turno.withLock {
        val dia = dia.first()
        val delPlan = dia.rutina(manana)?.delPlan ?: return@withLock
        preferencias.guardarRutina(delPlan.id, null)
        anotar(dia, manana, delPlan.ids)
    }
}
