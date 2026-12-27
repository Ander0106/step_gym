package com.step_gym.dominio.reglas

import com.step_gym.dominio.modelo.Constancia
import com.step_gym.dominio.modelo.PlanElegido
import java.time.LocalDate

// Valores propuestos: un entrenador debe confirmarlos.
private const val SESIONES_PARA_SUBIR = 24
private const val SEMANAS_QUE_MIRA = 8
private const val SEMANAS_CONSTANTES = 6
private const val DIAS_POR_SEMANA = 2

/** Sesiones que espera la app para volver a proponer el nivel si la persona dijo que no. */
const val SESIONES_DE_ESPERA = 12

/** No se le pide a la persona que se clasifique: sale de lo que hizo y de lo que sabe hacer. */
fun nivelInicial(constancia: Constancia, dominaLoBasico: Boolean): Int =
    if (constancia == Constancia.SEGUIDO && dominaLoBasico) PlanElegido.EN_PROGRESO else PlanElegido.PRINCIPIANTE

/**
 * Si conviene proponer el nivel 2: suficientes sesiones y constancia en las últimas semanas, sin
 * contar la actual. [fechas] trae una por sesión. La técnica se le pregunta a la persona.
 */
fun listoParaSubir(fechas: List<LocalDate>, hoy: LocalDate, desde: Int = 0): Boolean {
    if (fechas.size < maxOf(SESIONES_PARA_SUBIR, desde)) return false
    val diasPorSemana = fechas.distinct().groupingBy(::lunesDe).eachCount()
    val constantes = (1L..SEMANAS_QUE_MIRA).count {
        (diasPorSemana[lunesDe(hoy).minusWeeks(it)] ?: 0) >= DIAS_POR_SEMANA
    }
    return constantes >= SEMANAS_CONSTANTES
}
