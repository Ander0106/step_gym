package com.step_gym.app

import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.rules.ActivityScenarioRule

typealias ReglaApp = AndroidComposeTestRule<ActivityScenarioRule<MainActivity>, MainActivity>

fun ReglaApp.esperar(texto: String) = waitUntil(10_000) {
    onAllNodes(hasText(texto, substring = true)).fetchSemanticsNodes().isNotEmpty()
}

fun ReglaApp.tocar(texto: String) {
    esperar(texto)
    onNodeWithText(texto).performClick()
}

fun ReglaApp.escribir(campo: String, texto: String) {
    onNode(hasSetTextAction() and hasContentDescription(campo)).performScrollTo().performTextReplacement(texto)
}

fun ReglaApp.abrirColor() {
    esperar("Hola, hoy te toca")
    onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Color de la app"))
    onNodeWithText("Color de la app").performClick()
    esperar("Elige tu color")
}
