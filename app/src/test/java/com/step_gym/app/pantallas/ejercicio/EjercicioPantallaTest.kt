package com.step_gym.app.pantallas.ejercicio

import android.app.Application
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.step_gym.app.core.diseno.Step_GymTheme
import com.step_gym.app.ejercicioDePrueba
import com.step_gym.dominio.modelo.Peso
import com.step_gym.dominio.modelo.Registro
import com.step_gym.dominio.modelo.Serie
import com.step_gym.dominio.modelo.UnidadPeso
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [36], application = Application::class, qualifiers = "es-w400dp-h860dp")
class EjercicioPantallaTest {
    @get:Rule
    val regla = createComposeRule()
    private var abierto = ""

    @Test
    fun `los pasos van antes que el historial y lo demas se abre al tocarlo`() {
        val registros = listOf(1 to 1000, 8 to 1250).map { (dia, peso) ->
            Registro(LocalDate.of(2026, 12, dia), listOf(Serie(1, Peso(peso, UnidadPeso.KG), 12)), 3, 12)
        }
        mostrar(registros, "Sentadilla", "Zancada")
        regla.onNodeWithContentDescription("Dibujo de Prensa").assertHeightIsEqualTo(200.dp)
        regla.onNodeWithText("Acerca el asiento.").assertIsDisplayed()
        regla.onNodeWithText("Empuja.").assertIsDisplayed()
        assertTrue(arriba("Empuja.") < arriba("Errores comunes"))
        assertTrue(arriba("Errores comunes") < arriba("Última vez"))

        regla.onNodeWithText("10 kg").assertDoesNotExist()
        regla.onNodeWithText("Última vez").performScrollTo().performClick()
        regla.onNodeWithText("10 kg").assertExists()

        regla.onNodeWithText("Sentadilla").assertDoesNotExist()
        regla.onNodeWithText("Otra opción").performScrollTo().performClick()
        regla.onNodeWithText("Zancada").performScrollTo().performClick()
        assertEquals("Zancada", abierto)
    }

    @Test
    fun `sin historial no hay fila y la unica opcion se abre directo`() {
        mostrar(emptyList(), "Sentadilla")
        regla.onNodeWithText("Última vez").assertDoesNotExist()
        regla.onNodeWithText("Otra opción").performScrollTo().performClick()
        assertEquals("Sentadilla", abierto)
    }

    private fun arriba(texto: String) = regla.onNodeWithText(texto).getUnclippedBoundsInRoot().top

    private fun mostrar(historial: List<Registro>, vararg opciones: String) = regla.setContent {
        val estado = EjercicioEstado(ejercicioDePrueba("Prensa"), historial, null, opciones.map { ejercicioDePrueba(it, it) })
        Step_GymTheme { ContenidoEjercicio(estado, {}, { abierto = it }) }
    }
}
