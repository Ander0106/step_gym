package com.step_gym.dominio.reglas

import com.step_gym.dominio.modelo.Objetivo
import com.step_gym.dominio.modelo.Peso
import com.step_gym.dominio.modelo.UnidadPeso.KG
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class ObjetivosTest {
    /** Miércoles. */
    private val hoy = LocalDate.of(2026, 12, 30)
    private val lunes = lunesDe(hoy)

    private fun semana(hace: Long, dias: Int) = (0L until dias).map { lunes.minusWeeks(hace).plusDays(it) }

    private fun avance(
        objetivo: Objetivo,
        entrenados: List<LocalDate> = emptyList(),
        ejercicios: List<List<Punto>> = emptyList(),
        pesos: List<Pair<LocalDate, Peso>> = emptyList(),
    ) = avanceHacia(objetivo, entrenados.toSet(), 3, ejercicios, pesos, hoy)

    private fun punto(haceDias: Long, kilos: Int?) =
        Punto(hoy.minusDays(haceDias), kilos?.let { Peso(it * 100, KG) }, 12)

    @Test
    fun `ponerse en forma cuenta las semanas que cumplio su plan`() {
        val dias = semana(6, 3) + semana(4, 3) + semana(3, 2) + semana(2, 4) + semana(0, 2)
        val avance = avance(Objetivo.PONERME_EN_FORMA, dias) as AvanceObjetivo.Constante
        // La semana sin entrenar también cuenta. La actual va aparte: no terminó.
        assertEquals(AvanceObjetivo.Constante(listOf(3, 2, 4, 0), 3, 2), avance)
        assertEquals(2, avance.cumplidas)
    }

    @Test
    fun `la semana en que empezo no se le reclama`() {
        val pocos = avance(Objetivo.PONERME_EN_FORMA, semana(1, 1) + semana(0, 1))
        assertEquals(AvanceObjetivo.Constante(emptyList(), 3, 1), pocos)
        val cumplio = avance(Objetivo.PONERME_EN_FORMA, semana(1, 3))
        assertEquals(AvanceObjetivo.Constante(listOf(3), 3, 0), cumplio)
        assertEquals(AvanceObjetivo.Constante(emptyList(), 3, 0), avance(Objetivo.PONERME_EN_FORMA))
    }

    @Test
    fun `ganar musculo compara con el peso de hace cuatro semanas`() {
        val ejercicios = listOf(
            // Subió antes, pero en este mes sigue igual.
            listOf(punto(60, 20), punto(30, 30), punto(3, 30)),
            listOf(punto(20, 20), punto(2, 25)),
            listOf(punto(20, 20), punto(2, 15)),
            // No se pueden comparar: una sola vez, sin peso, o dejado hace mucho.
            listOf(punto(5, 40)),
            listOf(punto(20, null), punto(2, null)),
            listOf(punto(60, 20), punto(40, 30)),
        )
        assertEquals(AvanceObjetivo.Fuerza(1, 3), avance(Objetivo.GANAR_MUSCULO, ejercicios = ejercicios))
        assertEquals(AvanceObjetivo.Fuerza(0, 0), avance(Objetivo.GANAR_MUSCULO))
    }

    @Test
    fun `bajar de peso compara promedios de cada semana`() {
        val pesos = listOf(
            lunes.minusWeeks(9) to Peso(8000, KG),
            lunes.minusWeeks(4) to Peso(7200, KG),
            lunes.minusWeeks(4).plusDays(2) to Peso(7290, KG),
            lunes.minusWeeks(1) to Peso(7150, KG),
            hoy to Peso(7120, KG),
        )
        val avance = avance(Objetivo.BAJAR_DE_PESO, pesos = pesos) as AvanceObjetivo.PesoCorporal
        assertEquals(listOf(7250, 7150, 7120), avance.semanas.map { it.second.centesimas })
        assertEquals(-130, avance.cambio)
        assertEquals(4, avance.duracion)
        assertEquals(AvanceObjetivo.PesoCorporal(emptyList()), avance(Objetivo.BAJAR_DE_PESO, pesos = pesos.take(1)))
    }
}
