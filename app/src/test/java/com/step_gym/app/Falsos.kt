package com.step_gym.app

import com.step_gym.dominio.contrato.AvisoDescanso
import com.step_gym.dominio.contrato.PreferenciasRepository
import com.step_gym.dominio.contrato.Reloj
import com.step_gym.dominio.modelo.ColorApp
import com.step_gym.dominio.modelo.UnidadPeso
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow

class RelojFalso(var ahora: Long = 1_000_000, var hoy: LocalDate = LocalDate.of(2026, 12, 25)) : Reloj {
    private var transcurrido = 50_000L
    override fun ahora() = ahora
    override fun transcurrido() = transcurrido
    override fun hoy() = hoy

    fun avanzar(ms: Long) {
        ahora += ms
        transcurrido += ms
    }
}

class AvisoFalso : AvisoDescanso {
    var hasta: Long? = null
    override fun programar(hasta: Long) {
        this.hasta = hasta
    }

    override fun cancelar() {
        hasta = null
    }
}

class PreferenciasFalsas : PreferenciasRepository {
    override val color = MutableStateFlow(ColorApp.INICIAL)
    override val unidad = MutableStateFlow(UnidadPeso.INICIAL)
    override suspend fun cambiarColor(color: ColorApp) {
        this.color.value = color
    }

    override suspend fun cambiarUnidad(unidad: UnidadPeso) {
        this.unidad.value = unidad
    }
}
