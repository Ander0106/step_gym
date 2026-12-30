package com.step_gym.app.pantallas.entrenamiento

import android.app.Application
import androidx.lifecycle.SavedStateHandle
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.step_gym.app.AvisoFalso
import com.step_gym.app.PreferenciasFalsas
import com.step_gym.app.RelojFalso
import com.step_gym.app.datos.catalogo.CatalogoAssetsRepository
import com.step_gym.app.datos.db.StepGymDatabase
import com.step_gym.app.datos.repositorio.NotaRoomRepository
import com.step_gym.app.datos.repositorio.SesionRoomRepository
import com.step_gym.app.pantallas.entrenamiento.EntrenamientoEstado.Entrenando
import com.step_gym.dominio.modelo.Esfuerzo
import com.step_gym.dominio.modelo.Peso
import com.step_gym.dominio.modelo.UnidadPeso
import com.step_gym.dominio.reglas.Descanso
import com.step_gym.dominio.reglas.Motivo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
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
class EntrenamientoViewModelTest {
    private lateinit var base: StepGymDatabase
    private lateinit var repo: SesionRoomRepository
    private lateinit var catalogo: CatalogoAssetsRepository
    private val reloj = RelojFalso()
    private val aviso = AvisoFalso()
    private val preferencias = PreferenciasFalsas()
    private val alcance = CoroutineScope(Dispatchers.Unconfined)

    @Before
    fun abrir() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        val app = ApplicationProvider.getApplicationContext<Application>()
        base = Room.inMemoryDatabaseBuilder(app, StepGymDatabase::class.java).build()
        catalogo = CatalogoAssetsRepository(app)
        repo = SesionRoomRepository(base.sesionDao(), catalogo, reloj)
        runBlocking { repo.empezar(catalogo.catalogo().rutinas.first()) }
    }

    @After
    fun cerrar() {
        alcance.cancel()
        base.close()
        Dispatchers.resetMain()
    }

    @Test
    fun `dos toques seguidos guardan una sola serie`() = runBlocking {
        val vm = crear()
        vm.hasta { it.numeroSerie == 1 }
        vm.guardarSerie()
        vm.guardarSerie()
        vm.hasta { it.numeroSerie == 2 }
        reloj.avanzar(200)
        vm.guardarSerie()
        assertEquals(1, repo.enCurso.first()?.totalSeries)

        reloj.avanzar(1_000)
        vm.guardarSerie()
        vm.hasta { it.numeroSerie == 3 }
        assertEquals(2, repo.enCurso.first()?.totalSeries)
    }

    @Test
    fun `los botones suman el paso del ejercicio y no bajan de cero`() = runBlocking {
        val vm = crear()
        assertEquals("20", vm.hasta { true }.peso)
        vm.moverPeso(1)
        assertEquals("22,5", vm.hasta { it.peso != "20" }.peso)
        vm.escribirPeso("1.5")
        vm.moverPeso(-1)
        assertEquals("0", vm.hasta { it.peso == "0" }.peso)
        vm.guardarSerie()
        assertEquals(0, vm.hasta { it.numeroSerie == 2 }.series.single().peso?.centesimas)
    }

    @Test
    fun `las series se suben y se bajan, pero no por debajo de las anotadas`() = runBlocking {
        val vm = crear()
        assertEquals(3, vm.hasta { true }.seriesObjetivo)
        vm.escribirPeso("30")
        vm.moverSeries(1)
        // Lo escrito no se pierde.
        assertEquals("30", vm.hasta { it.seriesObjetivo == 4 }.peso)
        repeat(3) { vm.moverSeries(-1) }
        assertEquals(1..10, vm.hasta { it.seriesObjetivo == 1 }.seriesPosibles)
        vm.moverSeries(-1)

        vm.guardarSerie()
        assertEquals(1, vm.hasta { it.completo }.seriesObjetivo)
        vm.moverSeries(-1)
        // Ya completo, se puede pedir una más.
        vm.moverSeries(1)
        assertEquals(2, vm.hasta { !it.completo }.numeroSerie)
        assertEquals(1, repo.enCurso.first()?.totalSeries)
    }

    @Test
    fun `un numero invalido no se guarda`() = runBlocking {
        val vm = crear()
        vm.hasta { true }
        vm.escribirPeso("abc")
        vm.guardarSerie()
        vm.hasta { it.error == ErrorSerie.PESO }
        vm.escribirPeso("20")
        vm.escribirValor("0")
        vm.guardarSerie()
        vm.hasta { it.error == ErrorSerie.VALOR }
        assertEquals(0, repo.enCurso.first()?.totalSeries)
    }

    @Test
    fun `usa el descanso elegido y todavia se puede alargar`() = runBlocking {
        preferencias.descanso.value = Descanso.OPCIONES.last()
        val vm = crear()
        vm.hasta { true }
        vm.guardarSerie()
        assertEquals(150, withTimeout(5_000) { vm.descanso.first { it > 0 } })
        vm.alargarDescanso()
        assertEquals(165, withTimeout(5_000) { vm.descanso.first { it > 150 } })
    }

    @Test
    fun `el descanso sigue bien si cambia la hora del telefono`() = runBlocking {
        val vm = crear()
        vm.hasta { true }
        vm.guardarSerie()
        vm.hasta { it.numeroSerie == 2 }
        assertEquals(90, withTimeout(5_000) { vm.descanso.first { it > 0 } })
        assertEquals(reloj.ahora() + 90_000, aviso.hasta)

        reloj.ahora += 3_600_000
        vm.alargarDescanso()
        assertEquals(105, withTimeout(5_000) { vm.descanso.first { it > 90 } })
        assertEquals(reloj.ahora() + 105_000, aviso.hasta)

        vm.saltarDescanso()
        withTimeout(5_000) { vm.descanso.first { it == 0 } }
        assertNull(aviso.hasta)
    }

    @Test
    fun `si Android cierra la app conserva lo escrito y el descanso`() = runBlocking {
        val guardado = SavedStateHandle()
        val antes = crear(guardado)
        antes.hasta { true }
        antes.guardarSerie()
        antes.hasta { it.numeroSerie == 2 }
        antes.escribirPeso("33")
        antes.hasta { it.peso == "33" }

        val hasta = aviso.hasta
        aviso.hasta = null
        reloj.avanzar(30_000)
        val despues = crear(guardado)
        val estado = despues.hasta { true }
        assertEquals("33", estado.peso)
        assertEquals(2, estado.numeroSerie)
        assertEquals(60, withTimeout(5_000) { despues.descanso.first { it > 0 } })
        assertEquals(hasta, aviso.hasta)
    }

    @Test
    fun `al completar un ejercicio no queda descanso, aunque falten otros`() = runBlocking {
        val vm = crear()
        vm.hasta { true }
        repeat(3) {
            vm.guardarSerie()
            vm.hasta { estado -> estado.series.size == it + 1 }
            if (it < 2) assertEquals(reloj.ahora() + 90_000, aviso.hasta)
            reloj.avanzar(1_000)
        }
        withTimeout(5_000) { vm.descanso.first { it == 0 } }
        assertNull(aviso.hasta)
        assertNull(repo.enCurso.first()?.descansoHasta)

        // Una más es del mismo ejercicio: descansa. Si se arrepiente y la quita, ya no.
        vm.moverSeries(1)
        vm.hasta { !it.completo }
        withTimeout(5_000) { vm.descanso.first { it == 90 } }
        vm.moverSeries(-1)
        vm.hasta { it.completo }
        withTimeout(5_000) { vm.descanso.first { it == 0 } }
        assertNull(aviso.hasta)
    }

    @Test
    fun `la ultima serie de todas no inicia descanso y termina`() = runBlocking {
        val sesion = checkNotNull(repo.enCurso.first())
        val porHacer = sesion.ejercicios.flatMap { e -> (1..e.seriesObjetivo).map { e to it } }.dropLast(1)
        porHacer.forEach { (e, numero) ->
            val conPeso = checkNotNull(catalogo.catalogo().ejercicio(e.ejercicioId)).usaPeso
            val peso = if (conPeso) Peso(1000, UnidadPeso.KG) else null
            repo.guardarSerie(e.id, numero, peso, 12, null)
        }
        repo.irA(sesion.ejercicios.lastIndex)
        val vm = crear()
        vm.hasta { it.numeroSerie == 3 }
        vm.guardarSerie()
        vm.hasta { it.completo }
        assertEquals(EntrenamientoEvento.EjercicioListo(puedeOtra = true), withTimeout(5_000) { vm.eventos.first() })
        assertNull(aviso.hasta)
        assertNull(repo.enCurso.first()?.pendiente)

        // Si quiere una más, se suma y ahora sí descansa.
        vm.otraSerie()
        assertEquals(4, vm.hasta { !it.completo }.numeroSerie)
        withTimeout(5_000) { vm.descanso.first { it == 90 } }
        assertEquals(reloj.ahora() + 90_000, aviso.hasta)
        reloj.avanzar(1_000)
        vm.guardarSerie()
        vm.hasta { it.completo }
        assertEquals(EntrenamientoEvento.EjercicioListo(puedeOtra = true), withTimeout(5_000) { vm.eventos.first() })
        assertNull(aviso.hasta)
        reloj.avanzar(1_000)
        vm.terminar()
        assertEquals(EntrenamientoEvento.Terminado(sesion.id), withTimeout(5_000) { vm.eventos.first() })
    }

    @Test
    fun `corregir no pierde lo escrito para la serie siguiente`() = runBlocking {
        val vm = crear()
        vm.hasta { true }
        vm.escribirPeso("200")
        vm.guardarSerie()
        vm.hasta { it.numeroSerie == 2 }
        vm.escribirPeso("25")
        vm.hasta { it.peso == "25" }
        val descanso = aviso.hasta
        reloj.avanzar(1_000)

        vm.corregir(1)
        assertEquals("200", vm.hasta { it.corrigiendo == 1 }.peso)
        vm.escribirPeso("")
        vm.guardarSerie()
        vm.hasta { it.error == ErrorSerie.PESO && it.corrigiendo == 1 }
        vm.escribirPeso("20")
        vm.guardarSerie()

        val estado = vm.hasta { it.corrigiendo == null && it.series.single().peso?.centesimas == 2000 }
        assertEquals("25", estado.peso)
        assertEquals(2, estado.numeroSerie)
        assertEquals(descanso, aviso.hasta)
    }

    @Test
    fun `dos sesiones completas sugieren subir y el limite lo evita`() = runBlocking {
        completarPrensa(Esfuerzo.CON_MARGEN)
        completarPrensa(Esfuerzo.CON_MARGEN)
        repo.empezar(catalogo.catalogo().rutinas.first())
        val vm = crear()
        val estado = vm.hasta { true }
        assertEquals(Motivo.SUBIR, estado.sugerencia.motivo)
        assertEquals("42,5", estado.peso)
        repo.cancelar()

        reloj.avanzar(1_000)
        repo.empezar(catalogo.catalogo().rutinas.first())
        completarPrensa(Esfuerzo.LIMITE)
        repo.empezar(catalogo.catalogo().rutinas.first())
        val otra = crear().hasta { true }
        assertEquals(Motivo.CONSOLIDAR, otra.sugerencia.motivo)
        assertEquals("40", otra.peso)
    }

    @Test
    fun `al volver tras una pausa aparece escrito menos peso`() = runBlocking {
        completarPrensa(Esfuerzo.CON_MARGEN)
        reloj.hoy = reloj.hoy.plusDays(30)
        repo.empezar(catalogo.catalogo().rutinas.first())
        val estado = crear().hasta { true }
        assertEquals(Motivo.VOLVER, estado.sugerencia.motivo)
        assertEquals("30", estado.peso)
    }

    @Test
    fun `en libras muestra, suma y guarda libras`() = runBlocking {
        preferencias.unidad.value = UnidadPeso.LB
        val vm = crear()
        assertEquals("44", vm.hasta { true }.peso)
        vm.moverPeso(1)
        assertEquals("49", vm.hasta { it.peso != "44" }.peso)
        vm.guardarSerie()
        assertEquals(Peso(4900, UnidadPeso.LB), vm.hasta { it.numeroSerie == 2 }.series.single().peso)
    }

    @Test
    fun `maquina ocupada cambia el ejercicio y deja volver`() = runBlocking {
        val vm = crear()
        assertEquals(listOf("sentadilla_mancuerna", "sentadilla_banco"), vm.hasta { true }.opciones.map { it.id })
        vm.reemplazar("sentadilla_mancuerna")
        val cambiado = vm.hasta { it.ejercicio.id == "sentadilla_mancuerna" }
        assertEquals("6", cambiado.peso)
        assertEquals(listOf("prensa_piernas"), cambiado.opciones.map { it.id })
        vm.guardarSerie()
        assertEquals(0, vm.hasta { it.numeroSerie == 2 }.opciones.size)
    }

    @Test
    fun `la nota queda con su ejercicio`() = runBlocking {
        val vm = crear()
        vm.hasta { true }
        vm.guardarNota("Asiento en 4")
        vm.hasta { it.nota == "Asiento en 4" }
        reloj.avanzar(1_000)
        vm.mover(1)
        assertNull(vm.hasta { it.posicion == 2 }.nota)
    }

    private suspend fun completarPrensa(esfuerzo: Esfuerzo) {
        reloj.avanzar(1_000)
        repo.empezar(catalogo.catalogo().rutinas.first())
        val id = checkNotNull(repo.enCurso.first()).actual.id
        (1..3).forEach { repo.guardarSerie(id, it, Peso(4000, UnidadPeso.KG), 12, null) }
        repo.marcarEsfuerzo(id, esfuerzo)
        repo.terminar()
    }

    private fun crear(guardado: SavedStateHandle = SavedStateHandle()): EntrenamientoViewModel {
        val vm = EntrenamientoViewModel(
            repo, catalogo, NotaRoomRepository(base.notaDao(), reloj), preferencias, aviso, reloj, guardado,
        )
        alcance.launch { vm.estado.collect {} }
        return vm
    }

    private suspend fun EntrenamientoViewModel.hasta(cumple: (Entrenando) -> Boolean): Entrenando =
        withTimeout(5_000) { estado.first { it is Entrenando && cumple(it) } as Entrenando }
}
