package com.step_gym.app.pantallas.hoy

import com.step_gym.dominio.contrato.CatalogoRepository
import com.step_gym.dominio.contrato.PreferenciasRepository
import com.step_gym.dominio.contrato.SesionRepository
import com.step_gym.dominio.modelo.EdicionRutina
import com.step_gym.dominio.modelo.PlanElegido
import com.step_gym.dominio.modelo.Sesion
import com.step_gym.dominio.modelo.SesionTerminada
import com.step_gym.dominio.reglas.RutinaDeHoy
import com.step_gym.dominio.reglas.con
import com.step_gym.dominio.reglas.ordenada
import com.step_gym.dominio.reglas.rutinaDeHoy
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
)

/** Lee y cambia la rutina de hoy, esté o no empezado el entrenamiento. */
class EditorRutina @Inject constructor(
    private val sesiones: SesionRepository,
    private val catalogo: CatalogoRepository,
    private val preferencias: PreferenciasRepository,
) {
    /** De a un cambio por vez: dos toques seguidos no se pisan. */
    private val turno = Mutex()

    val dia: Flow<Dia> = combine(
        sesiones.enCurso,
        sesiones.terminadas,
        preferencias.plan,
        preferencias.edicion,
        preferencias.propias,
    ) { sesion, terminadas, plan, edicion, propias ->
        val hechas = terminadas.map { it.rutinaId }
        Dia(rutinaDeHoy(catalogo.catalogo(), plan, hechas, sesion, edicion, propias), sesion, terminadas, plan)
    }

    /** No quita los que tienen series ni deja la rutina vacía. */
    suspend fun cambiar(cambio: (List<String>) -> List<String>) = turno.withLock {
        val (hoy, sesion, terminadas) = dia.first()
        val nuevos = cambio(hoy.ids).distinct()
        val ids = hoy.fijos.filter { it !in nuevos } + nuevos
        if (ids.isEmpty()) return@withLock
        if (sesion == null) {
            anotar(hoy, terminadas.size, ids)
        } else {
            // Un entrenamiento de otro plan no pasa a ser el día libre que toca.
            val base = if (hoy.esLibre && sesion.rutinaId != hoy.delPlan.id) hoy.rutina else hoy.delPlan
            sesiones.ajustar(base.con(ids, catalogo.catalogo()))
        }
    }

    /** Los mismos ejercicios en otro orden. Vale por hoy, como los demás cambios. */
    suspend fun ordenar(ids: List<String>) = turno.withLock {
        val (hoy, sesion, terminadas) = dia.first()
        val rutina = hoy.rutina.ordenada(ids) ?: return@withLock
        if (sesion == null) {
            anotar(hoy, terminadas.size, ids)
        } else {
            sesiones.ajustar(rutina)
        }
    }

    /** Vale por hoy. Si la arma la persona, así queda siempre. */
    private suspend fun anotar(hoy: RutinaDeHoy, hechas: Int, ids: List<String>) = if (hoy.esLibre) {
        preferencias.guardarRutina(hoy.delPlan.id, ids)
    } else {
        preferencias.editarRutina(EdicionRutina(hoy.delPlan.id, hechas, ids))
    }

    /** Desde ahora ese día del plan es así. */
    suspend fun guardar() = turno.withLock {
        val hoy = dia.first().hoy
        if (hoy.sePuedeGuardar) preferencias.guardarRutina(hoy.delPlan.id, hoy.ids)
    }

    /** Vuelve a la original del plan. */
    suspend fun restaurar() = turno.withLock {
        preferencias.guardarRutina(dia.first().hoy.delPlan.id, null)
        preferencias.editarRutina(null)
    }
}
