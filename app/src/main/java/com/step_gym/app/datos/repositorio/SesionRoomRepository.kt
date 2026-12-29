package com.step_gym.app.datos.repositorio

import com.step_gym.app.datos.db.SerieEntity
import com.step_gym.app.datos.db.SesionCompleta
import com.step_gym.app.datos.db.SesionDao
import com.step_gym.app.datos.db.SesionEjercicioEntity
import com.step_gym.app.datos.db.SesionEntity
import com.step_gym.dominio.contrato.CatalogoRepository
import com.step_gym.dominio.contrato.Reloj
import com.step_gym.dominio.contrato.SesionRepository
import com.step_gym.dominio.modelo.Ejercicio
import com.step_gym.dominio.modelo.EjercicioSesion
import com.step_gym.dominio.modelo.Esfuerzo
import com.step_gym.dominio.modelo.EstadoSesion
import com.step_gym.dominio.modelo.Marca
import com.step_gym.dominio.modelo.Peso
import com.step_gym.dominio.modelo.Registro
import com.step_gym.dominio.modelo.Rutina
import com.step_gym.dominio.modelo.Serie
import com.step_gym.dominio.modelo.Sesion
import com.step_gym.dominio.modelo.SesionTerminada
import com.step_gym.dominio.modelo.UnidadPeso
import com.step_gym.dominio.reglas.objetivoAlReemplazar
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class SesionRoomRepository @Inject constructor(
    private val dao: SesionDao,
    private val catalogo: CatalogoRepository,
    private val reloj: Reloj,
) : SesionRepository {

    override val enCurso: Flow<Sesion?> =
        dao.observarEnCurso().map { it?.aDominio() }.distinctUntilChanged()

    override val terminadas: Flow<List<SesionTerminada>> = dao.observarTerminadas()
        .map { filas -> filas.map { SesionTerminada(it.id, it.rutinaId, LocalDate.parse(it.fechaLocal)) } }
        .distinctUntilChanged()

    override val marcas: Flow<List<Marca>> = dao.observarMarcas()
        .map { filas ->
            filas.map { Marca(it.ejercicioId, LocalDate.parse(it.fechaLocal), leerPeso(it.pesoCentesimas, it.unidad), it.valor) }
        }
        .distinctUntilChanged()

    override suspend fun sesion(id: String): Sesion? = dao.sesion(id)?.aDominio()

    override suspend fun historial(ejercicioId: String, limite: Int, antesDe: Long?): List<Registro> =
        dao.historial(ejercicioId, limite, antesDe ?: Long.MAX_VALUE).map { fila ->
            Registro(
                fecha = LocalDate.parse(fila.fechaLocal),
                series = dao.series(fila.sesionEjercicioId).map { it.aDominio() },
                seriesObjetivo = fila.seriesObjetivo,
                valorObjetivo = fila.valorObjetivo,
                esfuerzo = fila.esfuerzo.aEsfuerzo(),
            )
        }

    override suspend fun empezar(rutina: Rutina) {
        val sesion = nueva(rutina)
        dao.empezar(sesion, ejerciciosDe(rutina, sesion.id))
    }

    private fun nueva(rutina: Rutina) = SesionEntity(
        id = nuevoId(),
        rutinaId = rutina.id,
        estado = EstadoSesion.EN_CURSO,
        fechaLocal = reloj.hoy().toString(),
        iniciadaEn = reloj.ahora(),
    )

    private fun ejerciciosDe(rutina: Rutina, sesionId: String) = rutina.ejercicios.mapIndexed { orden, e ->
        SesionEjercicioEntity(
            id = nuevoId(),
            sesionId = sesionId,
            ejercicioId = e.ejercicioId,
            orden = orden,
            seriesObjetivo = e.series,
            valorObjetivo = e.valorObjetivo,
        )
    }

    override suspend fun guardarSerie(
        ejercicioSesionId: String,
        numero: Int,
        peso: Peso?,
        valor: Int,
        descansoHasta: Long?,
    ) {
        val (enSesion, ejercicio) = buscar(ejercicioSesionId)
        require(numero in 1..enSesion.seriesObjetivo) { "Número de serie inválido: $numero" }
        validar(ejercicio, peso, valor)
        val esTiempo = ejercicio.esTiempo
        dao.guardarSerie(
            SerieEntity(
                id = nuevoId(),
                sesionEjercicioId = ejercicioSesionId,
                numero = numero,
                pesoCentesimas = peso?.centesimas,
                unidad = peso?.unidad,
                repeticiones = valor.takeUnless { esTiempo },
                segundos = valor.takeIf { esTiempo },
                registradaEn = reloj.ahora(),
            ),
            descansoHasta,
        )
    }

    override suspend fun corregirSerie(ejercicioSesionId: String, numero: Int, peso: Peso?, valor: Int) {
        val ejercicio = buscar(ejercicioSesionId).second
        validar(ejercicio, peso, valor)
        val cambiadas = dao.cambiarSerie(
            sesionEjercicioId = ejercicioSesionId,
            numero = numero,
            peso = peso?.centesimas,
            unidad = peso?.unidad,
            repeticiones = valor.takeUnless { ejercicio.esTiempo },
            segundos = valor.takeIf { ejercicio.esTiempo },
        )
        check(cambiadas == 1) { "No existe la serie $numero" }
    }

    override suspend fun moverSeries(ejercicioSesionId: String, cambio: Int) =
        dao.moverSeries(ejercicioSesionId, cambio, EjercicioSesion.MAXIMO_SERIES)

    override suspend fun marcarEsfuerzo(ejercicioSesionId: String, esfuerzo: Esfuerzo) =
        dao.cambiarEsfuerzo(ejercicioSesionId, esfuerzo.ordinal)

    override suspend fun reemplazar(ejercicioSesionId: String, nuevoId: String) {
        val (enSesion, actual) = buscar(ejercicioSesionId)
        val nuevo = checkNotNull(catalogo.catalogo().ejercicio(nuevoId)) { "No existe $nuevoId" }
        val objetivo = objetivoAlReemplazar(actual, nuevo, enSesion.valorObjetivo)
        check(dao.reemplazar(ejercicioSesionId, nuevoId, objetivo) == 1) { "El ejercicio ya tiene series" }
    }

    override suspend fun ajustar(rutina: Rutina) = dao.ajustar(rutina.id, ejerciciosDe(rutina, sesionId = ""))

    override suspend fun reabrir(sesionId: String): Boolean = dao.reabrir(sesionId)

    override suspend fun irA(orden: Int) = dao.cambiarOrden(orden)

    override suspend fun cambiarDescanso(hasta: Long?) = dao.cambiarDescanso(hasta)

    override suspend fun terminar(): String? = dao.terminar(reloj.ahora())

    override suspend fun cancelar() = dao.cerrar(EstadoSesion.CANCELADA, reloj.ahora())

    private suspend fun buscar(ejercicioSesionId: String): Pair<EjercicioSesion, Ejercicio> {
        val sesion = checkNotNull(enCurso.first()) { "No hay un entrenamiento en curso" }
        val enSesion = sesion.ejercicios.first { it.id == ejercicioSesionId }
        return enSesion to checkNotNull(catalogo.catalogo().ejercicio(enSesion.ejercicioId))
    }

    private fun validar(ejercicio: Ejercicio, peso: Peso?, valor: Int) {
        require(valor > 0) { "Falta el valor de la serie" }
        require((peso != null) == ejercicio.usaPeso) { "El peso no corresponde al ejercicio" }
    }

    private fun nuevoId() = UUID.randomUUID().toString()
}

private fun SesionCompleta.aDominio() = Sesion(
    id = sesion.id,
    rutinaId = sesion.rutinaId,
    estado = sesion.estado,
    fecha = LocalDate.parse(sesion.fechaLocal),
    iniciadaEn = sesion.iniciadaEn,
    terminadaEn = sesion.terminadaEn,
    ordenActual = sesion.ordenActual,
    descansoHasta = sesion.descansoHasta,
    ejercicios = ejercicios.sortedBy { it.ejercicio.orden }.map { fila ->
        EjercicioSesion(
            id = fila.ejercicio.id,
            ejercicioId = fila.ejercicio.ejercicioId,
            orden = fila.ejercicio.orden,
            seriesObjetivo = fila.ejercicio.seriesObjetivo,
            valorObjetivo = fila.ejercicio.valorObjetivo,
            series = fila.series.sortedBy { it.numero }.map { it.aDominio() },
            esfuerzo = fila.ejercicio.esfuerzo.aEsfuerzo(),
            reemplazaA = fila.ejercicio.reemplazaA,
        )
    },
)

private fun Int?.aEsfuerzo(): Esfuerzo? = this?.let(Esfuerzo.entries::getOrNull)

private fun SerieEntity.aDominio() = Serie(
    numero = numero,
    peso = leerPeso(pesoCentesimas, unidad),
    valor = repeticiones ?: segundos ?: 0,
)

internal fun leerPeso(centesimas: Int?, unidad: UnidadPeso?): Peso? =
    if (centesimas != null && unidad != null) Peso(centesimas, unidad) else null
