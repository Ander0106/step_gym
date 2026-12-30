package com.step_gym.app.pantallas.resumen

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.step_gym.app.core.diseno.Step_GymTheme
import com.step_gym.app.ejercicioDePrueba
import com.step_gym.dominio.modelo.Peso
import com.step_gym.dominio.modelo.Serie
import com.step_gym.dominio.modelo.UnidadPeso
import com.step_gym.dominio.reglas.Comparacion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [36], application = Application::class, qualifiers = "es-w400dp-h860dp")
class ResumenPantallaTest {
    @get:Rule
    val regla = createComposeRule()
    private var ultimo = ""

    @Test
    fun `primero va lo que mejoro y Listo siempre esta a la vista`() {
        val iguales = (1..12).map { linea("Igual $it", Comparacion.Igual) }
        val bajo = linea("Bajó", Comparacion.CambioValor(2, subio = false))
        val subio = linea("Subió", Comparacion.CambioPeso(Peso(250, UnidadPeso.KG), subio = true))
        mostrar(iguales + bajo + subio)

        regla.onNodeWithText("14\u00A0ejercicios, 14\u00A0series, 38\u00A0min").assertIsDisplayed()
        regla.onNodeWithText("Mejoraste en 1").assertIsDisplayed()
        regla.onNodeWithText("Subiste 2,5 kg", substring = true).assertIsDisplayed()
        assertTrue(arriba("Subió") < arriba("También hiciste"))
        assertTrue(arriba("También hiciste") < arriba("Igual 1"))
        regla.onNodeWithText(PRIMERA).assertDoesNotExist()

        regla.onNodeWithText("Listo").assertIsDisplayed()
        regla.onNodeWithText("Bajó").performScrollTo()
        regla.onNodeWithText("Listo").assertIsDisplayed().performClick()
        assertEquals("volver", ultimo)
        regla.onNodeWithText("Seguir entrenando").performClick()
        assertEquals("seguir", ultimo)
    }

    @Test
    fun `la primera vez lo dice una sola frase`() {
        mostrar(listOf(linea("Uno", Comparacion.PrimeraVez), linea("Dos", Comparacion.PrimeraVez)))
        regla.onNodeWithText(PRIMERA).assertIsDisplayed()
        regla.onNodeWithText("Lo que hiciste").assertIsDisplayed()
        regla.onNodeWithText("También hiciste").assertDoesNotExist()
        regla.onNodeWithText("Mejoraste", substring = true).assertDoesNotExist()
    }

    private fun arriba(texto: String) = regla.onNodeWithText(texto).getUnclippedBoundsInRoot().top

    private fun mostrar(lineas: List<LineaResumen>) = regla.setContent {
        Step_GymTheme {
            ContenidoResumen(ResumenEstado(lineas, lineas.size, 38), { ultimo = "volver" }, { ultimo = "seguir" })
        }
    }

    private fun linea(nombre: String, comparacion: Comparacion) = LineaResumen(
        ejercicioDePrueba(nombre),
        listOf(Serie(1, Peso(1000, UnidadPeso.KG), 12)),
        comparacion,
    )

    private companion object {
        const val PRIMERA = "La próxima vez verás cuánto avanzaste."
    }
}
