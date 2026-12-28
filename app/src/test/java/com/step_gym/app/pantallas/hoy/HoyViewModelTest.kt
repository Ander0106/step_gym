package com.step_gym.app.pantallas.hoy

import android.app.Application
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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

    private suspend fun entrenar() {
        repo.empezar(catalogo.catalogo().rutinas.first())
        val ejercicio = checkNotNull(repo.enCurso.first()).actual
        repo.guardarSerie(ejercicio.id, 1, Peso(2000, UnidadPeso.KG), 12, null)
        reloj.avanzar(60_000)
        repo.terminar()
    }

    private fun crear() = HoyViewModel(repo, catalogo, preferencias, reloj, EditorRutina(repo, catalogo, preferencias))

    private suspend fun HoyViewModel.hasta(condicion: (HoyEstado) -> Boolean) =
        withTimeout(10_000) { estado.filterNotNull().first(condicion) }
}
