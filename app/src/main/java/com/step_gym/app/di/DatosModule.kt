package com.step_gym.app.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import com.step_gym.app.datos.RelojAndroid
import com.step_gym.app.datos.catalogo.CatalogoAssetsRepository
import com.step_gym.app.datos.db.MIGRACION_3_4
import com.step_gym.app.datos.db.MedicionDao
import com.step_gym.app.datos.db.NotaDao
import com.step_gym.app.datos.db.SesionDao
import com.step_gym.app.datos.db.StepGymDatabase
import com.step_gym.app.datos.preferencias.PreferenciasDataStoreRepository
import com.step_gym.app.datos.repositorio.DatosPersonalesAndroid
import com.step_gym.app.datos.repositorio.MedicionRoomRepository
import com.step_gym.app.datos.repositorio.NotaRoomRepository
import com.step_gym.app.datos.repositorio.SesionRoomRepository
import com.step_gym.app.descanso.AvisoDescansoAndroid
import com.step_gym.app.recordatorio.AvisoRecordatorioAndroid
import com.step_gym.dominio.contrato.AvisoDescanso
import com.step_gym.dominio.contrato.AvisoRecordatorio
import com.step_gym.dominio.contrato.CatalogoRepository
import com.step_gym.dominio.contrato.DatosPersonales
import com.step_gym.dominio.contrato.MedicionRepository
import com.step_gym.dominio.contrato.NotaRepository
import com.step_gym.dominio.contrato.PreferenciasRepository
import com.step_gym.dominio.contrato.Reloj
import com.step_gym.dominio.contrato.SesionRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DatosModule {

    @Binds
    abstract fun preferencias(repositorio: PreferenciasDataStoreRepository): PreferenciasRepository

    @Binds
    abstract fun catalogo(repositorio: CatalogoAssetsRepository): CatalogoRepository

    @Binds
    abstract fun sesiones(repositorio: SesionRoomRepository): SesionRepository

    @Binds
    abstract fun notas(repositorio: NotaRoomRepository): NotaRepository

    @Binds
    abstract fun mediciones(repositorio: MedicionRoomRepository): MedicionRepository

    @Binds
    abstract fun datosPersonales(datos: DatosPersonalesAndroid): DatosPersonales

    @Binds
    abstract fun reloj(reloj: RelojAndroid): Reloj

    @Binds
    abstract fun avisoDescanso(aviso: AvisoDescansoAndroid): AvisoDescanso

    @Binds
    abstract fun avisoRecordatorio(aviso: AvisoRecordatorioAndroid): AvisoRecordatorio

    companion object {
        @Provides
        @Singleton
        fun baseDeDatos(@ApplicationContext context: Context): StepGymDatabase =
            Room.databaseBuilder(context, StepGymDatabase::class.java, "step_gym.db")
                .addMigrations(MIGRACION_3_4)
                .build()

        @Provides
        fun sesionDao(base: StepGymDatabase): SesionDao = base.sesionDao()

        @Provides
        fun notaDao(base: StepGymDatabase): NotaDao = base.notaDao()

        @Provides
        fun medicionDao(base: StepGymDatabase): MedicionDao = base.medicionDao()

        @Provides
        @Singleton
        fun almacen(@ApplicationContext context: Context): DataStore<Preferences> =
            PreferenceDataStoreFactory.create { context.preferencesDataStoreFile("preferencias") }
    }
}
