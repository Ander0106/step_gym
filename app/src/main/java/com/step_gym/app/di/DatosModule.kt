package com.step_gym.app.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import com.step_gym.app.datos.db.SesionDao
import com.step_gym.app.datos.db.StepGymDatabase
import com.step_gym.app.datos.preferencias.PreferenciasDataStoreRepository
import com.step_gym.dominio.contrato.PreferenciasRepository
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

    companion object {
        @Provides
        @Singleton
        fun baseDeDatos(@ApplicationContext context: Context): StepGymDatabase =
            Room.databaseBuilder(context, StepGymDatabase::class.java, "step_gym.db").build()

        @Provides
        fun sesionDao(base: StepGymDatabase): SesionDao = base.sesionDao()

        @Provides
        @Singleton
        fun almacen(@ApplicationContext context: Context): DataStore<Preferences> =
            PreferenceDataStoreFactory.create { context.preferencesDataStoreFile("preferencias") }
    }
}
