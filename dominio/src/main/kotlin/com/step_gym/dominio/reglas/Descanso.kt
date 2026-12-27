package com.step_gym.dominio.reglas

object Descanso {
    /** Segundos entre los que puede elegir la persona. Más de 150 no deja lugar para alargar: ver [MAXIMO]. */
    val OPCIONES = listOf(60, 90, 120, 150)
    const val INICIAL = 90
    const val EXTRA = 15_000L

    /** Android solo garantiza unos 3 minutos al aviso con la pantalla apagada. */
    const val MAXIMO = 165_000L

    /** Tiempo que falta. Cero si ya pasó o si el valor no tiene sentido porque cambió la hora. */
    fun restante(hasta: Long?, ahora: Long): Long {
        val falta = (hasta ?: return 0) - ahora
        return if (falta in 1..MAXIMO) falta else 0
    }

    fun alargar(restante: Long): Long = (restante + EXTRA).coerceAtMost(MAXIMO)
}
