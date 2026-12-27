package com.step_gym.dominio.contrato

import com.step_gym.dominio.modelo.ColorApp
import com.step_gym.dominio.modelo.ModoApp
import com.step_gym.dominio.modelo.PlanElegido
import com.step_gym.dominio.modelo.Recordatorio
import com.step_gym.dominio.modelo.UnidadPeso
import kotlinx.coroutines.flow.Flow

interface PreferenciasRepository {
    val color: Flow<ColorApp>
    val modo: Flow<ModoApp>
    val unidad: Flow<UnidadPeso>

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
    suspend fun cambiarColor(color: ColorApp)
    suspend fun cambiarModo(modo: ModoApp)
    suspend fun cambiarUnidad(unidad: UnidadPeso)
    suspend fun elegirPlan(plan: PlanElegido)
    suspend fun posponerNivel(sesiones: Int)
    suspend fun cambiarBloqueo(activo: Boolean)
    suspend fun cambiarDescanso(segundos: Int)
    suspend fun cambiarRecordatorio(recordatorio: Recordatorio)
}
