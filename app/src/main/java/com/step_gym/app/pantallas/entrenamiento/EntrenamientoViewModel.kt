package com.step_gym.app.pantallas.entrenamiento

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.step_gym.app.descanso.cuentaDescanso
import com.step_gym.dominio.contrato.AvisoDescanso
import com.step_gym.dominio.contrato.CatalogoRepository
import com.step_gym.dominio.contrato.NotaRepository
import com.step_gym.dominio.contrato.PreferenciasRepository
import com.step_gym.dominio.contrato.Reloj
import com.step_gym.dominio.contrato.SesionRepository
import com.step_gym.dominio.modelo.Ejercicio
import com.step_gym.dominio.modelo.Peso
import com.step_gym.dominio.modelo.Registro
import com.step_gym.dominio.modelo.Sesion
import com.step_gym.dominio.modelo.UnidadPeso
import com.step_gym.dominio.reglas.Descanso
import com.step_gym.dominio.reglas.SESIONES_PARA_SUGERIR
import com.step_gym.dominio.reglas.Sugerencia
import com.step_gym.dominio.reglas.diasDePausa
import com.step_gym.dominio.reglas.sugerir
import com.step_gym.dominio.reglas.valoresIniciales
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class EntrenamientoViewModel @Inject constructor(
    private val sesiones: SesionRepository,
    private val catalogo: CatalogoRepository,
    private val notas: NotaRepository,
    private val preferencias: PreferenciasRepository,
    private val aviso: AvisoDescanso,
    private val reloj: Reloj,
    private val guardado: SavedStateHandle,
) : ViewModel() {

    /** Lo escrito para una serie que aún no se guardó. [clave] identifica ejercicio y número de serie. */
    private data class Borrador(val clave: String, val peso: String, val valor: String)

    /** Serie ya guardada que se está cambiando. No toca lo escrito para la próxima. */
    private data class Correccion(val numero: Int, val textos: Borrador)

    private class Base(
        val sesion: Sesion,
        val ejercicio: Ejercicio,
        val siguiente: String?,
        val ultimaVez: Registro?,
        val sugerencia: Sugerencia,
        val opciones: List<Ejercicio>,
        val unidad: UnidadPeso,
    ) {
        /** Incluye el ejercicio y la unidad: al cambiarlos, lo escrito antes ya no vale. */
        val clave = "${sesion.actual.id}:${ejercicio.id}:${sesion.actual.series.size}:$unidad"
    }

    private val borrador = MutableStateFlow(leerBorrador())
    private val correccion = MutableStateFlow<Correccion?>(null)
    private val error = MutableStateFlow<ErrorSerie?>(null)

    /** Momento en que acaba el descanso, medido con un reloj que no cambia con la hora del teléfono. */
    private val finDescanso = MutableStateFlow(0L)
    private var descansoLeido: Long? = null

    private var base: Base? = null
    private var ocupado = false
    private var cerrando = false
    private var ultimoGuardado = -ESPERA_TOQUES

    private val canal = Channel<EntrenamientoEvento>(Channel.BUFFERED)
    val eventos = canal.receiveAsFlow()

    val estado: StateFlow<EntrenamientoEstado> = combine(
        combine(sesiones.enCurso, preferencias.unidad, ::Pair).mapLatest { (sesion, unidad) ->
            sesion?.let { armar(it, unidad) }.also { base = it }
        },
        borrador,
        correccion,
        error,
        notas.notas,
    ) { base, borrador, correccion, error, notas ->
        when {
            base != null -> base.aEstado(borrador, correccion, error, notas[base.ejercicio.id])
            cerrando -> EntrenamientoEstado.Cargando
            else -> EntrenamientoEstado.SinSesion
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EntrenamientoEstado.Cargando)

    /** Segundos que faltan. Cero si no hay descanso. */
    val descanso: StateFlow<Int> = finDescanso.flatMapLatest(reloj::cuentaDescanso)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    fun escribirPeso(texto: String) = editar { it.copy(peso = texto.take(7)) }

    fun escribirValor(texto: String) = editar { it.copy(valor = texto.filter(Char::isDigit).take(3)) }

    fun moverPeso(sentido: Int) {
        val base = base ?: return
        editar {
            val actual = Peso.leer(it.peso, base.unidad)?.centesimas ?: 0
            val nuevo = (actual + sentido * base.ejercicio.pasoEn(base.unidad)).coerceIn(0, PESO_MAXIMO)
            it.copy(peso = Peso(nuevo, base.unidad).texto())
        }
    }

    fun moverValor(sentido: Int) {
        val paso = if (base?.ejercicio?.esTiempo == true) 5 else 1
        editar { it.copy(valor = ((it.valor.toIntOrNull() ?: 0) + sentido * paso).coerceIn(1, 999).toString()) }
    }

    /** Solo cambia este ejercicio y este entrenamiento. */
    fun moverSeries(sentido: Int) {
        val enSesion = base?.sesion?.actual ?: return
        if (enSesion.completo && sentido > 0) return otraSerie()
        val completa = enSesion.series.isNotEmpty() && enSesion.series.size == enSesion.seriesObjetivo + sentido
        viewModelScope.launch {
            sesiones.moverSeries(enSesion.id, sentido)
            if (completa) cambiarDescanso(null)
        }
    }

    /** Suma una serie al ejercicio recién completado. El descanso empieza ahora. */
    fun otraSerie() {
        val sesion = base?.sesion ?: return
        viewModelScope.launch {
            sesiones.moverSeries(sesion.actual.id, 1)
            if (sesion.descansoHasta == null) {
                cambiarDescanso(reloj.ahora() + preferencias.descanso.first() * 1_000L)
            }
        }
    }

    /** Guarda la serie nueva o, si se está corrigiendo una, su cambio. */
    fun guardarSerie() {
        val base = base ?: return
        val enSesion = base.sesion.actual
        val corregida = correccion.value
        if ((enSesion.completo && corregida == null) || !puedeActuar()) return
        val texto = corregida?.textos ?: base.borradorActual(borrador.value)
        val peso = if (base.ejercicio.usaPeso) Peso.leer(texto.peso, base.unidad) else null
        val valor = texto.valor.toIntOrNull() ?: 0
        error.value = when {
            base.ejercicio.usaPeso && peso == null -> ErrorSerie.PESO
            valor <= 0 -> ErrorSerie.VALOR
            else -> null
        }
        if (error.value != null) return

        if (corregida != null) {
            guardar {
                sesiones.corregirSerie(enSesion.id, corregida.numero, peso, valor)
                correccion.value = null
            }
            return
        }
        val completa = enSesion.series.size + 1 >= enSesion.seriesObjetivo
        guardar {
            // Entre ejercicios no hay cuenta: no se sabe cuánto tarda en cambiar de máquina.
            val hasta = if (completa) null else reloj.ahora() + preferencias.descanso.first() * 1_000L
            sesiones.guardarSerie(enSesion.id, enSesion.series.size + 1, peso, valor, hasta)
            avisarA(hasta)
            if (completa) {
                canal.send(EntrenamientoEvento.EjercicioListo(enSesion.seriesObjetivo < enSesion.seriesPosibles.last))
            }
        }
    }

    private fun guardar(accion: suspend () -> Unit) {
        ocupar {
            try {
                accion()
                ultimoGuardado = reloj.transcurrido()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("Entrenamiento", "No se guardó la serie", e)
                error.value = ErrorSerie.GUARDAR
            }
        }
    }

    fun corregir(numero: Int) {
        val base = base ?: return
        val serie = base.sesion.actual.series.find { it.numero == numero } ?: return
        error.value = null
        val peso = serie.peso?.en(base.unidad)?.texto().orEmpty()
        correccion.value = Correccion(numero, Borrador(base.clave, peso, serie.valor.toString()))
    }

    fun dejarDeCorregir() {
        correccion.value = null
        error.value = null
    }

    fun guardarNota(texto: String) {
        val id = base?.ejercicio?.id ?: return
        viewModelScope.launch { notas.guardar(id, texto) }
    }

    fun reemplazar(ejercicioId: String) {
        val base = base ?: return
        if (base.opciones.none { it.id == ejercicioId } || ocupado) return
        error.value = null
        ocupar { sesiones.reemplazar(base.sesion.actual.id, ejercicioId) }
    }

    fun alargarDescanso() {
        val restante = finDescanso.value - reloj.transcurrido()
        if (restante > 0) cambiarDescanso(reloj.ahora() + Descanso.alargar(restante))
    }

    fun saltarDescanso() = cambiarDescanso(null)

    fun mover(sentido: Int) {
        val sesion = base?.sesion ?: return
        val destino = sesion.ordenActual + sentido
        if (destino !in sesion.ejercicios.indices || !puedeActuar()) return
        dejarDeCorregir()
        ocupar { sesiones.irA(destino) }
    }

    fun terminar() = cerrar { sesiones.terminar()?.let(EntrenamientoEvento::Terminado) }

    fun descartar() = cerrar {
        sesiones.cancelar()
        EntrenamientoEvento.Descartado
    }

    private fun cerrar(accion: suspend () -> EntrenamientoEvento?) {
        if (!puedeActuar()) return
        cerrando = true
        ocupar {
            val evento = accion()
            if (evento == null) {
                cerrando = false
            } else {
                aviso.cancelar()
                canal.send(evento)
            }
        }
    }

    private fun cambiarDescanso(hasta: Long?) {
        viewModelScope.launch {
            sesiones.cambiarDescanso(hasta)
            avisarA(hasta)
        }
    }

    private fun avisarA(hasta: Long?) = if (hasta == null) aviso.cancelar() else aviso.programar(hasta)

    /** Ignora el segundo toque: el botón cambia de función en el mismo lugar al guardar. */
    private fun puedeActuar() = !ocupado && reloj.transcurrido() - ultimoGuardado >= ESPERA_TOQUES

    private fun ocupar(accion: suspend () -> Unit) {
        ocupado = true
        viewModelScope.launch {
            try {
                accion()
            } finally {
                ocupado = false
            }
        }
    }

    private suspend fun armar(sesion: Sesion, unidad: UnidadPeso): Base {
        val catalogo = catalogo.catalogo()
        val enSesion = sesion.actual
        val ejercicio = checkNotNull(catalogo.ejercicio(enSesion.ejercicioId)) { "Falta ${enSesion.ejercicioId}" }
        val siguiente = sesion.ejercicios.getOrNull(enSesion.orden + 1)
            ?.let { catalogo.ejercicio(it.ejercicioId)?.nombre }
        val historial = sesiones.historial(ejercicio.id, SESIONES_PARA_SUGERIR)
        val pausa = historial.firstOrNull()
            ?.let { ultima -> diasDePausa(ultima.fecha, sesiones.terminadas.first().map { it.fecha }, sesion.fecha) } ?: 0
        val enUso = sesion.ejercicios.map { it.ejercicioId }
        val opciones = if (enSesion.series.isEmpty()) {
            (listOfNotNull(enSesion.reemplazaA) + ejercicio.alternativas).distinct().filter { it !in enUso }
        } else {
            emptyList()
        }
        if (sesion.descansoHasta != descansoLeido) {
            descansoLeido = sesion.descansoHasta
            val restante = Descanso.restante(sesion.descansoHasta, reloj.ahora())
            finDescanso.value = reloj.transcurrido() + restante
            // Si Android cerró la app durante el descanso, el aviso se perdió: se programa otra vez.
            if (base == null && restante > 0) sesion.descansoHasta?.let(aviso::programar)
        }
        return Base(
            sesion = sesion,
            ejercicio = ejercicio,
            siguiente = siguiente,
            ultimaVez = historial.firstOrNull(),
            sugerencia = sugerir(ejercicio, enSesion.valorObjetivo, historial, unidad, pausa),
            opciones = opciones.mapNotNull(catalogo::ejercicio),
            unidad = unidad,
        )
    }

    private fun Base.borradorActual(escrito: Borrador?): Borrador =
        escrito?.takeIf { it.clave == clave } ?: valoresIniciales(sesion.actual, sugerencia, unidad).let {
            Borrador(clave, it.peso?.texto().orEmpty(), it.valor.toString())
        }

    private fun Base.aEstado(
        escrito: Borrador?,
        correccion: Correccion?,
        error: ErrorSerie?,
        nota: String?,
    ): EntrenamientoEstado.Entrenando {
        val textos = correccion?.textos ?: borradorActual(escrito)
        val enSesion = sesion.actual
        return EntrenamientoEstado.Entrenando(
            ejercicio = ejercicio,
            posicion = enSesion.orden + 1,
            totalEjercicios = sesion.ejercicios.size,
            series = enSesion.series,
            seriesObjetivo = enSesion.seriesObjetivo,
            seriesPosibles = enSesion.seriesPosibles,
            valorObjetivo = enSesion.valorObjetivo,
            ultimaVez = ultimaVez,
            sugerencia = sugerencia,
            nota = nota,
            opciones = opciones,
            corrigiendo = correccion?.numero,
            peso = textos.peso,
            valor = textos.valor,
            error = error,
            siguiente = siguiente,
            sesionVacia = sesion.totalSeries == 0,
        )
    }

    private fun editar(cambio: (Borrador) -> Borrador) {
        val base = base ?: return
        error.value = null
        correccion.value?.let {
            correccion.value = it.copy(textos = cambio(it.textos))
            return
        }
        val nuevo = cambio(base.borradorActual(borrador.value))
        borrador.value = nuevo
        guardado[BORRADOR] = arrayListOf(nuevo.clave, nuevo.peso, nuevo.valor)
    }

    private fun leerBorrador(): Borrador? =
        guardado.get<ArrayList<String>>(BORRADOR)?.let { (clave, peso, valor) -> Borrador(clave, peso, valor) }

    private companion object {
        const val BORRADOR = "borrador"
        const val ESPERA_TOQUES = 800L
        const val PESO_MAXIMO = 999_900
    }
}
