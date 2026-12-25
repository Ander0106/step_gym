package com.step_gym.app.datos.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface SesionDao {
    @Insert
    suspend fun insertarSesion(sesion: SesionEntity)

    @Insert
    suspend fun insertarEjercicios(ejercicios: List<SesionEjercicioEntity>)

    @Insert
    suspend fun insertarSerie(serie: SerieEntity)

    @Query("UPDATE sesion SET descanso_hasta = :hasta WHERE id = :sesionId")
    suspend fun cambiarDescanso(sesionId: String, hasta: Long?)

    @Query("SELECT * FROM sesion WHERE estado = 'EN_CURSO' ORDER BY iniciada_en DESC LIMIT 1")
    fun observarSesionEnCurso(): Flow<SesionEntity?>

    @Query("SELECT * FROM serie WHERE sesion_ejercicio_id = :sesionEjercicioId ORDER BY numero")
    suspend fun series(sesionEjercicioId: String): List<SerieEntity>

    /** Series de la última sesión terminada con este ejercicio. Vacío si nunca lo hizo. */
    @Query(
        """
        SELECT * FROM serie WHERE sesion_ejercicio_id = (
            SELECT se.id FROM sesion_ejercicio se
            JOIN sesion s ON s.id = se.sesion_id
            WHERE se.ejercicio_id = :ejercicioId
              AND s.estado = 'TERMINADA'
              AND EXISTS (SELECT 1 FROM serie r WHERE r.sesion_ejercicio_id = se.id)
            ORDER BY s.iniciada_en DESC
            LIMIT 1
        )
        ORDER BY numero
        """,
    )
    suspend fun seriesDeLaUltimaVez(ejercicioId: String): List<SerieEntity>

    @Transaction
    suspend fun crearSesion(sesion: SesionEntity, ejercicios: List<SesionEjercicioEntity>) {
        insertarSesion(sesion)
        insertarEjercicios(ejercicios)
    }

    /** La serie y el descanso se guardan juntos: o quedan los dos, o ninguno. */
    @Transaction
    suspend fun guardarSerie(sesionId: String, serie: SerieEntity, descansoHasta: Long?) {
        cambiarDescanso(sesionId, descansoHasta)
        insertarSerie(serie)
    }
}
