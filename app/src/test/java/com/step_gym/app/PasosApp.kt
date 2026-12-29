package com.step_gym.app

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.rules.ActivityScenarioRule

typealias ReglaApp = AndroidComposeTestRule<ActivityScenarioRule<MainActivity>, MainActivity>

fun ReglaApp.esperar(texto: String) = waitUntil(10_000) {
    onAllNodes(hasText(texto, substring = true)).fetchSemanticsNodes().isNotEmpty()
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
    esperar("Elige tu color")
}

/** Pasa la bienvenida con el plan de un músculo por día, que empieza por piernas. */
fun ReglaApp.elegirPlan() {
    tocar("Continuar")
    tocar("Nunca, o lo dejé hace mucho")
    tocar("Continuar")
    esperar("¿Te pasa algo de esto?")
    onNodeWithText("No").performScrollTo().performClick()
    tocar("Continuar")
    esperar("Tu plan de principiante")
    onNodeWithText("Un músculo por día").performScrollTo().performClick()
    esperar("Piernas y abdomen")
    tocar("Empezar mi plan")
    esperar("Hola, hoy te toca")
}
