package com.step_gym.app.pantallas.progreso

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.step_gym.app.core.diseno.Step_GymTheme
import com.step_gym.dominio.modelo.Objetivo
import com.step_gym.dominio.modelo.Peso
import com.step_gym.dominio.modelo.UnidadPeso
import com.step_gym.dominio.reglas.AvanceObjetivo
import com.step_gym.dominio.reglas.AvanceObjetivo.Constante
import com.step_gym.dominio.reglas.AvanceObjetivo.Fuerza
import com.step_gym.dominio.reglas.AvanceObjetivo.PesoCorporal
import java.time.LocalDate
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [36], application = Application::class, qualifiers = "es")
class SeccionObjetivoTest {
    @get:Rule
    val regla = createComposeRule()

    @Test
    fun `dice en una frase como va, sin inventar ni reganar`() {
        var avance: AvanceObjetivo by mutableStateOf(Constante(listOf(5, 4, 6, 5), 5, 2))
        var mide = false
        regla.setContent {
            Step_GymTheme(oscuro = true) { SeccionObjetivo(Objetivo.INICIAL, avance, {}) { mide = true } }
        }
        fun ver(nuevo: AvanceObjetivo, vararg textos: String) {
            avance = nuevo
            regla.waitForIdle()
            textos.forEach { regla.onNodeWithText(it).assertExists() }
        }
        ver(avance, "Cumpliste 3 de tus últimas 4 semanas", "Esta semana vas 2 de 5 días")
        ver(Constante(listOf(5), 5, 0), "Cumpliste tu última semana")
        ver(Constante(listOf(1, 0), 5, 0), "Todavía no completas los días de tu plan")
        ver(Constante(emptyList(), 5, 1), "Esta semana vas 1 de 5 días")

        ver(Fuerza(5, 8), "Estás más fuerte: subiste de peso en 5 de 8 ejercicios")
        ver(Fuerza(1, 1), "Estás más fuerte: subiste de peso en 1 ejercicio")
        ver(Fuerza(0, 8), "Todavía no subes de peso")
        ver(Fuerza(0, 0), "Aún es pronto para comparar")

        ver(pesos(7240, 7200, 7150, 7120), "Bajaste 1,2 kg en 3 semanas", "Promedio de cada semana.")
        ver(pesos(7120, 7160), "Subiste 0,4 kg en 1 semana", "El peso varía por muchas cosas. Sigue anotando una vez por semana.")
        ver(pesos(7120, 7120), "Tu peso se mantiene")
        ver(pesos(7120), "Aún es pronto para comparar")
        ver(pesos(), "Anota tu peso para ver tu avance")
        regla.onNodeWithText("Anotar mi peso").performClick()
        assertTrue(mide)
    }

    private fun pesos(vararg centesimas: Int) = PesoCorporal(
        centesimas.mapIndexed { i, c -> LocalDate.of(2026, 12, 7).plusWeeks(i.toLong()) to Peso(c, UnidadPeso.KG) },
    )
}
