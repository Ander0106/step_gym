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
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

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
        regla.esperar("Continuar")
        revisar("Bienvenida")
        regla.tocar("Continuar")
        regla.esperar("Nunca, o lo dejé hace mucho")
        revisar("Cuestionario")
        regla.onNodeWithText("Nunca, o lo dejé hace mucho").performScrollTo().performClick()
        regla.tocar("Continuar")
        regla.esperar("¿Te pasa algo de esto?")
        regla.onNodeWithText("No").performScrollTo().performClick()
        regla.tocar("Continuar")
        regla.esperar("Tu plan de principiante")
        revisar("Tu plan")
        regla.tocar("Empezar mi plan")
        regla.esperar("Hola, hoy te toca")
        revisar("Hoy")
        regla.tocarEnHoy("Editar rutina")
        revisar("Editar rutina")
        regla.tocarEnHoy("Agregar")
        regla.esperar("¿Qué quieres entrenar?")
        regla.onNodeWithText("Piernas").performScrollTo().performClick()
        regla.esperar("Pantorrillas")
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
        regla.esperar("Agregar peso o foto")
        revisar("Progreso")
        regla.tocar("Agregar peso o foto")
        regla.esperar("Tomar foto")
        revisar("Medir")
        regla.onNodeWithContentDescription("Volver").performClick()
        regla.tocar("Ajustes")
        regla.esperar("Color de la app")
        revisar("Ajustes")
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
