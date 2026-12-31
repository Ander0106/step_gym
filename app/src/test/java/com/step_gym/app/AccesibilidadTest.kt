package com.step_gym.app

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.text.TextLayoutResult
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.step_gym.app.core.diseno.cristalDe
import com.step_gym.app.core.diseno.esquemaDe
import com.step_gym.app.core.diseno.fondoGrupo
import com.step_gym.dominio.modelo.ColorApp
import java.time.Duration
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowSystemClock

/** Con la letra al doble, en un teléfono angosto. No reemplaza probar con TalkBack. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [36], qualifiers = "es-w360dp-h740dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AccesibilidadTest {
    private val regla = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val orden: RuleChain = RuleChain.outerRule(object : ExternalResource() {
        override fun before() = RuntimeEnvironment.setFontScale(2f)
    }).around(regla)

    private val problemas = sortedSetOf<String>()

    @Test
    fun `con letra grande nada se corta y todo boton tiene nombre y tamano`() {
        regla.esperar("Ponerme en forma")
        revisar("Bienvenida")
        regla.responder("Ponerme en forma")
        regla.responder("Seguido")
        regla.esperar("Todavía no")
        revisar("Cuestionario")
        regla.onNodeWithText("Nada todavía").performScrollTo()
        regla.responder("Nada todavía")
        regla.esperar("¿Te pasa algo de esto?")
        revisar("Salud")
        regla.responder("Sí, algo de esto")
        regla.esperar("Consulta primero")
        revisar("Consejo de salud")
        regla.responder("Entendido, continuar")
        regla.esperar("Tu plan de principiante")
        revisar("Tu plan")
        regla.responder("Empezar mi plan")
        regla.esperar("Hola, hoy te toca")
        revisar("Hoy")
        regla.tocarEnHoy("Editar")
        revisar("Editar rutina")
        regla.tocarEnHoy("Agregar")
        regla.esperar("¿Qué quieres entrenar?")
        regla.onNodeWithText("Piernas").performScrollTo().performClick()
        regla.esperar("Pantorrillas")
        regla.onAllNodesWithText("Máquinas").onFirst().performScrollTo().performClick()
        regla.esperar("Prensa de piernas")
        revisar("Agregar ejercicios")
        regla.onNodeWithContentDescription("Volver").performClick()
        regla.esperar("Listo")
        regla.tocarEnHoy("Listo")
        regla.onAllNodes(hasScrollToNodeAction()).onFirst().performScrollToNode(hasText("Hola, hoy te toca"))
        regla.onNode(hasContentDescription(", mañana", substring = true)).performClick()
        regla.esperar("Mañana te toca")
        revisar("Mañana")
        regla.onAllNodes(hasScrollToNodeAction()).onFirst().performScrollToNode(hasText("Mañana te toca"))
        regla.tocar("Progreso")
        regla.esperar("Agrega tu peso o una foto")
        revisar("Progreso")
        regla.tocarSobreBarra("Agrega tu peso o una foto")
        regla.esperar("Agregar foto")
        revisar("Medir")
        regla.onNodeWithContentDescription("Volver").performClick()
        regla.tocar("Ajustes")
        regla.esperar("Color de la app")
        revisar("Ajustes")
        regla.tocarSobreBarra("Descanso entre series")
        regla.esperar("Si levantas mucho peso")
        revisar("Opciones de un ajuste")
        regla.onNodeWithText("120 s").performScrollTo().performClick()
        regla.waitUntil(5_000) { regla.onAllNodesWithText("150 s").fetchSemanticsNodes().isEmpty() }
        regla.tocarSobreBarra("Color de la app")
        regla.esperar("Suaves")
        revisar("Color")
        regla.onNodeWithContentDescription("Volver").performClick()
        regla.esperar("Recordatorios")
        regla.tocarSobreBarra("Recordatorios")
        regla.esperar("Recordarme entrenar")
        revisar("Recordatorios")
        regla.onNodeWithContentDescription("Volver").performClick()
        regla.esperar("Mis datos")
        regla.tocarSobreBarra("Mis datos")
        regla.esperar("Incluir mis fotos")
        revisar("Mis datos")
        regla.onNodeWithContentDescription("Volver").performClick()
        regla.tocar("Hoy")
        regla.tocarEnHoy("Empezar")
        regla.esperar("Serie 1")
        revisar("Entrenamiento")
        regla.onNodeWithText("Cómo se hace").performScrollTo().performClick()
        regla.esperar("Leer más")
        revisar("Cómo se hace")
        regla.onNodeWithContentDescription("Volver").performClick()
        // Con una sola serie, la primera ya lo completa.
        regla.onNodeWithContentDescription("Quitar una serie").performScrollTo().performClick()
        regla.esperar("Serie 1 de 2")
        regla.onNodeWithContentDescription("Quitar una serie").performScrollTo().performClick()
        regla.esperar("Serie 1 de 1")
        regla.tocar("Serie lista")
        regla.esperar("Ya están guardadas")
        revisar("Una serie más")
        // Los toques muy seguidos se ignoran.
        ShadowSystemClock.advanceBy(Duration.ofSeconds(1))
        regla.tocar("Hacer una más")
        regla.esperar("Serie 2")
        revisar("Descanso")
        regla.onNodeWithContentDescription("Más opciones").performClick()
        regla.esperar("Terminar entrenamiento")
        revisar("Menú del entrenamiento")
        regla.tocar("Terminar entrenamiento")
        regla.tocar("Terminar y guardar")
        regla.esperar("¡Lo lograste!")
        revisar("Resumen")
        regla.tocar("Listo")
        regla.esperar("Completo, 1 de")
        revisar("Hoy terminado")
        regla.irEnHoy(hasText("Planificar"))
        revisar("Hoy terminado, opciones")
        regla.irEnHoy(hasText("Prensa de piernas"))
        revisar("Hoy terminado, lista")
        assertEquals("", problemas.joinToString("\n"))
    }

    @Test
    fun `los textos contrastan con su fondo`() {
        ColorApp.entries.forEach { color ->
            listOf(false, true).forEach { oscuro ->
                val e = esquemaDe(color, oscuro)
                val c = cristalDe(color, oscuro)
                val elegida = e.primary.copy(alpha = 0.16f).compositeOver(e.background)
                val marcada = e.tertiary.copy(alpha = 0.24f).compositeOver(e.background)
                val pares = (c.tarjeta + e.background + e.surfaceContainer + fondoGrupo(e)).flatMap { f ->
                    listOf(e.onSurface, e.onSurfaceVariant, e.primary, e.error, e.tertiary, c.aviso).map { it to f }
                } + (c.pieza + elegida + marcada).map { e.onSurface to it } + c.boton.map { c.sobreBoton to it } + listOf(
                    e.onPrimary to e.primary,
                    e.onTertiary to e.tertiary,
                    e.onSecondaryContainer to e.secondaryContainer,
                    e.onSurfaceVariant to c.barra,
                )
                pares.forEach { (texto, fondo) ->
                    val medido = contraste(texto, fondo)
                    if (medido < 4.5f) problemas += "$color oscuro=$oscuro: $medido $texto $fondo"
                }
            }
        }
        assertEquals("", problemas.joinToString("\n"))
    }

    private fun contraste(a: Color, b: Color): Float {
        val (menor, mayor) = listOf(a.luminance(), b.luminance()).sorted()
        return (mayor + 0.05f) / (menor + 0.05f)
    }

    private fun revisar(pantalla: String) {
        regla.waitForIdle()
        val densidad = regla.density.density
        regla.onAllNodes(hasClickAction()).fetchSemanticsNodes().forEach { nodo ->
            val nombre = nodo.nombre()
            if (nombre.isBlank()) problemas += "$pantalla: botón sin nombre en ${nodo.boundsInRoot}"
            val (ancho, alto) = nodo.size.width / densidad to nodo.size.height / densidad
            if (ancho < 39.5f || alto < 39.5f) problemas += "$pantalla: '$nombre' mide $ancho x $alto"
        }
        val conTexto = SemanticsMatcher("con texto") { SemanticsActions.GetTextLayoutResult in it.config }
        regla.onAllNodes(conTexto, useUnmergedTree = true).fetchSemanticsNodes().forEach { nodo ->
            val medidas = mutableListOf<TextLayoutResult>()
            regla.runOnUiThread { nodo.config[SemanticsActions.GetTextLayoutResult].action?.invoke(medidas) }
            val medida = medidas.firstOrNull() ?: return@forEach
            val linea = (0 until medida.lineCount).maxOf { medida.getLineRight(it) - medida.getLineLeft(it) }
            val alto = medida.multiParagraph.height
            val cortado = linea > nodo.size.width + 1 || alto > nodo.size.height + 1 || medida.didOverflowHeight
            if (cortado) problemas += "$pantalla: se corta '${nodo.nombre()}': $linea x $alto en ${nodo.size}"
        }
    }

    private fun SemanticsNode.nombre(): String = listOf(
        config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString().orEmpty(),
        config.getOrNull(SemanticsProperties.Text)?.joinToString { it.text }.orEmpty(),
        config.getOrNull(SemanticsProperties.EditableText)?.text.orEmpty(),
    ).filter { it.isNotBlank() }.joinToString(" ")
}
