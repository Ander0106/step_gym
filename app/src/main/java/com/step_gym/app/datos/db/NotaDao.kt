package com.step_gym.app.datos.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface NotaDao {
    @Query("SELECT * FROM nota_ejercicio")
    fun observar(): Flow<List<NotaEntity>>

    @Upsert
    suspend fun guardar(nota: NotaEntity)

    @Query("DELETE FROM nota_ejercicio WHERE ejercicio_id = :ejercicioId")
    suspend fun borrar(ejercicioId: String)
}
