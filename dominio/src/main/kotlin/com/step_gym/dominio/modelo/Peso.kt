package com.step_gym.dominio.modelo

import java.math.BigDecimal
import kotlin.math.roundToInt

enum class UnidadPeso {
    KG, LB;

    companion object {
        val INICIAL = KG

        fun desde(nombre: String?): UnidadPeso = entries.find { it.name == nombre } ?: INICIAL
    }
}

/** Peso en centésimas de su unidad, tal como lo escribió la persona: 17,5 kg = 1750 KG. */
data class Peso(val centesimas: Int, val unidad: UnidadPeso) {
    init {
        require(centesimas >= 0) { "El peso no puede ser negativo" }
    }

    /** Número sin ceros sobrantes y con coma decimal: "40", "17,5". */
    fun texto(): String =
        BigDecimal.valueOf(centesimas.toLong(), 2).stripTrailingZeros().toPlainString().replace('.', ',')

    /** Convierte redondeando a medio kilo o media libra. En su propia unidad no cambia nada. */
    fun en(otra: UnidadPeso): Peso {
        if (otra == unidad) return this
        val exacto = if (otra == UnidadPeso.LB) centesimas * LIBRAS_POR_KILO else centesimas / LIBRAS_POR_KILO
        return Peso((exacto / MEDIO).roundToInt() * MEDIO, otra)
    }

    companion object {
        private const val LIBRAS_POR_KILO = 2.20462
        private const val MEDIO = 50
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
