package com.step_gym.dominio.modelo

/** Solo decide qué se mira primero en Progreso. No cambia la rutina. */
enum class Objetivo {
    PONERME_EN_FORMA, GANAR_MUSCULO, BAJAR_DE_PESO;

    companion object {
        val INICIAL = PONERME_EN_FORMA

        /** Antes había otro, que no se podía medir: quien lo eligió pasa al inicial. */
        fun desde(nombre: String?): Objetivo = entries.find { it.name == nombre } ?: INICIAL
    }
}

/** Cuánto entrenó en los últimos meses. */
enum class Constancia { NADA, A_VECES, SEGUIDO }

/** En [LIBRE] las rutinas vienen vacías y las arma la persona. */
enum class ModoPlan { CUERPO_COMPLETO, POR_MUSCULO, GRUPOS, LIBRE }

/** Rutinas que se van turnando en un nivel y un modo. */
data class Plan(val nivel: Int, val modo: ModoPlan, val rutinas: List<String>)

/** Lo que la persona eligió. Se puede cambiar cuando quiera sin tocar su historial. */
data class PlanElegido(
    val modo: ModoPlan,
    val dias: Int,
    val nivel: Int = PRINCIPIANTE,
) {
    /** Con un modo y una cantidad de días que existan en su nivel. */
    fun valido() = copy(
        modo = modo.takeIf { it in modos(nivel) } ?: modos(nivel).first(),
        dias = dias.coerceIn(dias(nivel)),
    )

    companion object {
        const val PRINCIPIANTE = 1
        const val EN_PROGRESO = 2
        const val INTERMEDIO = 3
        val NIVELES = PRINCIPIANTE..INTERMEDIO
        const val DIAS_INICIAL = 5
        val DIAS = 2..6

        fun modos(nivel: Int) = if (nivel == INTERMEDIO) {
            listOf(ModoPlan.GRUPOS, ModoPlan.LIBRE)
        } else {
            listOf(ModoPlan.CUERPO_COMPLETO, ModoPlan.POR_MUSCULO)
        }

        /** Entrenar 6 días es solo para quien ya lleva tiempo. */
        fun dias(nivel: Int) = if (nivel == INTERMEDIO) DIAS else 2..5
    }
}
