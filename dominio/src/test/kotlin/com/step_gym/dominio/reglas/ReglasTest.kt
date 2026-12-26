package com.step_gym.dominio.reglas

import com.step_gym.dominio.modelo.Peso
import com.step_gym.dominio.modelo.Serie
import com.step_gym.dominio.modelo.UnidadPeso.KG
import com.step_gym.dominio.modelo.UnidadPeso.LB
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class ReglasTest {
    private fun series(peso: Int?, vararg valores: Int) =
        valores.mapIndexed { i, v -> Serie(i + 1, peso?.let { Peso(it, KG) }, v) }

    @Test
    fun `compara primero el peso y despues las repeticiones`() {
        assertEquals(Comparacion.PrimeraVez, comparar(series(4000, 12), null))
        assertEquals(Comparacion.CambioPeso(Peso(250, KG), true), comparar(series(4250, 8), series(4000, 12)))
        assertEquals(Comparacion.CambioPeso(Peso(500, KG), false), comparar(series(3500, 12), series(4000, 12)))
        assertEquals(Comparacion.CambioValor(2, true), comparar(series(4000, 12, 12), series(4000, 12, 10)))
        assertEquals(Comparacion.CambioValor(5, false), comparar(series(null, 20), series(null, 25)))
        assertEquals(Comparacion.Igual, comparar(series(4000, 12), series(4000, 12)))
        val enLibras = listOf(Serie(1, Peso(8800, LB), 12))
        assertEquals(Comparacion.Igual, comparar(enLibras, series(4000, 12)))
        assertEquals(Comparacion.Igual, comparar(series(4000, 12), enLibras))
    }

    @Test
    fun `el descanso no se vuelve absurdo si cambia la hora`() {
        assertEquals(90_000, Descanso.restante(190_000, 100_000))
        assertEquals(0, Descanso.restante(100_000, 100_000))
        assertEquals(0, Descanso.restante(100_000, 500_000))
        assertEquals(0, Descanso.restante(3_700_000, 100_000))
        assertEquals(0, Descanso.restante(null, 100_000))
        assertEquals(Descanso.MAXIMO, Descanso.alargar(160_000))
    }

    @Test
    fun `cuenta semanas seguidas sin cortar por la semana actual`() {
        val viernes = LocalDate.of(2026, 12, 25)
        assertEquals(0, semanasSeguidas(emptyList(), viernes))
        assertEquals(1, semanasSeguidas(listOf(viernes), viernes))
        assertEquals(2, semanasSeguidas(listOf(viernes.minusDays(7), viernes.minusDays(14)), viernes))
        assertEquals(1, semanasSeguidas(listOf(viernes, viernes.minusDays(14)), viernes))
        // Domingo y lunes son semanas distintas.
        val lunes = LocalDate.of(2026, 12, 21)
        assertEquals(2, semanasSeguidas(listOf(lunes, lunes.minusDays(1)), lunes))
    }
}
