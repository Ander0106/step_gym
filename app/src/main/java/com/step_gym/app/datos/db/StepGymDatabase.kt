package com.step_gym.app.datos.db

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/** La medición pasa de identificarse por el día a tener su propio id. Las que había usan su fecha. */
val MIGRACION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE medicion_nueva (id TEXT NOT NULL, fecha_local TEXT NOT NULL, peso_centesimas INTEGER, " +
                "unidad TEXT, foto TEXT, registrada_en INTEGER NOT NULL, PRIMARY KEY(id))",
        )
        db.execSQL(
            "INSERT INTO medicion_nueva SELECT fecha_local, fecha_local, peso_centesimas, unidad, foto, actualizada_en " +
                "FROM medicion ORDER BY fecha_local",
        )
        db.execSQL("DROP TABLE medicion")
        db.execSQL("ALTER TABLE medicion_nueva RENAME TO medicion")
    }
}

/** Al cambiar una tabla: subir la versión y escribir su migración. Nunca borrar los datos. */
@Database(
    entities = [
        SesionEntity::class,
        SesionEjercicioEntity::class,
        SerieEntity::class,
        NotaEntity::class,
        MedicionEntity::class,
    ],
    version = 4,
    // 2: agrega nota_ejercicio. 3: agrega medicion. 4: varias mediciones por día (MIGRACION_3_4).
    autoMigrations = [AutoMigration(from = 1, to = 2), AutoMigration(from = 2, to = 3)],
)
abstract class StepGymDatabase : RoomDatabase() {
    abstract fun sesionDao(): SesionDao
    abstract fun notaDao(): NotaDao
    abstract fun medicionDao(): MedicionDao
}
