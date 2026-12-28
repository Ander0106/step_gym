package com.step_gym.app.pantallas.progreso

import android.app.Application
import android.net.Uri
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.lifecycle.SavedStateHandle
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.step_gym.app.AvisoFalso
import com.step_gym.app.PreferenciasFalsas
import com.step_gym.app.RecordatorioFalso
import com.step_gym.app.RelojFalso
import com.step_gym.app.core.privado.BloqueoFotos
import com.step_gym.app.datos.catalogo.CatalogoAssetsRepository
import com.step_gym.app.datos.db.StepGymDatabase
import com.step_gym.app.datos.fotos.AlmacenFotos
import com.step_gym.app.datos.repositorio.DatosPersonalesAndroid
import com.step_gym.app.datos.repositorio.MedicionRoomRepository
import com.step_gym.app.datos.repositorio.SesionRoomRepository
import com.step_gym.app.pantallas.datos.DatosViewModel
import com.step_gym.app.pantallas.datos.EstadoDatos
import com.step_gym.app.pantallas.medir.MedirViewModel
import com.step_gym.dominio.modelo.Peso
import com.step_gym.dominio.modelo.UnidadPeso
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
@Config(sdk = [36], application = Application::class)
class ProgresoViewModelTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val reloj = RelojFalso()
    private val preferencias = PreferenciasFalsas()
    private val bloqueo = BloqueoFotos()
    private val catalogo = CatalogoAssetsRepository(app)
    private val fotos = AlmacenFotos(app)
    private lateinit var base: StepGymDatabase
    private lateinit var mediciones: MedicionRoomRepository

    @Before
    fun abrir() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        base = Room.inMemoryDatabaseBuilder(app, StepGymDatabase::class.java).build()
        mediciones = MedicionRoomRepository(base.medicionDao(), fotos, reloj)
    }

    @After
    fun cerrar() {
        base.close()
        Dispatchers.resetMain()
    }

    @Test
    fun `con bloqueo no entrega ninguna foto hasta confirmar`() = runBlocking {
        mediciones.guardar(Peso(6240, UnidadPeso.KG), byteArrayOf(1))
        preferencias.cambiarBloqueo(true)
        val sesiones = SesionRoomRepository(base.sesionDao(), catalogo, reloj)
        val vm = ProgresoViewModel(sesiones, mediciones, catalogo, preferencias, bloqueo, reloj)
        val cerrado = vm.estado.hasta { it.fotosBloqueadas }
        assertTrue(cerrado.fotos.isEmpty())
        assertEquals("El peso no se bloquea", 1, cerrado.pesos.size)
        assertEquals("El peso no lleva la ruta de la foto", null, cerrado.pesos.single().foto)
        assertEquals(28, cerrado.dias.size)

        vm.abrirFotos()
        assertEquals(1, vm.estado.hasta { !it.fotosBloqueadas }.fotos.size)
        assertTrue(vm.estado.hasta { it.sePuedenOcultar }.fotos.isNotEmpty())
        vm.ocultarFotos()
        assertTrue(vm.estado.hasta { it.fotosBloqueadas }.fotos.isEmpty())
        vm.abrirFotos()
        vm.estado.hasta { !it.fotosBloqueadas }
        // Es lo que hace MainActivity al salir de la app.
        bloqueo.cerrar()
        assertTrue(vm.estado.hasta { it.fotosBloqueadas }.fotos.isEmpty())
    }

    @Test
    fun `los botones parten del ultimo peso y una foto sola no lo copia a hoy`() = runBlocking {
        mediciones.guardar(Peso(6240, UnidadPeso.KG), null)
        reloj.hoy = reloj.hoy.plusDays(7)
        val vm = MedirViewModel(mediciones, preferencias, reloj, SavedStateHandle())
        val lector = launch(Dispatchers.Unconfined) { vm.estado.collect {} }
        assertEquals("", vm.estado.hasta { it.anterior != null }.peso)
        vm.ponerFoto(byteArrayOf(1))
        var listo = false
        vm.guardar { listo = true }
        withTimeout(10_000) { mediciones.mediciones.first { it.size == 2 } }
        assertEquals(null, mediciones.mediciones.first().first().peso)

        vm.mover(1)
        assertEquals("62,5", vm.estado.hasta { it.peso.isNotEmpty() }.peso)
        withTimeout(10_000) { while (!listo) kotlinx.coroutines.delay(10) }
        lector.cancel()
    }

    @Test
    fun `exportar avisa si termino o si fallo`() = runBlocking {
        val almacen = PreferenceDataStoreFactory.create { File(app.filesDir, "exportar.preferences_pb") }
        val datos = DatosPersonalesAndroid(base, fotos, almacen, catalogo, AvisoFalso(), RecordatorioFalso(), reloj)
        val vm = DatosViewModel(datos, preferencias, bloqueo, reloj, app)
        assertEquals("step_gym_2026-12-25.zip", vm.nombreArchivo())
        val destino = File(app.cacheDir, "copia.zip")
        vm.exportar(Uri.fromFile(destino), conFotos = false)
        withTimeout(10_000) { vm.estado.first { it == EstadoDatos.EXPORTADO } }
        assertTrue(destino.length() > 0)

        val imposible = File(app.cacheDir, "no/existe/copia.zip")
        vm.exportar(Uri.fromFile(imposible), conFotos = false)
        withTimeout(10_000) { vm.estado.first { it == EstadoDatos.ERROR_EXPORTAR } }
        assertFalse(imposible.exists())
    }

    private suspend fun <T : Any> Flow<T?>.hasta(condicion: (T) -> Boolean): T =
        withTimeout(10_000) { filterNotNull().first(condicion) }
}
