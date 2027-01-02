package com.step_gym.dominio.modelo

import java.time.LocalDate

enum class Musculo { CUADRICEPS, GLUTEOS, FEMORALES, ADUCTORES, PANTORRILLAS, ABDOMEN, PECHO, ESPALDA, HOMBROS, BICEPS, TRICEPS }

/** Partes del cuerpo entre las que elige la persona. */
enum class Zona { PECHO, ESPALDA, HOMBROS, BRAZOS, PIERNAS, ABDOMEN }

val Musculo.zona: Zona
    get() = when (this) {
        Musculo.CUADRICEPS, Musculo.GLUTEOS, Musculo.FEMORALES, Musculo.ADUCTORES, Musculo.PANTORRILLAS -> Zona.PIERNAS
        Musculo.ABDOMEN -> Zona.ABDOMEN
        Musculo.PECHO -> Zona.PECHO
        Musculo.ESPALDA -> Zona.ESPALDA
        Musculo.HOMBROS -> Zona.HOMBROS
        Musculo.BICEPS, Musculo.TRICEPS -> Zona.BRAZOS
    }

/** Como se muestran los ejercicios de una rutina. Los brazos van separados. */
enum class Grupo { PECHO, ESPALDA, HOMBROS, BICEPS, TRICEPS, PIERNAS, ABDOMEN }

val Musculo.grupo: Grupo
    get() = when (zona) {
        Zona.PECHO -> Grupo.PECHO
        Zona.ESPALDA -> Grupo.ESPALDA
        Zona.HOMBROS -> Grupo.HOMBROS
        Zona.BRAZOS -> if (this == Musculo.BICEPS) Grupo.BICEPS else Grupo.TRICEPS
        Zona.PIERNAS -> Grupo.PIERNAS
        Zona.ABDOMEN -> Grupo.ABDOMEN
    }

/** En el orden en que se muestran los grupos al elegir. */
enum class Equipo { BARRA, MANCUERNAS, POLEA, MAQUINA, NINGUNO }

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
    /** Nombre dentro de su grupo de equipo, donde el resto ya se sabe: "inclinada". */
    val corto: String = nombre,
    /** Qué parte del músculo trabaja más. */
    val enfoque: String? = null,
) {
    /** La del músculo principal, que va primero. */
    val zona get() = musculos.first().zona
    val grupo get() = musculos.first().grupo
    val usaPeso get() = medicion == Medicion.PESO_REPETICIONES
    val esTiempo get() = medicion == Medicion.SEGUNDOS

    /** Cuánto suman + y −: 2,5 kg equivalen a 5 lb en los discos y mancuernas. */
    fun pasoEn(unidad: UnidadPeso): Int = (pasoPeso ?: 0) * if (unidad == UnidadPeso.LB) 2 else 1
}

data class EjercicioRutina(val ejercicioId: String, val series: Int, val valorObjetivo: Int)

/** [zona] es la principal que trabaja. Null si es de cuerpo completo. */
data class Rutina(
    val id: String,
    val nombre: String,
    val ejercicios: List<EjercicioRutina>,
    val zona: Zona? = null,
)

val Rutina.ids get() = ejercicios.map { it.ejercicioId }

/** Cambios a la rutina [rutinaId] del plan. Valen mientras haya [hechas] entrenamientos terminados. */
data class EdicionRutina(val rutinaId: String, val hechas: Int, val ejercicios: List<String>)

/** Lo que la persona dejó armado para [fecha]. Si ese día no entrena, vale para la próxima vez. */
data class RutinaPlanificada(val fecha: LocalDate, val rutinaId: String, val ejercicios: List<String>)

class Catalogo(val ejercicios: List<Ejercicio>, val rutinas: List<Rutina>, val planes: List<Plan>) {
    private val porId = ejercicios.associateBy { it.id }

    fun ejercicio(id: String): Ejercicio? = porId[id]

    fun rutina(id: String): Rutina? = rutinas.find { it.id == id }

    /** Rutina suelta de una zona, fuera de los planes. */
    fun rutinaDe(zona: Zona): Rutina = rutinas.first { it.zona == zona && it.esSuelta }

    private val Rutina.esSuelta get() = planes.none { id in it.rutinas }

    fun plan(modo: ModoPlan, nivel: Int): Plan = planes.first { it.modo == modo && it.nivel == nivel }

    /** Problemas de contenido. Vacío si el catálogo se puede usar. */
    fun problemas(): List<String> = buildList {
        ejercicios.groupBy { it.id }.filterValues { it.size > 1 }.keys.forEach { add("Id repetido: $it") }
        ejercicios.forEach { e ->
            if (e.nombre.isBlank() || e.corto.isBlank() || e.ajustes.isBlank()) add("${e.id}: falta un texto")
            if (e.musculos.isEmpty() || e.pasos.isEmpty() || e.errores.isEmpty()) add("${e.id}: lista vacía")
            if (e.valorInicial <= 0 || e.valorObjetivo <= 0) add("${e.id}: valor inválido")
            val datosPeso = listOf(e.conteoPeso, e.pesoInicial, e.pasoPeso)
            if (e.usaPeso && datosPeso.any { it == null }) add("${e.id}: faltan datos de peso")
            if (!e.usaPeso && datosPeso.any { it != null }) add("${e.id}: no usa peso")
            e.alternativas.filter { it == e.id || it !in porId }.forEach { add("${e.id}: alternativa inválida $it") }
        }
        if (rutinas.isEmpty()) add("No hay rutinas")
        rutinas.groupBy { it.id }.filterValues { it.size > 1 }.keys.forEach { add("Rutina repetida: $it") }
        PlanElegido.NIVELES.forEach { n ->
            PlanElegido.modos(n).filter { m -> planes.none { it.modo == m && it.nivel == n } }
                .forEach { add("Falta el plan $it del nivel $n") }
        }
        Zona.entries.filter { z -> rutinas.none { it.zona == z && it.esSuelta } }
            .forEach { add("Falta la rutina de $it") }
        planes.forEach { p ->
            if (p.rutinas.isEmpty()) add("${p.modo}: plan vacío")
            p.rutinas.filter { rutina(it) == null }.forEach { add("${p.modo}: no existe $it") }
            p.rutinas.mapNotNull(::rutina).flatMap { it.ejercicios }.mapNotNull { ejercicio(it.ejercicioId) }
                .filter { it.nivelMinimo > p.nivel }.forEach { add("${p.modo}: ${it.id} es de un nivel mayor") }
        }
        rutinas.forEach { r ->
            val laArmaLaPersona = planes.any { it.modo == ModoPlan.LIBRE && r.id in it.rutinas }
            if (r.ejercicios.isEmpty() != laArmaLaPersona) add("${r.id}: rutina vacía, o libre con ejercicios")
            r.ejercicios.forEach {
                if (it.ejercicioId !in porId) add("${r.id}: no existe ${it.ejercicioId}")
                if (it.series <= 0 || it.valorObjetivo <= 0) add("${r.id}: objetivo inválido en ${it.ejercicioId}")
            }
        }
    }
}
