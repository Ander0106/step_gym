package com.step_gym.app.pantallas.progreso

import android.app.Application
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.step_gym.app.core.diseno.Step_GymTheme
import com.step_gym.app.core.textoFecha
import com.step_gym.dominio.modelo.MedicionCorporal
import com.step_gym.dominio.modelo.Objetivo
import com.step_gym.dominio.modelo.Peso
import com.step_gym.dominio.modelo.UnidadPeso
import com.step_gym.dominio.reglas.AvanceObjetivo
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [36], application = Application::class, qualifiers = "es-w400dp-h860dp")
class SeccionCuerpoTest {
    @get:Rule
    val regla = createComposeRule()
    private val hoy = LocalDate.of(2026, 12, 27)
    private var ultimo = ""

    @Test
    fun `sin registros solo invita a agregar el primero`() {
        mostrar()
        regla.onNodeWithText("Historial").assertDoesNotExist()
        regla.onNodeWithText("Agrega tu peso o una foto").performClick()
        assertEquals("medir", ultimo)
    }

    @Test
    fun `con una foto deja a la vista el lugar para comparar y el historial`() {
        mostrar(medicion(0, 6240))
        regla.onAllNodesWithText("62,4 kg").assertCountEquals(2)
        regla.onNodeWithText("Historial").assertExists()
        regla.onNodeWithText("Tu próxima foto").performScrollTo().performClick()
        assertEquals("medir", ultimo)
    }

    @Test
    fun `compara la primera con la ultima y se pueden cambiar desde el historial`() {
        mostrar(medicion(45, 6400), medicion(20, 6300), medicion(10, null), medicion(0, 6200))
        regla.onNodeWithText("De 64 kg a 62 kg en 45 días").assertExists()

        // Cambia la de ahora.
        tocarDia(20)
        regla.onNodeWithText("De 64 kg a 63 kg en 25 días").assertExists()
        // Cambia la de antes: primero toca esa foto y después la del historial.
        regla.onNodeWithContentDescription("Antes", substring = true).performScrollTo().performClick()
        tocarDia(0)
        regla.onNodeWithText("De 63 kg a 62 kg en 20 días").assertExists()
        // Sin peso ese día, dice solo el tiempo.
        tocarDia(10)
        regla.onNodeWithText("10 días entre las dos fotos").assertExists()
    }

    @Test
    fun `el historial borra solo lo que se elige`() {
        mostrar(medicion(5, 6400), medicion(0, null))
        borrarDia(5)
        regla.onNodeWithText("Cancelar").performClick()
        assertEquals("", ultimo)
        borrarDia(5)
        regla.onNodeWithText("Borrar la foto").assertExists()
        regla.onNodeWithText("Borrar el peso").performClick()
        assertEquals("peso hace5", ultimo)
        borrarDia(0)
        regla.onNodeWithText("Borrar el peso").assertDoesNotExist()
        regla.onNodeWithText("Borrar la foto").performClick()
        assertEquals("foto hace0", ultimo)
    }

    @Test
    fun `bloqueadas no muestra ni borra fotos pero si el peso`() {
        mostrar(medicion(0, 6240), bloqueadas = true)
        regla.onNodeWithText("Ocultar mis fotos").assertDoesNotExist()
        regla.onNodeWithText("Solo tú puedes ver tus fotos", substring = true).assertExists()
        regla.onAllNodesWithText("62,4 kg").assertCountEquals(2)
        regla.onNodeWithContentDescription("Foto del", substring = true).assertDoesNotExist()
        borrarDia(0)
        regla.onNodeWithText("Borrar la foto").assertDoesNotExist()
    }

    @Test
    fun `a la vista se pueden volver a ocultar`() {
        mostrar(medicion(0, 6240))
        regla.onNodeWithText("Ocultar mis fotos").performScrollTo().performClick()
        assertEquals("ocultar", ultimo)
    }

    @Test
    fun `compara fotos del mismo dia`() {
        val primera = medicion(0, 8700).copy(id = "a", registradaEn = MEDIODIA)
        val segunda = medicion(0, 8750).copy(id = "b", registradaEn = MEDIODIA + 600_000)
        mostrar(primera, segunda)
        regla.onNodeWithText("De 87 kg a 87,5 kg el mismo día").assertExists()
        regla.onNodeWithText("+0,5 kg desde el primer registro").assertExists()
        regla.onAllNodesWithContentDescription("Borrar el registro", substring = true).assertCountEquals(2)
    }

    private fun tocarDia(haceDias: Long) =
        regla.onNode(hasText(textoFecha(hoy.minusDays(haceDias)), substring = true) and hasClickAction()).performScrollTo().performClick()

    private fun borrarDia(haceDias: Long) =
        regla.onNodeWithContentDescription("Borrar el registro del ${textoFecha(hoy.minusDays(haceDias))}", substring = true)
            .performScrollTo().performClick()

    private fun medicion(haceDias: Long, peso: Int?) =
        MedicionCorporal("hace$haceDias", hoy.minusDays(haceDias), MEDIODIA - haceDias * DIA, peso?.let { Peso(it, UnidadPeso.KG) }, "no_existe.jpg")

    private fun mostrar(vararg medidas: MedicionCorporal, bloqueadas: Boolean = false) = regla.setContent {
        Step_GymTheme(oscuro = false) {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                SeccionCuerpo(
                    ProgresoEstado(
                        objetivo = Objetivo.INICIAL,
                        avanceObjetivo = AvanceObjetivo.Fuerza(0, 0),
                        avances = emptyList(),
                        pesos = medidas.filter { it.peso != null },
                        fotos = if (bloqueadas) emptyList() else medidas.toList(),
                        fotosBloqueadas = bloqueadas,
                        sePuedenOcultar = !bloqueadas,
                        dias = emptyList(),
                        semanasSeguidas = 0,
                    ),
                    {},
                    { ultimo = "ocultar" },
                    { ultimo = "medir" },
                    { ultimo = "peso $it" },
                    { ultimo = "foto $it" },
                )
            }
        }
    }

    private companion object {
        const val MEDIODIA = 1_798_387_200_000L
        const val DIA = 86_400_000L
    }
}
