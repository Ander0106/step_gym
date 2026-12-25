package com.step_gym.dominio.contrato

import com.step_gym.dominio.modelo.ColorApp
import kotlinx.coroutines.flow.Flow

interface PreferenciasRepository {
    val color: Flow<ColorApp>
    suspend fun cambiarColor(color: ColorApp)
}
