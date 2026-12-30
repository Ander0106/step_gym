package com.step_gym.app.pantallas.hoy

import android.app.Application
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.step_gym.app.AvisoFalso
import com.step_gym.app.PreferenciasFalsas
import com.step_gym.app.RelojFalso
import com.step_gym.app.datos.catalogo.CatalogoAssetsRepository
import com.step_gym.app.datos.db.StepGymDatabase
import com.step_gym.app.datos.repositorio.SesionRoomRepository
import com.step_gym.dominio.modelo.ModoPlan
import com.step_gym.dominio.modelo.Objetivo
import com.step_gym.dominio.modelo.Peso
import com.step_gym.dominio.modelo.PlanElegido
import com.step_gym.dominio.modelo.UnidadPeso
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
@Config(sdk = [36], application = Application::class)
class HoyViewModelTest {
    private lateinit var base: StepGymDatabase
    private lateinit var repo: SesionRoomRepository
    private lateinit var catalogo: CatalogoAssetsRepository
    private val reloj = RelojFalso()
    private val preferencias = PreferenciasFalsas()
    private val aviso = AvisoFalso()

    @Before
    fun abrir() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        val app = ApplicationProvider.getApplicationContext<Application>()
        base = Room.inMemoryDatabaseBuilder(app, StepGymDatabase::class.java).build()
        catalogo = CatalogoAssetsRepository(app)
        repo = SesionRoomRepository(base.sesionDao(), catalogo, reloj)
        preferencias.plan.value = PlanElegido(Objetivo.PONERME_EN_FORMA, ModoPlan.POR_MUSCULO, 5)
    }

    @After
    fun cerrar() {
        base.close()
        Dispatchers.resetMain()
    }

    @Test
    fun `propone el nivel dos, respeta el no y avisa tras una pausa`() = runBlocking {
        val inicio = reloj.hoy
        // Ocho semanas de lunes, martes y miércoles.
        repeat(8) { semana ->
            repeat(3) { dia ->
                reloj.hoy = inicio.plusWeeks(semana.toLong()).minusDays(4L - dia)
                entrenar()
            }
        }
        reloj.hoy = inicio.plusWeeks(8)
        val vm = crear()
        vm.hasta { it.proponerNivel }

        vm.posponerNivel()
        assertNull(vm.hasta { !it.proponerNivel }.pausa)
        assertEquals(36, preferencias.proponerNivelDesde.value)

        reloj.hoy = reloj.hoy.plusDays(20)
        assertEquals(29, crear().hasta { true }.pausa)
    }

    @Test
    fun `al completar un ejercicio toca el proximo que falte y al final se termina`() = runBlocking {
        repo.empezar(catalogo.catalogo().rutinas.first())
        val vm = crear()
        val ids = vm.hasta { it.enCurso }.paradas.map { it.ejercicio.id }

        // Saltó el primero: tras el segundo toca el tercero.
        repo.irA(1)
        completar(1, descanso = 90_000)
        vm.hasta { it.actual == 2 }
        assertEquals(90, withTimeout(5_000) { vm.descanso.first { it > 0 } })

        // Empezar va al que toca; tocar el completo lo abre sin cambiar lo que sigue.
        var abierto = 0
        vm.empezar { abierto++ }
        withTimeout(5_000) { repo.enCurso.first { it?.ordenActual == 2 } }
        vm.hasta { true }
        withTimeout(5_000) { while (abierto < 1) delay(10) }
        vm.abrir(ids[1]) { abierto++ }
        withTimeout(5_000) { while (abierto < 2) delay(10) }
        assertEquals(1, repo.enCurso.first()?.ordenActual)
        assertEquals(2, vm.hasta { it.actual != null }.actual)

        // Después del último vuelve al que había saltado.
        repo.irA(5)
        (2..5).forEach { completar(it) }
        vm.hasta { it.actual == 0 && !it.porTerminar }
        completar(0)
        assertNull(vm.hasta { it.porTerminar }.actual)
        aviso.hasta = 1
        var terminado: String? = null
        vm.terminar { terminado = it }
        withTimeout(5_000) { while (terminado == null) delay(10) }
        assertEquals(terminado, vm.hasta { !it.enCurso }.terminadaHoy)
        assertNull(aviso.hasta)
    }

    @Test
    fun `muestra lo hecho en un dia anterior y hoy vuelve a la rutina`() = runBlocking {
        val antier = reloj.hoy
        entrenar()
        reloj.hoy = antier.plusDays(20)
        reloj.avanzar(1_000)
        entrenar()
        reloj.hoy = reloj.hoy.plusDays(1)

        val vm = crear()
        val semanas = vm.hasta { true }.semanas
        assertEquals("Desde la semana del primer entrenamiento", 4, semanas.size)
        assertEquals(listOf(antier, antier.plusDays(20)), semanas.flatten().filter { it.entrenado }.map { it.fecha })
        assertEquals(reloj.hoy, semanas.last().single { it.esHoy }.fecha)
        assertTrue(semanas.flatten().filter { it.futuro }.all { it.fecha > reloj.hoy })

        vm.elegirDia(antier)
        val dia = withTimeout(5_000) { vm.pasado.first { it != null } }!!
        assertEquals(antier, dia.fecha)
        val hecho = dia.entrenamientos.single()
        assertEquals(1, hecho.series)
        assertEquals(Peso(2000, UnidadPeso.KG), hecho.lineas.single().series.single().peso)

        vm.elegirDia(antier.plusDays(1))
        assertTrue(withTimeout(5_000) { vm.pasado.first { it?.fecha != antier } }!!.entrenamientos.isEmpty())
        vm.elegirDia(reloj.hoy)
        withTimeout(5_000) { vm.pasado.first { it == null } }
        Unit
    }

    @Test
    fun `lo planificado para manana se ve manana y no se puede empezar hoy`() = runBlocking {
        val lunes = reloj.hoy
        val vm = crear()
        val deHoy = vm.hasta { true }.paradas.map { it.ejercicio.id }

        // Sin entrenar todavía: planificar mañana no toca lo de hoy.
        vm.planificarManana()
        val manana = vm.hasta { it.manana != null }
        val ids = manana.paradas.map { it.ejercicio.id }
        assertNull("Mirarlo no es planificarlo", manana.planificado())
        assertTrue(ids != deHoy)
        assertNull(manana.actual)
        vm.quitar(listOf(ids.first()))
        val cambiada = vm.hasta { it.paradas.size == ids.size - 1 }
        assertEquals(lunes.plusDays(1), cambiada.planificado())
        val planificada = cambiada.paradas.map { it.ejercicio.id }
        assertEquals(ids.drop(1), planificada)
        var empezo = false
        vm.empezar { empezo = true }
        assertNull(repo.enCurso.first())
        assertEquals(false, empezo)
        vm.volverAHoy()
        assertEquals(deHoy, vm.hasta { it.manana == null }.paradas.map { it.ejercicio.id })

        // Al terminar hoy se ve lo hecho, no lo que sigue.
        entrenar()
        val terminado = vm.hasta { it.terminadaHoy != null }
        assertTrue(terminado.paradas.isEmpty())
        assertEquals(1, terminado.hechoHoy.single().series)
        assertEquals(manana.rutina, terminado.sigue?.rutina)

        // Llega el día: es la de hoy. Si no va, la espera el siguiente.
        listOf(1L, 2L).forEach { dias ->
            reloj.hoy = lunes.plusDays(dias)
            val estado = crear().hasta { true }
            assertEquals(planificada, estado.paradas.map { it.ejercicio.id })
            assertEquals(0, estado.actual)
        }
    }

    @Test
    fun `el domingo se planifica el lunes, y hoy y manana no se mezclan`() = runBlocking {
        val domingo = LocalDate.of(2026, 12, 27)
        reloj.hoy = domingo.minusDays(1)
        val sabado = crear()
        sabado.planificarManana()
        val ids = sabado.hasta { it.manana != null }.paradas.map { it.ejercicio.id }
        sabado.quitar(listOf(ids.first()))
        sabado.hasta { it.paradas.size == ids.size - 1 }

        reloj.hoy = domingo
        val vm = crear()
        assertEquals(ids.drop(1), vm.hasta { true }.paradas.map { it.ejercicio.id })
        assertEquals(domingo.plusDays(1), vm.hasta { true }.semanas.last().first().fecha)
        vm.planificarManana()
        val lunes = vm.hasta { it.manana != null }.paradas.map { it.ejercicio.id }
        vm.quitar(listOf(lunes.last()))
        vm.hasta { it.paradas.size == lunes.size - 1 }
        // Cambiar lo de hoy después no toca lo de mañana, ni al revés.
        vm.volverAHoy()
        assertEquals(ids.drop(1), vm.hasta { it.manana == null }.paradas.map { it.ejercicio.id })
        vm.quitar(listOf(ids[1]))
        vm.hasta { it.paradas.size == ids.size - 2 }
        vm.planificarManana()
        assertEquals(lunes.dropLast(1), vm.hasta { it.manana != null }.paradas.map { it.ejercicio.id })
        vm.restaurar()
        val original = vm.hasta { it.paradas.size == lunes.size }
        assertEquals(lunes, original.paradas.map { it.ejercicio.id })
        assertNull("Volvió a la original", original.planificado())
        vm.volverAHoy()
        assertEquals(ids.drop(2), vm.hasta { it.manana == null }.paradas.map { it.ejercicio.id })
    }

    @Test
    fun `en el modo libre se arma manana y queda guardado`() = runBlocking {
        val plan = PlanElegido(Objetivo.PONERME_EN_FORMA, ModoPlan.LIBRE, 3, PlanElegido.INTERMEDIO)
        preferencias.plan.value = plan
        val editor = EditorRutina(repo, catalogo, preferencias, reloj)
        val dias = catalogo.catalogo().plan(ModoPlan.LIBRE, PlanElegido.INTERMEDIO).rutinas
        val elegidos = catalogo.catalogo().rutinas.first().ejercicios.take(2).map { it.ejercicioId }
        editor.cambiar(manana = true) { it + elegidos }
        assertEquals(elegidos.toSet(), preferencias.propias.value[dias[1]]?.toSet())
        assertTrue(crear().hasta { true }.paradas.isEmpty())

        // Hoy no fue: mañana toca lo que armó.
        reloj.hoy = reloj.hoy.plusDays(1)
        assertEquals(elegidos.toSet(), crear().hasta { true }.paradas.map { it.ejercicio.id }.toSet())
    }

    private suspend fun completar(orden: Int, descanso: Long? = null) {
        val enSesion = checkNotNull(repo.enCurso.first()).ejercicios[orden]
        val conPeso = checkNotNull(catalogo.catalogo().ejercicio(enSesion.ejercicioId)).usaPeso
        (1..enSesion.seriesObjetivo).forEach {
            reloj.avanzar(1_000)
            val peso = if (conPeso) Peso(2000, UnidadPeso.KG) else null
            repo.guardarSerie(enSesion.id, it, peso, 12, descanso?.plus(reloj.ahora()))
        }
    }

    private suspend fun entrenar() {
        repo.empezar(catalogo.catalogo().rutinas.first())
        val ejercicio = checkNotNull(repo.enCurso.first()).actual
        repo.guardarSerie(ejercicio.id, 1, Peso(2000, UnidadPeso.KG), 12, null)
        reloj.avanzar(60_000)
        repo.terminar()
    }

    private fun HoyEstado.planificado() = semanas.flatten().singleOrNull { it.planificado }?.fecha

    private fun crear() = HoyViewModel(repo, catalogo, preferencias, reloj, EditorRutina(repo, catalogo, preferencias, reloj), aviso)

    private suspend fun HoyViewModel.hasta(condicion: (HoyEstado) -> Boolean) =
        withTimeout(10_000) { estado.filterNotNull().first(condicion) }
}
