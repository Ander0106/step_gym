package com.step_gym.app.datos.repositorio

import com.step_gym.app.datos.db.MedicionDao
import com.step_gym.app.datos.db.MedicionEntity
import com.step_gym.app.datos.fotos.AlmacenFotos
import com.step_gym.dominio.contrato.MedicionRepository
import com.step_gym.dominio.contrato.Reloj
import com.step_gym.dominio.modelo.MedicionCorporal
import com.step_gym.dominio.modelo.Peso
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

@Singleton
class MedicionRoomRepository @Inject constructor(
    private val dao: MedicionDao,
    private val fotos: AlmacenFotos,
    private val reloj: Reloj,
) : MedicionRepository {
    private val turno = Mutex()

    override val mediciones: Flow<List<MedicionCorporal>> = dao.observar()
        .map { filas ->
            filas.map {
                MedicionCorporal(
                    fecha = LocalDate.parse(it.fechaLocal),
                    peso = leerPeso(it.pesoCentesimas, it.unidad),
                    foto = it.foto?.let(fotos::archivo)?.path,
                )
            }
        }
        .flowOn(Dispatchers.IO)

    override suspend fun guardar(peso: Peso?, foto: ByteArray?) {
        if (peso == null && foto == null) return
        val hoy = reloj.hoy().toString()
        cambiar(hoy) { actual ->
            val base = actual ?: MedicionEntity(hoy, actualizadaEn = 0)
            base.copy(
                pesoCentesimas = peso?.centesimas ?: base.pesoCentesimas,
                unidad = peso?.unidad ?: base.unidad,
                foto = foto?.let { fotos.guardar(hoy, it) } ?: base.foto,
            )
        }
    }

    override suspend fun borrarPeso(fecha: LocalDate) =
        cambiar(fecha.toString()) { it?.copy(pesoCentesimas = null, unidad = null) }

    override suspend fun borrarFoto(fecha: LocalDate) = cambiar(fecha.toString()) { it?.copy(foto = null) }

    /** El archivo se escribe antes que la base y el viejo se borra después: si algo falla, no se pierde nada. */
    private suspend fun cambiar(fecha: String, cambio: (MedicionEntity?) -> MedicionEntity?) =
        withContext(Dispatchers.IO) {
            turno.withLock {
                val nueva = cambio(dao.delDia(fecha))
                if (nueva == null || (nueva.pesoCentesimas == null && nueva.foto == null)) {
                    dao.borrar(fecha)
                } else {
                    dao.guardar(nueva.copy(actualizadaEn = reloj.ahora()))
                }
                fotos.dejarSolo(dao.fotos())
            }
        }
}
