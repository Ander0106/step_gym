package com.step_gym.dominio.modelo

import java.math.BigDecimal

enum class UnidadPeso { KG, LB }

/** Peso en centésimas de su unidad, tal como lo escribió la persona: 17,5 kg = 1750 KG. */
data class Peso(val centesimas: Int, val unidad: UnidadPeso) {
    init {
        require(centesimas >= 0) { "El peso no puede ser negativo" }
    }

    /** Número sin ceros sobrantes y con coma decimal: "40", "17,5". */
    fun texto(): String =
        BigDecimal.valueOf(centesimas.toLong(), 2).stripTrailingZeros().toPlainString().replace('.', ',')

    companion object {
        private val FORMATO = Regex("""\d{1,4}([.,]\d{1,2})?""")

        /** Acepta coma o punto decimal. Devuelve null si el texto no es un peso válido. */
        fun leer(texto: String, unidad: UnidadPeso): Peso? {
            val limpio = texto.trim()
            if (!FORMATO.matches(limpio)) return null
            val centesimas = BigDecimal(limpio.replace(',', '.')).movePointRight(2).intValueExact()
            return Peso(centesimas, unidad)
        }
    }
}
