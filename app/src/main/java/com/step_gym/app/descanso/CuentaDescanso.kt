package com.step_gym.app.descanso

import com.step_gym.dominio.contrato.Reloj
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/** Segundos que faltan hasta [fin], medido con [Reloj.transcurrido]. Termina en cero. */
fun Reloj.cuentaDescanso(fin: Long): Flow<Int> = flow {
    while (true) {
        val falta = fin - transcurrido()
        if (falta <= 0) break
        emit(((falta + 999) / 1_000).toInt())
        delay((falta - 1) % 1_000 + 1)
    }
    emit(0)
}
