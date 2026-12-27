package com.step_gym.app.datos.fotos

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.IOException
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Fotos en la carpeta privada de la app: ni la galería ni otras apps pueden verlas.
 * También están fuera de la copia automática de Android (res/xml).
 */
@Singleton
class AlmacenFotos @Inject constructor(@ApplicationContext context: Context) {
    private val carpeta = File(context.filesDir, "fotos")

    /** Devuelve el nombre del archivo. Cada foto lleva uno nuevo: nunca se pisa la anterior. */
    fun guardar(fecha: String, jpeg: ByteArray): String {
        if (!carpeta.isDirectory && !carpeta.mkdirs()) throw IOException("No se pudo crear la carpeta de fotos")
        val nombre = "${fecha}_${UUID.randomUUID()}.jpg"
        val archivo = File(carpeta, nombre)
        try {
            archivo.writeBytes(jpeg)
        } catch (e: IOException) {
            archivo.delete()
            throw e
        }
        return nombre
    }

    /** Null si el archivo no está, por ejemplo tras restaurar una copia sin fotos. */
    fun archivo(nombre: String): File? = File(carpeta, nombre).takeIf { it.isFile }

    /** Borra los archivos que ya no usa ninguna medición. */
    fun dejarSolo(usadas: Collection<String>) {
        carpeta.listFiles().orEmpty().filter { it.name !in usadas }.forEach { it.delete() }
    }

    fun borrarTodo() {
        if (!carpeta.deleteRecursively()) throw IOException("No se pudieron borrar todas las fotos")
    }
}
