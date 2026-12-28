package com.step_gym.app.datos.repositorio

import android.app.Application
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.step_gym.app.AvisoFalso
import com.step_gym.app.RecordatorioFalso
import com.step_gym.app.RelojFalso
import com.step_gym.app.datos.catalogo.CatalogoAssetsRepository
import com.step_gym.app.datos.db.StepGymDatabase
import com.step_gym.app.datos.fotos.AlmacenFotos
import com.step_gym.app.datos.preferencias.PreferenciasDataStoreRepository
import com.step_gym.dominio.modelo.ColorApp
import com.step_gym.dominio.modelo.Peso
import com.step_gym.dominio.modelo.UnidadPeso
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipInputStream
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [36], application = Application::class)
class DatosPersonalesTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val carpeta = File(app.filesDir, "fotos")
    private val reloj = RelojFalso()
    private val aviso = AvisoFalso()
    private val almacen = PreferenceDataStoreFactory.create { File(app.filesDir, "prueba.preferences_pb") }
    private val preferencias = PreferenciasDataStoreRepository(almacen)
    private val catalogo = CatalogoAssetsRepository(app)
    private val fotos = AlmacenFotos(app)
    private lateinit var base: StepGymDatabase
    private lateinit var sesiones: SesionRoomRepository
    private lateinit var mediciones: MedicionRoomRepository
    private lateinit var datos: DatosPersonalesAndroid

    @Before
    fun abrir() {
        base = Room.inMemoryDatabaseBuilder(app, StepGymDatabase::class.java).build()
        sesiones = SesionRoomRepository(base.sesionDao(), catalogo, reloj)
        mediciones = MedicionRoomRepository(base.medicionDao(), fotos, reloj)
        datos = DatosPersonalesAndroid(base, fotos, almacen, catalogo, aviso, RecordatorioFalso(), reloj)
    }

    @After
    fun cerrar() = base.close()

    @Test
    fun `cada registro del mismo dia se guarda aparte y no deja archivos sueltos`() = runBlocking {
        repeat(4) { i ->
            mediciones.guardar(Peso(6200 + i * 10, UnidadPeso.KG), byteArrayOf(i.toByte()))
            reloj.avanzar(60_000)
        }
        // De la más reciente a la más antigua, cada una con su peso y su foto.
        val todas = mediciones.mediciones.first()
        assertEquals(listOf(6230, 6220, 6210, 6200), todas.map { it.peso?.centesimas })
        assertEquals(listOf(3, 2, 1, 0), todas.map { File(checkNotNull(it.foto)).readBytes().single().toInt() })

        // Borrar en una no toca las demás.
        val elegida = todas[1].id
        mediciones.borrarFoto(elegida)
        assertEquals(3, carpeta.listFiles()!!.size)
        assertNull(mediciones.mediciones.first()[1].foto)
        mediciones.borrarPeso(elegida)
        assertEquals(todas - todas[1], mediciones.mediciones.first())
    }

    @Test
    fun `exporta todos los registros y las fotos solo si se piden`() = runBlocking {
        llenar()
        val zip = exportar(conFotos = true)
        val json = Json.parseToJsonElement(zip.getValue("datos.json").decodeToString()).jsonObject
        val tablas = json.getValue("tablas").jsonObject
        // Si se agrega una tabla y no sale aquí, la exportación está incompleta.
        val esperadas = mapOf("sesion" to 1, "sesion_ejercicio" to 6, "serie" to 1, "nota_ejercicio" to 1, "medicion" to 1)
        assertEquals(esperadas, tablas.mapValues { it.value.jsonArray.size })
        assertEquals("2250", tablas["serie"]!!.jsonArray[0].jsonObject["peso_centesimas"]!!.jsonPrimitive.content)
        assertEquals("AZUL", json["preferencias"]!!.jsonObject["color"]!!.jsonPrimitive.content)
        val entrenamientos = zip.getValue("entrenamientos.csv").decodeToString().lines()
        assertEquals("2026-12-25;TERMINADA;Piernas y abdomen;Prensa de piernas;1;22,5;KG;12;", entrenamientos[1].trim())
        val foto = zip.keys.single { it.startsWith("fotos/") }
        assertArrayEquals(byteArrayOf(7, 8), zip[foto])
        assertEquals(
            "2026-12-25;62,4;KG;" + foto.removePrefix("fotos/"),
            zip.getValue("mediciones.csv").decodeToString().lines()[1].trim(),
        )

        assertEquals(setOf("datos.json", "entrenamientos.csv", "mediciones.csv"), exportar(conFotos = false).keys)
    }

    @Test
    fun `borrar todo no deja registros, fotos ni preferencias`() = runBlocking {
        llenar()
        aviso.programar(99)
        datos.borrarTodo()
        val json = Json.parseToJsonElement(exportar(true).getValue("datos.json").decodeToString()).jsonObject
        assertTrue(json.getValue("tablas").jsonObject.values.all { it.jsonArray.isEmpty() })
        assertTrue(json.getValue("preferencias").jsonObject.isEmpty())
        assertTrue(carpeta.listFiles().isNullOrEmpty())
        assertNull(aviso.hasta)
        assertTrue("Las fotos vienen protegidas", preferencias.bloquearFotos.first())
        // Y se puede volver a usar.
        mediciones.guardar(null, byteArrayOf(1))
        assertEquals(1, carpeta.listFiles()!!.size)
    }

    private suspend fun llenar() {
        preferencias.cambiarColor(ColorApp.AZUL)
        sesiones.empezar(catalogo.catalogo().rutinas.first())
        sesiones.guardarSerie(sesiones.enCurso.first()!!.actual.id, 1, Peso(2250, UnidadPeso.KG), 12, null)
        sesiones.terminar()
        NotaRoomRepository(base.notaDao(), reloj).guardar("prensa_piernas", "Asiento en 4")
        mediciones.guardar(Peso(6240, UnidadPeso.KG), byteArrayOf(7, 8))
    }

    private suspend fun exportar(conFotos: Boolean): Map<String, ByteArray> {
        val salida = ByteArrayOutputStream()
        datos.exportar(salida, conFotos)
        return ZipInputStream(ByteArrayInputStream(salida.toByteArray())).use { zip ->
            generateSequence { zip.nextEntry }.associate { it.name to zip.readBytes() }
        }
    }
}
