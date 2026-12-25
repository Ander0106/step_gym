package com.step_gym.app.datos.preferencias

import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.step_gym.dominio.contrato.PreferenciasRepository
import com.step_gym.dominio.modelo.ColorApp
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

class PreferenciasDataStoreRepository @Inject constructor(
    private val almacen: DataStore<Preferences>,
) : PreferenciasRepository {

    override val color: Flow<ColorApp> = almacen.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { ColorApp.desde(it[COLOR]) }

    override suspend fun cambiarColor(color: ColorApp) {
        almacen.edit { it[COLOR] = color.name }
    }

    private companion object {
        val COLOR = stringPreferencesKey("color")
    }
}
