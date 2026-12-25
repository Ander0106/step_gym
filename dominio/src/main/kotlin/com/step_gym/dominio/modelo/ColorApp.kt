package com.step_gym.dominio.modelo

/** Color que la persona elige para la app. El fondo oscuro no cambia. */
enum class ColorApp {
    TERRACOTA, AZUL, ARENA;

    companion object {
        val INICIAL = TERRACOTA

        fun desde(nombre: String?): ColorApp = entries.find { it.name == nombre } ?: INICIAL
    }
}
