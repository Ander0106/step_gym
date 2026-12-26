package com.step_gym.app.datos.db

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase

/** Al cambiar una tabla: subir la versión y escribir su migración. Nunca borrar los datos. */
@Database(
    entities = [SesionEntity::class, SesionEjercicioEntity::class, SerieEntity::class, NotaEntity::class],
    version = 2,
    // 2: agrega nota_ejercicio.
    autoMigrations = [AutoMigration(from = 1, to = 2)],
)
abstract class StepGymDatabase : RoomDatabase() {
    abstract fun sesionDao(): SesionDao
    abstract fun notaDao(): NotaDao
}
