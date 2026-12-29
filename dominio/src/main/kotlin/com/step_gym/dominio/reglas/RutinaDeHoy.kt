package com.step_gym.dominio.reglas

import com.step_gym.dominio.modelo.Catalogo
import com.step_gym.dominio.modelo.EdicionRutina
import com.step_gym.dominio.modelo.EjercicioRutina
import com.step_gym.dominio.modelo.PlanElegido
import com.step_gym.dominio.modelo.Rutina
import com.step_gym.dominio.modelo.RutinaPlanificada
import com.step_gym.dominio.modelo.Sesion
import com.step_gym.dominio.modelo.ids
import java.time.LocalDate

private const val SERIES_AL_AGREGAR = 3

/**
 * Lo que toca hoy: sale del plan y la persona lo puede cambiar.
 * [delPlan] es la original y [habitual] la que guardó en su lugar, si guardó una.
 */
data class RutinaDeHoy(
    val rutina: Rutina,
    val delPlan: Rutina,
    private val habitual: Rutina,
    /** Con series anotadas: no se quitan. */
    val fijos: Set<String>,
) {
    val ids get() = rutina.ids

    /** La arma la persona: no hay una original a la que volver. */
    val esLibre get() = delPlan.ejercicios.isEmpty()
    val editada get() = !esLibre && ids != delPlan.ids

    /** Si ya casi no trabaja el músculo de ese día, no se guarda en su lugar: el plan dejaría de avanzar. */
    val sePuedeGuardar get() = rutina.id == delPlan.id && ids != habitual.ids
}

/** La que vale en [fecha]: la última que no pasó de largo un entrenamiento terminado en [fechas]. */
fun List<RutinaPlanificada>.vigenteEl(fecha: LocalDate, fechas: List<LocalDate>): RutinaPlanificada? =
    filter { plan -> plan.fecha <= fecha && fechas.none { it >= plan.fecha } }.maxByOrNull { it.fecha }

/**
 * [hechas] son las rutinas terminadas, de la más reciente a la más antigua.
 * Con una [planificada] del plan elegido, toca esa y no la que sigue en el orden.
 */
fun rutinaDeHoy(
    catalogo: Catalogo,
    plan: PlanElegido?,
    hechas: List<String>,
    sesion: Sesion?,
    edicion: EdicionRutina?,
    propias: Map<String, List<String>>,
    planificada: RutinaPlanificada? = null,
): RutinaDeHoy {
    val deLaSesion = sesion?.let { catalogo.rutina(it.rutinaId) }
    val elegida = planificada?.takeIf { plan != null && it.rutinaId in rutinasDelPlan(catalogo, plan) }
    val delPlan = elegida?.let { catalogo.rutina(it.rutinaId)?.agrupada(catalogo) } ?: plan?.let { proximasRutinas(catalogo, it, hechas).first() } ?: deLaSesion ?: catalogo.rutinas.first()
    val habitual = propias[delPlan.id]?.let { delPlan.con(it, catalogo) } ?: delPlan
    val vigente = edicion?.takeIf { it.rutinaId == delPlan.id && it.hechas == hechas.size }
    val rutina = when {
        sesion != null -> (deLaSesion ?: delPlan).copy(
            ejercicios = sesion.ejercicios.map { EjercicioRutina(it.ejercicioId, it.seriesObjetivo, it.valorObjetivo) },
        )
        // Un día libre siempre es como la persona lo tiene armado.
        elegida != null && delPlan.ejercicios.isNotEmpty() -> delPlan.con(elegida.ejercicios, catalogo)
        vigente != null -> delPlan.con(vigente.ejercicios, catalogo)
        else -> habitual
    }
    val fijos = sesion?.ejercicios.orEmpty().filter { it.series.isNotEmpty() }.map { it.ejercicioId }.toSet()
    return RutinaDeHoy(rutina, delPlan, habitual, fijos)
}

/** La que toca mañana: la planificada o, si no hay, la que sigue a la de [hoy]. */
fun rutinaDeManana(
    catalogo: Catalogo,
    plan: PlanElegido,
    hechas: List<String>,
    hoy: RutinaDeHoy,
    entrenoHoy: Boolean,
    edicion: EdicionRutina?,
    propias: Map<String, List<String>>,
    planificada: RutinaPlanificada?,
): RutinaDeHoy {
    val antes = if (entrenoHoy) hechas else listOf(hoy.rutina.id) + hechas
    return rutinaDeHoy(catalogo, plan, antes, null, edicion, propias, planificada)
}

/**
 * La rutina con estos ejercicios, agrupados por músculo. Los que ya tenía conservan sus series.
 * Si ya no [sigueSiendo] la misma, pasa a ser la rutina suelta de la zona principal y
 * así el plan no da ese día por hecho.
 */
fun Rutina.con(ids: List<String>, catalogo: Catalogo): Rutina {
    val nuevos = ids.mapNotNull { id ->
        ejercicios.find { it.ejercicioId == id }
            ?: catalogo.ejercicio(id)?.let { EjercicioRutina(id, SERIES_AL_AGREGAR, it.valorObjetivo) }
    }
    if (nuevos.isEmpty()) return this
    val zonas = nuevos.mapNotNull { catalogo.ejercicio(it.ejercicioId)?.zona }.groupingBy { it }.eachCount()
    val principal = zonas.maxByOrNull { it.value }?.key
    val base = if (principal == null || sigueSiendo(ids, catalogo)) {
        this
    } else {
        catalogo.rutinaDe(principal)
    }
    return base.copy(ejercicios = nuevos).agrupada(catalogo)
}

/** La misma rutina en este orden. Null si no son los mismos ejercicios o si ya estaba así. */
fun Rutina.ordenada(ids: List<String>): Rutina? {
    if (ids == this.ids || ids.sorted() != this.ids.sorted()) return null
    return copy(ejercicios = ids.map { id -> ejercicios.first { it.ejercicioId == id } })
}

/** Conserva al menos la mitad de su zona o, si es de cuerpo completo, la mitad de sus ejercicios. */
fun Rutina.sigueSiendo(ids: List<String>, catalogo: Catalogo): Boolean {
    if (zona == null) return ids.count { it in this.ids } * 2 >= ejercicios.size
    fun deLaZona(ids: List<String>) = ids.count { catalogo.ejercicio(it)?.zona == zona }
    return deLaZona(ids) * 2 >= deLaZona(this.ids)
}

/** Junta los ejercicios del mismo grupo, en el orden en que aparece cada uno. */
fun Rutina.agrupada(catalogo: Catalogo): Rutina =
    copy(ejercicios = ejercicios.groupBy { catalogo.ejercicio(it.ejercicioId)?.grupo }.values.flatten())
