package com.step_gym.app

import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Registrar el peso y borrar los datos, en la app real. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [36], qualifiers = "es-w400dp-h860dp")
class ProgresoAppTest {
    @get:Rule
    val regla = createAndroidComposeRule<MainActivity>()

    @Test
    fun `registra el peso, lo muestra y borra todo`() {
        regla.elegirPlan()
        regla.tocar("Progreso")
        regla.esperar("Aquí verás cuánto avanzas")
        // La tarjeta sigue el objetivo elegido, y se cambia ahí mismo.
        regla.esperar("Esta semana vas 0 de 5 días")
        regla.onNodeWithContentDescription("Cambiar objetivo").performClick()
        regla.esperar("Tu rutina sigue igual")
        regla.tocar("Ganar músculo")
        regla.esperar("Aún es pronto para comparar")
        regla.waitForIdle()
        regla.onNodeWithContentDescription("Cambiar objetivo").performClick()
        regla.esperar("Tu rutina sigue igual")
        regla.tocar("Bajar de peso")
        regla.esperar("Anota tu peso para ver tu avance")
        regla.activityRule.scenario.recreate()
        regla.esperar("Anota tu peso para ver tu avance")
        regla.tocarSobreBarra("Agrega tu peso o una foto")
        // Sin un peso anterior no hay de dónde sumar o restar.
        regla.esperar("Toca el número para escribirlo.")
        regla.onNodeWithContentDescription("Subir peso en kilos").assertIsNotEnabled()
        regla.tocar("Guardar")
        regla.esperar("Escribe tu peso o toma una foto.")
        regla.escribir("peso en kilos", "624")
        regla.tocar("Guardar")
        regla.esperar("Revisa el peso")
        regla.escribir("peso en kilos", "62,4")
        regla.tocar("Guardar")
        regla.esperar("62,4 kg")
        regla.esperar("Anota tu peso otra vez")

        // Viene activado. Sin PIN ni huella en el teléfono avisa, y no se puede volver a activar.
        regla.tocar("Ajustes")
        regla.esperar("Primero activa un PIN")
        regla.tocarSobreBarra("Proteger mis fotos")
        regla.waitUntil(5_000) {
            regla.onAllNodes(hasText("Primero activa un PIN", substring = true)).fetchSemanticsNodes().isEmpty()
        }
        regla.tocarSobreBarra("Proteger mis fotos")
        regla.esperar("Primero activa un PIN")

        regla.tocarSobreBarra("Mis datos")
        regla.esperar("La app todavía no puede volver a cargarlo")
        regla.onNodeWithText("Borrar todos mis datos").performScrollTo().performClick()
        regla.esperar("¿Borrar todos tus datos?")
        regla.tocar("Cancelar")
        regla.onNodeWithText("Borrar todos mis datos").performScrollTo().performClick()
        regla.esperar("¿Borrar todos tus datos?")
        regla.onNode(hasText("Borrar todo") and hasClickAction()).performClick()
        regla.esperar("¿Qué te gustaría lograr?")
        regla.onNodeWithText("Step_Gym").assertExists()

        // Empieza de cero.
        regla.elegirPlan()
        regla.tocar("Progreso")
        regla.esperar("Agrega tu peso o una foto")
        regla.onNodeWithText("62,4 kg").assertDoesNotExist()
    }
}
