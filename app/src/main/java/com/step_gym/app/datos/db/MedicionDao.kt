package com.step_gym.app.datos.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicionDao {
    @Query("SELECT * FROM medicion ORDER BY fecha_local DESC")
    fun observar(): Flow<List<MedicionEntity>>

    @Query("SELECT * FROM medicion WHERE fecha_local = :fecha")
    suspend fun delDia(fecha: String): MedicionEntity?

    @Query("SELECT foto FROM medicion WHERE foto IS NOT NULL")
    suspend fun fotos(): List<String>

    @Upsert
    suspend fun guardar(medicion: MedicionEntity)

    @Query("DELETE FROM medicion WHERE fecha_local = :fecha")
    suspend fun borrar(fecha: String)
}
