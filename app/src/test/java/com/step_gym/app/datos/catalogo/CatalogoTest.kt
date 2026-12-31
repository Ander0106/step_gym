package com.step_gym.app.datos.catalogo

import com.step_gym.app.core.diseno.figura.DIBUJOS
import com.step_gym.dominio.modelo.ModoPlan
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogoTest {
    private val catalogo = leerCatalogo(File("src/main/assets/catalogo.json").readText())

    @Test
    fun `el catalogo no tiene problemas y trae los 54 ejercicios`() {
        assertEquals(emptyList<String>(), catalogo.problemas())
        assertEquals(54, catalogo.ejercicios.size)
    }

    @Test
    fun `los planes no repiten ejercicio en dias seguidos`() {
        catalogo.planes.forEach { plan ->
            val ids = plan.rutinas.map { id -> catalogo.rutina(id)!!.ejercicios.map { it.ejercicioId } }
            ids.forEachIndexed { i, hoy ->
                assertEquals("${plan.modo} ${plan.nivel}, día ${i + 1}", emptySet<String>(), hoy intersect ids[(i + 1) % ids.size].toSet())
            }
        }
        assertEquals(6, catalogo.planes.size)
    }

    @Test
    fun `cada ejercicio tiene fuente y otra opcion de su nivel`() {
        catalogo.ejercicios.forEach { e ->
            assertTrue(e.id, e.fuentes.isNotEmpty() && e.fuentes.all { it.startsWith("https://") })
            val opciones = e.alternativas.mapNotNull(catalogo::ejercicio)
            assertTrue("${e.id}: sin otra opción", opciones.isNotEmpty())
            assertTrue("${e.id}: opción más difícil", opciones.all { it.nivelMinimo <= e.nivelMinimo })
            assertTrue("${e.id}: opción de otra zona", opciones.all { it.zona == e.zona })
        }
    }

    @Test
    fun `cada dia tiene los ejercicios que pidio el instructor`() {
        catalogo.planes.filter { it.modo != ModoPlan.LIBRE }.forEach { plan ->
            val esperados = if (plan.nivel == 1) 6 else 7
            plan.rutinas.forEach { id ->
                val ids = catalogo.rutina(id)!!.ejercicios.map { it.ejercicioId }
                assertEquals(id, esperados, ids.distinct().size)
                assertEquals(id, ids.size, ids.distinct().size)
            }
        }
    }

    @Test
    fun `dentro de su grupo ningun ejercicio se llama igual que otro`() {
        catalogo.ejercicios.groupBy { it.musculos.first() to it.equipo }.forEach { (grupo, ejercicios) ->
            assertEquals("$grupo", ejercicios.size, ejercicios.distinctBy { it.corto }.size)
        }
    }

    @Test
    fun `cada ejercicio tiene su dibujo`() {
        assertEquals(emptyList<String>(), catalogo.ejercicios.map { it.id }.filter { it !in DIBUJOS })
    }
}
