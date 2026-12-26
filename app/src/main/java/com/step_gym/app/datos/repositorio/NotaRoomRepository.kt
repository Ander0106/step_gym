package com.step_gym.app.datos.repositorio

import com.step_gym.app.datos.db.NotaDao
import com.step_gym.app.datos.db.NotaEntity
import com.step_gym.dominio.contrato.NotaRepository
import com.step_gym.dominio.contrato.Reloj
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class NotaRoomRepository @Inject constructor(
    private val dao: NotaDao,
    private val reloj: Reloj,
) : NotaRepository {

    override val notas: Flow<Map<String, String>> =
        dao.observar().map { filas -> filas.associate { it.ejercicioId to it.texto } }

    override suspend fun guardar(ejercicioId: String, texto: String) {
        val limpio = texto.trim()
        if (limpio.isEmpty()) dao.borrar(ejercicioId) else dao.guardar(NotaEntity(ejercicioId, limpio, reloj.ahora()))
    }
}
