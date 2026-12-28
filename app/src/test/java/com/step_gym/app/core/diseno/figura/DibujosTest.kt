package com.step_gym.app.core.diseno.figura

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DibujosTest {
    private val recorrido = (0..20).map { it / 20f }

    @Test
    fun `los huesos no cambian de largo en ningun momento del ejercicio`() {
        DIBUJOS.forEach { (id, dibujo) ->
            recorrido.forEach { t ->
                val cuerpo = dibujo.cuerpo(t)
                assertEquals(id, LARGO_TORSO, (cuerpo.hombros - cuerpo.cadera).getDistance(), 0.1f)
                if (dibujo.poses.none { it.pierna is Puntos }) mide("$id $t", cuerpo.pierna, MUSLO, PANTORRILLA)
                if (dibujo.poses.none { it.brazo is Puntos }) mide("$id $t", cuerpo.brazo, BRAZO, ANTEBRAZO)
                if (dibujo.poses.none { it.otraPierna is Puntos }) {
                    cuerpo.otraPierna?.takeIf { dibujo.vista == Vista.LADO }?.let { mide("$id $t", it, MUSLO, PANTORRILLA) }
                }
                if (dibujo.poses.none { it.otroBrazo is Puntos }) {
                    cuerpo.otroBrazo?.takeIf { dibujo.vista == Vista.LADO }?.let { mide("$id $t", it, BRAZO, ANTEBRAZO) }
                }
            }
        }
    }

    @Test
    fun `nadie atraviesa el suelo`() {
        DIBUJOS.forEach { (id, dibujo) ->
            recorrido.forEach { t ->
                val cuerpo = dibujo.cuerpo(t)
                listOfNotNull(cuerpo.pierna, cuerpo.brazo, cuerpo.otraPierna, cuerpo.otroBrazo).forEach {
                    assertTrue("$id $t", maxOf(it.medio.y, it.fin.y) <= 174f)
                }
            }
        }
    }

    @Test
    fun `la cabeza no se sale del cuadro`() {
        DIBUJOS.forEach { (id, dibujo) ->
            recorrido.forEach { t ->
                val cuerpo = dibujo.cuerpo(t)
                val giro = Math.toRadians(cuerpo.cabeza.toDouble())
                val alto = cuerpo.hombros.y - Math.cos(giro) * 20 - 17
                assertTrue("$id $t", alto >= -2)
            }
        }
    }

    @Test
    fun `la polea se toma con las dos manos`() {
        DIBUJOS.filterValues { it.accesorio is Cable }.forEach { (id, dibujo) ->
            assertTrue(id, dibujo.poses.all { it.otroBrazo != null })
        }
    }

    private fun mide(caso: String, tramo: Tramo, primero: Float, segundo: Float) {
        assertEquals(caso, primero, (tramo.medio - tramo.inicio).getDistance(), 0.1f)
        assertEquals(caso, segundo, (tramo.fin - tramo.medio).getDistance(), 0.1f)
    }
}
