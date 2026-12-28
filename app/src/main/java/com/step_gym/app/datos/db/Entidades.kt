package com.step_gym.app.datos.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.step_gym.dominio.modelo.EstadoSesion
import com.step_gym.dominio.modelo.UnidadPeso

@Entity(tableName = "sesion", indices = [Index("estado", "iniciada_en"), Index("fecha_local")])
data class SesionEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "rutina_id") val rutinaId: String,
    val estado: EstadoSesion,
    /** AAAA-MM-DD del día en que empezó. */
    @ColumnInfo(name = "fecha_local") val fechaLocal: String,
    @ColumnInfo(name = "iniciada_en") val iniciadaEn: Long,
    @ColumnInfo(name = "terminada_en") val terminadaEn: Long? = null,
    @ColumnInfo(name = "orden_actual") val ordenActual: Int = 0,
    @ColumnInfo(name = "descanso_hasta") val descansoHasta: Long? = null,
)

@Entity(
    tableName = "sesion_ejercicio",
    foreignKeys = [
        ForeignKey(
            entity = SesionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sesion_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("sesion_id", "orden", unique = true), Index("ejercicio_id")],
)
data class SesionEjercicioEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "sesion_id") val sesionId: String,
    @ColumnInfo(name = "ejercicio_id") val ejercicioId: String,
    @ColumnInfo(name = "reemplaza_a") val reemplazaA: String? = null,
    val orden: Int,
    @ColumnInfo(name = "series_objetivo") val seriesObjetivo: Int,
    @ColumnInfo(name = "valor_objetivo") val valorObjetivo: Int,
    val esfuerzo: Int? = null,
)

@Entity(
    tableName = "serie",
    foreignKeys = [
        ForeignKey(
            entity = SesionEjercicioEntity::class,
            parentColumns = ["id"],
            childColumns = ["sesion_ejercicio_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("sesion_ejercicio_id", "numero", unique = true)],
)
data class SerieEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "sesion_ejercicio_id") val sesionEjercicioId: String,
    val numero: Int,
    @ColumnInfo(name = "peso_centesimas") val pesoCentesimas: Int? = null,
    val unidad: UnidadPeso? = null,
    val repeticiones: Int? = null,
    val segundos: Int? = null,
    @ColumnInfo(name = "registrada_en") val registradaEn: Long,
)

/** Puede haber varias por día. Al menos uno de peso y foto tiene valor. */
@Entity(tableName = "medicion")
data class MedicionEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "fecha_local") val fechaLocal: String,
    @ColumnInfo(name = "peso_centesimas") val pesoCentesimas: Int? = null,
    val unidad: UnidadPeso? = null,
    /** Nombre del archivo en la carpeta privada de fotos. */
    val foto: String? = null,
    @ColumnInfo(name = "registrada_en") val registradaEn: Long,
)

@Entity(tableName = "nota_ejercicio")
data class NotaEntity(
    @PrimaryKey @ColumnInfo(name = "ejercicio_id") val ejercicioId: String,
    val texto: String,
    @ColumnInfo(name = "actualizada_en") val actualizadaEn: Long,
)
