package com.step_gym.app.datos.db

import android.app.Application
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.step_gym.dominio.modelo.UnidadPeso
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Crea la base tal como la dejó una versión anterior y la abre con la app actual. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [36], application = Application::class)
class MigracionTest {
    private val app = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun `al actualizar desde la version 1 no se pierde ningun registro`() = runTest {
        crear(version = 1)
        val base = Room.databaseBuilder(app, StepGymDatabase::class.java, NOMBRE)
            .addMigrations(MIGRACION_3_4)
            .build()
        try {
            val fila = base.sesionDao().historial("prensa_piernas", 6, Long.MAX_VALUE).single()
            assertEquals("2026-12-25", fila.fechaLocal)
            assertEquals(2250, base.sesionDao().series(fila.sesionEjercicioId).single().pesoCentesimas)
            base.notaDao().guardar(NotaEntity("prensa_piernas", "Asiento en 4", 1))
            assertEquals("Asiento en 4", base.notaDao().observar().first().single().texto)
            base.medicionDao().guardar(MedicionEntity("m", "2026-12-25", 6240, UnidadPeso.KG, null, 1))
            assertEquals(6240, base.medicionDao().medicion("m")?.pesoCentesimas)
        } finally {
            base.close()
        }
    }

    @Test
    fun `al pasar a varias mediciones por dia se conservan las que habia`() = runTest {
        crear(version = 3) {
            execSQL("INSERT INTO medicion VALUES ('2026-12-20', NULL, NULL, 'a.jpg', 10)")
            execSQL("INSERT INTO medicion VALUES ('2026-12-27', 8750, 'KG', 'b.jpg', 20)")
        }
        val base = Room.databaseBuilder(app, StepGymDatabase::class.java, NOMBRE)
            .addMigrations(MIGRACION_3_4)
            .build()
        try {
            assertEquals(
                listOf(
                    MedicionEntity("2026-12-27", "2026-12-27", 8750, UnidadPeso.KG, "b.jpg", 20),
                    MedicionEntity("2026-12-20", "2026-12-20", null, null, "a.jpg", 10),
                ),
                base.medicionDao().observar().first(),
            )
            assertEquals(2250, base.sesionDao().series("e").single().pesoCentesimas)
        } finally {
            base.close()
        }
    }

    private fun crear(version: Int, llenar: SQLiteDatabase.() -> Unit = {}) {
        val archivo = app.getDatabasePath(NOMBRE).apply { parentFile?.mkdirs() }
        val esquema = JSONObject(File("schemas/${StepGymDatabase::class.java.name}/$version.json").readText())
            .getJSONObject("database")
        SQLiteDatabase.openOrCreateDatabase(archivo, null).use { db ->
            val tablas = esquema.getJSONArray("entities")
            for (i in 0 until tablas.length()) {
                val tabla = tablas.getJSONObject(i)
                val nombre = tabla.getString("tableName")
                db.execSQL(tabla.getString("createSql").replace(MARCA, nombre))
                val indices = tabla.optJSONArray("indices") ?: continue
                for (j in 0 until indices.length()) {
                    db.execSQL(indices.getJSONObject(j).getString("createSql").replace(MARCA, nombre))
                }
            }
            val preparar = esquema.getJSONArray("setupQueries")
            for (i in 0 until preparar.length()) db.execSQL(preparar.getString(i))
            db.execSQL("INSERT INTO sesion VALUES ('s', 'piernas_abdomen', 'TERMINADA', '2026-12-25', 1, 2, 0, NULL)")
            db.execSQL("INSERT INTO sesion_ejercicio VALUES ('e', 's', 'prensa_piernas', NULL, 0, 3, 12, NULL)")
            db.execSQL("INSERT INTO serie VALUES ('r', 'e', 1, 2250, 'KG', 12, NULL, 1)")
            db.llenar()
            db.version = version
        }
    }

    private companion object {
        const val NOMBRE = "migracion.db"
        const val MARCA = "\${TABLE_NAME}"
    }
}
