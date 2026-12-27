package com.step_gym.dominio.reglas

import com.step_gym.dominio.modelo.Catalogo
import com.step_gym.dominio.modelo.EjercicioRutina
import com.step_gym.dominio.modelo.ModoPlan
import com.step_gym.dominio.modelo.ModoPlan.CUERPO_COMPLETO
import com.step_gym.dominio.modelo.ModoPlan.POR_MUSCULO
import com.step_gym.dominio.modelo.Objetivo
import com.step_gym.dominio.modelo.Plan
import com.step_gym.dominio.modelo.PlanElegido
import com.step_gym.dominio.modelo.Rutina
import com.step_gym.dominio.modelo.Zona
import org.junit.Assert.assertEquals
import org.junit.Test

class PlanesTest {
    private val musculos = listOf("piernas", "pecho", "espalda", "hombros", "brazos")
    private val catalogo = Catalogo(
        ejercicios = emptyList(),
        rutinas = (musculos + musculos.flatMap { listOf("solo_$it", "${it}_2") } + listOf("a", "b")).map { id ->
            val zona = Zona.entries.find { it.name.lowercase() == id.removePrefix("solo_").removeSuffix("_2") }
            Rutina(id, id, listOf(EjercicioRutina("x", 3, 12)), zona)
        },
        planes = listOf(
            Plan(1, CUERPO_COMPLETO, listOf("a", "b")),
            Plan(1, POR_MUSCULO, musculos),
            Plan(2, POR_MUSCULO, musculos.map { "${it}_2" }),
        ),
    )

    @Test
    fun `un musculo por dia recorre los cinco sin repetir`() {
        assertEquals(musculos, proximas(POR_MUSCULO, 5))
        assertEquals(listOf("piernas", "pecho", "espalda"), proximas(POR_MUSCULO, 3))
    }

    @Test
    fun `cuerpo completo turna dos rutinas y nunca repite la del dia anterior`() {
        assertEquals(listOf("a", "b", "a", "b", "a"), proximas(CUERPO_COMPLETO, 5))
        assertEquals(listOf("b", "a", "b", "a", "b"), proximas(CUERPO_COMPLETO, 5, "a", "b"))
    }

    @Test
    fun `sigue desde la ultima hecha aunque se falte o se cambie de modo`() {
        assertEquals("espalda", proximas(POR_MUSCULO, 5, "pecho", "piernas").first())
        assertEquals("piernas", proximas(POR_MUSCULO, 5, "brazos").first())
        // Probó cuerpo completo y volvió: retoma donde estaba.
        assertEquals("espalda", proximas(POR_MUSCULO, 5, "b", "a", "pecho").first())
        assertEquals("a", proximas(CUERPO_COMPLETO, 5, "pecho").first())
    }

    @Test
    fun `un entrenamiento suelto avanza el plan solo si era lo que tocaba`() {
        assertEquals("pecho", proximas(POR_MUSCULO, 5, "solo_piernas").first())
        assertEquals("piernas", proximas(POR_MUSCULO, 5, "solo_brazos").first())
        assertEquals("espalda", proximas(POR_MUSCULO, 5, "solo_brazos", "pecho").first())
        assertEquals("hombros", proximas(POR_MUSCULO, 5, "solo_espalda", "solo_brazos", "pecho").first())
        assertEquals("b", proximas(CUERPO_COMPLETO, 5, "solo_piernas", "a").first())
    }

    @Test
    fun `al subir de nivel sigue con el musculo que tocaba`() {
        val nivel2 = elegido(POR_MUSCULO, 5).copy(nivel = 2)
        assertEquals("espalda_2", proximasRutinas(catalogo, nivel2, listOf("pecho", "piernas")).first().id)
    }

    @Test
    fun `cuerpo completo baja a dos series desde cuatro dias`() {
        assertEquals(listOf(3, 3, 2, 2), PlanElegido.DIAS.map { series(CUERPO_COMPLETO, it) })
        assertEquals(listOf(3, 3, 3, 3), PlanElegido.DIAS.map { series(POR_MUSCULO, it) })
    }

    private fun series(modo: ModoPlan, dias: Int) =
        proximasRutinas(catalogo, elegido(modo, dias), emptyList()).first().ejercicios.first().series

    private fun proximas(modo: ModoPlan, dias: Int, vararg hechas: String) =
        proximasRutinas(catalogo, elegido(modo, dias), hechas.toList()).map { it.id }

    private fun elegido(modo: ModoPlan, dias: Int) = PlanElegido(Objetivo.PONERME_EN_FORMA, modo, dias)
}
