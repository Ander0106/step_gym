package com.step_gym.dominio.modelo

enum class Musculo { CUADRICEPS, GLUTEOS, FEMORALES, PANTORRILLAS, ABDOMEN }

enum class Equipo { MAQUINA, MANCUERNAS, NINGUNO }

enum class Medicion { PESO_REPETICIONES, REPETICIONES, SEGUNDOS }

enum class ConteoPeso { TOTAL, POR_MANO }

/** El id nunca cambia ni se reutiliza: el historial depende de él. */
data class Ejercicio(
    val id: String,
    val nombre: String,
    val nivelMinimo: Int,
    val musculos: List<Musculo>,
    val equipo: Equipo,
    val medicion: Medicion,
    val conteoPeso: ConteoPeso?,
    /** Peso sugerido la primera vez y cuánto suman los botones + y −, en centésimas de kilo. */
    val pesoInicial: Int?,
    val pasoPeso: Int?,
    val valorInicial: Int,
    /** Meta por serie cuando el ejercicio entra como reemplazo de otro que se mide distinto. */
    val valorObjetivo: Int,
    val ajustes: String,
    val pasos: List<String>,
    val errores: List<String>,
    val alternativas: List<String>,
    val fuentes: List<String>,
    val revisadoPor: String?,
) {
    val usaPeso get() = medicion == Medicion.PESO_REPETICIONES
    val esTiempo get() = medicion == Medicion.SEGUNDOS

    /** Cuánto suman + y −: 2,5 kg equivalen a 5 lb en los discos y mancuernas. */
    fun pasoEn(unidad: UnidadPeso): Int = (pasoPeso ?: 0) * if (unidad == UnidadPeso.LB) 2 else 1
}

data class EjercicioRutina(val ejercicioId: String, val series: Int, val valorObjetivo: Int)

data class Rutina(val id: String, val nombre: String, val ejercicios: List<EjercicioRutina>)

class Catalogo(val ejercicios: List<Ejercicio>, val rutinas: List<Rutina>) {
    private val porId = ejercicios.associateBy { it.id }

    fun ejercicio(id: String): Ejercicio? = porId[id]

    /** Problemas de contenido. Vacío si el catálogo se puede usar. */
    fun problemas(): List<String> = buildList {
        ejercicios.groupBy { it.id }.filterValues { it.size > 1 }.keys.forEach { add("Id repetido: $it") }
        ejercicios.forEach { e ->
            if (e.nombre.isBlank() || e.ajustes.isBlank()) add("${e.id}: falta un texto")
            if (e.musculos.isEmpty() || e.pasos.isEmpty() || e.errores.isEmpty()) add("${e.id}: lista vacía")
            if (e.valorInicial <= 0 || e.valorObjetivo <= 0) add("${e.id}: valor inválido")
            val datosPeso = listOf(e.conteoPeso, e.pesoInicial, e.pasoPeso)
            if (e.usaPeso && datosPeso.any { it == null }) add("${e.id}: faltan datos de peso")
            if (!e.usaPeso && datosPeso.any { it != null }) add("${e.id}: no usa peso")
            e.alternativas.filter { it == e.id || it !in porId }.forEach { add("${e.id}: alternativa inválida $it") }
        }
        if (rutinas.isEmpty()) add("No hay rutinas")
        rutinas.forEach { r ->
            if (r.ejercicios.isEmpty()) add("${r.id}: rutina vacía")
            r.ejercicios.forEach {
                if (it.ejercicioId !in porId) add("${r.id}: no existe ${it.ejercicioId}")
                if (it.series <= 0 || it.valorObjetivo <= 0) add("${r.id}: objetivo inválido en ${it.ejercicioId}")
            }
        }
    }
}
