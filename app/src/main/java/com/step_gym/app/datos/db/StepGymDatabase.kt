package com.step_gym.app.datos.db

import androidx.room.Database
import androidx.room.RoomDatabase

/** Al cambiar una tabla: subir la versión y escribir su migración. Nunca borrar los datos. */
@Database(
    entities = [SesionEntity::class, SesionEjercicioEntity::class, SerieEntity::class],
    version = 1,
)
abstract class StepGymDatabase : RoomDatabase() {
    abstract fun sesionDao(): SesionDao
}
