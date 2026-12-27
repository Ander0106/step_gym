package com.step_gym.app.datos.repositorio

import android.database.Cursor
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.room.withTransaction
import com.step_gym.app.datos.db.StepGymDatabase
import com.step_gym.app.datos.fotos.AlmacenFotos
import com.step_gym.dominio.contrato.AvisoDescanso
import com.step_gym.dominio.contrato.AvisoRecordatorio
import com.step_gym.dominio.contrato.CatalogoRepository
import com.step_gym.dominio.contrato.DatosPersonales
import com.step_gym.dominio.contrato.Reloj
import com.step_gym.dominio.modelo.Recordatorio
import com.step_gym.dominio.modelo.Peso
import com.step_gym.dominio.modelo.UnidadPeso
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

private typealias Fila = Map<String, Any?>

private val LEGIBLE = Json { prettyPrint = true }

class DatosPersonalesAndroid @Inject constructor(
    private val base: StepGymDatabase,
    private val fotos: AlmacenFotos,
    private val almacen: DataStore<Preferences>,
    private val catalogo: CatalogoRepository,
    private val aviso: AvisoDescanso,
    private val recordatorio: AvisoRecordatorio,
    private val reloj: Reloj,
) : DatosPersonales {

    override suspend fun exportar(salida: OutputStream, conFotos: Boolean) = withContext(Dispatchers.IO) {
        ZipOutputStream(salida.buffered()).use { zip ->
            val preferencias = almacen.data.first().asMap().entries.associate { (clave, valor) -> clave.name to valor }
            // Las tablas se leen de la propia base: una tabla nueva se exporta sin tener que acordarse.
            val (tablas, series) = base.withTransaction {
                leer(TABLAS).map { it.getValue("name").toString() }.associateWith { leer("SELECT * FROM `$it`") } to
                    leer(SERIES)
            }
            val mediciones = tablas.getValue("medicion")
            zip.texto("datos.json", json(preferencias, tablas))
            zip.texto("entrenamientos.csv", entrenamientos(series))
            zip.texto("mediciones.csv", mediciones(mediciones, conFotos))
            if (conFotos) {
                mediciones.mapNotNull { it["foto"]?.toString() }.forEach { nombre ->
                    val archivo = fotos.archivo(nombre) ?: return@forEach
                    zip.putNextEntry(ZipEntry("fotos/$nombre"))
                    archivo.inputStream().use { it.copyTo(zip) }
                    zip.closeEntry()
                }
            }
        }
    }

    override suspend fun borrarTodo() = withContext(Dispatchers.IO) {
        aviso.cancelar()
        recordatorio.programar(Recordatorio())
        fotos.borrarTodo()
        base.clearAllTables()
        almacen.edit { it.clear() }
        Unit
    }

    private fun leer(sql: String): List<Fila> = base.openHelper.writableDatabase.query(sql).use { cursor ->
        buildList {
            while (cursor.moveToNext()) {
                add(
                    cursor.columnNames.withIndex().associate { (i, columna) ->
                        columna to when (cursor.getType(i)) {
                            Cursor.FIELD_TYPE_NULL -> null
                            Cursor.FIELD_TYPE_INTEGER -> cursor.getLong(i)
                            else -> cursor.getString(i)
                        }
                    },
                )
            }
        }
    }

    private fun json(preferencias: Fila, tablas: Map<String, List<Fila>>): String {
        val todo = JsonObject(
            mapOf(
                "app" to JsonPrimitive("Step_Gym"),
                "formato" to JsonPrimitive(1),
                "exportado" to JsonPrimitive(reloj.hoy().toString()),
                "preferencias" to preferencias.aJson(),
                "tablas" to JsonObject(tablas.mapValues { (_, filas) -> JsonArray(filas.map { it.aJson() }) }),
            ),
        )
        return LEGIBLE.encodeToString(JsonElement.serializer(), todo)
    }

    private suspend fun entrenamientos(series: List<Fila>): String {
        val catalogo = catalogo.catalogo()
        return csv(
            listOf("fecha", "estado", "rutina", "ejercicio", "serie", "peso", "unidad", "repeticiones", "segundos"),
            series.map {
                val rutina = it["rutina_id"].toString()
                val ejercicio = it["ejercicio_id"].toString()
                listOf(
                    it["fecha_local"],
                    it["estado"],
                    catalogo.rutina(rutina)?.nombre ?: rutina,
                    catalogo.ejercicio(ejercicio)?.nombre ?: ejercicio,
                    it["numero"],
                    it.peso(),
                    it["unidad"],
                    it["repeticiones"],
                    it["segundos"],
                )
            },
        )
    }

    private fun mediciones(filas: List<Fila>, conFotos: Boolean) = csv(
        listOf("fecha", "peso", "unidad", "foto"),
        filas.map { listOf(it["fecha_local"], it.peso(), it["unidad"], it["foto"].takeIf { conFotos }) },
    )

    private companion object {
        const val TABLAS = "SELECT name FROM sqlite_master WHERE type = 'table' AND name NOT LIKE 'sqlite%' " +
            "AND name NOT LIKE 'android%' AND name NOT LIKE 'room%' ORDER BY name"
        const val SERIES = "SELECT s.fecha_local, s.estado, s.rutina_id, se.ejercicio_id, r.* FROM serie r " +
            "JOIN sesion_ejercicio se ON se.id = r.sesion_ejercicio_id JOIN sesion s ON s.id = se.sesion_id " +
            "ORDER BY s.iniciada_en, se.orden, r.numero"
    }
}

private fun Fila.peso(): String? {
    val centesimas = this["peso_centesimas"] as? Long ?: return null
    return Peso(centesimas.toInt(), UnidadPeso.desde(this["unidad"]?.toString())).texto()
}

private fun Fila.aJson() = JsonObject(
    mapValues { (_, valor) ->
        when (valor) {
            null -> JsonNull
            is Number -> JsonPrimitive(valor)
            is Boolean -> JsonPrimitive(valor)
            else -> JsonPrimitive(valor.toString())
        }
    },
)

/** Con punto y coma y marca UTF-8: así lo abre bien una hoja de cálculo en español. */
private fun csv(titulos: List<String>, filas: List<List<Any?>>): String =
    (listOf(titulos) + filas).joinToString("\r\n", prefix = "\uFEFF") { fila ->
        fila.joinToString(";") { valor ->
            val texto = valor?.toString().orEmpty()
            if (texto.any { it in ";\"\r\n" }) "\"" + texto.replace("\"", "\"\"") + "\"" else texto
        }
    }

private fun ZipOutputStream.texto(nombre: String, contenido: String) {
    putNextEntry(ZipEntry(nombre))
    write(contenido.toByteArray())
    closeEntry()
}
