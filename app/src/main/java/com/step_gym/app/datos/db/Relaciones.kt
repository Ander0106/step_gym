package com.step_gym.app.datos.db

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Relation
import com.step_gym.dominio.modelo.UnidadPeso

data class EjercicioConSeries(
    @Embedded val ejercicio: SesionEjercicioEntity,
    @Relation(parentColumn = "id", entityColumn = "sesion_ejercicio_id")
    val series: List<SerieEntity>,
)

data class SesionCompleta(
    @Embedded val sesion: SesionEntity,
    @Relation(entity = SesionEjercicioEntity::class, parentColumn = "id", entityColumn = "sesion_id")
    val ejercicios: List<EjercicioConSeries>,
)

/** Un ejercicio terminado, con el objetivo que tenía ese día. */
data class FilaHistorial(
    @ColumnInfo(name = "sesion_ejercicio_id") val sesionEjercicioId: String,
    @ColumnInfo(name = "fecha_local") val fechaLocal: String,
    @ColumnInfo(name = "series_objetivo") val seriesObjetivo: Int,
    @ColumnInfo(name = "valor_objetivo") val valorObjetivo: Int,
    val esfuerzo: Int?,
)

data class SesionFecha(
    val id: String,
    @ColumnInfo(name = "rutina_id") val rutinaId: String,
    @ColumnInfo(name = "fecha_local") val fechaLocal: String,
)

data class FilaMarca(
    @ColumnInfo(name = "ejercicio_id") val ejercicioId: String,
    @ColumnInfo(name = "fecha_local") val fechaLocal: String,
    @ColumnInfo(name = "peso_centesimas") val pesoCentesimas: Int?,
    val unidad: UnidadPeso?,
    val valor: Int,
)
