package com.step_gym.app.datos

import android.os.SystemClock
import com.step_gym.dominio.contrato.Reloj
import java.time.LocalDate
import javax.inject.Inject

class RelojAndroid @Inject constructor() : Reloj {
    override fun ahora() = System.currentTimeMillis()
    override fun transcurrido() = SystemClock.elapsedRealtime()
    override fun hoy(): LocalDate = LocalDate.now()
}
