package com.step_gym.app.datos.catalogo

import com.step_gym.dominio.modelo.Catalogo
import com.step_gym.dominio.modelo.ConteoPeso
import com.step_gym.dominio.modelo.Ejercicio
import com.step_gym.dominio.modelo.EjercicioRutina
import com.step_gym.dominio.modelo.Equipo
import com.step_gym.dominio.modelo.Medicion
import com.step_gym.dominio.modelo.ModoPlan
import com.step_gym.dominio.modelo.Musculo
import com.step_gym.dominio.modelo.Plan
import com.step_gym.dominio.modelo.Rutina
import com.step_gym.dominio.modelo.Zona
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

fun leerCatalogo(texto: String): Catalogo {
    val json = Json.decodeFromString<CatalogoJson>(texto)
    return Catalogo(
        ejercicios = json.ejercicios.map { it.aDominio() },
        rutinas = json.rutinas.map { it.aDominio() },
        planes = json.planes.map { Plan(it.nivel, it.modo, it.rutinas) },
    )
}

@Serializable
private class CatalogoJson(
    val ejercicios: List<EjercicioJson>,
    val rutinas: List<RutinaJson>,
    val planes: List<PlanJson>,
)

@Serializable
private class PlanJson(val nivel: Int, val modo: ModoPlan, val rutinas: List<String>)

@Serializable
private class EjercicioJson(
    val id: String,
    val nombre: String,
    val corto: String,
    val enfoque: String? = null,
    val nivelMinimo: Int,
    val musculos: List<Musculo>,
    val equipo: Equipo,
    val medicion: Medicion,
    val conteoPeso: ConteoPeso?,
    val pesoInicial: Int?,
    val pasoPeso: Int?,
    val valorInicial: Int,
    val valorObjetivo: Int,
    val ajustes: String,
    val pasos: List<String>,
    val errores: List<String>,
    val alternativas: List<String>,
    val fuentes: List<String>,
    val revisadoPor: String?,
) {
    fun aDominio() = Ejercicio(
        id = id, nombre = nombre, nivelMinimo = nivelMinimo, musculos = musculos, equipo = equipo,
        medicion = medicion, conteoPeso = conteoPeso, pesoInicial = pesoInicial, pasoPeso = pasoPeso,
        valorInicial = valorInicial, valorObjetivo = valorObjetivo, ajustes = ajustes, pasos = pasos, errores = errores,
        alternativas = alternativas, fuentes = fuentes, revisadoPor = revisadoPor, corto = corto, enfoque = enfoque,
    )
}

@Serializable
private class RutinaJson(
    val id: String,
    val nombre: String,
    val zona: Zona? = null,
    val ejercicios: List<EjercicioRutinaJson>,
) {
    fun aDominio() = Rutina(
        id = id,
        nombre = nombre,
        ejercicios = ejercicios.map { EjercicioRutina(it.ejercicioId, it.series, it.valorObjetivo) },
        zona = zona,
    )
}

@Serializable
private class EjercicioRutinaJson(val ejercicioId: String, val series: Int, val valorObjetivo: Int)
