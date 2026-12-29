package com.step_gym.dominio.modelo

import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.LocalTime

data class Recordatorio(
    val activo: Boolean = false,
    val dias: Set<DayOfWeek> = emptySet(),
    val hora: LocalTime = LocalTime.of(18, 0),
) {
    /** El próximo aviso después de [desde]. Null si está apagado o no tiene días. */
    fun proximo(desde: LocalDateTime): LocalDateTime? = if (!activo) {
        null
    } else {
        (0L..7L).map { desde.toLocalDate().plusDays(it).atTime(hora) }
            .firstOrNull { it.dayOfWeek in dias && it > desde }
    }

    companion object {
        /** Días repartidos en la semana para un plan de [cantidad] días. */
        fun sugerido(cantidad: Int) = Recordatorio(
            dias = when (cantidad) {
                2 -> setOf(DayOfWeek.MONDAY, DayOfWeek.THURSDAY)
                3 -> setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY)
                4 -> setOf(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY)
                else -> DayOfWeek.entries.take(cantidad).toSet()
            },
        )
    }
}
