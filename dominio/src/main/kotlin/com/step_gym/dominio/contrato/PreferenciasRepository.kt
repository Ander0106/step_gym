package com.step_gym.dominio.contrato

import com.step_gym.dominio.modelo.ColorApp
import com.step_gym.dominio.modelo.EdicionRutina
import com.step_gym.dominio.modelo.ModoApp
import com.step_gym.dominio.modelo.Objetivo
import com.step_gym.dominio.modelo.PlanElegido
import com.step_gym.dominio.modelo.Recordatorio
import com.step_gym.dominio.modelo.RutinaPlanificada
import com.step_gym.dominio.modelo.UnidadPeso
import kotlinx.coroutines.flow.Flow

interface PreferenciasRepository {
    val color: Flow<ColorApp>
    val modo: Flow<ModoApp>
    val unidad: Flow<UnidadPeso>

    val objetivo: Flow<Objetivo>

    /** Null si todavía no eligió un plan. */
    val plan: Flow<PlanElegido?>

    /** Cantidad de sesiones desde la que se puede proponer el nivel 2. */
    val proponerNivelDesde: Flow<Int>

    /** Si las fotos piden el bloqueo del teléfono para verse. */
    val bloquearFotos: Flow<Boolean>

    /** Segundos entre series, uno de [com.step_gym.dominio.reglas.Descanso.OPCIONES]. */
    val descanso: Flow<Int>

    /** Null si nunca lo configuró. */
    val recordatorio: Flow<Recordatorio?>

    /** Lo que cambió de la rutina de hoy, solo por esta vez. */
    val edicion: Flow<EdicionRutina?>

    /** Las que dejó armadas para un día, como mucho la pendiente y la de mañana. */
    val planificadas: Flow<List<RutinaPlanificada>>

    /** Ejercicios que guardó en lugar de los del plan, por id de rutina. */
    val propias: Flow<Map<String, List<String>>>
    suspend fun cambiarColor(color: ColorApp)
    suspend fun cambiarModo(modo: ModoApp)
    suspend fun cambiarUnidad(unidad: UnidadPeso)
    suspend fun cambiarObjetivo(objetivo: Objetivo)
    suspend fun elegirPlan(plan: PlanElegido)
    suspend fun editarRutina(edicion: EdicionRutina?)

    /** Reemplaza la que hubiera para esa fecha. */
    suspend fun planificar(rutina: RutinaPlanificada)

    /** Con null vuelve a la del plan. */
    suspend fun guardarRutina(rutinaId: String, ejercicios: List<String>?)
    suspend fun posponerNivel(sesiones: Int)
    suspend fun cambiarBloqueo(activo: Boolean)
    suspend fun cambiarDescanso(segundos: Int)
    suspend fun cambiarRecordatorio(recordatorio: Recordatorio)
}
