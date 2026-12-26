package com.step_gym.dominio.reglas

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

fun lunesDe(fecha: LocalDate): LocalDate = fecha.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

/** Semanas seguidas con algún entrenamiento. La actual suma si ya entrenó, pero no corta la racha. */
fun semanasSeguidas(fechas: Collection<LocalDate>, hoy: LocalDate): Int {
    val semanas = fechas.map(::lunesDe).toSet()
    var semana = lunesDe(hoy)
    var total = if (semana in semanas) 1 else 0
    semana = semana.minusWeeks(1)
    while (semana in semanas) {
        total++
        semana = semana.minusWeeks(1)
    }
    return total
}
