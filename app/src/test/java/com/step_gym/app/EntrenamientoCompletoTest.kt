package com.step_gym.app

import android.Manifest
import android.app.Application
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.step_gym.app.core.textoFecha
import java.time.Duration
import java.time.LocalDate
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
        // Con la última serie pregunta si hace otra. Al decir que no, queda completado y toca el próximo.
        guardarSerie("¿Haces una serie más?")
        regla.tocar("Sí, una más")
        regla.esperar("Serie 4 de 4")
        guardarSerie("Ya guardamos tus 4 series.")
        regla.tocar("No, ir a la lista")
        regla.esperar("Completado")
        esperarTarjeta("Ejercicio 2 de 6", "Extensión de piernas")
        regla.waitUntil(5_000) { regla.onAllNodesWithText("Serie lista").fetchSemanticsNodes().isEmpty() }

        // Lo completado se puede abrir, y volver no cambia lo que sigue.
        regla.tocarEnHoy("Prensa de piernas")
        regla.esperar("4 series listas")
        regla.tocar("Volver a la lista")
        esperarTarjeta("Ejercicio 2 de 6", "Extensión de piernas")
        regla.waitUntil(5_000) { regla.onAllNodesWithText("4 series listas").fetchSemanticsNodes().isEmpty() }
        regla.tocarEnHoy("Empezar")
        regla.esperar("Ejercicio 2 de 6")
        regla.esperar("Serie 1 de 3")

        regla.tocar("Terminar")
        regla.esperar("¿Terminar ahora?")
        regla.tocar("Terminar y guardar")
        regla.esperar("¡Lo lograste!")
        regla.esperar("Primer registro")
        regla.onNodeWithText("Listo").performScrollTo().performClick()
        regla.esperar("Entrenamiento de hoy completo")
        regla.esperar("Lo que hiciste hoy")
        regla.esperar("1 de 5 días esta semana")
        regla.onNodeWithText("Empezar").assertDoesNotExist()
        regla.onNodeWithText("Editar rutina").assertDoesNotExist()

        // La rutina siguiente se ve en mañana, y se cambia sin poder empezarla.
        regla.tocarEnHoy("Planificar mañana")
        regla.esperar("Mañana te toca")
        regla.irEnHoy(hasText("Press de pecho en máquina"))
        regla.onNodeWithText("Empezar").assertDoesNotExist()
        abrirElegir()
        regla.onNodeWithText("Espalda").performScrollTo().performClick()
        tocarBoton("Agregar Jalón en polea")
        regla.tocar("Agregar a la rutina de mañana")
        regla.esperar("Mañana te toca")
        regla.irEnHoy(hasText("Jalón en polea"))
        regla.tocarEnHoy("Volver a hoy")
        regla.esperar("Lo que hiciste hoy")
        regla.onNodeWithText("Jalón en polea").assertDoesNotExist()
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
        regla.esperar("18 series")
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
    fun `en el modo libre arma sus dias y entrena con ellos`() {
        regla.elegirPlan()
        regla.tocar("Ajustes")
        regla.tocar("Mi plan")
        regla.esperar("Tu plan de principiante")
        regla.onNodeWithText("Intermedio").performScrollTo().performClick()
        regla.esperar("Tu plan intermedio")
        regla.esperar("Espalda y tríceps")
        regla.onNodeWithText("Libre").performScrollTo().performClick()
        regla.esperar("Armar Día 2")

        // Arma el segundo día desde el plan, y lo puede cambiar.
        regla.onNodeWithText("Armar Día 2").performScrollTo().performClick()
        regla.esperar("Arma tu Día 2")
        regla.onNodeWithText("Pecho").performScrollTo().performClick()
        tocarBoton("Agregar Press de pecho en máquina")
        regla.tocar("Guardar Día 2")
        regla.esperar("Editar Día 2")
        regla.onNodeWithText("Editar Día 2").performScrollTo().performClick()
        regla.esperar("Tu Día 2")
        regla.onNodeWithContentDescription("Volver").performClick()
        regla.esperar("Editar Día 2")
        regla.tocar("Guardar")
        regla.tocar("Hoy")

        // El primero está vacío: se arma desde Hoy y queda guardado.
        regla.esperar("Arma tu Día 1")
        regla.tocarEnHoy("Elegir ejercicios")
        regla.esperar("¿Qué quieres entrenar?")
        regla.onNodeWithText("Espalda").performScrollTo().performClick()
        tocarBoton("Agregar Jalón en polea")
        regla.tocar("Agregar a la rutina de hoy")
        regla.irEnHoy(hasText("Empezar"))
        regla.activityRule.scenario.recreate()
        regla.irEnHoy(hasText("Empezar"))
        regla.tocarEnHoy("Empezar")
        regla.esperar("Ejercicio 1 de 1")
        regla.esperar("Serie 1 de 3")
    }

    @Test
    fun `mantener presionado cambia el orden y el entrenamiento sigue ese orden`() {
        regla.elegirPlan()
        arrastrar("Extensión de piernas", hasta = "Prensa de piernas")
        // El botón de empezar pasa al que quedó primero.
        esperarTarjeta("Primer ejercicio", "Extensión de piernas")
        regla.tocarEnHoy("Empezar")
        regla.esperar("Ejercicio 1 de 6")
        regla.onNodeWithText("Extensión de piernas").assertExists()
        regla.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }

        // Con el entrenamiento abierto también se puede, y toca el que quedó primero.
        esperarTarjeta("Ejercicio 1 de 6", "Extensión de piernas")
        arrastrar("Prensa de piernas", hasta = "Extensión de piernas")
        esperarTarjeta("Ejercicio 1 de 6", "Prensa de piernas")
        regla.tocarEnHoy("Empezar")
        regla.esperar("Ejercicio 1 de 6")
        regla.onNodeWithText("Prensa de piernas").assertExists()
    }

    @Test
    fun `los dias se deslizan y al salir vuelve a hoy`() {
        regla.elegirPlan()
        regla.esperar("Esta semana")
        regla.onNodeWithContentDescription("Semana siguiente").assertDoesNotExist()
        regla.onNodeWithContentDescription("Semana anterior").performClick()
        val dia = textoFecha(LocalDate.now().minusWeeks(1))
        regla.waitUntil(5_000) { regla.onAllNodes(hasContentDescription(dia)).fetchSemanticsNodes().isNotEmpty() }
        regla.waitForIdle()
        regla.onNodeWithContentDescription(dia).performClick()
        regla.esperar("Lo que hiciste")
        regla.esperar("Ese día no registraste ningún entrenamiento.")
        regla.onNodeWithText("Editar rutina").assertDoesNotExist()
        regla.tocar("Volver a hoy")
        regla.esperar("Hola, hoy te toca")
        regla.esperar("Esta semana")

        // Si se va a otra pantalla mirando otro día, al volver está en hoy.
        regla.onNodeWithContentDescription("Semana anterior").performClick()
        regla.waitUntil(5_000) { regla.onAllNodes(hasContentDescription(dia)).fetchSemanticsNodes().isNotEmpty() }
        regla.waitForIdle()
        regla.onNodeWithContentDescription(dia).performClick()
        regla.esperar("Lo que hiciste")
        regla.tocar("Ajustes")
        regla.esperar("Mi plan")
        regla.waitForIdle()
        regla.tocar("Hoy")
        regla.esperar("Hola, hoy te toca")
        regla.esperar("Esta semana")
    }

    private fun esperarTarjeta(titulo: String, ejercicio: String) = regla.waitUntil(5_000) {
        regla.onAllNodes(hasText(titulo) and hasText(ejercicio)).fetchSemanticsNodes().isNotEmpty()
    }

    /** Lleva un ejercicio hacia arriba, hasta pasar a otro. */
    private fun arrastrar(nombre: String, hasta: String) {
        regla.irEnHoy(hasText(nombre))
        fun arriba(texto: String) = regla.onNodeWithText(texto).fetchSemanticsNode().boundsInRoot.top
        val distancia = arriba(hasta) - arriba(nombre) - 60f
        regla.onNodeWithText(nombre).performTouchInput {
            down(center)
            advanceEventTime(700)
            repeat(10) { moveBy(Offset(0f, distancia / 10)) }
            up()
        }
        regla.waitUntil(5_000) { arriba(nombre) < arriba(hasta) }
        regla.waitForIdle()
    }

    @Test
    fun `suma ejercicios de otro musculo y quedan agrupados`() {
        regla.elegirPlan()
        abrirElegir()
        // Lo de hoy va marcado y no se vuelve a sumar.
        regla.onNodeWithText("Piernas").performScrollTo().performClick()
        regla.esperar("Ya está en tu rutina")
        // Piernas se divide por músculo; pecho, que es uno solo, no.
        listOf("Cuádriceps", "Glúteos", "Femorales", "Pantorrillas").forEach { regla.onNodeWithText(it).assertExists() }
        regla.onNodeWithText("Curl femoral acostado").performScrollTo().performClick()
        regla.esperar("Leer más")
        regla.onNodeWithContentDescription("Volver").performClick()
        regla.esperar("Toca + en los ejercicios")

        // Elige de dos músculos y se arrepiente de uno.
        regla.onNodeWithText("Pecho").performScrollTo().performClick()
        regla.waitUntil(5_000) { regla.onAllNodesWithText("Femorales").fetchSemanticsNodes().isEmpty() }
        regla.onAllNodesWithText("Pecho").assertCountEquals(1)
        tocarBoton("Agregar Press de pecho en máquina")
        tocarBoton("Agregar Aperturas en máquina")
        regla.onNodeWithText("Brazos").performScrollTo().performClick()
        regla.esperar("Tríceps")
        tocarBoton("Agregar Curl martillo")
        tocarBoton("Quitar Aperturas en máquina")
        regla.tocar("Agregar a la rutina de hoy")

        // Todavía no empezó: vuelve a Hoy con la lista más larga.
        regla.irEnHoy(hasText("Piernas, abdomen, pecho y bíceps"))
        regla.esperar("Empezar")
        regla.irEnHoy(hasText("Curl martillo"))
        regla.onNodeWithText("Bíceps").assertExists()

        // Al reabrir sigue igual, y al empezar entran todos.
        regla.activityRule.scenario.recreate()
        regla.irEnHoy(hasText("Piernas, abdomen, pecho y bíceps"))
        regla.tocarEnHoy("Empezar")
        regla.esperar("Ejercicio 1 de 8")
    }

    @Test
    fun `edita la rutina, la guarda y con series no se quita`() {
        regla.elegirPlan()
        regla.esperar("Prensa de piernas")
        regla.tocarEnHoy("Editar rutina")
        regla.tocarEnHoy(hasContentDescription("Quitar Prensa de piernas"))
        regla.tocarEnHoy("Guardar para siempre")
        regla.esperar("Esta es tu versión guardada")
        regla.tocarEnHoy("Volver a la rutina original")
        regla.waitUntil(5_000) {
            regla.onAllNodesWithText("Volver a la rutina original").fetchSemanticsNodes().isEmpty()
        }
        regla.tocarEnHoy("Listo")

        regla.tocarEnHoy("Empezar")
        regla.esperar("Prensa de piernas")
        guardarSerie("Serie 1: 20 kg × 12")
        regla.tocar("Salir")
        regla.esperar("Continuar")
        regla.tocarEnHoy("Editar rutina")
        regla.esperar("Ya tiene series: no se quita")
        regla.onNodeWithContentDescription("Quitar Prensa de piernas").assertDoesNotExist()
        regla.tocarEnHoy(hasContentDescription("Quitar Extensión de piernas"))
        regla.tocarEnHoy("Listo")
        regla.esperar("Ejercicio 1 de 5")
    }

    @Test
    fun `cambiar todo el musculo no mueve el plan y avisa al repetirlo`() {
        regla.elegirPlan()
        abrirElegir()
        regla.onNodeWithText("Brazos").performScrollTo().performClick()
        tocarBoton("Agregar Curl de bíceps con mancuernas")
        regla.tocar("Agregar a la rutina de hoy")
        regla.tocarEnHoy("Editar rutina")
        regla.tocarEnHoy("Quitar todos")
        regla.tocarEnHoy(hasContentDescription("Quitar Plancha"))
        regla.tocarEnHoy("Listo")
        regla.tocarEnHoy("Empezar")
        regla.esperar("Curl de bíceps con mancuernas")
        guardarSerie("Serie 1: 3 kg × 12")
        regla.tocar("Terminar")
        regla.tocar("Terminar y guardar")
        regla.esperar("¡Lo lograste!")
        regla.onNodeWithText("Listo").performScrollTo().performClick()
        regla.esperar("Entrenamiento de hoy completo")
        regla.tocarEnHoy("Planificar mañana")
        regla.esperar("Piernas y abdomen")

        abrirElegir()
        regla.onNodeWithText("Brazos").performScrollTo().performClick()
        regla.esperar("Trabajaste brazos hoy o ayer")
        regla.esperar("Ya lo hiciste hoy")
        tocarBoton("Agregar Curl martillo")
        regla.esperar("Agregar a la rutina de mañana")
    }

    private fun tocarBoton(boton: String) {
        val busca = hasContentDescription(boton)
        regla.waitUntil(10_000) { regla.onAllNodes(busca).fetchSemanticsNodes().isNotEmpty() }
        regla.onNode(busca).performScrollTo().performClick()
        regla.waitForIdle()
    }

    private fun abrirElegir() {
        // Al volver del resumen la lista todavía se acomoda: se toca cuando ya está quieta.
        regla.waitUntil(10_000) { regla.onAllNodesWithText("¡Lo lograste!").fetchSemanticsNodes().isEmpty() }
        regla.waitForIdle()
        regla.tocarEnHoy("Agregar")
        regla.esperar("¿Qué quieres entrenar?")
    }

    @Test
    fun `cambia de maquina, corrige y retoma`() {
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
        guardarSerie("¿Haces una serie más?")
        regla.tocar("No, ir a la lista")
        regla.esperar("Completado")
        regla.waitUntil(5_000) { regla.onAllNodesWithText("Serie lista").fetchSemanticsNodes().isEmpty() }
        regla.tocarEnHoy("Prensa de piernas")
        regla.esperar("3 series listas")

        regla.tocar("Terminar")
        regla.tocar("Terminar y guardar")
        bajar("Faltó algo, seguir entrenando")

        // Vuelve a la lista, con lo hecho y lo que falta.
        esperarTarjeta("Ejercicio 2 de 6", "Extensión de piernas")

        // En libras cambia lo que se ve, no lo guardado.
        regla.tocar("Ajustes")
        regla.tocar("Libras")
        regla.tocar("Hoy")
        regla.tocarEnHoy("Prensa de piernas")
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
