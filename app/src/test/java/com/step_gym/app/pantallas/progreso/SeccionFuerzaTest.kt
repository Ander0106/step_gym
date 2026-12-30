package com.step_gym.app.pantallas.progreso

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.step_gym.app.core.diseno.Step_GymTheme
import com.step_gym.app.ejercicioDePrueba
import com.step_gym.dominio.modelo.Peso
import com.step_gym.dominio.modelo.UnidadPeso
import com.step_gym.dominio.reglas.Punto
import java.time.LocalDate
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [36], qualifiers = "es-w400dp-h860dp")
class SeccionFuerzaTest {
    @get:Rule
    val regla = createComposeRule()

    @Test
    fun `muestra la marca de ahora, abre el grafico y ver todos trae el resto`() {
        val avances = listOf(
            avance("Prensa", 4000, 4500),
            avance("Remo", 2000),
            avance("Press", 1000),
            avance("Curl", 500),
        )
        regla.setContent { Step_GymTheme(oscuro = false) { Column { SeccionFuerza(avances) } } }
        regla.onNode(hasText("Prensa") and hasText("45 kg") and hasText("De 40 kg a 45 kg")).performClick()
        regla.onNodeWithContentDescription("De 40 kg a 45 kg").assertExists()
        // Con una sola vez no hay nada que comparar.
        regla.onNode(hasText("Remo") and hasText("20 kg")).assertHasNoClickAction()
        regla.onNodeWithText("Curl").assertDoesNotExist()
        regla.onNodeWithText("Ver todos").performClick()
        regla.onNodeWithText("Curl").assertExists()
        regla.onNodeWithText("Ver menos").assertExists()
    }

    private fun avance(nombre: String, vararg pesos: Int) = AvanceEjercicio(
        ejercicioDePrueba(nombre, nombre.lowercase()),
        pesos.mapIndexed { i, p -> Punto(LocalDate.of(2026, 12, 1 + i), Peso(p, UnidadPeso.KG), p) },
    )
}
