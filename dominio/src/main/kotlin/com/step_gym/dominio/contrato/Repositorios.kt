package com.step_gym.dominio.contrato

import com.step_gym.dominio.modelo.Catalogo
import com.step_gym.dominio.modelo.Esfuerzo
import com.step_gym.dominio.modelo.Marca
import com.step_gym.dominio.modelo.MedicionCorporal
import com.step_gym.dominio.modelo.Peso
import com.step_gym.dominio.modelo.Recordatorio
import com.step_gym.dominio.modelo.Registro
import com.step_gym.dominio.modelo.Rutina
import com.step_gym.dominio.modelo.Sesion
import com.step_gym.dominio.modelo.SesionTerminada
import java.io.OutputStream
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

interface CatalogoRepository {
    suspend fun catalogo(): Catalogo
}

interface SesionRepository {
    val enCurso: Flow<Sesion?>

    /** De la más reciente a la más antigua. */
    val terminadas: Flow<List<SesionTerminada>>

    /** Todas las series terminadas, de la más antigua a la más reciente. */
    val marcas: Flow<List<Marca>>

    suspend fun sesion(id: String): Sesion?

    /** Registros terminados de este ejercicio, del más reciente al más antiguo y anteriores a [antesDe]. */
    suspend fun historial(ejercicioId: String, limite: Int, antesDe: Long? = null): List<Registro>

    /** Si ya hay una sesión en curso, la conserva y no crea otra. */
    suspend fun empezar(rutina: Rutina)

    /** Guarda la serie y el descanso juntos. Falla si ese número de serie ya existe. */
    suspend fun guardarSerie(ejercicioSesionId: String, numero: Int, peso: Peso?, valor: Int, descansoHasta: Long?)

    /** Cambia una serie ya guardada del entrenamiento en curso. No toca el descanso. */
    suspend fun corregirSerie(ejercicioSesionId: String, numero: Int, peso: Peso?, valor: Int)

    /** Suma o quita series por hacer en el entrenamiento en curso. No baja de las ya anotadas. */
    suspend fun moverSeries(ejercicioSesionId: String, cambio: Int)

    suspend fun marcarEsfuerzo(ejercicioSesionId: String, esfuerzo: Esfuerzo)

    /** Cambia el ejercicio por otra opción. Solo si todavía no tiene series. */
    suspend fun reemplazar(ejercicioSesionId: String, nuevoId: String)

    /** Deja el entrenamiento en curso con los ejercicios de [rutina]. Los que tienen series siempre quedan. */
    suspend fun ajustar(rutina: Rutina)

    suspend fun irA(orden: Int)

    suspend fun cambiarDescanso(hasta: Long?)

    /** Devuelve el id de la sesión terminada, o null si no tenía ninguna serie. */
    suspend fun terminar(): String?

    suspend fun cancelar()

    /** Vuelve a abrir el último entrenamiento terminado. Devuelve false si no es el último o ya hay otro en curso. */
    suspend fun reabrir(sesionId: String): Boolean
}

suspend fun SesionRepository.ultimaVez(ejercicioId: String, antesDe: Long? = null): Registro? =
    historial(ejercicioId, 1, antesDe).firstOrNull()

/** Una nota por ejercicio, como "Asiento en posición 4". */
interface NotaRepository {
    /** Texto de cada nota por id de ejercicio. */
    val notas: Flow<Map<String, String>>

    /** Un texto vacío borra la nota. */
    suspend fun guardar(ejercicioId: String, texto: String)
}

/** Peso corporal y fotos. Hay una medición por día. */
interface MedicionRepository {
    /** De la más reciente a la más antigua. */
    val mediciones: Flow<List<MedicionCorporal>>

    /** Agrega un registro nuevo: nunca cambia los anteriores. [foto] es un JPEG. */
    suspend fun guardar(peso: Peso?, foto: ByteArray?)

    suspend fun borrarPeso(id: String)

    suspend fun borrarFoto(id: String)
}

/** Todo lo que la persona guardó en la app. */
interface DatosPersonales {
    /** Escribe un ZIP con todos los registros y cierra [salida]. */
    suspend fun exportar(salida: OutputStream, conFotos: Boolean)

    /** Borra registros, fotos y preferencias. No se puede deshacer. */
    suspend fun borrarTodo()
}

/** Avisa que terminó el descanso, aunque la pantalla esté apagada. */
interface AvisoDescanso {
    fun programar(hasta: Long)
    fun cancelar()
}

/** Avisa los días que la persona eligió para entrenar. */
interface AvisoRecordatorio {
    /** Reemplaza el aviso anterior. Si está apagado, lo quita. */
    fun programar(recordatorio: Recordatorio)
}

interface Reloj {
    /** Milisegundos UTC. Cambia si la persona cambia la hora. */
    fun ahora(): Long

    /** Milisegundos desde que se encendió el teléfono. No cambia con la hora. */
    fun transcurrido(): Long

    fun hoy(): LocalDate
}
