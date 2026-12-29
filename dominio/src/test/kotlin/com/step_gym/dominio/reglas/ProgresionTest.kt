package com.step_gym.dominio.reglas

import com.step_gym.dominio.modelo.ConteoPeso
import com.step_gym.dominio.modelo.Ejercicio
import com.step_gym.dominio.modelo.EjercicioSesion
import com.step_gym.dominio.modelo.Equipo
import com.step_gym.dominio.modelo.Esfuerzo
import com.step_gym.dominio.modelo.Esfuerzo.CON_MARGEN
import com.step_gym.dominio.modelo.Esfuerzo.LIMITE
import com.step_gym.dominio.modelo.Medicion
import com.step_gym.dominio.modelo.Musculo
import com.step_gym.dominio.modelo.Peso
import com.step_gym.dominio.modelo.Registro
import com.step_gym.dominio.modelo.Serie
import com.step_gym.dominio.modelo.UnidadPeso
import com.step_gym.dominio.modelo.UnidadPeso.KG
import com.step_gym.dominio.modelo.UnidadPeso.LB
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

/** Reglas de la sección 4 de docs/plan.md. El historial va del más reciente al más antiguo. */
class ProgresionTest {
    private val prensa = ejercicio(Medicion.PESO_REPETICIONES)
    private val plancha = ejercicio(Medicion.SEGUNDOS)
    private val completa = registro(4000, 12, 12, 12)

    @Test
    fun `la primera vez usa el peso liviano del catalogo`() {
        assertEquals(sugerencia(2000, 12, Motivo.PRIMERA_VEZ), prensa())
        assertEquals(sugerencia(4400, 12, Motivo.PRIMERA_VEZ, LB), prensa(unidad = LB))
    }

    @Test
    fun `sube tras completar dos sesiones seguidas con el mismo peso`() {
        val subir = sugerencia(4250, 12, Motivo.SUBIR)
        assertEquals(subir, prensa(completa, completa))
        assertEquals(subir, prensa(completa.copy(esfuerzo = CON_MARGEN), completa))
        // Igual que el prototipo, solo cuenta el esfuerzo de la última sesión.
        assertEquals(subir, prensa(completa, completa.copy(esfuerzo = LIMITE)))
        // Pasarse del objetivo también es completar.
        assertEquals(subir, prensa(registro(4000, 15, 12, 13), completa))
    }

    @Test
    fun `no sube con una sola sesion, otro peso o una anterior incompleta`() {
        val repetir = sugerencia(4000, 12, Motivo.CONFIRMAR)
        assertEquals(repetir, prensa(completa))
        assertEquals(repetir, prensa(completa, registro(3750, 12, 12, 12)))
        assertEquals(repetir, prensa(completa, registro(4000, 12, 12, 11)))
        assertEquals(repetir, prensa(completa, registro(4000, 12, 11, 12), completa))
    }

    @Test
    fun `no sube si completo pero llego al limite`() {
        val esperada = sugerencia(4000, 12, Motivo.CONSOLIDAR)
        assertEquals(esperada, prensa(completa.copy(esfuerzo = LIMITE), completa))
    }

    @Test
    fun `repite si no completo el objetivo`() {
        val esperada = sugerencia(4000, 12, Motivo.COMPLETAR)
        assertEquals(esperada, prensa(registro(4000, 12, 10, 9), completa))
        assertEquals("Le faltó una serie", esperada, prensa(registro(4000, 12, 12), completa))
        val mezcla = registro(4000, 12, 12, 12).let {
            it.copy(series = it.series.dropLast(1) + Serie(3, Peso(4250, KG), 12))
        }
        assertEquals("Cambió de peso", sugerencia(4250, 12, Motivo.COMPLETAR), prensa(mezcla, completa))
    }

    @Test
    fun `al limite y sin completar baja un paso para poder completar`() {
        val dura = registro(4000, 12, 10, 8).copy(esfuerzo = LIMITE)
        assertEquals(sugerencia(3750, 12, Motivo.ALIVIAR), prensa(dura, completa))
        val minima = registro(250, 12, 10, 8).copy(esfuerzo = LIMITE)
        assertEquals("Nunca queda en cero", sugerencia(250, 12, Motivo.COMPLETAR), prensa(minima))
    }

    @Test
    fun `con repeticiones de mas en todas las series sube sin esperar`() {
        val holgada = registro(4000, 15, 14, 14)
        assertEquals(sugerencia(4250, 12, Motivo.SOBRAR), prensa(holgada))
        assertEquals(sugerencia(4250, 12, Motivo.SOBRAR), prensa(holgada, registro(3750, 12, 12, 12)))
        assertEquals("Dos completas ya subían", sugerencia(4250, 12, Motivo.SUBIR), prensa(holgada, completa))
        assertEquals("Una serie justa", sugerencia(4000, 12, Motivo.CONFIRMAR), prensa(registro(4000, 15, 14, 13)))
        assertEquals("Faltó una serie", sugerencia(4000, 12, Motivo.COMPLETAR), prensa(registro(4000, 15, 15)))
        assertEquals("Dijo que llegó al límite", Motivo.CONSOLIDAR, prensa(holgada.copy(esfuerzo = LIMITE)).motivo)
    }

    @Test
    fun `baja un paso si le faltan repeticiones dos veces seguidas con el mismo peso`() {
        val corta = registro(4000, 12, 10, 9)
        val repetir = sugerencia(4000, 12, Motivo.COMPLETAR)
        assertEquals(sugerencia(3750, 12, Motivo.BAJAR), prensa(corta, corta))
        assertEquals("Una sola vez", repetir, prensa(corta))
        assertEquals("Antes completó", repetir, prensa(corta, completa, corta))
        assertEquals("Antes usó otro peso", repetir, prensa(corta, registro(4250, 12, 10, 9)))
        assertEquals("Dejó una serie sin hacer", repetir, prensa(registro(4000, 12, 12), corta))
        val minima = registro(250, 12, 10, 8)
        assertEquals("Nunca queda en cero", sugerencia(250, 12, Motivo.COMPLETAR), prensa(minima, minima))
    }

    @Test
    fun `cada sesion se juzga con el objetivo que tenia ese dia`() {
        val antigua = registro(4000, 10, 10, 10).copy(valorObjetivo = 10)
        assertEquals(sugerencia(4250, 12, Motivo.SUBIR), prensa(antigua, antigua))
    }

    @Test
    fun `al cambiar de unidad mantiene la regla y suma cinco libras`() {
        assertEquals(sugerencia(9300, 12, Motivo.SUBIR, LB), prensa(completa, completa, unidad = LB))
        val enLibras = completa.copy(series = completa.series.map { it.copy(peso = Peso(8800, LB)) })
        assertEquals(sugerencia(4250, 12, Motivo.SUBIR), prensa(enLibras, completa))
    }

    @Test
    fun `sin peso busca mantener la mejor marca y despues sumar`() {
        fun plancha(vararg h: Registro) = sugerir(plancha, 30, h.toList(), KG)
        val corta = registro(null, 25, 28, 20).copy(valorObjetivo = 30)
        val larga = registro(null, 30, 35, 30).copy(valorObjetivo = 30)
        assertEquals(Sugerencia(Valores(null, 20), Motivo.PRIMERA_VEZ), plancha())
        assertEquals(Sugerencia(Valores(null, 28), Motivo.MANTENER), plancha(corta))
        assertEquals(Sugerencia(Valores(null, 35), Motivo.SUMAR), plancha(larga))
    }

    @Test
    fun `tras una pausa baja el peso segun los dias`() {
        fun volver(peso: Int, pausa: Int, unidad: UnidadPeso = KG) =
            sugerir(prensa, 12, listOf(registro(peso, 12, 12, 12), registro(peso, 12, 12, 12)), unidad, pausa)
        assertEquals(Motivo.SUBIR, volver(4000, 13).motivo)
        // La prensa del ejemplo suma de a 2,5 kg: el resultado siempre se puede armar.
        assertEquals(sugerencia(3500, 12, Motivo.VOLVER), volver(4000, 14))
        assertEquals(sugerencia(3500, 12, Motivo.VOLVER), volver(4000, 27))
        assertEquals(sugerencia(3000, 12, Motivo.VOLVER), volver(4000, 28))
        assertEquals("No queda en cero", sugerencia(250, 12, Motivo.VOLVER), volver(250, 90))
        assertEquals("Sin peso sigue en cero", sugerencia(0, 12, Motivo.VOLVER), volver(0, 90))
        assertEquals(sugerencia(7500, 12, Motivo.VOLVER, LB), volver(4000, 14, LB))
        assertEquals(Motivo.PRIMERA_VEZ, sugerir(prensa, 12, emptyList(), KG, 90).motivo)
        assertEquals(
            Sugerencia(Valores(null, 32), Motivo.VOLVER),
            sugerir(plancha, 30, listOf(registro(null, 40, 30, 30)), KG, 30),
        )
    }

    @Test
    fun `la pausa es el mayor hueco sin entrenar nada`() {
        val hoy = LocalDate.of(2026, 12, 25)
        fun hace(dias: Long) = hoy.minusDays(dias)
        assertEquals(20, diasDePausa(hace(20), listOf(hace(20)), hoy))
        assertEquals("Entrenó otra cosa", 4, diasDePausa(hace(20), listOf(18L, 14, 11, 7, 3).map(::hace), hoy))
        assertEquals("Volvió ayer con otro músculo", 19, diasDePausa(hace(20), listOf(hace(1)), hoy))
        assertEquals(0, diasDePausa(hoy, listOf(hoy, hace(40)), hoy))
    }

    @Test
    fun `la proxima serie copia la anterior de hoy y si no hay usa la sugerencia`() {
        val vacio = EjercicioSesion("x", "x", 0, 3, 12, emptyList())
        val sugerida = sugerencia(4250, 12, Motivo.SUBIR)
        assertEquals(sugerida.valores, valoresIniciales(vacio, sugerida, KG))
        val conSerie = vacio.copy(series = listOf(Serie(1, Peso(4000, KG), 11)))
        assertEquals(Valores(Peso(4000, KG), 11), valoresIniciales(conSerie, sugerida, KG))
        assertEquals(Valores(Peso(8800, LB), 11), valoresIniciales(conSerie, sugerida, LB))
    }

    @Test
    fun `al reemplazar conserva el objetivo solo si se mide igual`() {
        assertEquals(15, objetivoAlReemplazar(prensa, prensa, 15))
        assertEquals(30, objetivoAlReemplazar(prensa, plancha, 15))
    }

    private fun prensa(vararg historial: Registro, unidad: UnidadPeso = KG) =
        sugerir(prensa, 12, historial.toList(), unidad)

    private fun sugerencia(peso: Int, valor: Int, motivo: Motivo, unidad: UnidadPeso = KG) =
        Sugerencia(Valores(Peso(peso, unidad), valor), motivo)

    private fun registro(peso: Int?, vararg valores: Int, esfuerzo: Esfuerzo? = null) = Registro(
        fecha = LocalDate.of(2026, 12, 21),
        series = valores.mapIndexed { i, v -> Serie(i + 1, peso?.let { Peso(it, KG) }, v) },
        seriesObjetivo = 3,
        valorObjetivo = 12,
        esfuerzo = esfuerzo,
    )

    private fun ejercicio(medicion: Medicion): Ejercicio {
        val peso = medicion == Medicion.PESO_REPETICIONES
        return Ejercicio(
            id = "x", nombre = "X", nivelMinimo = 1, musculos = listOf(Musculo.CUADRICEPS),
            equipo = Equipo.NINGUNO, medicion = medicion,
            conteoPeso = if (peso) ConteoPeso.TOTAL else null,
            pesoInicial = if (peso) 2000 else null, pasoPeso = if (peso) 250 else null,
            valorInicial = if (peso) 12 else 20, valorObjetivo = if (peso) 12 else 30,
            ajustes = "a", pasos = listOf("p"), errores = listOf("e"),
            alternativas = emptyList(), fuentes = emptyList(), revisadoPor = null,
        )
    }
}
