package com.step_gym.app

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.rules.ActivityScenarioRule
import java.time.Duration
import org.robolectric.shadows.ShadowSystemClock

typealias ReglaApp = AndroidComposeTestRule<ActivityScenarioRule<MainActivity>, MainActivity>

fun ReglaApp.esperar(texto: String) = waitUntil(10_000) {
    onAllNodes(hasText(texto, substring = true) or hasContentDescription(texto, substring = true))
        .fetchSemanticsNodes().isNotEmpty()
}

/** Desde el entrenamiento, lo que está en el menú de arriba. */
fun ReglaApp.tocarEnMenu(texto: String) {
    esperar("Más opciones")
    onNodeWithContentDescription("Más opciones").performClick()
    tocar(texto)
    waitUntil(5_000) { onAllNodesWithText(texto).fetchSemanticsNodes().isEmpty() }
}

fun ReglaApp.tocar(texto: String) {
    esperar(texto)
    onNodeWithText(texto).performClick()
}

/** En las pantallas con barra: baja hasta el renglón y un poco más, para que la barra no lo tape. */
fun ReglaApp.tocarSobreBarra(texto: String) {
    onNodeWithText(texto).performScrollTo()
    val extra = with(density) { 120.dp.toPx() }
    onNode(hasScrollAction()).performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, extra) }
    waitForIdle()
    onNodeWithText(texto).performClick()
}

/** En Hoy: baja o sube hasta el renglón. Un cambio recién hecho tarda un instante en guardarse y verse. */
fun ReglaApp.irEnHoy(busca: SemanticsMatcher) {
    waitUntil(10_000) { runCatching { onAllNodes(hasScrollToNodeAction()).onFirst().performScrollToNode(busca) }.isSuccess }
    waitForIdle()
}

/** En Hoy: busca el renglón en la lista y lo toca donde la barra no lo tapa. */
fun ReglaApp.tocarEnHoy(busca: SemanticsMatcher) {
    irEnHoy(busca)
    val extra = with(density) { 120.dp.toPx() }
    if (onNode(busca).fetchSemanticsNode().boundsInRoot.bottom > onRoot().fetchSemanticsNode().size.height - extra) {
        onAllNodes(hasScrollToNodeAction()).onFirst().performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, extra) }
        waitForIdle()
    }
    onNode(busca).performClick()
    waitForIdle()
}

fun ReglaApp.tocarEnHoy(texto: String) = tocarEnHoy(hasText(texto))

fun ReglaApp.escribir(campo: String, texto: String) {
    onNode(hasSetTextAction() and hasContentDescription(campo)).performScrollTo().performTextReplacement(texto)
}

fun ReglaApp.abrirColor() {
    // Tras cambiar el color se vuelve a Ajustes, que ya puede estar abierto.
    if (onAllNodes(hasText("Color de la app")).fetchSemanticsNodes().isEmpty()) tocar("Ajustes")
    tocar("Color de la app")
    esperar("Cambia al tocarlo.")
}

/** En la bienvenida: cada respuesta avanza. Los toques muy seguidos se ignoran. */
fun ReglaApp.responder(texto: String) {
    esperar(texto)
    ShadowSystemClock.advanceBy(Duration.ofSeconds(1))
    val respuesta = onNode(hasText(texto) and hasClickAction())
    // Los botones de abajo no están en la parte que se desliza.
    runCatching { respuesta.performScrollTo() }
    respuesta.performClick()
    waitForIdle()
}

/** Pasa la bienvenida con el plan de un músculo por día, que empieza por piernas. */
fun ReglaApp.elegirPlan() {
    responder("Ponerme en forma")
    responder("Nada todavía")
    esperar("¿Te pasa algo de esto?")
    responder("No, nada de esto")
    esperar("Tu plan de principiante")
    onNodeWithText("Un músculo por día").performScrollTo().performClick()
    esperar("Piernas y abdomen")
    responder("Empezar mi plan")
    esperar("Hola, hoy te toca")
}
