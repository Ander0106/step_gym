package com.step_gym.app.datos.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicionDao {
    @Query("SELECT * FROM medicion ORDER BY fecha_local DESC, registrada_en DESC, rowid DESC")
    fun observar(): Flow<List<MedicionEntity>>

    @Query("SELECT * FROM medicion WHERE id = :id")
    suspend fun medicion(id: String): MedicionEntity?

    @Query("SELECT foto FROM medicion WHERE foto IS NOT NULL")
    suspend fun fotos(): List<String>

    @Upsert
    suspend fun guardar(medicion: MedicionEntity)

    @Query("DELETE FROM medicion WHERE id = :id")
    suspend fun borrar(id: String)
}
