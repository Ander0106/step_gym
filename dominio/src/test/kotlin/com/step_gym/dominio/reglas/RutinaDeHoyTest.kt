package com.step_gym.dominio.reglas

import com.step_gym.dominio.modelo.Catalogo
import com.step_gym.dominio.modelo.EdicionRutina
import com.step_gym.dominio.modelo.Ejercicio
import com.step_gym.dominio.modelo.EjercicioRutina
import com.step_gym.dominio.modelo.Equipo
import com.step_gym.dominio.modelo.Medicion
import com.step_gym.dominio.modelo.ModoPlan
import com.step_gym.dominio.modelo.Musculo
import com.step_gym.dominio.modelo.Objetivo
import com.step_gym.dominio.modelo.Plan
import com.step_gym.dominio.modelo.PlanElegido
import com.step_gym.dominio.modelo.Rutina
import com.step_gym.dominio.modelo.RutinaPlanificada
import com.step_gym.dominio.modelo.Zona
import com.step_gym.dominio.modelo.ids
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private val PLAN = PlanElegido(Objetivo.PONERME_EN_FORMA, ModoPlan.POR_MUSCULO, 5)

class RutinaDeHoyTest {
    private val ejercicios = listOf(
        "e1" to Musculo.ESPALDA,
        "e2" to Musculo.ESPALDA,
        "p1" to Musculo.PECHO,
        "p2" to Musculo.PECHO,
        "b1" to Musculo.BICEPS,
        "b2" to Musculo.BICEPS,
        "t1" to Musculo.TRICEPS,
    ).map { (id, musculo) -> ejercicio(id, musculo) }
    private val catalogo = Catalogo(
        ejercicios = ejercicios,
        rutinas = listOf(
            rutina("espalda", Zona.ESPALDA, "e1", "e2", "b1"),
            rutina("brazos", Zona.BRAZOS, "b1", "t1", "b2"),
            rutina("solo_pecho", Zona.PECHO, "p1", "p2"),
        ),
        planes = listOf(Plan(1, ModoPlan.POR_MUSCULO, listOf("espalda", "brazos"))),
    )

    @Test
    fun `agrupa por musculo y conserva las series de la rutina`() {
        assertEquals(listOf("b1", "b2", "t1"), hoy(hechas = listOf("espalda")).ids)
        val editada = hoy(EdicionRutina("espalda", 0, listOf("e1", "e2", "b1", "p1", "b2")))
        assertEquals(listOf("e1", "e2", "b1", "b2", "p1"), editada.ids)
        assertEquals(listOf(4, 4, 4, 3, 3), editada.rutina.ejercicios.map { it.series })
        assertEquals("espalda", editada.rutina.id)
        assertTrue(editada.editada && editada.sePuedeGuardar)
    }

    @Test
    fun `la edicion vale hasta terminar y la guardada siempre`() {
        val edicion = EdicionRutina("espalda", 0, listOf("e1", "e2"))
        assertEquals(listOf("e1", "e2"), hoy(edicion).ids)
        val vuelta = listOf("brazos", "espalda")
        assertEquals(listOf("e1", "e2", "b1"), hoy(edicion, hechas = vuelta).ids)

        val guardada = hoy(edicion, hechas = vuelta, propias = mapOf("espalda" to listOf("e1", "p1")))
        assertEquals(listOf("e1", "p1"), guardada.ids)
        assertTrue(guardada.editada)
        assertFalse(guardada.sePuedeGuardar)
    }

    @Test
    fun `cambiar solo el orden tambien es una edicion`() {
        val movida = hoy(EdicionRutina("espalda", 0, listOf("e2", "e1", "b1")))
        assertEquals(listOf("e2", "e1", "b1"), movida.ids)
        assertEquals("espalda", movida.rutina.id)
        assertTrue(movida.editada && movida.sePuedeGuardar)

        val rutina = hoy().rutina
        assertEquals(listOf("b1", "e1", "e2"), rutina.ordenada(listOf("b1", "e1", "e2"))?.ids)
        assertNull(rutina.ordenada(rutina.ids))
        assertNull(rutina.ordenada(listOf("e1", "e2")))
    }

    @Test
    fun `si cambia todo el musculo no cuenta como ese dia del plan`() {
        val otra = hoy(EdicionRutina("espalda", 0, listOf("p1", "p2")))
        assertEquals("solo_pecho", otra.rutina.id)
        assertFalse(otra.sePuedeGuardar)
    }

    @Test
    fun `cuerpo completo deja de serlo si casi todo es otro`() {
        val completo = Rutina("a", "a", listOf("e1", "p1", "b1", "t1").map { EjercicioRutina(it, 3, 12) })
        assertEquals("a", completo.con(listOf("e1", "p1", "b2"), catalogo).id)
        assertEquals("solo_pecho", completo.con(listOf("p1", "p2", "b2"), catalogo).id)
    }

    @Test
    fun `lo planificado espera hasta que se entrena y manda sobre el orden`() {
        val lunes = LocalDate.of(2026, 12, 28)
        val martes = RutinaPlanificada(lunes.plusDays(1), "brazos", listOf("b1", "t1"))
        val planes = listOf(martes)
        assertNull(planes.vigenteEl(lunes, emptyList()))
        assertEquals(martes, planes.vigenteEl(lunes.plusDays(1), listOf(lunes)))
        assertEquals("Faltó: vale después", martes, planes.vigenteEl(lunes.plusDays(4), listOf(lunes)))
        assertNull(planes.vigenteEl(lunes.plusDays(4), listOf(lunes.plusDays(2), lunes)))

        // No hizo la de espalda, pero planificó brazos.
        assertEquals(listOf("b1", "t1"), hoy(planificada = martes).ids)
        assertEquals("brazos", hoy(planificada = martes).rutina.id)
        // Si cambió de plan, ya no vale.
        assertEquals("espalda", hoy(planificada = martes.copy(rutinaId = "solo_pecho")).rutina.id)
    }

    @Test
    fun `manana toca la que sigue a la de hoy`() {
        fun manana(hechas: List<String>, entreno: Boolean, planificada: RutinaPlanificada? = null) = rutinaDeManana(
            catalogo, PLAN, hechas, hoy(hechas = hechas), entreno, EdicionRutina("espalda", 0, listOf("e1")), emptyMap(), planificada,
        )
        assertEquals("brazos", manana(emptyList(), entreno = false).rutina.id)
        assertEquals("brazos", manana(listOf("espalda"), entreno = true).rutina.id)
        assertEquals(listOf("e1", "e2", "b1"), manana(listOf("brazos"), entreno = true).ids)
        val planificada = RutinaPlanificada(LocalDate.of(2026, 12, 29), "brazos", listOf("t1", "b2"))
        assertEquals(listOf("t1", "b2"), manana(emptyList(), entreno = false, planificada).ids)
    }

    private fun hoy(
        edicion: EdicionRutina? = null,
        hechas: List<String> = emptyList(),
        propias: Map<String, List<String>> = emptyMap(),
        planificada: RutinaPlanificada? = null,
    ) = rutinaDeHoy(
        catalogo,
        PLAN,
        hechas,
        null,
        edicion,
        propias,
        planificada,
    )

    private fun rutina(id: String, zona: Zona, vararg ids: String) =
        Rutina(id, id, ids.map { EjercicioRutina(it, 4, 12) }, zona)

    private fun ejercicio(id: String, musculo: Musculo) = Ejercicio(
        id = id, nombre = id, nivelMinimo = 1, musculos = listOf(musculo), equipo = Equipo.NINGUNO,
        medicion = Medicion.REPETICIONES, conteoPeso = null, pesoInicial = null, pasoPeso = null,
        valorInicial = 8, valorObjetivo = 12, ajustes = "", pasos = emptyList(), errores = emptyList(),
        alternativas = emptyList(), fuentes = emptyList(), revisadoPor = null,
    )
}
