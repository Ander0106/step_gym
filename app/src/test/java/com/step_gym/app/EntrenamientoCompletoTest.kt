package com.step_gym.app

import android.Manifest
import android.app.Application
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.time.Duration
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowSystemClock

/** Recorrido principal en la app real: empezar, registrar, cerrar, continuar y terminar. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [36], qualifiers = "es-w400dp-h860dp")
class EntrenamientoCompletoTest {
    @get:Rule
    val regla = createAndroidComposeRule<MainActivity>()

    @Before
    fun permitirAvisos() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
    }

    @Test
    fun `registra, continua donde quedo y muestra el resumen`() {
        regla.elegirPlan()
        regla.tocar("Empezar")
        regla.esperar("Serie 1 de 3")

        // Un peso vacío no se guarda y lo explica.
        regla.escribir("kilos", "")
        regla.tocar("Serie lista")
        regla.esperar("Usa 0 si es sin peso")

        regla.escribir("kilos", "42,5")
        guardarSerie("Serie 1: 42,5 kg × 12")
        regla.esperar("Saltar descanso")

        // Al volver a abrir, sigue en el mismo ejercicio y con la serie guardada.
        regla.tocar("Salir")
        regla.activityRule.scenario.recreate()
        regla.tocar("Continuar")
        regla.esperar("Serie 2 de 3")
        guardarSerie("Serie 2: 42,5 kg × 12")

        // Ver cómo se hace no interrumpe el entrenamiento.
        regla.onNodeWithText("Cómo se hace").performScrollTo().performClick()
        regla.esperar("Errores comunes")
        regla.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        regla.esperar("Serie 3 de 3")
        guardarSerie("Serie 3: 42,5 kg × 12")
        regla.tocar("Siguiente: Extensión de piernas")
        regla.esperar("Ejercicio 2 de 6")

        regla.tocar("Terminar")
        regla.esperar("¿Terminar ahora?")
        regla.tocar("Terminar y guardar")
        regla.esperar("¡Lo lograste!")
        regla.esperar("Primer registro")
        regla.onNodeWithText("Listo").performScrollTo().performClick()
        regla.esperar("Entrenamiento de hoy completo")
        // El plan pasa a la rutina siguiente.
        regla.esperar("La próxima vez te toca")
        regla.esperar("1 de 5 días esta semana")
        regla.esperar("Press de pecho en máquina")
    }

    @Test
    fun `el plan se puede cambiar y avisa si hay un problema de salud`() {
        regla.tocar("Ganar músculo")
        regla.tocar("Continuar")
        regla.tocar("A veces, sin constancia")
        regla.tocar("Continuar")
        regla.onNodeWithText("Sí, algo de esto").performScrollTo().performClick()
        regla.esperar("Consulta primero con un profesional de salud")
        regla.tocar("Entendido, continuar")
        regla.esperar("Para ganar músculo")
        regla.esperar("Cuerpo completo A")
        regla.esperar("12 series")
        regla.tocar("Empezar mi plan")
        regla.esperar("0 de 5 días esta semana")

        // No vuelve a preguntar al abrir, y el cambio se conserva.
        regla.activityRule.scenario.recreate()
        regla.esperar("Cuerpo completo A")
        regla.tocar("Ajustes")
        regla.tocar("Mi plan")
        regla.esperar("Tu plan de principiante")
        regla.onNodeWithText("Un músculo por día").performScrollTo().performClick()
        regla.onNodeWithText("3").performScrollTo().performClick()
        regla.esperar("Con menos de 5 días")
        regla.tocar("Guardar")
        regla.tocar("Hoy")
        regla.esperar("Piernas y abdomen")
        regla.esperar("0 de 3 días esta semana")
    }

    @Test
    fun `quien ya entrena empieza en progreso y puede bajar`() {
        regla.tocar("Continuar")
        regla.tocar("Seguido, 2 o más veces por semana")
        regla.onNodeWithText("Sí").performScrollTo().performClick()
        regla.tocar("Continuar")
        regla.onNodeWithText("No").performScrollTo().performClick()
        regla.tocar("Continuar")
        regla.esperar("Tu plan en progreso")
        regla.tocar("Empezar mi plan")
        regla.esperar("Sentadilla con mancuerna")

        regla.activityRule.scenario.recreate()
        regla.esperar("Sentadilla con mancuerna")
        regla.tocar("Ajustes")
        regla.tocar("Mi plan")
        regla.esperar("Tu plan en progreso")
        regla.onNodeWithText("Principiante").performScrollTo().performClick()
        regla.esperar("Tu plan de principiante")
        regla.tocar("Guardar")
        regla.tocar("Hoy")
        regla.esperar("Prensa de piernas")
    }

    @Test
    fun `elige un musculo suelto sin mover el plan`() {
        regla.elegirPlan()
        abrirElegir()
        regla.onNodeWithText("Brazos").performScrollTo().performClick()
        regla.esperar("Tu plan no cambia")
        regla.tocar("Entrenar brazos")
        regla.esperar("Curl de bíceps con mancuernas")
        guardarSerie("Serie 1: 3 kg × 12")
        regla.tocar("Terminar")
        regla.tocar("Terminar y guardar")
        regla.esperar("¡Lo lograste!")
        regla.onNodeWithText("Listo").performScrollTo().performClick()
        regla.esperar("Piernas y abdomen")

        // Recién entrenada: avisa, pero no lo impide.
        abrirElegir()
        regla.onNodeWithText("Brazos").performScrollTo().performClick()
        regla.esperar("Trabajaste brazos hoy o ayer")
        regla.onNodeWithText("Piernas").performScrollTo().performClick()
        regla.esperar("Es lo que te toca en tu plan")
    }

    private fun abrirElegir() {
        // Al volver del resumen la lista todavía se acomoda: se toca cuando ya está quieta.
        regla.waitUntil(10_000) { regla.onAllNodesWithText("¡Lo lograste!").fetchSemanticsNodes().isEmpty() }
        regla.waitForIdle()
        regla.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Entrenar otro músculo"))
        regla.waitForIdle()
        regla.tocar("Entrenar otro músculo")
        regla.esperar("¿Qué quieres entrenar?")
    }

    @Test
    fun `cambia de maquina, corrige, marca el esfuerzo y retoma`() {
        regla.elegirPlan()
        regla.tocar("Empezar")
        bajar("Está ocupada")
        regla.tocar("Sentadilla con mancuerna")
        regla.esperar("Sentadilla con mancuerna")
        regla.waitUntil(5_000) { regla.onAllNodesWithText("Cambiar por hoy").fetchSemanticsNodes().isEmpty() }
        bajar("Está ocupada")
        regla.tocar("Prensa de piernas")
        regla.esperar("Prensa de piernas")

        regla.escribir("kilos", "400")
        guardarSerie("Serie 1: 400 kg × 12")
        regla.onNodeWithContentDescription("Corregir serie 1", useUnmergedTree = true).performScrollTo().performClick()
        regla.esperar("Corrigiendo serie 1")
        regla.escribir("kilos", "40")
        regla.tocar("Guardar cambio")
        regla.esperar("Serie 1: 40 kg × 12")
        ShadowSystemClock.advanceBy(Duration.ofSeconds(1))
        guardarSerie("Serie 2: 40 kg × 12")
        guardarSerie("Serie 3: 40 kg × 12")
        bajar("3 o más")
        regla.waitUntil(5_000) {
            regla.onAllNodes(hasText("3 o más") and isSelected()).fetchSemanticsNodes().isNotEmpty()
        }

        regla.tocar("Terminar")
        regla.tocar("Terminar y guardar")
        bajar("Faltó algo, seguir entrenando")
        regla.esperar("3 series listas")
        regla.tocar("Salir")

        // En libras cambia lo que se ve, no lo guardado.
        regla.esperar("Hola, hoy te toca")
        regla.tocar("Ajustes")
        regla.tocar("Libras")
        regla.tocar("Hoy")
        regla.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Continuar"))
        regla.tocar("Continuar")
        regla.esperar("Serie 1: 88 lb × 12")
    }

    private fun bajar(texto: String) {
        regla.esperar(texto)
        regla.onNodeWithText(texto).performScrollTo().performClick()
        regla.waitForIdle()
    }

    @Test
    fun `sin series ofrece descartar`() {
        regla.elegirPlan()
        regla.tocar("Empezar")
        regla.tocar("Terminar")
        regla.esperar("Todavía no registraste ninguna serie")
        regla.tocar("Descartar")
        regla.tocar("Empezar")
        regla.esperar("Serie 1 de 3")
    }

    private fun guardarSerie(esperada: String) {
        regla.tocar("Serie lista")
        regla.esperar(esperada)
        // El botón ignora toques seguidos: pasa el tiempo de una serie real.
        ShadowSystemClock.advanceBy(Duration.ofSeconds(1))
    }
}
