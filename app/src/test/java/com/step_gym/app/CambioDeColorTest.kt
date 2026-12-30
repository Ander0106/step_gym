package com.step_gym.app

import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.core.view.WindowCompat
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Recorre la app real: navegación, Hilt y preferencias guardadas. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [36], qualifiers = "es-w400dp-h860dp")
class CambioDeColorTest {
    @get:Rule
    val regla = createAndroidComposeRule<MainActivity>()

    @Test
    fun `el color elegido se conserva al volver a la pantalla`() {
        regla.elegirPlan()
        regla.abrirColor()
        regla.onNodeWithText("Azul").assertIsSelected()
        regla.onNodeWithText("Fucsia").performScrollTo().performClick()
        regla.waitUntil(10_000) {
            regla.onAllNodes(hasText("Fucsia") and isSelected()).fetchSemanticsNodes().isNotEmpty()
        }
        regla.onNodeWithContentDescription("Volver").performClick()

        regla.activityRule.scenario.recreate()
        regla.esperar("Ajustes")
        regla.abrirColor()
        regla.onNodeWithText("Fucsia").assertIsSelected()
    }

    @Test
    fun `el modo empieza en automatico, cambia la app y se conserva`() {
        regla.elegirPlan()
        regla.tocar("Ajustes")
        regla.esperar("Automático")
        // El teléfono de prueba está en modo claro.
        assertTrue(iconosOscuros())
        regla.elegirModo("Oscuro", antes = "Automático")
        assertFalse(iconosOscuros())

        regla.activityRule.scenario.recreate()
        regla.esperar("Oscuro")
        assertFalse(iconosOscuros())
        regla.elegirModo("Claro", antes = "Oscuro")
        assertTrue(iconosOscuros())
    }

    /** Se abre desde su fila; al elegir se cierra y la fila muestra el nuevo. */
    private fun ReglaApp.elegirModo(nombre: String, antes: String) {
        tocar("Modo")
        esperar("En automático, la app usa")
        onNode(hasText(antes) and isSelectable()).assertIsSelected()
        onNode(hasText(nombre) and isSelectable()).performScrollTo().performClick()
        waitUntil(10_000) { onAllNodes(hasText(nombre) and isSelectable()).fetchSemanticsNodes().isEmpty() }
        waitUntil(10_000) { onAllNodes(hasText("Modo") and hasText(nombre)).fetchSemanticsNodes().isNotEmpty() }
        waitForIdle()
    }

    /** En modo claro, los íconos de la barra de estado van oscuros. */
    private fun iconosOscuros(): Boolean = regla.runOnUiThread {
        val ventana = regla.activity.window
        WindowCompat.getInsetsController(ventana, ventana.decorView).isAppearanceLightStatusBars
    }
}
