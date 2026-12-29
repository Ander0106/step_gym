package com.step_gym.dominio.modelo

import java.time.LocalDate

/** Cuánto más podía hacer al terminar el ejercicio. El orden no cambia: se guarda su posición. */
enum class Esfuerzo { LIMITE, POCO_MARGEN, CON_MARGEN }

/** [valor] son repeticiones o segundos, según cómo se mide el ejercicio. */
data class Serie(val numero: Int, val peso: Peso?, val valor: Int)

data class EjercicioSesion(
    val id: String,
    val ejercicioId: String,
    val orden: Int,
    val seriesObjetivo: Int,
    val valorObjetivo: Int,
    val series: List<Serie>,
    val esfuerzo: Esfuerzo? = null,
    /** Ejercicio del plan, si se cambió por otra opción. */
    val reemplazaA: String? = null,
) {
    val completo get() = series.size >= seriesObjetivo

    /** Cuántas series se pueden pedir: nunca menos que las ya anotadas. */
    val seriesPosibles get() = maxOf(1, series.size)..MAXIMO_SERIES

    companion object {
        const val MAXIMO_SERIES = 10
    }
}

data class Sesion(
    val id: String,
    val rutinaId: String,
    val estado: EstadoSesion,
    val fecha: LocalDate,
    val iniciadaEn: Long,
    val terminadaEn: Long?,
    val ordenActual: Int,
    val descansoHasta: Long?,
    val ejercicios: List<EjercicioSesion>,
) {
    val actual get() = ejercicios.first { it.orden == ordenActual }
    val totalSeries get() = ejercicios.sumOf { it.series.size }

    /** Orden del ejercicio que toca: el actual o, si ya está completo, el próximo que falte. Null si no falta ninguno. */
    val pendiente: Int?
        get() = actual.takeUnless { it.completo }?.orden
            ?: ejercicios.firstOrNull { it.orden > ordenActual && !it.completo }?.orden
            ?: ejercicios.firstOrNull { !it.completo }?.orden

    /** Al menos 1 minuto, aunque se cambie la hora del teléfono a mitad del entrenamiento. */
    val minutos get() = (((terminadaEn ?: iniciadaEn) - iniciadaEn) / 60_000).coerceAtLeast(1)
}

/** Lo que se hizo un día con un ejercicio, con el objetivo que tenía entonces. */
data class Registro(
    val fecha: LocalDate,
    val series: List<Serie>,
    val seriesObjetivo: Int,
    val valorObjetivo: Int,
    val esfuerzo: Esfuerzo? = null,
)

/** Una sesión terminada, sin sus series. */
data class SesionTerminada(val id: String, val rutinaId: String, val fecha: LocalDate)
