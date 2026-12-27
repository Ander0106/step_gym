package com.step_gym.dominio.reglas

import com.step_gym.dominio.modelo.Constancia
import com.step_gym.dominio.modelo.PlanElegido.Companion.EN_PROGRESO
import com.step_gym.dominio.modelo.PlanElegido.Companion.PRINCIPIANTE
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NivelesTest {
    private val hoy = LocalDate.of(2026, 12, 25)

    /** [dias] entrenamientos en cada una de las semanas anteriores. */
    private fun semanas(cuantas: Int, dias: Int) = (1L..cuantas).flatMap { s ->
        (0L until dias).map { lunesDe(hoy).minusWeeks(s).plusDays(it) }
    }

    @Test
    fun `empieza en el nivel dos solo si entrena seguido y domina lo basico`() {
        assertEquals(EN_PROGRESO, nivelInicial(Constancia.SEGUIDO, true))
        assertEquals(PRINCIPIANTE, nivelInicial(Constancia.SEGUIDO, false))
        assertEquals(PRINCIPIANTE, nivelInicial(Constancia.A_VECES, true))
        assertEquals(PRINCIPIANTE, nivelInicial(Constancia.NADA, true))
    }

    @Test
    fun `propone subir con suficientes sesiones y constancia`() {
        assertTrue(listoParaSubir(semanas(8, 3), hoy))
        assertTrue("6 de 8 semanas alcanzan", listoParaSubir(semanas(6, 4), hoy))
        assertFalse("Pocas sesiones", listoParaSubir(semanas(8, 2), hoy))
        assertFalse("Pocas semanas", listoParaSubir(semanas(5, 5), hoy))
        assertFalse("Un día por semana", listoParaSubir(semanas(30, 1), hoy))
        assertFalse("Lo dejó hace dos meses", listoParaSubir(semanas(8, 4).map { it.minusWeeks(8) }, hoy))
        val repetidas = semanas(8, 1).flatMap { d -> List(4) { d } }
        assertFalse("Cuatro sesiones el mismo día no son constancia", listoParaSubir(repetidas, hoy))
    }

    @Test
    fun `si dijo que no espera mas sesiones`() {
        assertFalse(listoParaSubir(semanas(8, 3), hoy, desde = 24 + SESIONES_DE_ESPERA))
        assertTrue(listoParaSubir(semanas(12, 3), hoy, desde = 24 + SESIONES_DE_ESPERA))
    }
}
