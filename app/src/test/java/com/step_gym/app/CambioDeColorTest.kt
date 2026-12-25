package com.step_gym.app

import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Recorre la app real: navegación, Hilt y preferencias guardadas. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [36])
class CambioDeColorTest {
    @get:Rule
    val regla = createAndroidComposeRule<MainActivity>()

    @Test
    fun `el color elegido se conserva al volver a la pantalla`() {
        esperar("Color de la app")
        regla.onNodeWithText("Color de la app").performClick()
        esperar("Elige tu color")
        regla.onNodeWithText("Terracota").assertIsSelected()

        regla.onNodeWithText("Azul").performClick()
        regla.waitUntil(5_000) {
            regla.onAllNodes(hasText("Azul") and isSelected()).fetchSemanticsNodes().isNotEmpty()
        }

        regla.onNodeWithText("Listo").performScrollTo().performClick()
        esperar("Color de la app")
        regla.activityRule.scenario.recreate()
        esperar("Color de la app")
        regla.onNodeWithText("Color de la app").performClick()
        esperar("Elige tu color")
        regla.onNodeWithText("Azul").assertIsSelected()
    }

    private fun esperar(texto: String) = regla.waitUntil(5_000) {
        regla.onAllNodes(hasText(texto)).fetchSemanticsNodes().isNotEmpty()
    }
}
