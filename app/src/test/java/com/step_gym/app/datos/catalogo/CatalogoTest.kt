package com.step_gym.app.datos.catalogo

import com.step_gym.app.core.diseno.figura.DIBUJOS
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Test

class CatalogoTest {
    private val catalogo = leerCatalogo(File("src/main/assets/catalogo.json").readText())

    @Test
    fun `el catalogo no tiene problemas y trae los 9 ejercicios`() {
        assertEquals(emptyList<String>(), catalogo.problemas())
        assertEquals(9, catalogo.ejercicios.size)
    }

    @Test
    fun `cada ejercicio tiene su dibujo`() {
        assertEquals(emptyList<String>(), catalogo.ejercicios.map { it.id }.filter { it !in DIBUJOS })
    }
}
