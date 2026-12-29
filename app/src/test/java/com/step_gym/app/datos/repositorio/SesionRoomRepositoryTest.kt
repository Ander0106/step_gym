package com.step_gym.app.datos.repositorio

import android.app.Application
import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.step_gym.app.RelojFalso
import com.step_gym.app.datos.catalogo.CatalogoAssetsRepository
import com.step_gym.app.datos.db.StepGymDatabase
import com.step_gym.dominio.contrato.ultimaVez
import com.step_gym.dominio.modelo.EjercicioRutina
import com.step_gym.dominio.modelo.Esfuerzo
import com.step_gym.dominio.modelo.Peso
import com.step_gym.dominio.modelo.Rutina
import com.step_gym.dominio.modelo.UnidadPeso
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [36], application = Application::class)
class SesionRoomRepositoryTest {
    private lateinit var base: StepGymDatabase
    private lateinit var repo: SesionRoomRepository
    private lateinit var catalogo: CatalogoAssetsRepository
    private val reloj = RelojFalso()

    @Before
    fun abrir() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        base = Room.inMemoryDatabaseBuilder(app, StepGymDatabase::class.java).build()
        catalogo = CatalogoAssetsRepository(app)
        repo = SesionRoomRepository(base.sesionDao(), catalogo, reloj)
    }

    @After
    fun cerrar() = base.close()

    @Test
    fun `ajustar suma, quita y ordena sin perder series ni el lugar`() = runTest {
        entrenar(4000)
        val ids = repo.enCurso.first()!!.ejercicios.map { it.ejercicioId }
        val (n1, n2) = catalogo.catalogo().ejercicios.map { it.id }.filter { it !in ids }
        repo.irA(2)

        // Suma uno en el medio y quita otro: sigue en el mismo ejercicio.
        val pedidos = listOf(PRENSA, n1) + ids.drop(2)
        repo.ajustar(con(pedidos))
        val sesion = repo.enCurso.first()!!
        assertEquals(pedidos, sesion.ejercicios.map { it.ejercicioId })
        assertEquals(pedidos.indices.toList(), sesion.ejercicios.map { it.orden })
        assertEquals(ids[2], sesion.actual.ejercicioId)

        // El que tiene series queda aunque no se pida, y si se quita el actual pasa al que falta.
        repo.ajustar(con(listOf(n1, n2)).copy(id = "solo_pecho"))
        val despues = repo.enCurso.first()!!
        assertEquals(listOf(PRENSA, n1, n2), despues.ejercicios.map { it.ejercicioId })
        assertEquals(PRENSA, despues.actual.ejercicioId)
        assertEquals(1, despues.totalSeries)
        assertEquals("solo_pecho", despues.rutinaId)
    }

    @Test
    fun `cambiar el orden pone primero lo que se adelanto y no toca las series`() = runTest {
        entrenar(4000)
        val (a, b, c, d) = repo.enCurso.first()!!.ejercicios.map { it.ejercicioId }
        val resto = repo.enCurso.first()!!.ejercicios.map { it.ejercicioId }.drop(4)
        suspend fun ordenar(vararg ids: String): String {
            repo.ajustar(con(ids.toList() + resto))
            val sesion = repo.enCurso.first()!!
            assertEquals(ids.toList() + resto, sesion.ejercicios.map { it.ejercicioId })
            assertEquals(1, sesion.totalSeries)
            assertEquals(1, sesion.ejercicios.first { it.ejercicioId == a }.series.size)
            return sesion.actual.ejercicioId
        }
        repo.irA(1)
        // Mover algo de más adelante no cambia lo que toca.
        assertEquals(b, ordenar(a, b, d, c))
        // Lo que se pone antes del actual pasa a ser lo que toca.
        assertEquals(c, ordenar(a, c, b, d))
        // Si se baja el actual, toca el que quedó en su lugar. No vuelve a "a", que ya se había pasado.
        assertEquals(b, ordenar(a, b, d, c))
    }

    private suspend fun con(ids: List<String>) = rutina().copy(ejercicios = ids.map { EjercicioRutina(it, 3, 12) })

    @Test
    fun `la ultima vez ignora sesiones canceladas y en curso`() = runTest {
        entrenar(4000)
        repo.terminar()
        entrenar(9900)
        repo.cancelar()
        entrenar(4250)

        val ultima = repo.ultimaVez(PRENSA)
        assertEquals(listOf(4000), ultima?.series?.map { it.peso?.centesimas })
        assertNull(repo.ultimaVez("plancha"))
    }

    @Test
    fun `la ultima vez puede excluir la sesion que se resume`() = runTest {
        entrenar(4000)
        repo.terminar()
        entrenar(4250)
        val id = checkNotNull(repo.terminar())
        val sesion = checkNotNull(repo.sesion(id))
        assertEquals(4000, repo.ultimaVez(PRENSA, sesion.iniciadaEn)?.series?.single()?.peso?.centesimas)
    }

    @Test
    fun `una serie repetida se rechaza y no cambia el descanso`() = runTest {
        repo.empezar(rutina())
        val id = checkNotNull(repo.enCurso.first()).actual.id
        repo.guardarSerie(id, 1, kg(4000), 12, 90_000)
        val error = runCatching { repo.guardarSerie(id, 1, kg(4000), 12, 180_000) }.exceptionOrNull()

        assertTrue("Fue: $error", error is SQLiteConstraintException)
        assertEquals(1, repo.enCurso.first()?.totalSeries)
        assertEquals(90_000L, repo.enCurso.first()?.descansoHasta)
    }

    @Test
    fun `rechaza valores que no corresponden al ejercicio`() = runTest {
        repo.empezar(rutina())
        val ejercicios = checkNotNull(repo.enCurso.first()).ejercicios
        val prensa = ejercicios.first().id
        val plancha = ejercicios.last().id
        assertTrue(runCatching { repo.guardarSerie(prensa, 1, null, 12, null) }.isFailure)
        assertTrue(runCatching { repo.guardarSerie(prensa, 1, kg(0), 0, null) }.isFailure)
        assertTrue(runCatching { repo.guardarSerie(prensa, 4, kg(0), 12, null) }.isFailure)
        assertTrue(runCatching { repo.guardarSerie(plancha, 1, kg(100), 30, null) }.isFailure)
        repo.guardarSerie(plancha, 1, null, 30, null)
        assertEquals(30, repo.enCurso.first()?.ejercicios?.last()?.series?.single()?.valor)
    }

    @Test
    fun `solo hay una sesion en curso y no se termina vacia`() = runTest {
        repo.empezar(rutina())
        val id = repo.enCurso.first()?.id
        repo.empezar(rutina())
        assertEquals(id, repo.enCurso.first()?.id)
        assertNull(repo.terminar())
        assertNotNull(repo.enCurso.first())
    }

    @Test
    fun `cuenta para el dia en que empezo aunque pase la medianoche`() = runTest {
        entrenar(4000)
        reloj.hoy = LocalDate.of(2026, 12, 26)
        repo.terminar()
        assertEquals(LocalDate.of(2026, 12, 25), repo.terminadas.first().single().fecha)
    }

    @Test
    fun `se puede entrenar dos veces el mismo dia`() = runTest {
        entrenar(4000)
        repo.terminar()
        entrenar(4000)
        repo.terminar()
        assertEquals(2, repo.terminadas.first().size)
    }

    @Test
    fun `el historial va del mas reciente al mas antiguo con su objetivo y esfuerzo`() = runTest {
        entrenar(4000)
        repo.marcarEsfuerzo(actual().id, Esfuerzo.LIMITE)
        repo.terminar()
        entrenar(4250)
        repo.terminar()
        entrenar(4500)
        repo.terminar()

        val historial = repo.historial(PRENSA, 2)
        assertEquals(listOf(4500, 4250), historial.map { it.series.single().peso?.centesimas })
        val primera = repo.historial(PRENSA, 6).last()
        assertEquals(Esfuerzo.LIMITE, primera.esfuerzo)
        assertEquals(3 to 12, primera.seriesObjetivo to primera.valorObjetivo)
    }

    @Test
    fun `corregir cambia solo esa serie y no el descanso`() = runTest {
        repo.empezar(rutina())
        val id = actual().id
        repo.guardarSerie(id, 1, kg(4000), 12, null)
        repo.guardarSerie(id, 2, kg(40000), 12, 90_000)
        repo.corregirSerie(id, 2, kg(4000), 10)

        assertEquals(listOf(4000 to 12, 4000 to 10), actual().series.map { it.peso?.centesimas to it.valor })
        assertEquals(90_000L, repo.enCurso.first()?.descansoHasta)
        assertTrue(runCatching { repo.corregirSerie(id, 3, kg(4000), 12) }.isFailure)
        assertTrue(runCatching { repo.corregirSerie(id, 1, null, 12) }.isFailure)
    }

    @Test
    fun `reemplazar guarda el original, ajusta el objetivo y permite volver`() = runTest {
        repo.empezar(rutina())
        repo.irA(5)
        val id = actual().id
        repo.reemplazar(id, "bicho_muerto")
        assertEquals(Triple("bicho_muerto", "plancha", 10), actual().run { Triple(ejercicioId, reemplazaA, valorObjetivo) })
        repo.reemplazar(id, "plancha")
        assertEquals(Triple("plancha", null, 30), actual().run { Triple(ejercicioId, reemplazaA, valorObjetivo) })

        repo.guardarSerie(id, 1, null, 30, null)
        assertTrue(runCatching { repo.reemplazar(id, "bicho_muerto") }.isFailure)
        assertEquals("plancha", actual().ejercicioId)
    }

    @Test
    fun `solo se reabre el ultimo entrenamiento y sin otro en curso`() = runTest {
        entrenar(4000)
        val primero = checkNotNull(repo.terminar())
        entrenar(4250)
        val segundo = checkNotNull(repo.terminar())

        assertEquals(false, repo.reabrir(primero))
        assertEquals(true, repo.reabrir(segundo))
        assertEquals(segundo, repo.enCurso.first()?.id)
        assertEquals(1, repo.enCurso.first()?.totalSeries)
        assertEquals(4000, repo.ultimaVez(PRENSA)?.series?.single()?.peso?.centesimas)
        assertEquals(false, repo.reabrir(primero))
    }

    @Test
    fun `una nota vacia se borra`() = runTest {
        val notas = NotaRoomRepository(base.notaDao(), reloj)
        notas.guardar(PRENSA, "  Asiento en 4 ")
        assertEquals(mapOf(PRENSA to "Asiento en 4"), notas.notas.first())
        notas.guardar(PRENSA, "Asiento en 5")
        assertEquals(mapOf(PRENSA to "Asiento en 5"), notas.notas.first())
        notas.guardar(PRENSA, " ")
        assertTrue(notas.notas.first().isEmpty())
    }

    private suspend fun actual() = checkNotNull(repo.enCurso.first()).actual

    private suspend fun entrenar(peso: Int) {
        reloj.avanzar(60_000)
        repo.empezar(rutina())
        val id = checkNotNull(repo.enCurso.first()).actual.id
        repo.guardarSerie(id, 1, kg(peso), 12, null)
    }

    private suspend fun rutina(): Rutina = catalogo.catalogo().rutinas.first()
    private fun kg(centesimas: Int) = Peso(centesimas, UnidadPeso.KG)

    private companion object {
        const val PRENSA = "prensa_piernas"
    }
}
