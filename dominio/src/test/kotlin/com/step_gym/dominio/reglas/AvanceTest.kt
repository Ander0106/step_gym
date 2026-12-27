package com.step_gym.dominio.reglas

import com.step_gym.dominio.modelo.Marca
import com.step_gym.dominio.modelo.Peso
import com.step_gym.dominio.modelo.UnidadPeso.KG
import com.step_gym.dominio.modelo.UnidadPeso.LB
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AvanceTest {
    private fun dia(n: Int) = LocalDate.of(2026, 12, n)

    @Test
    fun `toma la mejor serie de cada dia y ordena por los mas hechos`() {
        val marcas = listOf(
            Marca("plancha", dia(3), null, 20),
            Marca("prensa", dia(3), Peso(2000, KG), 12),
            Marca("prensa", dia(3), Peso(2250, KG), 8),
            Marca("prensa", dia(3), Peso(2250, KG), 10),
            // 88 lb son 40 kg.
            Marca("prensa", dia(10), Peso(8800, LB), 12),
        )
        val (prensa, plancha) = avances(marcas, KG)
        assertEquals("prensa", prensa.ejercicioId)
        assertEquals(
            listOf(Punto(dia(3), Peso(2250, KG), 10), Punto(dia(10), Peso(4000, KG), 12)),
            prensa.puntos,
        )
        assertEquals(listOf(Punto(dia(3), null, 20)), plancha.puntos)
        assertEquals(emptyList<Avance>(), avances(emptyList(), KG))
    }

    @Test
    fun `el peso corporal solo descarta errores de escritura`() {
        assertTrue(pesoCorporalPosible(Peso(6240, KG)))
        assertTrue(pesoCorporalPosible(Peso(13750, LB)))
        assertFalse(pesoCorporalPosible(Peso(62400, KG)))
        assertFalse(pesoCorporalPosible(Peso(624, KG)))
        assertFalse(pesoCorporalPosible(Peso(0, LB)))
    }
}
