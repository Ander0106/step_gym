package com.step_gym.dominio.contrato

import com.step_gym.dominio.modelo.ColorApp
import com.step_gym.dominio.modelo.UnidadPeso
import kotlinx.coroutines.flow.Flow

interface PreferenciasRepository {
    val color: Flow<ColorApp>
    val unidad: Flow<UnidadPeso>
    suspend fun cambiarColor(color: ColorApp)
    suspend fun cambiarUnidad(unidad: UnidadPeso)
}
