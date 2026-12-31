package com.step_gym.app

import com.step_gym.dominio.contrato.AvisoDescanso
import com.step_gym.dominio.contrato.AvisoRecordatorio
import com.step_gym.dominio.contrato.PreferenciasRepository
import com.step_gym.dominio.contrato.Reloj
import com.step_gym.dominio.modelo.ColorApp
import com.step_gym.dominio.modelo.ConteoPeso
import com.step_gym.dominio.modelo.EdicionRutina
import com.step_gym.dominio.modelo.Ejercicio
import com.step_gym.dominio.modelo.Equipo
import com.step_gym.dominio.modelo.Medicion
import com.step_gym.dominio.modelo.ModoApp
import com.step_gym.dominio.modelo.Musculo
import com.step_gym.dominio.modelo.Objetivo
import com.step_gym.dominio.modelo.PlanElegido
import com.step_gym.dominio.modelo.Recordatorio
import com.step_gym.dominio.modelo.RutinaPlanificada
import com.step_gym.dominio.modelo.UnidadPeso
import com.step_gym.dominio.reglas.Descanso
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow

class RelojFalso(var ahora: Long = 1_000_000, var hoy: LocalDate = LocalDate.of(2026, 12, 25)) : Reloj {
    private var transcurrido = 50_000L
    override fun ahora() = ahora
    override fun transcurrido() = transcurrido
    override fun hoy() = hoy

    fun avanzar(ms: Long) {
        ahora += ms
        transcurrido += ms
    }
}

class AvisoFalso : AvisoDescanso {
    var hasta: Long? = null
    override fun programar(hasta: Long) {
        this.hasta = hasta
    }

    override fun cancelar() {
        hasta = null
    }
}

class RecordatorioFalso : AvisoRecordatorio {
    var ultimo: Recordatorio? = null
    override fun programar(recordatorio: Recordatorio) {
        ultimo = recordatorio
    }
}

class PreferenciasFalsas : PreferenciasRepository {
    override val color = MutableStateFlow(ColorApp.INICIAL)
    override val modo = MutableStateFlow(ModoApp.INICIAL)
    override val unidad = MutableStateFlow(UnidadPeso.INICIAL)
    override val objetivo = MutableStateFlow(Objetivo.INICIAL)
    override val plan = MutableStateFlow<PlanElegido?>(null)
    override val proponerNivelDesde = MutableStateFlow(0)
    override val bloquearFotos = MutableStateFlow(false)
    override val descanso = MutableStateFlow(Descanso.INICIAL)
    override val recordatorio = MutableStateFlow<Recordatorio?>(null)
    override val edicion = MutableStateFlow<EdicionRutina?>(null)
    override val propias = MutableStateFlow(emptyMap<String, List<String>>())
    override val planificadas = MutableStateFlow(emptyList<RutinaPlanificada>())
    override suspend fun planificar(rutina: RutinaPlanificada) {
        planificadas.value = planificadas.value.filter { it.fecha != rutina.fecha } + rutina
    }

    override suspend fun editarRutina(edicion: EdicionRutina?) {
        this.edicion.value = edicion
    }

    override suspend fun guardarRutina(rutinaId: String, ejercicios: List<String>?) {
        propias.value = if (ejercicios == null) propias.value - rutinaId else propias.value + (rutinaId to ejercicios)
    }

    override suspend fun cambiarColor(color: ColorApp) {
        this.color.value = color
    }

    override suspend fun cambiarModo(modo: ModoApp) {
        this.modo.value = modo
    }

    override suspend fun cambiarUnidad(unidad: UnidadPeso) {
        this.unidad.value = unidad
    }

    override suspend fun cambiarObjetivo(objetivo: Objetivo) {
        this.objetivo.value = objetivo
    }

    override suspend fun elegirPlan(plan: PlanElegido) {
        this.plan.value = plan
    }

    override suspend fun posponerNivel(sesiones: Int) {
        proponerNivelDesde.value = sesiones
    }

    override suspend fun cambiarBloqueo(activo: Boolean) {
        bloquearFotos.value = activo
    }

    override suspend fun cambiarDescanso(segundos: Int) {
        descanso.value = segundos
    }

    override suspend fun cambiarRecordatorio(recordatorio: Recordatorio) {
        this.recordatorio.value = recordatorio
    }
}

fun ejercicioDePrueba(nombre: String, id: String = "prensa_piernas") = Ejercicio(
    id = id,
    nombre = nombre,
    nivelMinimo = 1,
    musculos = listOf(Musculo.entries.first()),
    equipo = Equipo.entries.first(),
    medicion = Medicion.entries.first(),
    conteoPeso = ConteoPeso.entries.first(),
    pesoInicial = null,
    pasoPeso = null,
    valorInicial = 12,
    valorObjetivo = 12,
    ajustes = "Acerca el asiento.",
    pasos = listOf("Apoya la espalda.", "Empuja."),
    errores = listOf("Despegar la cadera."),
    alternativas = emptyList(),
    fuentes = emptyList(),
    revisadoPor = null,
)
