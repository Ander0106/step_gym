package com.step_gym.dominio.modelo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class PesoTest {
    @Test
    fun `acepta coma y punto decimal`() {
        assertEquals(1750, Peso.leer("17,5", UnidadPeso.KG)?.centesimas)
        assertEquals(1750, Peso.leer(" 17.5 ", UnidadPeso.KG)?.centesimas)
        assertEquals(0, Peso.leer("0", UnidadPeso.KG)?.centesimas)
    }

    @Test
    fun `rechaza textos que no son un peso`() {
        listOf("", "abc", "-5", "1,2,3", "17,", "99999").forEach {
            assertNull("Debía rechazar: $it", Peso.leer(it, UnidadPeso.KG))
        }
    }

    @Test
    fun `muestra el numero sin ceros sobrantes`() {
        assertEquals("40", Peso(4000, UnidadPeso.KG).texto())
        assertEquals("17,5", Peso(1750, UnidadPeso.KG).texto())
        assertEquals("0", Peso(0, UnidadPeso.KG).texto())
    }

    @Test
    fun `no permite pesos negativos`() {
        assertThrows(IllegalArgumentException::class.java) { Peso(-1, UnidadPeso.KG) }
    }

    @Test
    fun `un color desconocido vuelve al inicial`() {
        assertEquals(ColorApp.AZUL, ColorApp.desde("AZUL"))
        assertEquals(ColorApp.TERRACOTA, ColorApp.desde("ROSA"))
        assertEquals(ColorApp.TERRACOTA, ColorApp.desde(null))
    }

    @Test
    fun `convierte a medias unidades y no toca su propia unidad`() {
        assertEquals(Peso(8800, UnidadPeso.LB), Peso(4000, UnidadPeso.KG).en(UnidadPeso.LB))
        assertEquals(Peso(4000, UnidadPeso.KG), Peso(8800, UnidadPeso.LB).en(UnidadPeso.KG))
        assertEquals(Peso(1733, UnidadPeso.KG), Peso(1733, UnidadPeso.KG).en(UnidadPeso.KG))
        assertEquals(Peso(0, UnidadPeso.LB), Peso(0, UnidadPeso.KG).en(UnidadPeso.LB))
    }
}
