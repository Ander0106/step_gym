package com.step_gym.app.datos.db

import android.app.Application
import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.step_gym.dominio.modelo.EstadoSesion
import com.step_gym.dominio.modelo.UnidadPeso
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [36], application = Application::class)
class SesionDaoTest {
    private lateinit var base: StepGymDatabase
    private lateinit var dao: SesionDao

    @Before
    fun abrir() {
        base = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            StepGymDatabase::class.java,
        ).build()
        dao = base.sesionDao()
    }

    @After
    fun cerrar() = base.close()

    @Test
    fun `la ultima vez ignora sesiones canceladas, vacias y en curso`() = runTest {
        sesion("a", EstadoSesion.TERMINADA, 1_000)
        dao.guardarSerie("a", serie("a", 1, 4_000), null)
        sesion("b", EstadoSesion.CANCELADA, 2_000)
        dao.guardarSerie("b", serie("b", 1, 9_900), null)
        sesion("c", EstadoSesion.TERMINADA, 3_000)
        sesion("d", EstadoSesion.EN_CURSO, 4_000)
        dao.guardarSerie("d", serie("d", 1, 4_250), null)

        assertEquals(listOf(4_000), dao.seriesDeLaUltimaVez("prensa").map { it.pesoCentesimas })
        assertTrue(dao.seriesDeLaUltimaVez("curl").isEmpty())
    }

    @Test
    fun `una serie repetida se rechaza y no cambia el descanso`() = runTest {
        sesion("a", EstadoSesion.EN_CURSO, 1_000)
        dao.guardarSerie("a", serie("a", 1, 4_000), 90_000)

        val error = runCatching {
            dao.guardarSerie("a", serie("a", 1, 4_000).copy(id = "otra"), 180_000)
        }.exceptionOrNull()

        assertTrue("Se esperaba un rechazo, fue: $error", error is SQLiteConstraintException)
        assertEquals(1, dao.series("a-prensa").size)
        assertEquals(90_000L, dao.observarSesionEnCurso().first()?.descansoHasta)
    }

    private suspend fun sesion(id: String, estado: EstadoSesion, inicio: Long) = dao.crearSesion(
        SesionEntity(id, "piernas", estado, "2026-12-25", inicio),
        listOf(
            SesionEjercicioEntity(
                id = "$id-prensa",
                sesionId = id,
                ejercicioId = "prensa",
                orden = 0,
                seriesObjetivo = 3,
                valorObjetivo = 12,
            ),
        ),
    )

    private fun serie(sesionId: String, numero: Int, peso: Int) = SerieEntity(
        id = "$sesionId-$numero",
        sesionEjercicioId = "$sesionId-prensa",
        numero = numero,
        pesoCentesimas = peso,
        unidad = UnidadPeso.KG,
        repeticiones = 12,
        registradaEn = 1,
    )
}
