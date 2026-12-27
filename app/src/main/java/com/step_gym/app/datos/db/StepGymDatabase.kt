package com.step_gym.app.datos.db

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase

/** Al cambiar una tabla: subir la versión y escribir su migración. Nunca borrar los datos. */
@Database(
    entities = [
        SesionEntity::class,
        SesionEjercicioEntity::class,
        SerieEntity::class,
        NotaEntity::class,
        MedicionEntity::class,
    ],
    version = 3,
    // 2: agrega nota_ejercicio. 3: agrega medicion.
    autoMigrations = [AutoMigration(from = 1, to = 2), AutoMigration(from = 2, to = 3)],
)
abstract class StepGymDatabase : RoomDatabase() {
    abstract fun sesionDao(): SesionDao
    abstract fun notaDao(): NotaDao
    abstract fun medicionDao(): MedicionDao
}
