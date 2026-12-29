package com.step_gym.app.datos.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.step_gym.dominio.modelo.EstadoSesion
import com.step_gym.dominio.modelo.UnidadPeso
import kotlinx.coroutines.flow.Flow

/** Las operaciones con varios pasos van en una transacción: o se guarda todo, o nada. */
@Dao
interface SesionDao {
    @Transaction
    @Query("SELECT * FROM sesion WHERE estado = 'EN_CURSO' ORDER BY iniciada_en DESC LIMIT 1")
    fun observarEnCurso(): Flow<SesionCompleta?>

    @Query("SELECT id, rutina_id, fecha_local FROM sesion WHERE estado = 'TERMINADA' ORDER BY iniciada_en DESC")
    fun observarTerminadas(): Flow<List<SesionFecha>>

    @Query(
        """
        SELECT se.ejercicio_id, s.fecha_local, r.peso_centesimas, r.unidad,
               COALESCE(r.repeticiones, r.segundos, 0) AS valor
        FROM serie r
        JOIN sesion_ejercicio se ON se.id = r.sesion_ejercicio_id
        JOIN sesion s ON s.id = se.sesion_id
        WHERE s.estado = 'TERMINADA'
        ORDER BY s.iniciada_en, se.orden, r.numero
        """,
    )
    fun observarMarcas(): Flow<List<FilaMarca>>

    @Transaction
    @Query("SELECT * FROM sesion WHERE id = :id")
    suspend fun sesion(id: String): SesionCompleta?

    /** Registros terminados y con series de este ejercicio, del más reciente al más antiguo. */
    @Query(
        """
        SELECT se.id AS sesion_ejercicio_id, s.fecha_local, se.series_objetivo, se.valor_objetivo, se.esfuerzo
        FROM sesion_ejercicio se
        JOIN sesion s ON s.id = se.sesion_id
        WHERE se.ejercicio_id = :ejercicioId
          AND s.estado = 'TERMINADA'
          AND s.iniciada_en < :antesDe
          AND EXISTS (SELECT 1 FROM serie r WHERE r.sesion_ejercicio_id = se.id)
        ORDER BY s.iniciada_en DESC
        LIMIT :limite
        """,
    )
    suspend fun historial(ejercicioId: String, limite: Int, antesDe: Long): List<FilaHistorial>

    @Query("SELECT * FROM serie WHERE sesion_ejercicio_id = :sesionEjercicioId ORDER BY numero")
    suspend fun series(sesionEjercicioId: String): List<SerieEntity>

    @Query("SELECT id FROM sesion WHERE estado = 'EN_CURSO' LIMIT 1")
    suspend fun idEnCurso(): String?

    @Query(
        """
        SELECT COUNT(*) FROM serie r
        JOIN sesion_ejercicio se ON se.id = r.sesion_ejercicio_id
        WHERE se.sesion_id = :sesionId
        """,
    )
    suspend fun contarSeries(sesionId: String): Int

    @Query("SELECT COUNT(*) FROM sesion_ejercicio WHERE id = :id AND sesion_id = :sesionId")
    suspend fun contarEjercicio(id: String, sesionId: String): Int

    @Insert
    suspend fun insertarSesion(sesion: SesionEntity)

    @Insert
    suspend fun insertarEjercicios(ejercicios: List<SesionEjercicioEntity>)

    @Insert
    suspend fun insertarSerie(serie: SerieEntity)

    @Query(
        """
        UPDATE serie SET peso_centesimas = :peso, unidad = :unidad, repeticiones = :repeticiones, segundos = :segundos
        WHERE sesion_ejercicio_id = :sesionEjercicioId AND numero = :numero
        """,
    )
    suspend fun cambiarSerie(
        sesionEjercicioId: String,
        numero: Int,
        peso: Int?,
        unidad: UnidadPeso?,
        repeticiones: Int?,
        segundos: Int?,
    ): Int

    @Query(
        """
        UPDATE sesion_ejercicio SET esfuerzo = :esfuerzo
        WHERE id = :id AND sesion_id IN (SELECT id FROM sesion WHERE estado = 'EN_CURSO')
        """,
    )
    suspend fun cambiarEsfuerzo(id: String, esfuerzo: Int)

    /** No hace nada si quedaría fuera de 1 a [maximo] o por debajo de las series anotadas. */
    @Query(
        """
        UPDATE sesion_ejercicio SET series_objetivo = series_objetivo + :cambio
        WHERE id = :id
          AND sesion_id IN (SELECT id FROM sesion WHERE estado = 'EN_CURSO')
          AND series_objetivo + :cambio BETWEEN 1 AND :maximo
          AND series_objetivo + :cambio >= (SELECT COUNT(*) FROM serie r WHERE r.sesion_ejercicio_id = :id)
        """,
    )
    suspend fun moverSeries(id: String, cambio: Int, maximo: Int)

    /** Recuerda el ejercicio del plan. Al volver a él, deja de ser un reemplazo. */
    @Query(
        """
        UPDATE sesion_ejercicio
        SET reemplaza_a = NULLIF(COALESCE(reemplaza_a, ejercicio_id), :nuevoId),
            ejercicio_id = :nuevoId,
            valor_objetivo = :valorObjetivo
        WHERE id = :id
          AND sesion_id IN (SELECT id FROM sesion WHERE estado = 'EN_CURSO')
          AND NOT EXISTS (SELECT 1 FROM serie r WHERE r.sesion_ejercicio_id = :id)
        """,
    )
    suspend fun reemplazar(id: String, nuevoId: String, valorObjetivo: Int): Int

    @Query("SELECT id FROM sesion WHERE estado = 'TERMINADA' ORDER BY iniciada_en DESC LIMIT 1")
    suspend fun idUltimaTerminada(): String?

    @Query("UPDATE sesion SET estado = 'EN_CURSO', terminada_en = NULL WHERE id = :id")
    suspend fun ponerEnCurso(id: String)

    @Query("UPDATE sesion SET descanso_hasta = :hasta WHERE estado = 'EN_CURSO'")
    suspend fun cambiarDescanso(hasta: Long?)

    @Query("UPDATE sesion SET orden_actual = :orden WHERE estado = 'EN_CURSO'")
    suspend fun cambiarOrden(orden: Int)

    @Query("UPDATE sesion SET estado = :estado, terminada_en = :hora, descanso_hasta = NULL WHERE estado = 'EN_CURSO'")
    suspend fun cerrar(estado: EstadoSesion, hora: Long)

    /** Solo puede haber una sesión en curso: si ya existe, no crea otra. */
    @Transaction
    suspend fun empezar(sesion: SesionEntity, ejercicios: List<SesionEjercicioEntity>) {
        if (idEnCurso() != null) return
        insertarSesion(sesion)
        insertarEjercicios(ejercicios)
    }

    @Transaction
    suspend fun guardarSerie(serie: SerieEntity, descansoHasta: Long?) {
        val sesionId = checkNotNull(idEnCurso()) { "No hay un entrenamiento en curso" }
        check(contarEjercicio(serie.sesionEjercicioId, sesionId) == 1) { "El ejercicio no es de esta sesión" }
        insertarSerie(serie)
        cambiarDescanso(descansoHasta)
    }

    @Query("SELECT * FROM sesion_ejercicio WHERE sesion_id = :sesionId ORDER BY orden")
    suspend fun ejercicios(sesionId: String): List<SesionEjercicioEntity>

    @Query("SELECT orden_actual FROM sesion WHERE id = :id")
    suspend fun ordenActual(id: String): Int

    @Query("DELETE FROM sesion_ejercicio WHERE id = :id")
    suspend fun borrarEjercicio(id: String)

    /** El orden no se puede repetir ni un momento: primero todos pasan a negativo. */
    @Query("UPDATE sesion_ejercicio SET orden = -orden - 1 WHERE sesion_id = :sesionId")
    suspend fun apartar(sesionId: String)

    @Query("UPDATE sesion_ejercicio SET orden = :orden WHERE id = :id")
    suspend fun ordenar(id: String, orden: Int)

    @Query("UPDATE sesion SET rutina_id = :rutinaId WHERE id = :id")
    suspend fun cambiarRutina(id: String, rutinaId: String)

    /** Deja la sesión en curso con [nuevos]. Los que ya estaban conservan sus datos y los que tienen series no se quitan. */
    @Transaction
    suspend fun ajustar(rutinaId: String, nuevos: List<SesionEjercicioEntity>) {
        val sesionId = idEnCurso() ?: return
        val antes = ejercicios(sesionId)
        val hechas = antes.associate { it.id to series(it.id).size }
        val pedidos = nuevos.map { it.ejercicioId }
        val (quedan, sobran) = antes.partition { hechas[it.id] != 0 || it.ejercicioId in pedidos }
        val porEjercicio = quedan.associateBy { it.ejercicioId }
        val lista = quedan.filter { it.ejercicioId !in pedidos } + nuevos.map { porEjercicio[it.ejercicioId] ?: it }
        if (lista.isEmpty()) return
        sobran.forEach { borrarEjercicio(it.id) }
        apartar(sesionId)
        lista.forEachIndexed { orden, ejercicio ->
            if (ejercicio.id in hechas) {
                ordenar(ejercicio.id, orden)
            } else {
                insertarEjercicios(listOf(ejercicio.copy(sesionId = sesionId, orden = orden)))
            }
        }
        // Sigue en el mismo ejercicio; si se quitó o ya estaba completo, pasa al primero que falte.
        val actual = ordenActual(sesionId)
        val actualId = antes.find { it.orden == actual }?.id
        val falta = lista.map { (hechas[it.id] ?: 0) < it.seriesObjetivo }
        val mismo = lista.indexOfFirst { it.id == actualId }.takeIf { it >= 0 && falta[it] }
        // Si solo cambió el orden, toca el primero que falte, sin volver a los que ya había pasado.
        val soloOrden = sobran.isEmpty() && lista.size == antes.size
        val adelantado = lista.indices.firstOrNull { soloOrden && falta[it] && lista[it].orden >= actual }
        cambiarOrden(adelantado ?: mismo ?: falta.indexOf(true).takeIf { it >= 0 } ?: lista.lastIndex)
        cambiarRutina(sesionId, rutinaId)
    }

    @Transaction
    suspend fun terminar(hora: Long): String? {
        val id = idEnCurso() ?: return null
        if (contarSeries(id) == 0) return null
        cerrar(EstadoSesion.TERMINADA, hora)
        return id
    }

    @Transaction
    suspend fun reabrir(id: String): Boolean {
        if (idEnCurso() != null || idUltimaTerminada() != id) return false
        ponerEnCurso(id)
        return true
    }
}
