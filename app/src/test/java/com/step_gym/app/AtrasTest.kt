package com.step_gym.app

import androidx.activity.BackEventCompat
import androidx.activity.OnBackPressedDispatcher
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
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
        regla.onNodeWithText("Cambia al tocarlo.").assertDoesNotExist()
        regla.onNodeWithText("Mis datos").assertExists()
    }

    private fun lugar() = regla.onNodeWithText("Cambia al tocarlo.").fetchSemanticsNode().boundsInWindow

    private fun deslizar(avance: Float, paso: OnBackPressedDispatcher.(BackEventCompat) -> Unit) {
        regla.runOnUiThread {
            regla.activity.onBackPressedDispatcher.paso(BackEventCompat(0f, 0f, avance, BackEventCompat.EDGE_LEFT))
        }
        regla.waitForIdle()
    }
}
