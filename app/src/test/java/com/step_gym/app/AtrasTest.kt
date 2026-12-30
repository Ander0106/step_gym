package com.step_gym.app

import androidx.activity.BackEventCompat
import androidx.activity.OnBackPressedDispatcher
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeRight
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.step_gym.app.core.textoFecha
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** El gesto de atrás del teléfono, deslizando desde el borde. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [36], qualifiers = "es-w400dp-h860dp")
class AtrasTest {
    @get:Rule
    val regla = createAndroidComposeRule<MainActivity>()

    @Test
    fun `al deslizar la pantalla no se encoge ni se mueve`() {
        regla.elegirPlan()
        regla.abrirColor()
        regla.waitForIdle()
        val quieta = lugar()

        deslizar(0f) { dispatchOnBackStarted(it) }
        deslizar(0.4f) { dispatchOnBackProgressed(it) }
        deslizar(0.8f) { dispatchOnBackProgressed(it) }
        regla.onNodeWithText("Mis datos").assertExists("El gesto no empezó: no se ve la pantalla de atrás")
        assertEquals(quieta, lugar())

        // Si se arrepiente, se queda donde estaba.
        regla.runOnUiThread { regla.activity.onBackPressedDispatcher.dispatchOnBackCancelled() }
        regla.waitForIdle()
        assertEquals(quieta, lugar())
        regla.onNodeWithText("Mis datos").assertDoesNotExist()

        deslizar(0f) { dispatchOnBackStarted(it) }
        deslizar(0.8f) { dispatchOnBackProgressed(it) }
        regla.runOnUiThread { regla.activity.onBackPressedDispatcher.onBackPressed() }
        regla.waitForIdle()
        regla.onNodeWithText("Suaves").assertDoesNotExist()
        regla.onNodeWithText("Mis datos").assertExists()
    }

    @Test
    fun `en Hoy atras cierra la edicion, vuelve a hoy y recien ahi sale`() {
        regla.elegirPlan()
        regla.onNode(hasContentDescription(", mañana", substring = true)).performClick()
        regla.esperar("Mañana te toca")
        regla.tocarEnHoy("Editar")
        regla.esperar("Mantén presionado")

        atras()
        regla.onNodeWithText("Editar").assertExists()
        regla.onNodeWithText("Mañana te toca").assertExists()
        atras()
        regla.esperar("Hola, hoy te toca")
        assertFalse(regla.activity.isFinishing)

        // Un día pasado también vuelve a hoy.
        regla.onNode(hasContentDescription(", hoy", substring = true)).performTouchInput { swipeRight(0f, width * 5f) }
        val dia = textoFecha(LocalDate.now().minusWeeks(1))
        regla.esperar(dia)
        regla.waitForIdle()
        regla.onNodeWithContentDescription(dia).performClick()
        regla.esperar("Volver a hoy")
        atras()
        regla.esperar("Hola, hoy te toca")

        // Desde hoy no queda nada que atender: sale, sin avisos.
        regla.runOnUiThread { assertFalse(regla.activity.onBackPressedDispatcher.hasEnabledCallbacks()) }
    }

    private fun atras() {
        regla.runOnUiThread { regla.activity.onBackPressedDispatcher.onBackPressed() }
        regla.waitForIdle()
    }

    private fun lugar() = regla.onNodeWithText("Suaves").fetchSemanticsNode().boundsInWindow

    private fun deslizar(avance: Float, paso: OnBackPressedDispatcher.(BackEventCompat) -> Unit) {
        regla.runOnUiThread {
            regla.activity.onBackPressedDispatcher.paso(BackEventCompat(0f, 0f, avance, BackEventCompat.EDGE_LEFT))
        }
        regla.waitForIdle()
    }
}
