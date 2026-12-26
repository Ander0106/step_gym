package com.step_gym.app.datos.catalogo

import com.step_gym.dominio.modelo.Catalogo
import com.step_gym.dominio.modelo.ConteoPeso
import com.step_gym.dominio.modelo.Ejercicio
import com.step_gym.dominio.modelo.EjercicioRutina
import com.step_gym.dominio.modelo.Equipo
import com.step_gym.dominio.modelo.Medicion
import com.step_gym.dominio.modelo.Musculo
import com.step_gym.dominio.modelo.Rutina
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

fun leerCatalogo(texto: String): Catalogo {
    val json = Json.decodeFromString<CatalogoJson>(texto)
    return Catalogo(json.ejercicios.map { it.aDominio() }, json.rutinas.map { it.aDominio() })
}

@Serializable
private class CatalogoJson(val ejercicios: List<EjercicioJson>, val rutinas: List<RutinaJson>)

@Serializable
private class EjercicioJson(
    val id: String,
    val nombre: String,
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
        alternativas = alternativas, fuentes = fuentes, revisadoPor = revisadoPor,
    )
}

@Serializable
private class RutinaJson(val id: String, val nombre: String, val ejercicios: List<EjercicioRutinaJson>) {
    fun aDominio() = Rutina(id, nombre, ejercicios.map { EjercicioRutina(it.ejercicioId, it.series, it.valorObjetivo) })
}

@Serializable
private class EjercicioRutinaJson(val ejercicioId: String, val series: Int, val valorObjetivo: Int)
