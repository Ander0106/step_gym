package com.step_gym.dominio.modelo

/** Fondo claro, oscuro o el mismo que usa el teléfono. */
enum class ModoApp {
    CLARO, OSCURO, SISTEMA;

    companion object {
        val INICIAL = SISTEMA

        fun desde(nombre: String?): ModoApp = entries.find { it.name == nombre } ?: INICIAL
    }
}
