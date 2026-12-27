package com.step_gym.dominio.modelo

import java.time.DayOfWeek
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RecordatorioTest {
    // Viernes.
    private val viernes = LocalDateTime.of(2026, 12, 25, 10, 0)
    private val aviso = Recordatorio(activo = true, dias = setOf(DayOfWeek.FRIDAY))

    @Test
    fun `avisa hoy si falta y si no la semana siguiente`() {
        assertEquals(LocalDateTime.of(2026, 12, 25, 18, 0), aviso.proximo(viernes))
        val alSonar = viernes.withHour(18)
        assertEquals(LocalDateTime.of(2027, 1, 1, 18, 0), aviso.proximo(alSonar))
    }

    @Test
    fun `elige el dia mas cercano`() {
        val lunes = aviso.copy(dias = setOf(DayOfWeek.THURSDAY, DayOfWeek.MONDAY))
        assertEquals(LocalDateTime.of(2026, 12, 28, 18, 0), lunes.proximo(viernes))
    }

    @Test
    fun `apagado o sin dias no avisa`() {
        assertNull(aviso.copy(activo = false).proximo(viernes))
        assertNull(aviso.copy(dias = emptySet()).proximo(viernes))
    }

    @Test
    fun `sugiere tantos dias como el plan`() {
        PlanElegido.DIAS.forEach { assertEquals(it, Recordatorio.sugerido(it).dias.size) }
    }
}
