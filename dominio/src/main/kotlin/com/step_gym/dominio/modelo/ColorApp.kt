package com.step_gym.dominio.modelo

/** Color que la persona elige para la app. Los [vivo]s tienen más energía; los demás son suaves. El fondo no cambia: depende de [ModoApp]. */
enum class ColorApp(val vivo: Boolean = false) {
    AZUL, TERRACOTA, ARENA, LAVANDA, ELECTRICO(vivo = true), VIOLETA(vivo = true), FUCSIA(vivo = true), LIMA(vivo = true);

    companion object {
        val INICIAL = AZUL

        fun desde(nombre: String?): ColorApp = entries.find { it.name == nombre } ?: INICIAL
    }
}
