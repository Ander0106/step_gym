package com.step_gym.app.datos.preferencias

import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.step_gym.dominio.contrato.PreferenciasRepository
import com.step_gym.dominio.modelo.ColorApp
import com.step_gym.dominio.modelo.EdicionRutina
import com.step_gym.dominio.modelo.ModoApp
import com.step_gym.dominio.modelo.ModoPlan
import com.step_gym.dominio.modelo.Objetivo
import com.step_gym.dominio.modelo.PlanElegido
import com.step_gym.dominio.modelo.Recordatorio
import com.step_gym.dominio.modelo.RutinaPlanificada
import com.step_gym.dominio.modelo.UnidadPeso
import com.step_gym.dominio.reglas.Descanso
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

class PreferenciasDataStoreRepository @Inject constructor(
    private val almacen: DataStore<Preferences>,
) : PreferenciasRepository {

    private val datos = almacen.data.catch { if (it is IOException) emit(emptyPreferences()) else throw it }

    override val color: Flow<ColorApp> = datos.map { ColorApp.desde(it[COLOR]) }.distinctUntilChanged()

    override val modo: Flow<ModoApp> = datos.map { ModoApp.desde(it[MODO_APP]) }.distinctUntilChanged()

    override val unidad: Flow<UnidadPeso> = datos.map { UnidadPeso.desde(it[UNIDAD]) }.distinctUntilChanged()

    override val objetivo: Flow<Objetivo> = datos.map { Objetivo.desde(it[OBJETIVO]) }.distinctUntilChanged()

    override val plan: Flow<PlanElegido?> = datos.map { p ->
        val modo = ModoPlan.entries.find { it.name == p[MODO] }
        val dias = p[DIAS]?.takeIf { it in PlanElegido.DIAS }
        // Los planes guardados antes de que hubiera niveles son de principiante.
        val nivel = p[NIVEL]?.takeIf { it in PlanElegido.NIVELES } ?: PlanElegido.PRINCIPIANTE
        if (modo == null || dias == null) null else PlanElegido(modo, dias, nivel).valido()
    }.distinctUntilChanged()

    override val proponerNivelDesde: Flow<Int> = datos.map { it[PROPONER_DESDE] ?: 0 }.distinctUntilChanged()

    override val bloquearFotos: Flow<Boolean> = datos.map { it[BLOQUEAR_FOTOS] ?: true }.distinctUntilChanged()

    override val descanso: Flow<Int> =
        datos.map { p -> p[DESCANSO]?.takeIf { it in Descanso.OPCIONES } ?: Descanso.INICIAL }.distinctUntilChanged()

    override val recordatorio: Flow<Recordatorio?> = datos.map { p ->
        val minutos = p[RECORDATORIO_HORA]?.takeIf { it in 0 until 24 * 60 } ?: return@map null
        Recordatorio(
            activo = p[RECORDATORIO_ACTIVO] ?: false,
            dias = p[RECORDATORIO_DIAS].orEmpty().mapNotNull { n -> DayOfWeek.entries.find { it.name == n } }.toSet(),
            hora = LocalTime.of(minutos / 60, minutos % 60),
        )
    }.distinctUntilChanged()

    override val edicion: Flow<EdicionRutina?> = datos.map { p ->
        val rutina = p[EDICION_RUTINA] ?: return@map null
        EdicionRutina(rutina, p[EDICION_HECHAS] ?: 0, p[EDICION_EJERCICIOS].orEmpty().split(','))
    }.distinctUntilChanged()

    override val propias: Flow<Map<String, List<String>>> = datos.map { p ->
        p[PROPIAS].orEmpty().associate { it.substringBefore(':') to it.substringAfter(':').split(',') }
    }.distinctUntilChanged()

    override val planificadas: Flow<List<RutinaPlanificada>> = datos.map { p ->
        p[PLANIFICADAS].orEmpty().map(::leerPlanificada)
    }.distinctUntilChanged()

    override suspend fun planificar(rutina: RutinaPlanificada) {
        almacen.edit { p ->
            val otras = p[PLANIFICADAS].orEmpty().map(::leerPlanificada).filter { it.fecha != rutina.fecha }
            p[PLANIFICADAS] = (otras + rutina).sortedByDescending { it.fecha }.take(2)
                .map { "${it.fecha}:${it.rutinaId}:${it.ejercicios.joinToString(",")}" }.toSet()
        }
    }

    private fun leerPlanificada(texto: String): RutinaPlanificada {
        val (fecha, rutina, ejercicios) = texto.split(':', limit = 3)
        return RutinaPlanificada(LocalDate.parse(fecha), rutina, ejercicios.split(','))
    }

    override suspend fun editarRutina(edicion: EdicionRutina?) {
        almacen.edit {
            if (edicion == null) {
                it.remove(EDICION_RUTINA)
                it.remove(EDICION_HECHAS)
                it.remove(EDICION_EJERCICIOS)
            } else {
                it[EDICION_RUTINA] = edicion.rutinaId
                it[EDICION_HECHAS] = edicion.hechas
                it[EDICION_EJERCICIOS] = edicion.ejercicios.joinToString(",")
            }
        }
    }

    override suspend fun guardarRutina(rutinaId: String, ejercicios: List<String>?) {
        almacen.edit { p ->
            val otras = p[PROPIAS].orEmpty().filterNot { it.startsWith("$rutinaId:") }.toSet()
            p[PROPIAS] = otras + listOfNotNull(ejercicios?.joinToString(",", prefix = "$rutinaId:"))
        }
    }

    override suspend fun cambiarColor(color: ColorApp) {
        almacen.edit { it[COLOR] = color.name }
    }

    override suspend fun cambiarModo(modo: ModoApp) {
        almacen.edit { it[MODO_APP] = modo.name }
    }

    override suspend fun cambiarUnidad(unidad: UnidadPeso) {
        almacen.edit { it[UNIDAD] = unidad.name }
    }

    override suspend fun cambiarObjetivo(objetivo: Objetivo) {
        almacen.edit { it[OBJETIVO] = objetivo.name }
    }

    override suspend fun elegirPlan(plan: PlanElegido) {
        almacen.edit {
            it[MODO] = plan.modo.name
            it[DIAS] = plan.dias
            it[NIVEL] = plan.nivel
        }
    }

    override suspend fun posponerNivel(sesiones: Int) {
        almacen.edit { it[PROPONER_DESDE] = sesiones }
    }

    override suspend fun cambiarBloqueo(activo: Boolean) {
        almacen.edit { it[BLOQUEAR_FOTOS] = activo }
    }

    override suspend fun cambiarDescanso(segundos: Int) {
        almacen.edit { it[DESCANSO] = segundos }
    }

    override suspend fun cambiarRecordatorio(recordatorio: Recordatorio) {
        almacen.edit { p ->
            p[RECORDATORIO_ACTIVO] = recordatorio.activo
            p[RECORDATORIO_DIAS] = recordatorio.dias.map { it.name }.toSet()
            p[RECORDATORIO_HORA] = recordatorio.hora.hour * 60 + recordatorio.hora.minute
        }
    }

    private companion object {
        val DESCANSO = intPreferencesKey("descanso_segundos")
        val RECORDATORIO_ACTIVO = booleanPreferencesKey("recordatorio_activo")
        val RECORDATORIO_DIAS = stringSetPreferencesKey("recordatorio_dias")
        val RECORDATORIO_HORA = intPreferencesKey("recordatorio_minuto_del_dia")
        val OBJETIVO = stringPreferencesKey("plan_objetivo")
        val MODO = stringPreferencesKey("plan_modo")
        val DIAS = intPreferencesKey("plan_dias")
        val BLOQUEAR_FOTOS = booleanPreferencesKey("bloquear_fotos")
        val NIVEL = intPreferencesKey("plan_nivel")
        val PROPONER_DESDE = intPreferencesKey("proponer_nivel_desde")
        val MODO_APP = stringPreferencesKey("modo_claro_oscuro")
        val EDICION_RUTINA = stringPreferencesKey("edicion_rutina")
        val EDICION_HECHAS = intPreferencesKey("edicion_hechas")
        val EDICION_EJERCICIOS = stringPreferencesKey("edicion_ejercicios")

        /** Cada una es "rutina:ejercicio,ejercicio". */
        val PROPIAS = stringSetPreferencesKey("rutinas_propias")

        /** Cada una es "fecha:rutina:ejercicio,ejercicio". */
        val PLANIFICADAS = stringSetPreferencesKey("rutinas_planificadas")
        val COLOR = stringPreferencesKey("color")
        val UNIDAD = stringPreferencesKey("unidad")
    }
}
