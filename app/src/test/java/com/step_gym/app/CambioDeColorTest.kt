package com.step_gym.app

import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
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
        regla.onNodeWithText("Terracota").performClick()
        regla.waitUntil(10_000) {
            regla.onAllNodes(hasText("Terracota") and isSelected()).fetchSemanticsNodes().isNotEmpty()
        }
        regla.onNodeWithText("Listo").performScrollTo().performClick()

        regla.activityRule.scenario.recreate()
        regla.esperar("Ajustes")
        regla.abrirColor()
        regla.onNodeWithText("Terracota").assertIsSelected()
    }

    @Test
    fun `el modo empieza en automatico, cambia la app y se conserva`() {
        regla.elegirPlan()
        regla.tocar("Ajustes")
        regla.esperar("Automático")
        regla.onNodeWithText("Automático").assertIsSelected()
        // El teléfono de prueba está en modo claro.
        assertTrue(iconosOscuros())
        regla.elegirModo("Oscuro")
        assertFalse(iconosOscuros())

        regla.activityRule.scenario.recreate()
        regla.esperar("Automático")
        regla.onNodeWithText("Oscuro").assertIsSelected()
        assertFalse(iconosOscuros())
        regla.elegirModo("Claro")
        assertTrue(iconosOscuros())
    }

    private fun ReglaApp.elegirModo(nombre: String) {
        onNodeWithText(nombre).performScrollTo().performClick()
        waitUntil(10_000) { onAllNodes(hasText(nombre) and isSelected()).fetchSemanticsNodes().isNotEmpty() }
        waitForIdle()
    }

    /** En modo claro, los íconos de la barra de estado van oscuros. */
    private fun iconosOscuros(): Boolean = regla.runOnUiThread {
        val ventana = regla.activity.window
        WindowCompat.getInsetsController(ventana, ventana.decorView).isAppearanceLightStatusBars
    }
}
