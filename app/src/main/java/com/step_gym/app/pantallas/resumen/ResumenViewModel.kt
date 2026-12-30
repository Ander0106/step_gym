package com.step_gym.app.pantallas.resumen

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.step_gym.dominio.contrato.CatalogoRepository
import com.step_gym.dominio.contrato.SesionRepository
import com.step_gym.dominio.contrato.ultimaVez
import com.step_gym.dominio.modelo.Catalogo
import com.step_gym.dominio.modelo.Ejercicio
import com.step_gym.dominio.modelo.Serie
import com.step_gym.dominio.modelo.Sesion
import com.step_gym.dominio.reglas.Comparacion
import com.step_gym.dominio.reglas.comparar
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LineaResumen(val ejercicio: Ejercicio, val series: List<Serie>, val comparacion: Comparacion)

data class ResumenEstado(val lineas: List<LineaResumen>, val series: Int, val minutos: Long) {
    val mejores = lineas.filter { it.comparacion.mejoro }
    val otras = lineas - mejores.toSet()

    /** Todavía no hay nada con qué comparar. */
    val todoNuevo = lineas.isNotEmpty() && lineas.all { it.comparacion == Comparacion.PrimeraVez }
}

internal val Comparacion.mejoro: Boolean
    get() = when (this) {
        is Comparacion.CambioPeso -> subio
        is Comparacion.CambioValor -> subio
        else -> false
    }


/** Los ejercicios con series de [sesion], comparados con la vez anterior a ese día. */
internal suspend fun SesionRepository.lineasDe(sesion: Sesion, catalogo: Catalogo): List<LineaResumen> =
    sesion.ejercicios.filter { it.series.isNotEmpty() }.mapNotNull { hecho ->
        catalogo.ejercicio(hecho.ejercicioId)?.let {
            val antes = ultimaVez(hecho.ejercicioId, antesDe = sesion.iniciadaEn)
            LineaResumen(it, hecho.series, comparar(hecho.series, antes?.series))
        }
    }

@HiltViewModel
class ResumenViewModel @Inject constructor(
    private val sesiones: SesionRepository,
    private val catalogo: CatalogoRepository,
    guardado: SavedStateHandle,
) : ViewModel() {
    private val id = checkNotNull(guardado.get<String>(ID))
    private val _estado = MutableStateFlow<ResumenEstado?>(null)

    /** Null mientras carga. */
    val estado: StateFlow<ResumenEstado?> = _estado.asStateFlow()

    init {
        viewModelScope.launch { _estado.value = armar(id) }
    }

    /** Vuelve a abrir este entrenamiento para agregar o corregir series. */
    fun seguir(alAbrir: () -> Unit) {
        viewModelScope.launch { if (sesiones.reabrir(id)) alAbrir() }
    }

    private suspend fun armar(id: String): ResumenEstado? {
        val sesion = sesiones.sesion(id) ?: return null
        val catalogo = catalogo.catalogo()
        return ResumenEstado(sesiones.lineasDe(sesion, catalogo), sesion.totalSeries, sesion.minutos)
    }

    companion object {
        const val ID = "sesionId"
    }
}
