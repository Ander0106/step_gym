package com.step_gym.app.datos.repositorio

import com.step_gym.app.datos.db.MedicionDao
import com.step_gym.app.datos.db.MedicionEntity
import com.step_gym.app.datos.fotos.AlmacenFotos
import com.step_gym.dominio.contrato.MedicionRepository
import com.step_gym.dominio.contrato.Reloj
import com.step_gym.dominio.modelo.MedicionCorporal
import com.step_gym.dominio.modelo.Peso
import java.time.LocalDate
import java.util.UUID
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
                    id = it.id,
                    fecha = LocalDate.parse(it.fechaLocal),
                    registradaEn = it.registradaEn,
                    peso = leerPeso(it.pesoCentesimas, it.unidad),
                    foto = it.foto?.let(fotos::archivo)?.path,
                )
            }
        }
        .flowOn(Dispatchers.IO)

    override suspend fun guardar(peso: Peso?, foto: ByteArray?) {
        if (peso == null && foto == null) return
        enOrden {
            val hoy = reloj.hoy().toString()
            // El archivo se escribe antes que la base: si algo falla, no queda un registro sin su foto.
            dao.guardar(
                MedicionEntity(
                    id = UUID.randomUUID().toString(),
                    fechaLocal = hoy,
                    pesoCentesimas = peso?.centesimas,
                    unidad = peso?.unidad,
                    foto = foto?.let { fotos.guardar(hoy, it) },
                    registradaEn = reloj.ahora(),
                ),
            )
        }
    }

    override suspend fun borrarPeso(id: String) = cambiar(id) { it.copy(pesoCentesimas = null, unidad = null) }

    override suspend fun borrarFoto(id: String) = cambiar(id) { it.copy(foto = null) }

    /** Si queda sin peso ni foto, se borra el registro. */
    private suspend fun cambiar(id: String, cambio: (MedicionEntity) -> MedicionEntity) = enOrden {
        val nueva = dao.medicion(id)?.let(cambio) ?: return@enOrden
        if (nueva.pesoCentesimas == null && nueva.foto == null) dao.borrar(id) else dao.guardar(nueva)
    }

    /** De a un cambio por vez. Al final borra los archivos que ya no usa ningún registro. */
    private suspend fun enOrden(cambio: suspend () -> Unit) = withContext(Dispatchers.IO) {
        turno.withLock {
            cambio()
            fotos.dejarSolo(dao.fotos())
        }
    }
}
