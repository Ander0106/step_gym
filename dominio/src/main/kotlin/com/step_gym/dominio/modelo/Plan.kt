package com.step_gym.dominio.modelo

enum class Objetivo { PONERME_EN_FORMA, GANAR_MUSCULO, BAJAR_DE_PESO, SENTIRME_MEJOR }

/** Cuánto entrenó en los últimos meses. */
enum class Constancia { NADA, A_VECES, SEGUIDO }

enum class ModoPlan { CUERPO_COMPLETO, POR_MUSCULO }

/** Rutinas que se van turnando en un nivel y un modo. */
data class Plan(val nivel: Int, val modo: ModoPlan, val rutinas: List<String>)

/** Lo que la persona eligió. Se puede cambiar cuando quiera sin tocar su historial. */
data class PlanElegido(
    val objetivo: Objetivo,
    val modo: ModoPlan,
    val dias: Int,
    val nivel: Int = PRINCIPIANTE,
) {
    companion object {
        const val PRINCIPIANTE = 1
        const val EN_PROGRESO = 2
        val NIVELES = PRINCIPIANTE..EN_PROGRESO
        const val DIAS_INICIAL = 5
        val DIAS = 2..5
    }
}
