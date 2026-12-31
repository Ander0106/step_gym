package com.step_gym.dominio.reglas

import com.step_gym.dominio.modelo.Objetivo
import com.step_gym.dominio.modelo.Peso
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt

private const val SEMANAS_DEL_OBJETIVO = 4L

/** Cuánto avanzó hacia su objetivo, solo con lo que anotó. No cambia la rutina ni los pesos sugeridos. */
sealed interface AvanceObjetivo {
    /** Ponerse en forma. [semanas] trae los días de cada semana ya terminada, de la más antigua a la última. */
    data class Constante(val semanas: List<Int>, val plan: Int, val estaSemana: Int) : AvanceObjetivo {
        val cumplidas get() = semanas.count { it >= plan }
    }

    /** Ganar músculo. [total] son los ejercicios con peso que se pueden comparar. */
    data class Fuerza(val subieron: Int, val total: Int) : AvanceObjetivo

    /** Bajar de peso. Promedio de cada semana con registros: el peso cambia de un día a otro. */
    data class PesoCorporal(val semanas: List<Pair<LocalDate, Peso>>) : AvanceObjetivo {
        /** En centésimas. Negativo si bajó. */
        val cambio get() = semanas.last().second.centesimas - semanas.first().second.centesimas
        val duracion get() = ChronoUnit.WEEKS.between(semanas.first().first, semanas.last().first).toInt()
    }
}

/** [pesos] va con su fecha y todos en la misma unidad. */
fun avanceHacia(
    objetivo: Objetivo,
    entrenados: Set<LocalDate>,
    diasDelPlan: Int,
    ejercicios: List<List<Punto>>,
    pesos: List<Pair<LocalDate, Peso>>,
    hoy: LocalDate,
): AvanceObjetivo = when (objetivo) {
    Objetivo.PONERME_EN_FORMA -> constante(entrenados, diasDelPlan, hoy)
    Objetivo.GANAR_MUSCULO -> fuerza(ejercicios, hoy)
    Objetivo.BAJAR_DE_PESO -> pesoCorporal(pesos, hoy)
}

private fun constante(entrenados: Set<LocalDate>, plan: Int, hoy: LocalDate): AvanceObjetivo.Constante {
    val actual = lunesDe(hoy)
    val porSemana = entrenados.groupingBy(::lunesDe).eachCount()
    val primera = porSemana.keys.minOrNull()
    val semanas = (SEMANAS_DEL_OBJETIVO downTo 1).map(actual::minusWeeks).filter {
        // La semana en que empezó pudo no alcanzarle: solo cuenta si la cumplió.
        primera != null && (it > primera || it == primera && porSemana.getValue(it) >= plan)
    }
    return AvanceObjetivo.Constante(semanas.map { porSemana[it] ?: 0 }, plan, porSemana[actual] ?: 0)
}

/** Compara la última vez de cada ejercicio con lo que levantaba hace cuatro semanas, o la primera vez si empezó después. */
private fun fuerza(ejercicios: List<List<Punto>>, hoy: LocalDate): AvanceObjetivo.Fuerza {
    val desde = hoy.minusWeeks(SEMANAS_DEL_OBJETIVO)
    val subidas = ejercicios.mapNotNull { puntos ->
        val conPeso = puntos.mapNotNull { p -> p.peso?.let { p.fecha to it.centesimas } }
        val (fecha, ahora) = conPeso.lastOrNull() ?: return@mapNotNull null
        val (antesFecha, antes) = conPeso.lastOrNull { it.first < desde } ?: conPeso.first()
        if (fecha < desde || fecha == antesFecha) null else ahora > antes
    }
    return AvanceObjetivo.Fuerza(subidas.count { it }, subidas.size)
}

private fun pesoCorporal(pesos: List<Pair<LocalDate, Peso>>, hoy: LocalDate): AvanceObjetivo.PesoCorporal {
    val desde = lunesDe(hoy).minusWeeks(SEMANAS_DEL_OBJETIVO)
    val semanas = pesos.filter { it.first >= desde }.groupBy { lunesDe(it.first) }.toSortedMap().map { (lunes, deEsta) ->
        // A un decimal, como se muestra: así la diferencia coincide con lo que se lee.
        val promedio = (deEsta.map { it.second.centesimas }.average() / 10).roundToInt() * 10
        lunes to Peso(promedio, deEsta.first().second.unidad)
    }
    return AvanceObjetivo.PesoCorporal(semanas)
}
