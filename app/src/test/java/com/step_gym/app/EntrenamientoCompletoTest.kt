package com.step_gym.app

import android.Manifest
import android.app.Application
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeRight
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.step_gym.app.core.textoFecha
import java.time.Duration
import java.time.LocalDate
import org.junit.Assert.assertEquals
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

    private val ayuda = "toca «Serie lista». Ahí empieza tu descanso."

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
        regla.onNodeWithText("Haciendo ejercicio").assertIsDisplayed()

        regla.onNodeWithText(ayuda, substring = true).assertIsDisplayed()

        // Un peso vacío no se guarda y lo explica.
        regla.escribir("kilos", "")
        regla.tocar("Serie lista")
        regla.esperar("Usa 0 si es sin peso")

        regla.escribir("kilos", "42,5")
        val antes = regla.lugarDe("repeticiones")
        guardarSerie("Serie 1: 42,5 kg × 12")
        // La cuenta va en el anillo: al descansar nada se mueve de lugar.
        regla.esperar("Saltar descanso")
        regla.esperar("Descansando")
        regla.onNodeWithText("Haciendo ejercicio").assertDoesNotExist()
        regla.onNodeWithText(ayuda, substring = true).assertDoesNotExist()
        assertEquals(antes, regla.lugarDe("repeticiones"))
        regla.onNodeWithContentDescription("Saltar descanso").performClick()
        regla.waitUntil(5_000) { regla.onAllNodesWithText("Descansando").fetchSemanticsNodes().isEmpty() }
        regla.onNodeWithText("Haciendo ejercicio").assertExists()
        assertEquals(antes, regla.lugarDe("repeticiones"))

        // Las series se suman y se quitan a los costados de sus fichas.
        regla.onNodeWithText("Series").assertExists()
        regla.onNodeWithContentDescription("Agregar una serie").performScrollTo().performClick()
        regla.esperar("Serie 2 de 4")
        regla.onNodeWithContentDescription("Quitar una serie").performScrollTo().performClick()
        regla.esperar("Serie 2 de 3")
        // La que ya hizo no se quita: el − se apaga.
        regla.onNodeWithContentDescription("Quitar una serie").performScrollTo().performClick()
        regla.esperar("Serie 2 de 2")
        regla.onNodeWithContentDescription("Quitar una serie").performScrollTo().performClick()
        regla.esperar("1 serie lista")
        regla.onNodeWithText("Haciendo ejercicio").assertDoesNotExist()
        regla.onNodeWithContentDescription("Quitar una serie").assertIsNotEnabled()
        repeat(2) { regla.onNodeWithContentDescription("Agregar una serie").performScrollTo().performClick() }
        regla.esperar("Serie 2 de 3")

        // Al volver a abrir, sigue en el mismo ejercicio y con la serie guardada.
        regla.onNodeWithContentDescription("Volver").performClick()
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
        regla.tocar("Serie lista")
        regla.esperar("Ya están guardadas")
        // La hoja sube donde estaba el botón: un segundo toque seguido no responde.
        volverALaLista()
        regla.esperar("Ya están guardadas")
        ShadowSystemClock.advanceBy(Duration.ofSeconds(1))
        regla.tocar("Hacer una más")
        regla.esperar("Serie 4 de 4")
        guardarSerie("Ya están guardadas")
        volverALaLista()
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

        regla.tocarEnMenu("Terminar entrenamiento")
        regla.esperar("¿Terminar ahora?")
        regla.tocar("Terminar y guardar")
        regla.esperar("¡Lo lograste!")
        regla.esperar("La próxima vez verás cuánto avanzaste.")
        regla.tocar("Listo")
        regla.esperar("Completo, 1 de 5 días")
        regla.irEnHoy(hasText("4 series en", substring = true))
        regla.irEnHoy(hasText("Lo que hiciste"))
        regla.irEnHoy(hasText("Prensa de piernas"))
        regla.onNodeWithText("Empezar").assertDoesNotExist()
        regla.onNodeWithText("Editar").assertDoesNotExist()

        // La rutina siguiente se ve en mañana, y se cambia sin poder empezarla.
        regla.tocarEnHoy("Planificar")
        regla.esperar("Mañana te toca")
        regla.irEnHoy(hasText("Press de pecho en máquina"))
        regla.onNodeWithText("Empezar").assertDoesNotExist()
        abrirElegir()
        regla.onNodeWithText("Espalda").performScrollTo().performClick()
        abrirGrupo("Poleas")
        tocarBoton("Agregar Jalón en polea")
        regla.tocar("Agregar a la rutina de mañana")
        regla.esperar("Mañana te toca")
        regla.irEnHoy(hasText("Jalón en polea"))
        regla.tocarEnHoy("Volver a hoy")
        regla.esperar("Completo, 1 de 5 días")
        regla.onNodeWithText("Jalón en polea").assertDoesNotExist()
    }

    @Test
    fun `el plan se puede cambiar y avisa si hay un problema de salud`() {
        regla.esperar("Paso 1 de 4")
        regla.responder("Ganar músculo")
        regla.esperar("Paso 2 de 4")
        // Un segundo toque seguido no responde la pregunta que acaba de aparecer.
        regla.tocar("Nada todavía")
        regla.esperar("Paso 2 de 4")
        regla.responder("A veces")
        regla.esperar("Paso 3 de 4")
        regla.responder("Sí, algo de esto")
        regla.esperar("Consulta primero con un profesional de salud")
        // Si se equivocó, atrás vuelve a la pregunta.
        regla.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        regla.responder("Sí, algo de esto")
        regla.responder("Entendido, continuar")
        regla.esperar("Paso 4 de 4")
        ShadowSystemClock.advanceBy(Duration.ofSeconds(1))
        regla.esperar("Cuerpo completo A")
        regla.esperar("6 ejercicios")
        regla.tocar("Empezar mi plan")
        regla.esperar("Hola, hoy te toca")

        // No vuelve a preguntar al abrir, y el cambio se conserva.
        regla.activityRule.scenario.recreate()
        regla.esperar("Cuerpo completo A")
        regla.tocar("Ajustes")
        regla.tocar("Mi plan")
        regla.esperar("para aprender con seguridad")
        // Sin cambios no hay nada que guardar, y si se deshacen tampoco.
        regla.onNodeWithText("Guardar cambios").assertDoesNotExist()
        regla.onNodeWithText("Un músculo por día").performScrollTo().performClick()
        regla.esperar("Guardar cambios")
        regla.onNodeWithText("Cuerpo completo").performScrollTo().performClick()
        regla.waitUntil(5_000) { regla.onAllNodesWithText("Guardar cambios").fetchSemanticsNodes().isEmpty() }
        regla.onNodeWithText("Un músculo por día").performScrollTo().performClick()
        regla.onNodeWithText("3").performScrollTo().performClick()
        regla.tocar("Guardar cambios")
        regla.tocar("Hoy")
        regla.esperar("Piernas y abdomen")
        regla.tocar("Ajustes")
        regla.esperar("Principiante, 3 días")
    }

    @Test
    fun `quien ya entrena empieza en progreso y puede bajar`() {
        regla.responder("Ponerme en forma")
        // Quien entrena seguido contesta una pregunta más antes de avanzar.
        regla.responder("Seguido")
        regla.esperar("sin que nadie te ayude?")
        regla.esperar("Paso 2 de 4")
        regla.responder("Sí")
        regla.responder("No, nada de esto")
        regla.esperar("Tu plan en progreso")
        ShadowSystemClock.advanceBy(Duration.ofSeconds(1))
        regla.tocar("Empezar mi plan")
        regla.esperar("Sentadilla con mancuerna")

        regla.activityRule.scenario.recreate()
        regla.esperar("Sentadilla con mancuerna")
        regla.tocar("Ajustes")
        regla.tocar("Mi plan")
        regla.esperar("Para quien ya entrena seguido.")
        regla.onNodeWithText("Principiante").performScrollTo().performClick()
        regla.esperar("para aprender con seguridad")
        regla.tocar("Guardar cambios")
        regla.tocar("Hoy")
        regla.esperar("Prensa de piernas")
    }

    @Test
    fun `en el modo libre arma sus dias y entrena con ellos`() {
        regla.elegirPlan()
        regla.tocar("Ajustes")
        regla.tocar("Mi plan")
        regla.esperar("para aprender con seguridad")
        regla.onNodeWithText("Intermedio").performScrollTo().performClick()
        regla.esperar("cerca de un año constante")
        regla.esperar("Espalda y tríceps")
        regla.onNodeWithText("Libre").performScrollTo().performClick()
        regla.esperar("Todavía vacío")

        // Arma el segundo día desde el plan, y lo puede cambiar.
        regla.onNode(hasText("Día 2") and hasText("Armar")).performScrollTo().performClick()
        regla.esperar("Arma tu Día 2")
        regla.onNodeWithText("Pecho").performScrollTo().performClick()
        abrirGrupo("Máquinas")
        tocarBoton("Agregar Press de pecho en máquina")
        regla.tocar("Guardar Día 2")
        regla.esperar("Editar")
        regla.onNode(hasText("Día 2") and hasText("Editar")).performScrollTo().performClick()
        regla.esperar("Tu Día 2")
        regla.onNodeWithContentDescription("Volver").performClick()
        regla.esperar("Editar")
        regla.tocar("Guardar cambios")
        regla.tocar("Hoy")

        // El primero está vacío: se arma desde Hoy y queda guardado.
        regla.esperar("Arma tu Día 1")
        regla.tocarEnHoy("Elegir ejercicios")
        regla.esperar("¿Qué quieres entrenar?")
        regla.onNodeWithText("Espalda").performScrollTo().performClick()
        abrirGrupo("Poleas")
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
        regla.esperar(", hoy")
        regla.onNode(hasContentDescription(", hoy", substring = true)).performTouchInput { swipeRight(0f, width * 5f) }
        val dia = textoFecha(LocalDate.now().minusWeeks(1))
        regla.waitUntil(5_000) { regla.onAllNodes(hasContentDescription(dia)).fetchSemanticsNodes().isNotEmpty() }
        regla.waitForIdle()
        regla.onNodeWithContentDescription(dia).performClick()
        regla.esperar("Ese día no registraste ningún entrenamiento.")
        regla.onNodeWithText("Editar").assertDoesNotExist()
        regla.tocar("Volver a hoy")
        regla.esperar("Hola, hoy te toca")
        regla.esperar(", hoy")

        // Si se va a otra pantalla mirando otro día, al volver está en hoy.
        // Con TalkBack, desde las acciones del día.
        val acciones = regla.onNode(hasContentDescription(", hoy", substring = true))
            .fetchSemanticsNode().config[SemanticsActions.CustomActions]
        regla.runOnUiThread { acciones.first { it.label == "Semana anterior" }.action() }
        regla.waitUntil(5_000) { regla.onAllNodes(hasContentDescription(dia)).fetchSemanticsNodes().isNotEmpty() }
        regla.waitForIdle()
        regla.onNodeWithContentDescription(dia).performClick()
        regla.esperar("Ese día no registraste ningún entrenamiento.")
        regla.tocar("Ajustes")
        regla.esperar("Mi plan")
        regla.waitForIdle()
        regla.tocar("Hoy")
        regla.esperar("Hola, hoy te toca")
        regla.esperar(", hoy")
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
        // Cerrado dice cuántos ya están; abierto, cuáles.
        regla.esperar("Prensa, prensa a 45°, sentadilla hack, sentadilla en V, sentadilla Smith y extensión")
        regla.onNodeWithText("Prensa de piernas").assertDoesNotExist()
        abrirGrupo("Máquinas")
        regla.esperar("Prensa de piernas")
        regla.esperar("Ya está en tu rutina")
        // Piernas se divide por músculo; pecho, que es uno solo, no.
        listOf("Cuádriceps", "Glúteos", "Femorales", "Aductores", "Pantorrillas").forEach { regla.onNodeWithText(it).assertExists() }
        abrirGrupo("Máquinas", 1)
        regla.esperar("Hiperextensión en banco")
        abrirGrupo("Máquinas", 2)
        regla.onNodeWithText("Curl femoral acostado").performScrollTo().performClick()
        regla.esperar("Leer más")
        regla.onNodeWithContentDescription("Volver").performClick()
        regla.esperar("Toca + en los ejercicios")

        // Elige de dos músculos y se arrepiente de uno.
        regla.onNodeWithText("Pecho").performScrollTo().performClick()
        regla.waitUntil(5_000) { regla.onAllNodesWithText("Femorales").fetchSemanticsNodes().isEmpty() }
        regla.onAllNodesWithText("Pecho").assertCountEquals(1)
        listOf("Barra", "Mancuernas", "Poleas", "Máquinas", "Sin equipo").forEach { regla.onNodeWithText(it).assertExists() }
        abrirGrupo("Máquinas")
        tocarBoton("Agregar Press de pecho en máquina")
        tocarBoton("Agregar Aperturas en máquina")
        regla.onNodeWithText("Brazos").performScrollTo().performClick()
        regla.esperar("Tríceps")
        abrirGrupo("Mancuernas")
        tocarBoton("Agregar Curl martillo")
        tocarBoton("Quitar Aperturas en máquina")
        // Lo elegido se sigue viendo con el grupo cerrado, y vuelve a estar abierto lo que se dejó abierto.
        abrirGrupo("Mancuernas")
        regla.esperar("Curl martillo")
        regla.onNodeWithText("1 elegido").assertExists()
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
        regla.tocarEnHoy("Editar")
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
        regla.onNodeWithContentDescription("Volver").performClick()
        regla.esperar("Continuar")
        regla.tocarEnHoy("Editar")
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
        abrirGrupo("Mancuernas")
        tocarBoton("Agregar Curl de bíceps con mancuernas")
        regla.tocar("Agregar a la rutina de hoy")
        regla.tocarEnHoy("Editar")
        regla.tocarEnHoy("Quitar todos")
        // La lista se acorta al quitarlos: se toca cuando ya está quieta.
        esperarSinQuitar("Prensa de piernas")
        regla.tocarEnHoy(hasContentDescription("Quitar Plancha"))
        esperarSinQuitar("Plancha")
        regla.tocarEnHoy("Listo")
        regla.tocarEnHoy("Empezar")
        regla.esperar("Curl de bíceps con mancuernas")
        guardarSerie("Serie 1: 3 kg × 12")
        regla.tocarEnMenu("Terminar entrenamiento")
        regla.tocar("Terminar y guardar")
        regla.esperar("¡Lo lograste!")
        regla.tocar("Listo")
        regla.esperar("Completo, 1 de 5 días")
        regla.tocarEnHoy("Planificar")
        regla.esperar("Piernas y abdomen")

        abrirElegir()
        regla.onNodeWithText("Brazos").performScrollTo().performClick()
        regla.esperar("Trabajaste brazos hoy o ayer")
        abrirGrupo("Mancuernas")
        regla.esperar("Ya lo hiciste hoy")
        tocarBoton("Agregar Curl martillo")
        regla.esperar("Agregar a la rutina de mañana")
    }

    /** [lugar]: cuál de los que se llaman igual, si la zona tiene varios músculos. */
    private fun abrirGrupo(equipo: String, lugar: Int = 0) {
        val busca = hasText(equipo) and hasClickAction()
        regla.waitUntil(10_000) { regla.onAllNodes(busca).fetchSemanticsNodes().size > lugar }
        regla.onAllNodes(busca)[lugar].performScrollTo().performClick()
        regla.waitForIdle()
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
        regla.onNodeWithContentDescription("Serie 1: 400 kg × 12").performScrollTo().performClick()
        regla.esperar("Corrigiendo serie 1")
        regla.escribir("kilos", "40")
        regla.tocar("Guardar cambio")
        regla.esperar("Serie 1: 40 kg × 12")
        ShadowSystemClock.advanceBy(Duration.ofSeconds(1))
        guardarSerie("Serie 2: 40 kg × 12")
        guardarSerie("Ya están guardadas")
        volverALaLista()
        regla.esperar("Completado")
        regla.waitUntil(5_000) { regla.onAllNodesWithText("Serie lista").fetchSemanticsNodes().isEmpty() }
        regla.tocarEnHoy("Prensa de piernas")
        regla.esperar("3 series listas")

        regla.tocarEnMenu("Terminar entrenamiento")
        regla.tocar("Terminar y guardar")
        regla.tocar("Seguir entrenando")

        // Vuelve a la lista, con lo hecho y lo que falta.
        esperarTarjeta("Ejercicio 2 de 6", "Extensión de piernas")

        // En libras cambia lo que se ve, no lo guardado.
        regla.tocar("Ajustes")
        regla.tocar("Unidad de peso")
        regla.tocar("Libras")
        regla.waitUntil(5_000) { regla.onAllNodesWithText("Kilos").fetchSemanticsNodes().isEmpty() }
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
        regla.tocarEnMenu("Terminar entrenamiento")
        regla.esperar("Todavía no registraste ninguna serie")
        regla.tocar("Descartar")
        regla.tocar("Empezar")
        regla.esperar("Serie 1 de 3")
    }

    private fun ReglaApp.lugarDe(campo: String) =
        onNode(hasSetTextAction() and hasContentDescription(campo)).fetchSemanticsNode().positionInRoot

    /** En la hoja. Atrás, la pantalla tiene un botón igual. */
    private fun volverALaLista() {
        regla.onAllNodesWithText("Volver a la lista").onLast().performClick()
        regla.waitForIdle()
    }

    private fun esperarSinQuitar(ejercicio: String) {
        val boton = hasContentDescription("Quitar $ejercicio")
        regla.waitUntil(10_000) { regla.onAllNodes(boton).fetchSemanticsNodes().isEmpty() }
        regla.waitForIdle()
    }

    private fun guardarSerie(esperada: String) {
        regla.tocar("Serie lista")
        regla.esperar(esperada)
        // El botón ignora toques seguidos: pasa el tiempo de una serie real.
        ShadowSystemClock.advanceBy(Duration.ofSeconds(1))
    }
}
