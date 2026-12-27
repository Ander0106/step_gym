package com.step_gym.dominio.modelo

/** Color que la persona elige para la app. El fondo no cambia: depende de [ModoApp]. */
enum class ColorApp {
    AZUL, TERRACOTA, ARENA;

    companion object {
        val INICIAL = AZUL

        fun desde(nombre: String?): ColorApp = entries.find { it.name == nombre } ?: INICIAL
    }
}
