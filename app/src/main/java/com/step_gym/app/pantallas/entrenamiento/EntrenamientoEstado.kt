package com.step_gym.app.pantallas.entrenamiento

import com.step_gym.dominio.modelo.Ejercicio
import com.step_gym.dominio.modelo.Registro
import com.step_gym.dominio.modelo.Serie
import com.step_gym.dominio.reglas.Sugerencia

sealed interface EntrenamientoEstado {
    data object Cargando : EntrenamientoEstado

    /** No hay nada en curso: la pantalla se cierra. */
    data object SinSesion : EntrenamientoEstado

    data class Entrenando(
        val ejercicio: Ejercicio,
        val posicion: Int,
        val totalEjercicios: Int,
        val series: List<Serie>,
        val seriesObjetivo: Int,
        val seriesPosibles: IntRange,
        val valorObjetivo: Int,
        val ultimaVez: Registro?,
        val sugerencia: Sugerencia,
        val nota: String?,
        /** Con qué se puede cambiar este ejercicio. Vacío si ya tiene series. */
        val opciones: List<Ejercicio>,
        /** Número de la serie que se está corrigiendo. */
        val corrigiendo: Int?,
        val peso: String,
        val valor: String,
        val error: ErrorSerie?,
        val siguiente: String?,
        val sesionVacia: Boolean,
    ) : EntrenamientoEstado {
        val completo get() = series.size >= seriesObjetivo
        val numeroSerie get() = series.size + 1
        val muestraCampos get() = !completo || corrigiendo != null
    }
}

enum class ErrorSerie { PESO, VALOR, GUARDAR }

sealed interface EntrenamientoEvento {
    data class Terminado(val sesionId: String) : EntrenamientoEvento
    data object Descartado : EntrenamientoEvento

    /** Anotó la última serie del ejercicio. Si [puedeOtra], se ofrece una más antes de volver a la lista. */
    data class EjercicioListo(val puedeOtra: Boolean) : EntrenamientoEvento
}
