package com.step_gym.dominio.reglas

import com.step_gym.dominio.modelo.Catalogo
import com.step_gym.dominio.modelo.ModoPlan
import com.step_gym.dominio.modelo.PlanElegido
import com.step_gym.dominio.modelo.Rutina
import com.step_gym.dominio.modelo.Sesion
import com.step_gym.dominio.modelo.Zona
import java.time.LocalDate

/** Con cuerpo completo desde estos días se hacen menos series, porque cada músculo se repite más. */
private const val DIAS_DE_CARGA_REPARTIDA = 4
private const val SERIES_REPARTIDAS = 2

/**
 * Próximas rutinas, una por día de la semana elegida. Sigue el orden del plan desde la última
 * hecha, no el día del calendario: faltar un día no hace perder ninguna. [hechas] va de la más
 * reciente a la más antigua. Un entrenamiento suelto solo avanza el plan si era la zona que tocaba.
 */
fun proximasRutinas(catalogo: Catalogo, elegido: PlanElegido, hechas: List<String>): List<Rutina> {
    val ids = catalogo.plan(elegido.modo, elegido.nivel).rutinas
    val zonas = ids.map { catalogo.rutina(it)?.zona }
    val inicio = hechas.asReversed().fold(0) { toca, hecha ->
        val zona = catalogo.rutina(hecha)?.zona
        when {
            hecha in ids -> (ids.indexOf(hecha) + 1) % ids.size
            zona != null && zona == zonas[toca] -> (toca + 1) % ids.size
            else -> toca
        }
    }
    return List(elegido.dias) { i ->
        checkNotNull(catalogo.rutina(ids[(inicio + i) % ids.size])).ajustada(elegido).agrupada(catalogo)
    }
}

/** Días que descansa una zona antes de repetirla, contando el día en que se entrenó. */
private const val DIAS_DE_DESCANSO = 2L

/** Desde qué fecha un entrenamiento cuenta como reciente. */
fun inicioDelDescanso(hoy: LocalDate): LocalDate = hoy.minusDays(DIAS_DE_DESCANSO - 1)

/** Zonas con alguna serie hecha hoy o ayer. */
fun zonasRecientes(catalogo: Catalogo, sesiones: List<Sesion>, hoy: LocalDate): Set<Zona> =
    sesiones.filter { it.fecha >= inicioDelDescanso(hoy) }
        .flatMap { it.ejercicios }
        .filter { it.series.isNotEmpty() }
        .mapNotNull { catalogo.ejercicio(it.ejercicioId)?.zona }
        .toSet()

private fun Rutina.ajustada(elegido: PlanElegido): Rutina {
    if (elegido.modo != ModoPlan.CUERPO_COMPLETO || elegido.dias < DIAS_DE_CARGA_REPARTIDA) return this
    return copy(ejercicios = ejercicios.map { it.copy(series = minOf(it.series, SERIES_REPARTIDAS)) })
}
